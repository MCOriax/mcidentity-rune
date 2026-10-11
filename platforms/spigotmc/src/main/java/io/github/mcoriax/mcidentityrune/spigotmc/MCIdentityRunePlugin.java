package io.github.mcoriax.mcidentityrune.spigotmc;

import io.github.mcoriax.mcidentity.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.AbstractMCIdentityRunePlugin;

/**
 * SpigotMC entry point.
 * <p>
 * Installs the classic Bukkit scheduler; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentityRunePlugin}.
 * </p>
 */
public class MCIdentityRunePlugin extends AbstractMCIdentityRunePlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
