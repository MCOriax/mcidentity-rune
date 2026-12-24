package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents.BukkitRuneToolPort;
import io.github.mcoriax.mcidentityrune.bukkit.commands.MCIdentityRuneCommand;
import io.github.mcoriax.mcidentityrune.bukkit.listeners.RuneGuiListener;
import io.github.mcoriax.mcidentityrune.bukkit.tabcompleter.MCIdentityRuneTabCompleter;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneManager;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import io.github.mcoriax.mcidentityrune.tools.GetMyRunesTool;
import io.github.mcoriax.mcidentityrune.tools.ListRuneTypesTool;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/**
 * The plugin on every server: it owns the start and stop order.
 *
 * <p>Runes are permanent slot assignments on a player. They are stored in this
 * plugin's own database rather than on an item, because an equipped rune has to
 * survive a relog and follow the player, not the item that granted it.</p>
 *
 * <p>This class has to load on every MCIdentity version, or the check in
 * {@link #onEnable()} never runs: no field, parameter or return type that the
 * JVM resolves while loading it may come from MCIdentity.</p>
 */
public class MCIdentityRunePlugin extends JavaPlugin {

    /** The lowest MCIdentity version this add-on runs on. */
    private static final String MINIMUM_CORE_VERSION = "7.0.0";

    /** A class that exists only in {@value #MINIMUM_CORE_VERSION} and later, as text so that naming it never loads it. */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.common.IdentityServer";

    private StorageRetry storage;
    private IMCIdentityRuneDB database;
    private MCIdentityRuneProvider provider;
    private volatile MCIdentityRuneService service;

    /** The {@code agents} block of config.yml, all {@code global} until enabled. */
    private volatile AgentsSettings agentsSettings = new AgentsSettings(null, null);

    @Override
    public void onEnable() {
        if (!isCoreSupported(getClassLoader())) {
            getLogger().severe("MCIdentity " + MINIMUM_CORE_VERSION + " or newer is required. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        // A disabled plugin writes config.yml, which holds the switch, and nothing else.
        saveDefaultConfig();
        if (!getConfig().getBoolean("enable", false)) {
            getLogger().warning("Plugin is disabled in config.yml. No data files were generated. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }

        agentsSettings = AgentsConfig.read(getConfig());
        getLogger().info("AI agent model: " + (agentsSettings.globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agentsSettings.model(Modality.TEXT)));

        MCIdentityProvider identity = getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            getLogger().severe("MCIdentity is not enabled. Disabling...");
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        PlatformScheduler scheduler = PlatformSchedulers.create(this);
        if (!startStorage(scheduler)) {
            getServer().getPluginManager().disablePlugin(this);
            return;
        }
        service = new MCIdentityRuneService(scheduler, provider, identity::getActiveProfession);

        PluginCommand command = getCommand("rune");
        command.setExecutor(new MCIdentityRuneCommand(service, scheduler));
        command.setTabCompleter(new MCIdentityRuneTabCompleter());
        getServer().getPluginManager().registerEvents(new RuneGuiListener(), this);
        BukkitRuneToolPort port = new BukkitRuneToolPort(this);
        AgentServices.register(this, List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port)));

        getServer().getServicesManager().register(
                MCIdentityRuneProvider.class, provider, this, ServicePriority.Normal);
        getLogger().info("MCIdentityRunePlugin has been enabled!");
    }

    @Override
    public void onDisable() {
        service = null;
        getServer().getServicesManager().unregisterAll(this);
        if (storage != null) {
            storage.stop();
        }
        if (database != null) {
            database.shutdown();
        }
        getLogger().info("MCIdentityRunePlugin has been disabled!");
    }

    /**
     * Starts the backend named by {@code database.type}.
     * @param scheduler The plugin's scheduler.
     * @return False when the backend cannot be created from the configuration.
     */
    private boolean startStorage(PlatformScheduler scheduler) {
        String type = getConfig().getString("database.type", "sqlite");
        try {
            database = MCIdentityRuneManager.createDatabase(type,
                    DatabaseOptions.read(getConfig(), getDataFolder(), type, "mcidentityrune.db"));
        } catch (IllegalArgumentException e) {
            getLogger().severe(e.getMessage() + ". Disabling...");
            return false;
        }
        provider = new MCIdentityRuneProvider(database);
        storage = new StorageRetry(scheduler, getLogger(), type, "created the rune schema", database::initializeSchema);
        storage.start();
        return true;
    }

    /**
     * Whether the MCIdentity a class loader sees is new enough.
     * @param loader The class loader, normally this plugin's own.
     * @return False on a version older than {@value #MINIMUM_CORE_VERSION}.
     */
    static boolean isCoreSupported(ClassLoader loader) {
        try {
            Class.forName(CORE_CLASS, false, loader);
            return true;
        } catch (ClassNotFoundException | LinkageError e) {
            return false;
        }
    }

    /** {@return the runtime facade, or null while the plugin is not running} */
    public MCIdentityRuneService getRuneService() {
        return service;
    }

    /** {@return whether the rune schema exists} */
    public boolean isStorageInitialized() {
        return storage != null && storage.isInitialized();
    }

    /** {@return the {@code agents} block as written in config.yml} */
    public AgentsSettings getAgentsSettings() {
        return agentsSettings;
    }

    /** {@return the model this plugin's agent work runs on, blank when it is global and MCAgents has none} */
    public String getAgentsModel() {
        return agentsSettings.resolveModel(Modality.TEXT, AgentServices.find(this));
    }

    /** {@return the API key this plugin's agent work spends, blank when it is global and MCAgents has none} */
    public String getAgentsToken() {
        return agentsSettings.resolveToken(AgentServices.find(this));
    }
}
