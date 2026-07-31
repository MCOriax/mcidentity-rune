package io.github.mcoriax.mcidentityrune.foliamc;

import io.github.mcoriax.mcidentityrune.bukkit.AbstractMCIdentityRunePlugin;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.foliamc.scheduler.FoliaPlatformScheduler;

/**
 * Folia entry point.
 * <p>
 * Installs the region-aware Folia scheduler so database callbacks land on the
 * thread owning the player's region; the rest of the bootstrap is inherited from
 * {@link AbstractMCIdentityRunePlugin}.
 * </p>
 */
public class MCIdentityRunePlugin extends AbstractMCIdentityRunePlugin {

    @Override
    protected PlatformScheduler createScheduler() {
        return new FoliaPlatformScheduler(this);
    }
}
