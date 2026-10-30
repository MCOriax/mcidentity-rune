package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.entity.Player;

/**
 * The slot argument and the slot write shared by {@code /rune set} and
 * {@code /rune clear}, with the outcome reported on the player's own thread.
 */
final class RuneSlotChange {

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    RuneSlotChange(MCIdentityRuneService service) {
        this.service = service;
    }

    /**
     * Parses and range-checks a slot argument.
     * @param player The player to report a bad value to.
     * @param raw The raw argument.
     * @return The slot number, or {@code -1} when invalid.
     */
    int parseSlot(Player player, String raw) {
        int slot;
        try {
            slot = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            Messages.error(player, "Slot must be a number between 1 and "
                    + RuneGuiLayout.slotCount() + ".");
            return -1;
        }
        if (slot < 1 || slot > RuneGuiLayout.slotCount()) {
            Messages.error(player, "Slot must be between 1 and " + RuneGuiLayout.slotCount() + ".");
            return -1;
        }
        return slot;
    }

    /**
     * Applies a slot change and reports the outcome on the player's own thread.
     * @param player The player.
     * @param slot The rune slot.
     * @param runeCode The rune code, or null to clear.
     */
    void apply(Player player, int slot, String runeCode) {
        // The service refuses both of these too. Answering them here as well
        // keeps the message immediate rather than arriving after a storage
        // round trip that was never going to write anything.
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to change runes.");
            return;
        }
        if (identity.isBaseProfession()) {
            Messages.error(player, "The base Player profession cannot use runes.");
            return;
        }

        service.setRune(player, slot, runeCode).thenAccept(result ->
                Schedulers.runForEntity(player, () -> report(player, slot, runeCode, result), null));
    }

    /**
     * Tells the player how a slot change ended.
     * @param player   The player.
     * @param slot     The rune slot.
     * @param runeCode The rune code, or null for a clear.
     * @param result   The outcome.
     */
    private static void report(Player player, int slot, String runeCode,
                               MCIdentityRuneService.RuneSetResult result) {
        switch (result) {
            case SET -> Messages.success(player, "Equipped "
                    + Messages.sanitize(runeCode) + " into rune slot " + slot + ".");
            case CLEARED -> Messages.success(player, "Cleared rune slot " + slot + ".");
            case SLOT_OCCUPIED -> Messages.error(player, "Rune slot " + slot
                    + " already holds a rune. An assignment is permanent, so clear the"
                    + " slot before setting it.");
            case DUPLICATE_RUNE -> Messages.error(player, "This identity already holds "
                    + Messages.sanitize(runeCode) + " in another slot. A rune is held"
                    + " in one slot or none.");
            case NO_IDENTITY -> Messages.error(player,
                    "You must be wearing an identity to change runes.");
            case BASE_PROFESSION -> Messages.error(player,
                    "The base Player profession cannot use runes.");
            case CANCELLED -> Messages.error(player, "That rune change was refused.");
        }
    }
}
