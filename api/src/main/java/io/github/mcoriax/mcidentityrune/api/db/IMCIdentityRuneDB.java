package io.github.mcoriax.mcidentityrune.api.db;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The persistence contract every storage backend implements.
 *
 * <p>Five backends satisfy it — SQLite, MySQL, PostgreSQL, MongoDB, and the
 * MCIdentity central REST server — so callers never see which one is
 * configured.</p>
 *
 * <p>Every slot operation is keyed by the player's own UUID.</p>
 *
 * <p>Failure semantics: reads resolve to their neutral fallback (an empty
 * collection or map) after logging. A write that failed completes exceptionally,
 * so nobody is told that something was saved when it was not.</p>
 */
public interface IMCIdentityRuneDB {

    /**
     * Creates this plugin's tables if they do not exist.
     *
     * <p>Idempotent: re-run on every start. Completes exceptionally on failure
     * so the caller can retry rather than run against a missing schema.</p>
     * @return A future that completes when the schema is ready.
     */
    CompletableFuture<Void> initializeSchema();

    /**
     * Registers a rune type, ignoring the call if the code already exists.
     * @param systemCode The unique rune code, lower-cased by the caller.
     * @param displayName The human facing name.
     * @param item The Base64 item template, or null when the type has none.
     * @return A future containing true when registered, and false when the code already
     *         exists and was kept as it is.
     */
    CompletableFuture<Boolean> createRune(String systemCode, String displayName, String item);

    /**
     * Retrieves every registered rune type.
     * @return A future containing the registered runes, empty on failure.
     */
    CompletableFuture<Collection<Rune>> getRunes();

    /**
     * Changes the display name of a rune type. The code stays, so equipped runes stay.
     * @param systemCode The rune system code.
     * @param displayName The new display name.
     * @return A future containing false when no type has the code.
     */
    CompletableFuture<Boolean> renameRune(String systemCode, String displayName);

    /**
     * Deletes a rune type and empties every slot that holds it.
     * @param systemCode The rune system code.
     * @return A future containing false when no type has the code.
     */
    CompletableFuture<Boolean> deleteRune(String systemCode);

    /**
     * Retrieves the runes a player holds.
     * @param playerUuid The UUID of the player.
     * @return A future containing a map of slot number to rune system code,
     *         empty when the player holds none.
     */
    CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid);

    /**
     * Equips a registered rune into an empty slot, replacing nothing.
     * @param playerUuid The UUID of the player.
     * @param slot The slot number.
     * @param runeCode The rune system code.
     * @return A future containing whether the slot now holds the rune. False when the slot was
     *         filled, the player holds the rune in another slot, or the code is not registered.
     */
    CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode);

    /**
     * Equips a rune into a slot, or clears the slot.
     *
     * <p>Equipping into an occupied slot replaces whatever was there. Other
     * slots are never touched. A SQL database refuses a rune the player holds in
     * another slot, and the future then fails.</p>
     * @param playerUuid The UUID of the player.
     * @param slot The slot number.
     * @param runeCode The rune system code, or null to clear the slot.
     * @return A future that completes when saved.
     */
    CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode);

    /**
     * Releases the backend's connections and worker threads.
     */
    void shutdown();
}
