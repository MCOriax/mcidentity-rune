package io.github.mcoriax.mcidentityrune.bukkit;

import org.bukkit.plugin.java.JavaPlugin;

/**
 * The class the server loads. It only hands the server's calls to {@link MCIdentityRuneLifecycle};
 * the API of the plugin is {@code MCIdentityRuneProvider}.
 */
public final class MCIdentityRunePlugin extends JavaPlugin {

    private MCIdentityRuneLifecycle lifecycle;

    @Override
    public void onEnable() {
        lifecycle = new MCIdentityRuneLifecycle(this);
        lifecycle.start();
    }

    @Override
    public void onDisable() {
        lifecycle.stop();
    }
}
