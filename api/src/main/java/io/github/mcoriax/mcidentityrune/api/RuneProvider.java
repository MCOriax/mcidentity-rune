package io.github.mcoriax.mcidentityrune.api;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The public API other plugins compile against.
 *
 * <p>Every method takes an <strong>identity</strong> UUID, never a player UUID.
 * To answer a question about a player, resolve their active identity through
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
     * Retrieves the runes an identity holds.
     * @param identityUuid The UUID of the identity.
     * @return A future containing a map of slot number to rune system code.
     */
    CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID identityUuid);

    /**
     * Equips a rune into a slot, or clears the slot.
     * @param identityUuid The UUID of the identity.
     * @param slot The slot number.
     * @param runeCode The rune system code, or null to clear the slot.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> setEquippedRune(UUID identityUuid, int slot, String runeCode);
}
