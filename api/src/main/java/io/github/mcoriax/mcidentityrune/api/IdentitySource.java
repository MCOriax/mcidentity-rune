package io.github.mcoriax.mcidentityrune.api;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;

import java.util.Optional;
import java.util.UUID;

/**
 * Supplies the identity a player is currently wearing.
 *
 * <p>This is the whole of what MCIdentityRune reads from the core MCIdentity
 * plugin. Keeping it behind a pure Java interface lets the rune logic be tested
 * without a running server, and keeps the core plugin's types out of the
 * {@code api} and {@code common} modules.</p>
 *
 * <p>Implementations must be cheap enough to call inside an event handler: the
 * live binding is a synchronous, RAM-only read from MCIdentity's session cache,
 * never a database query.</p>
 */
@FunctionalInterface
public interface IdentitySource {

    /**
     * Gets the identity the player is currently wearing.
     *
     * <p>Returns empty when the player has no active session — offline, between
     * identity swaps, or when the core plugin could not be reached. Callers must
     * treat empty as "show nothing", never as an invitation to fall back to a
     * player-keyed lookup: runes belong to identities, and showing another of
     * the player's identities' runes would be worse than showing none.</p>
     *
     * @param playerUuid The UUID of the player.
     * @return An Optional containing the active identity, or empty if none.
     */
    Optional<ActiveIdentity> activeIdentity(UUID playerUuid);
}
