package io.github.mcoriax.mcidentityrune.papermc;

import io.github.mcoriax.mcidentityrune.bukkit.AbstractMCIdentityRunePlugin;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.BukkitPlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.PlatformScheduler;

/**
 * PaperMC entry point.
 * <p>
 * Paper still ticks the whole world on a single main thread, so it shares the
 * classic Bukkit scheduler with SpigotMC; the rest of the bootstrap is inherited
 * from {@link AbstractMCIdentityRunePlugin}.
 * </p>
 */
public class MCIdentityRunePlugin extends AbstractMCIdentityRunePlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new BukkitPlatformScheduler(this);
    }
}
