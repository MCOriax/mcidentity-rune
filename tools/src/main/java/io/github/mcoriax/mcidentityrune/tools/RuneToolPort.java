package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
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
     * Resolves the profession the player is currently wearing.
     *
     * <p>Empty means "show nothing": the player is offline, between profession
     * swaps, or MCIdentity could not be read.</p>
     *
     * @param playerUuid The player UUID.
     * @return The worn profession, or empty when there is none.
     */
    Optional<ActiveProfession> activeProfession(UUID playerUuid);

    /**
     * Reads the runes a player holds.
     * @param playerUuid The player UUID.
     * @return A future containing slot number to rune system code.
     */
    CompletableFuture<Map<Integer, String>> equippedRunes(UUID playerUuid);

    /**
     * Reads every rune type registered on the server.
     * @return A future containing the registered rune types.
     */
    CompletableFuture<Collection<Rune>> runeTypes();

    /**
     * Finds an online player.
     * @param nameOrUuid The exact name or the UUID.
     * @return The UUID, empty when no such player is online.
     */
    Optional<UUID> findOnline(String nameOrUuid);

    /**
     * Equips a rune for an online player, or clears the slot.
     * @param playerUuid The player.
     * @param slot The slot number.
     * @param runeCode The rune code, or null to clear.
     * @return A future containing a sentence that says how it ended.
     */
    CompletableFuture<String> changeSlot(UUID playerUuid, int slot, String runeCode);

    /**
     * Registers a rune type without an item.
     * @param code The rune code.
     * @param displayName The display name.
     * @return A future containing false when the code is taken.
     */
    CompletableFuture<Boolean> registerRune(String code, String displayName);

    /**
     * Changes the display name of a rune type.
     * @param code The rune code.
     * @param displayName The new name.
     * @return A future containing false when no type has the code.
     */
    CompletableFuture<Boolean> renameRune(String code, String displayName);

    /**
     * Deletes a rune type and empties its slots.
     * @param code The rune code.
     * @return A future containing false when no type has the code.
     */
    CompletableFuture<Boolean> deleteRune(String code);

    /**
     * Gets how many rune slots a player has.
     * @return The slot count; slots are numbered from 1.
     */
    int slotCount();

    /**
     * Gets the slot number reserved for the ultimate rune.
     * @return The ultimate slot number.
     */
    int ultimateSlot();
}
