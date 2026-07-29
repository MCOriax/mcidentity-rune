package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Shared bootstrap for every platform plugin entry point.
 * <p>
 * The enable/disable lifecycle, config loading, and hard dependency
 * verification are identical across SpigotMC, PaperMC, and Folia. Each platform
 * module supplies only its scheduler via {@link #createScheduler()} and extends
 * this class with a concrete entry point.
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
     * <p>MCIdentity 4.0.0 is the release that removed its own rune system, so
     * it is the first version where runes belong here and nowhere else. An older
     * core still answers the identity lookups this add-on makes, which is why a
     * mismatch is a warning rather than a refusal to enable — but it also still
     * ships its own rune commands and GUI, so the two systems would sit side by
     * side and confuse players.</p>
     */
    public static final String MINIMUM_CORE_VERSION = "4.0.0";

    /**
     * Supplies the platform specific scheduler installed during {@link #onEnable()}.
     * @return the scheduler implementation for this platform.
     */
    protected abstract PlatformScheduler createScheduler();

    @Override
    public void onEnable() {
        Schedulers.set(createScheduler());

        // Only config.yml is written up front, because the enable flag lives in
        // it and the admin needs the file to toggle the plugin on. Everything
        // else, including the SQLite database file, is generated only once the
        // plugin is enabled, so a disabled plugin never litters the data folder.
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

        getLogger().info("MCIdentityRunePlugin has been enabled!");
    }

    /**
     * Warns when the installed core plugin predates the rune decoupling.
     *
     * <p>Only the major version is compared: the lookups this add-on uses are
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
        getLogger().info("MCIdentityRunePlugin has been disabled!");
    }
}
