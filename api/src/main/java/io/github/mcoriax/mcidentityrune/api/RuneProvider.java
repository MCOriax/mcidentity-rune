package io.github.mcoriax.mcidentityrune.api;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The public API other plugins compile against.
 *
 * <p>Every method takes the player's own UUID: a player has one character and
 * their runes belong to it.</p>
 */
public interface RuneProvider {

    /**
     * Registers a rune type, ignoring the call if the code already exists.
     * @param systemCode The unique rune code; lower-cased before storage.
     * @param displayName The human facing name.
     * @param item The Base64 item template, or null when the type has none.
     * @return A future that completes when registered.
     */
    CompletableFuture<Void> createRune(String systemCode, String displayName, String item);

    /**
     * Retrieves every registered rune type.
     * @return A future containing the registered runes, empty on failure.
     */
    CompletableFuture<Collection<Rune>> getRunes();

    /**
     * Retrieves the runes a player holds.
     * @param playerUuid The UUID of the player.
     * @return A future containing a map of slot number to rune system code.
     */
    CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid);

    /**
     * Equips a registered rune into an empty slot, replacing nothing.
     * @param playerUuid The UUID of the player.
     * @param slot The slot number.
     * @param runeCode The rune system code.
     * @return A future containing whether the slot now holds the rune. False when the slot was
     *         filled, the player holds the rune in another slot, the code is not registered, or
     *         the write failed.
     */
    CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode);

    /**
     * Equips a rune into a slot, replacing what it held, or clears the slot.
     * @param playerUuid The UUID of the player.
     * @param slot The slot number.
     * @param runeCode The rune system code, or null to clear the slot.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode);
}
