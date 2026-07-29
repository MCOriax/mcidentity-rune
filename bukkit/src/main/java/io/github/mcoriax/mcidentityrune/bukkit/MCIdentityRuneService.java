package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.api.IdentitySource;
import io.github.mcoriax.mcidentityrune.api.RuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the identity lookup, so callers never
 * have to remember that a rune belongs to an identity rather than a player —
 * they pass a {@link Player}, and this class resolves which identity that
 * currently means.</p>
 */
public final class MCIdentityRuneService {

    private final Plugin plugin;
    private final RuneProvider provider;
    private final IdentitySource identitySource;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param provider       The storage facade.
     * @param identitySource Resolves which identity a player is wearing.
     */
    public MCIdentityRuneService(Plugin plugin, RuneProvider provider, IdentitySource identitySource) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.identitySource = Objects.requireNonNull(identitySource, "identitySource");
    }

    /**
     * @return The storage facade.
     */
    public RuneProvider provider() {
        return provider;
    }

    /**
     * Resolves the identity a player is currently wearing.
     *
     * <p>Empty means "show nothing". Never substitute a player-keyed lookup:
     * runes belong to identities.</p>
     *
     * @param player The player.
     * @return The active identity, or empty when there is none.
     */
    public Optional<ActiveIdentity> activeIdentity(Player player) {
        return player == null ? Optional.empty() : identitySource.activeIdentity(player.getUniqueId());
    }

    /**
     * Equips a rune into a slot, or clears it, for the identity the player is
     * currently wearing.
     *
     * <p>The identity is resolved once, up front, and the write is made against
     * that UUID. A player who swaps identity mid-interaction therefore cannot
     * write to the identity they just left.</p>
     *
     * @param player   The player performing the change.
     * @param slot     The rune slot number.
     * @param runeCode The rune code to equip, or null to clear the slot.
     * @return A future completing with true when the change was saved, or false
     *         when it was refused.
     */
    public CompletableFuture<Boolean> setRune(Player player, int slot, String runeCode) {
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null || identity.isBaseProfession()) {
            return CompletableFuture.completedFuture(false);
        }

        MCIdentityRuneSetEvent event =
                new MCIdentityRuneSetEvent(player, identity.identityUuid(), slot, runeCode);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return CompletableFuture.completedFuture(false);
        }

        return provider.setEquippedRune(identity.identityUuid(), slot, runeCode)
                .thenApply(ignored -> true);
    }
}
