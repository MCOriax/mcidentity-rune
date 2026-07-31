package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.bukkit.tabcompleter.MCIdentityRuneTabCompleter;
import io.github.mcoriax.mcidentityrune.bukkit.commands.MCIdentityRuneCommand;
import io.github.mcoriax.mcidentityrune.bukkit.identity.MCIdentityBridge;
import io.github.mcoriax.mcidentityrune.bukkit.listeners.RuneGuiListener;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneManager;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, hard dependency verification,
 * and storage wiring are identical across SpigotMC, PaperMC, and Folia. Each
 * platform module supplies only its scheduler via {@link #createScheduler()} and
 * extends this class with a concrete entry point.
 * </p>
 * <p>
 * Runes are permanent slot assignments on an identity. They are stored in this
 * plugin's own database rather than on an item, because an equipped rune has to
 * survive a relog and follow the identity, not the item that granted it.
 * </p>
 */
public abstract class AbstractMCIdentityRunePlugin extends JavaPlugin {

    /**
     * Name of the core identity plugin this add-on extends.
     */
    public static final String CORE_PLUGIN_NAME = "MCIdentity";

    /**
     * Lowest core plugin version this add-on is built against.
     *
     * <p>MCIdentity 4.0.0 is the release that removed its own rune system, so it
     * is the first version where runes belong here and nowhere else. An older
     * core still answers the identity lookup this add-on makes, which is why a
     * mismatch is a warning rather than a refusal to enable — but it also still
     * ships its own rune GUI, so the two systems would sit side by side and
     * confuse players.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "4.0.0";

    /**
     * Milliseconds between storage initialization retries.
     */
    private static final long STORAGE_RETRY_PERIOD_MILLIS = 10_000L;

    /**
     * Whether the schema has been created successfully since enable.
     */
    private volatile boolean storageInitialized;

    /**
     * Guards against overlapping initialization attempts when one is still
     * waiting on the database while the retry ticker fires again.
     */
    private final AtomicBoolean storageInitAttemptInFlight = new AtomicBoolean();

    /**
     * The retry ticker driving initialization attempts until one succeeds.
     */
    private volatile PlatformTask storageRetryTask;

    /**
     * The runtime facade shared by the listener and the command.
     */
    private MCIdentityRuneService service;

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    /**
     * Gets the runtime facade.
     * @return The service, or null when the plugin failed to enable.
     */
    public MCIdentityRuneService getRuneService() {
        return service;
    }

    /**
     * Whether the schema has been created successfully.
     * @return True once storage initialization has completed.
     */
    public boolean isStorageInitialized() {
        return storageInitialized;
    }

    @Override
    public void onEnable() {
        Schedulers.set(createScheduler());

        // Only config.yml is written up front, because the enable flag lives in
        // it and the admin needs the file to toggle the plugin on. The SQLite
        // database file is created later, so a disabled plugin never litters the
        // data folder.
        saveDefaultConfig();

        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Plugin corePlugin = getServer().getPluginManager().getPlugin(CORE_PLUGIN_NAME);
        if (corePlugin == null) {
            getLogger().severe("Required plugin " + CORE_PLUGIN_NAME + " was not found. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        warnOnOutdatedCore(corePlugin);

        Optional<MCIdentityBridge> identitySource = MCIdentityBridge.resolve(this, corePlugin);
        if (identitySource.isEmpty()) {
            getLogger().severe("Cannot resolve the active identity without MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!setupDatabase()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        service = new MCIdentityRuneService(this, MCIdentityRuneProvider.instance, identitySource.get());

        getCommand("rune").setExecutor(new MCIdentityRuneCommand(this, service));
        getCommand("rune").setTabCompleter(new MCIdentityRuneTabCompleter());
        getServer().getPluginManager().registerEvents(new RuneGuiListener(service), this);

        getLogger().info("MCIdentityRunePlugin has been enabled!");
    }

    /**
     * Creates the storage backend named by {@code database.type} and starts the
     * schema initialization retry ticker.
     *
     * @return True when a backend was created; false when the configured type is
     *         unknown and the plugin cannot continue.
     */
    private boolean setupDatabase() {
        String type = getConfig().getString("database.type", "sqlite");

        IMCIdentityRuneDB database;
        try {
            database = MCIdentityRuneManager.createDatabase(type, databaseOptions(type));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        new MCIdentityRuneProvider(database);

        // The ticker keeps retrying until one attempt succeeds, so a briefly
        // unreachable database only delays startup instead of leaving the plugin
        // half-initialized. The first attempt runs immediately.
        storageRetryTask = Schedulers.runAsyncAtFixedRate(
                () -> attemptStorageInitialization(database, type),
                STORAGE_RETRY_PERIOD_MILLIS, STORAGE_RETRY_PERIOD_MILLIS);
        attemptStorageInitialization(database, type);
        return true;
    }

    /**
     * Runs one schema initialization attempt, skipping while storage is already
     * initialized or a previous attempt is still in flight.
     * @param database The storage backend to initialize.
     * @param type The configured database type, used in log messages.
     */
    private void attemptStorageInitialization(IMCIdentityRuneDB database, String type) {
        if (storageInitialized || !storageInitAttemptInFlight.compareAndSet(false, true)) {
            return;
        }
        database.initializeSchema().whenComplete((ignored, error) -> {
            storageInitAttemptInFlight.set(false);
            if (error == null) {
                storageInitialized = true;
                cancelStorageRetryTask();
                getLogger().info("Connected to " + type + " storage and created the rune schema");
            } else {
                getLogger().warning("Failed to initialize the " + type + " storage: "
                        + error.getMessage() + ". Retrying in 10 seconds...");
            }
        });
    }

    /**
     * Cancels the storage initialization retry ticker if it is still armed.
     */
    private void cancelStorageRetryTask() {
        PlatformTask task = storageRetryTask;
        if (task != null) {
            task.cancel();
            storageRetryTask = null;
        }
    }

    /**
     * Collects the connection settings of the selected database type.
     * @param type The configured database type.
     * @return The connection settings passed to the backend factory.
     */
    private Map<String, Object> databaseOptions(String type) {
        String normalized = type == null ? "" : type.trim().toLowerCase();
        String sectionPath = switch (normalized) {
            case "central", "central_server" -> "central_server";
            case "postgres" -> "database.postgresql";
            case "mongo" -> "database.mongodb";
            case "mariadb" -> "database.mysql";
            default -> "database." + normalized;
        };

        ConfigurationSection section = getConfig().getConfigurationSection(sectionPath);
        Map<String, Object> options = section != null
                ? new HashMap<>(section.getValues(false)) : new HashMap<>();

        if (normalized.equals("sqlite") || normalized.isEmpty()) {
            // The configured file name is relative to the plugin data folder.
            if (!getDataFolder().exists()) {
                getDataFolder().mkdirs();
            }
            String fileName = options.getOrDefault("file", "mcidentityrune.db").toString();
            options.put("file", new File(getDataFolder(), fileName).getAbsolutePath());
        }
        return options;
    }

    /**
     * Warns when the installed core plugin predates the rune decoupling.
     *
     * <p>Only the major version is compared: the lookup this add-on uses is
     * stable across a major line, and a stricter check would reject a perfectly
     * working server over a patch release.</p>
     * @param corePlugin The loaded MCIdentity plugin.
     */
    protected void warnOnOutdatedCore(Plugin corePlugin) {
        String version = corePlugin.getDescription().getVersion();
        int major;
        try {
            major = Integer.parseInt(version.split("\\.")[0].trim());
        } catch (RuntimeException e) {
            getLogger().warning("Could not read the " + CORE_PLUGIN_NAME + " version ('" + version
                    + "'). This add-on expects " + MINIMUM_CORE_VERSION + " or newer.");
            return;
        }
        if (major < 4) {
            getLogger().warning(CORE_PLUGIN_NAME + " " + version + " is installed, but this add-on"
                    + " expects " + MINIMUM_CORE_VERSION + " or newer. That release still ships its"
                    + " own rune system, so players may see two competing rune systems."
                    + " Upgrade the core plugin.");
        }
    }

    @Override
    public void onDisable() {
        cancelStorageRetryTask();
        if (MCIdentityRuneProvider.hasDatabase()) {
            MCIdentityRuneProvider.instance.shutdown();
        }
        service = null;
        getLogger().info("MCIdentityRunePlugin has been disabled!");
    }
}
