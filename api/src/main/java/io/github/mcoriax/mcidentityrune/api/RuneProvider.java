package io.github.mcoriax.mcidentityrune.api;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The public API other plugins compile against.
 *
 * <p>Every method takes an <strong>player</strong> UUID: since MCIdentity 5.0.0 a
 * player has one character and their runes belong to it.
 * To answer a question about a player, resolve their worn profession through
 * MCIdentity first and then ask about that identity.</p>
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
     * Equips a rune into a slot, or clears the slot.
     * @param playerUuid The UUID of the player.
     * @param slot The slot number.
     * @param runeCode The rune system code, or null to clear the slot.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode);
}
