package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcengine.mclibs.bukkit.agent.AgentCommands;
import io.github.mcengine.mclibs.bukkit.agent.AgentServices;
import io.github.mcengine.mclibs.bukkit.agent.AgentsConfig;
import io.github.mcengine.mclibs.bukkit.agent.PlayerLookupTool;
import io.github.mcengine.mclibs.bukkit.log.PluginLogs;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformSchedulers;
import io.github.mcengine.mclibs.bukkit.settings.PluginSettings;
import io.github.mcengine.mclibs.bukkit.version.PluginVersions;
import io.github.mcoriax.mcidentity.bukkit.config.DatabaseOptions;
import io.github.mcoriax.mcidentity.bukkit.storage.StorageRetry;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents.BukkitRuneToolPort;
import io.github.mcoriax.mcidentityrune.bukkit.commands.MCIdentityRuneCommand;
import io.github.mcoriax.mcidentityrune.bukkit.listeners.RuneGuiListener;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.tabcompleter.MCIdentityRuneTabCompleter;
import io.github.mcoriax.mcidentityrune.bukkit.util.Chat;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneManager;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import io.github.mcoriax.mcidentityrune.common.RuneLogEntries;
import io.github.mcoriax.mcidentityrune.tools.GetMyRunesTool;
import io.github.mcoriax.mcidentityrune.tools.ListRuneTypesTool;
import io.github.mcoriax.mcidentityrune.tools.RuneAdminTools;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

/**
 * The plugin on every server: it owns the start and stop order.
 *
 * <p>Runes are permanent slot assignments on a player. They are stored in this
 * plugin's own database rather than on an item, because an equipped rune has to
 * survive a relog and follow the player, not the item that granted it.</p>
 *
 * <p>This class has to load on every MCIdentity version, or the check in
 * {@link #start()} never runs: no field, parameter or return type that the
 * JVM resolves while loading it may come from MCIdentity.</p>
 */
final class MCIdentityRuneLifecycle {

    /** The lowest MCIdentity version this add-on runs on. */
    private static final String MINIMUM_CORE_VERSION = "10.0.0";

    /** A class that exists only in {@value #MINIMUM_CORE_VERSION} and later, as text so that naming it never loads it. */
    private static final String CORE_CLASS = "io.github.mcoriax.mcidentity.api.display.IdentityDisplay";

    private final JavaPlugin plugin;

    private StorageRetry storage;
    private IMCIdentityRuneDB database;
    private MCIdentityRuneProvider provider;
    private volatile MCIdentityRuneService service;

    /**
     * @param plugin The plugin this starts and stops.
     */
    MCIdentityRuneLifecycle(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    /** Starts the plugin. */
    void start() {
        if (!isCoreSupported(plugin.getClass().getClassLoader())) {
            plugin.getLogger().severe("MCIdentity " + MINIMUM_CORE_VERSION + " or newer is required. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }

        PluginSettings.load(plugin, DefaultSettings.YAML);

        AgentAccess agents = AgentsConfig.access(plugin);
        plugin.getLogger().info("AI agent model: " + (agents.settings().globalModel(Modality.TEXT)
                ? "global (MCAgents)" : agents.settings().model(Modality.TEXT)));

        MCIdentityProvider identity = plugin.getServer().getServicesManager().load(MCIdentityProvider.class);
        if (identity == null) {
            plugin.getLogger().severe("MCIdentity is not enabled. Disabling...");
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        PlatformScheduler scheduler = PlatformSchedulers.create(plugin);
        if (!startStorage(scheduler, agents)) {
            plugin.getServer().getPluginManager().disablePlugin(plugin);
            return;
        }
        service = new MCIdentityRuneService(scheduler, provider,
                ProfessionLookup.create(plugin, identity), new PlayerAlerts(plugin, Chat.CHAT));

        PluginCommand command = plugin.getCommand("rune");
        command.setExecutor(new MCIdentityRuneCommand(service, scheduler));
        command.setTabCompleter(new MCIdentityRuneTabCompleter());
        PluginVersions.enable(plugin, "rune", Permissions.VERSION);
        AgentCommands.enable(plugin, "rune", "mcoriax.mcidentity.rune.command");
        PluginLogs.enable(plugin, "rune", "mcoriax.mcidentity.rune.command");
        plugin.getServer().getPluginManager().registerEvents(new RuneGuiListener(), plugin);
        BukkitRuneToolPort port = new BukkitRuneToolPort(plugin.getServer(), () -> service);
        List<AgentTool> tools = new ArrayList<>(RuneAdminTools.all(port));
        tools.add(new GetMyRunesTool(port));
        tools.add(new ListRuneTypesTool(port));
        tools.add(PlayerLookupTool.of(plugin.getServer(), "get_player_runes", "List the runes one player has equipped.",
                "rune", "mcoriax.mcidentity.rune.tool.get_player_runes", port::describe));
        AgentServices.register(plugin, tools);

        plugin.getServer().getServicesManager().register(
                MCIdentityRuneProvider.class, provider, plugin, ServicePriority.Normal);
        plugin.getLogger().info("MCIdentityRunePlugin has been enabled!");
    }

    /** Stops the plugin, also after a refused or failed start. */
    void stop() {
        service = null;
        plugin.getServer().getServicesManager().unregisterAll(plugin);
        if (storage != null) {
            storage.stop();
        }
        if (database != null) {
            database.shutdown();
        }
        plugin.getLogger().info("MCIdentityRunePlugin has been disabled!");
    }

    /**
     * Starts the backend named by {@code database.type}.
     * @param scheduler The plugin's scheduler.
     * @param agents    What the agent work of this plugin runs on.
     * @return False when the backend cannot be created from the configuration.
     */
    private boolean startStorage(PlatformScheduler scheduler, AgentAccess agents) {
        String type = plugin.getConfig().getString("database.type", "sqlite");
        try {
            database = PluginLogs.of(plugin).observe(IMCIdentityRuneDB.class, MCIdentityRuneManager.createDatabase(type,
                    DatabaseOptions.read(plugin.getConfig(), plugin.getDataFolder(), type, "mcidentityrune.db")),
                    RuneLogEntries::describe);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().severe(e.getMessage() + ". Disabling...");
            return false;
        }
        provider = new MCIdentityRuneProvider(database, agents);
        storage = new StorageRetry(scheduler, plugin.getLogger(), type, "created the rune schema", database::initializeSchema);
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
}
