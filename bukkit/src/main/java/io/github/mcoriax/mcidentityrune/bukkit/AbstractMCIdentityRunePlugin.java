package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents.MCAgentsToolRegistrar;
import io.github.mcoriax.mcidentityrune.bukkit.tabcompleter.MCIdentityRuneTabCompleter;
import io.github.mcoriax.mcidentityrune.bukkit.commands.MCIdentityRuneCommand;
import io.github.mcoriax.mcidentityrune.bukkit.config.AgentsSettings;
import io.github.mcoriax.mcidentityrune.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentityrune.bukkit.config.MCAgentsGlobal;
import io.github.mcoriax.mcidentityrune.bukkit.identity.MCIdentityProfessionSource;
import io.github.mcoriax.mcidentityrune.bukkit.listeners.RuneGuiListener;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.bukkit.storage.RuneStorageInitializer;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneManager;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Optional;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, hard dependency verification,
 * and storage wiring are identical across SpigotMC, PaperMC, and Folia. Each
 * platform module supplies only its scheduler via {@link #createScheduler()} and
 * extends this class with a concrete entry point.
 * </p>
 * <p>
 * Runes are permanent slot assignments on a player. They are stored in this
 * plugin's own database rather than on an item, because an equipped rune has to
 * survive a relog and follow the player, not the item that granted it.
 * </p>
 */
public abstract class AbstractMCIdentityRunePlugin extends JavaPlugin {

    /**
     * Name of the core plugin this add-on extends.
     */
    public static final String CORE_PLUGIN_NAME = "MCIdentity";

    /**
     * Lowest core plugin version this add-on can run on.
     *
     * <p>MCIdentity 5.0.0 is the first release with profession wearing, where a
     * player has one character keyed by their own UUID and runes belong to it.
     * It also exports the scheduler types ({@code PlatformScheduler},
     * {@code PlatformTask}, {@code BukkitPlatformScheduler}) this add-on shares
     * with the core. An older core lacks them, so the add-on refuses to enable
     * rather than failing later.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "5.0.0";

    /**
     * The core class whose presence proves the shared scheduler types exist.
     * Held as a string so naming it never loads it.
     */
    private static final String CORE_SCHEDULER_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler";

    /**
     * The core class whose presence proves profession wearing (MCIdentity
     * 5.0.0), where runes belong to the player's own UUID. It lives in the
     * core's bukkit module, the one this add-on compiles against.
     */
    private static final String CORE_PROFESSION_CLASS =
            "io.github.mcoriax.mcidentity.bukkit.profession.ProfessionWearing";

    /**
     * Creates the schema on enable, retrying until the database answers; null
     * until a backend has been created.
     */
    private volatile RuneStorageInitializer storage;

    /**
     * The runtime facade shared by the listener and the command.
     */
    private MCIdentityRuneService service;

    /**
     * The {@code agents} block of {@code config.yml}, read on enable; both
     * values {@value AgentsSettings#GLOBAL} until then.
     */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    /**
     * Gets the {@code agents} block as configured, with {@code global} values
     * left unresolved.
     * @return The agents settings read on enable.
     */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /**
     * Gets the AI model this plugin's agent work runs on: {@code agents.text},
     * or MCAgents' own when it is {@code global}.
     * @return The model id, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(AgentsSettings.Modality.TEXT, new MCAgentsGlobal());
    }

    /**
     * Gets the OpenRouter API key this plugin's agent work runs on:
     * {@code agents.token}, or MCAgents' own when it is {@code global}.
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(new MCAgentsGlobal());
    }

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
        RuneStorageInitializer current = storage;
        return current != null && current.isInitialized();
    }

    @Override
    public void onEnable() {
        if (!coreSchedulerAvailable(getClassLoader())) {
            getLogger().severe(CORE_PLUGIN_NAME + " " + MINIMUM_CORE_VERSION + " or newer is required:"
                    + " the installed " + CORE_PLUGIN_NAME + " does not export the shared scheduler or wear professions."
                    + " Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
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

        agentsSettings = AgentsSettings.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(AgentsSettings.Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(AgentsSettings.Modality.TEXT)));

        Plugin corePlugin = getServer().getPluginManager().getPlugin(CORE_PLUGIN_NAME);
        if (corePlugin == null) {
            getLogger().severe("Required plugin " + CORE_PLUGIN_NAME + " was not found. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        Optional<MCIdentityProfessionSource> professionSource = MCIdentityProfessionSource.resolve(this, corePlugin);
        if (professionSource.isEmpty()) {
            getLogger().severe("Cannot resolve the worn profession without MCIdentity. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        if (!setupDatabase()) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        service = new MCIdentityRuneService(this, MCIdentityRuneProvider.instance, professionSource.get());

        getCommand("rune").setExecutor(new MCIdentityRuneCommand(this, service));
        getCommand("rune").setTabCompleter(new MCIdentityRuneTabCompleter());
        getServer().getPluginManager().registerEvents(new RuneGuiListener(service), this);

        // Optional: hands the read-only rune tools to MCAgents when it is
        // installed. Never fails the enable; an absent MCAgents is one info line.
        MCAgentsToolRegistrar.registerAll(this);

        getLogger().info("MCIdentityRunePlugin has been enabled!");
    }

    /**
     * Creates the storage backend named by {@code database.type} and starts
     * creating its schema.
     *
     * @return True when a backend was created; false when the configured type is
     *         unknown and the plugin cannot continue.
     */
    private boolean setupDatabase() {
        String type = getConfig().getString("database.type", "sqlite");

        IMCIdentityRuneDB database;
        try {
            database = MCIdentityRuneManager.createDatabase(type,
                    DatabaseOptions.read(getConfig(), getDataFolder(), type));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage()
                    + " (supported: sqlite, mysql, postgresql, mongodb, central). Disabling...");
            return false;
        }
        new MCIdentityRuneProvider(database);
        storage = new RuneStorageInitializer(getLogger());
        storage.start(database, type);
        return true;
    }

    /**
     * Whether the core plugin visible to the given class loader exports the
     * scheduler types this add-on shares with it, and wears professions.
     *
     * @param loader The class loader to probe, normally this plugin's own.
     * @return True when {@code PlatformScheduler} and {@code ProfessionWearing}
     *         can be found, false on a core
     *         older than {@value #MINIMUM_CORE_VERSION}.
     */
    static boolean coreSchedulerAvailable(ClassLoader loader) {
        try {
            Class.forName(CORE_SCHEDULER_CLASS, false, loader);
            Class.forName(CORE_PROFESSION_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    @Override
    public void onDisable() {
        RuneStorageInitializer current = storage;
        if (current != null) {
            current.stop();
        }
        if (MCIdentityRuneProvider.hasDatabase()) {
            MCIdentityRuneProvider.instance.shutdown();
        }
        service = null;
        getLogger().info("MCIdentityRunePlugin has been disabled!");
    }
}
