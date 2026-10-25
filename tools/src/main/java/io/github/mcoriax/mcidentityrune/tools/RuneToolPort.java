package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Everything the rune tools read from the running server.
 *
 * <p>The bukkit module implements this against the live plugin. Keeping it a
 * pure Java interface keeps platform types out of this module and lets the
 * tools be tested without a server.</p>
 */
public interface RuneToolPort {

    /**
     * Whether a player with this UUID is online on this server.
     * @param playerUuid The player UUID.
     * @return True when the player is online.
     */
    boolean isOnlinePlayer(UUID playerUuid);

    /**
     * Resolves the identity the player is currently wearing.
     *
     * <p>Empty means "show nothing": the player is offline, between identities,
     * or MCIdentity could not be read. Callers never fall back to a player-keyed
     * lookup.</p>
     *
     * @param playerUuid The player UUID.
     * @return A future containing the active identity, or empty when there is none.
     */
    CompletableFuture<Optional<ActiveIdentity>> activeIdentity(UUID playerUuid);

    /**
     * Reads the runes an identity holds.
     * @param identityUuid The identity UUID, never a player UUID.
     * @return A future containing slot number to rune system code.
     */
    CompletableFuture<Map<Integer, String>> equippedRunes(UUID identityUuid);

    /**
     * Reads every rune type registered on the server.
     * @return A future containing the registered rune types.
     */
    CompletableFuture<Collection<Rune>> runeTypes();

    /**
     * Gets how many rune slots an identity has.
     * @return The slot count; slots are numbered from 1.
     */
    int slotCount();

    /**
     * Gets the slot number reserved for the ultimate rune.
     * @return The ultimate slot number.
     */
    int ultimateSlot();
}
