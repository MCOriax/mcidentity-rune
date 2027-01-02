package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * The slot argument and the slot write shared by {@code /rune set} and
 * {@code /rune clear}, with the outcome reported on the player's own thread.
 */
final class RuneSlotChange {

    private final MCIdentityRuneService service;
    private final PlatformScheduler scheduler;

    /**
     * @param service   The runtime facade.
     * @param scheduler The plugin's scheduler.
     */
    RuneSlotChange(MCIdentityRuneService service, PlatformScheduler scheduler) {
        this.service = service;
        this.scheduler = scheduler;
    }

    /**
     * Applies a slot change to the sender, or to a named online player, and reports the outcome to the sender.
     * @param sender The command sender.
     * @param rawSlot The slot argument.
     * @param runeCode The rune code, or null to clear.
     * @param playerName The other player, or null for the sender.
     * @param othersNode The node needed to change another player.
     */
    void run(CommandSender sender, String rawSlot, String runeCode, String playerName, String othersNode) {
        Player target;
        if (playerName == null) {
            if (!(sender instanceof Player player)) {
                CHAT.error(sender, "Name a player: the console has no rune slots.");
                return;
            }
            target = player;
        } else {
            if (!sender.hasPermission(othersNode)) {
                CHAT.error(sender, "You do not have permission to do that.");
                return;
            }
            target = sender.getServer().getPlayerExact(playerName);
            if (target == null) {
                CHAT.error(sender, "That player is not online.");
                return;
            }
        }
        int slot = service.parseSlot(rawSlot);
        if (slot < 0) {
            CHAT.error(sender, "Slot must be a number between 1 and " + RuneGuiLayout.slotCount() + ".");
            return;
        }
        if (target.equals(sender)) {
            applyOwn(target, slot, runeCode);
        } else {
            service.setRune(target, slot, runeCode).thenAccept(result ->
                    CHAT.info(sender, service.describe(result, target.getName(), slot, runeCode)));
        }
    }

    /**
     * Applies a slot change and reports the outcome on the player's own thread.
     * @param player The player.
     * @param slot The rune slot.
     * @param runeCode The rune code, or null to clear.
     */
    private void applyOwn(Player player, int slot, String runeCode) {
        // The service refuses both of these too. Answering them here as well
        // keeps the message immediate rather than arriving after a storage
        // round trip that was never going to write anything.
        ActiveProfession worn = service.activeProfession(player.getUniqueId()).orElse(null);
        if (worn == null) {
            CHAT.error(player, "Your runes are not ready yet. Try again in a moment.");
            return;
        }
        if (worn.isBaseProfession()) {
            CHAT.error(player, "The base Player profession cannot use runes.");
            return;
        }

        service.setRune(player, slot, runeCode).thenAccept(result ->
                scheduler.runForEntity(player, () -> report(player, slot, runeCode, result)));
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
            case SET -> CHAT.success(player, "Equipped "
                    + Messages.plain(runeCode) + " into rune slot " + slot + ".");
            case CLEARED -> CHAT.success(player, "Cleared rune slot " + slot + ".");
            case SLOT_OCCUPIED -> CHAT.error(player, "Rune slot " + slot
                    + " already holds a rune. An assignment is permanent, so clear the"
                    + " slot before setting it.");
            case DUPLICATE_RUNE -> CHAT.error(player, "You already hold "
                    + Messages.plain(runeCode) + " in another slot. A rune is held"
                    + " in one slot or none.");
            case NO_PROFESSION -> CHAT.error(player,
                    "Your runes are not ready yet. Try again in a moment.");
            case BASE_PROFESSION -> CHAT.error(player,
                    "The base Player profession cannot use runes.");
            case CANCELLED -> CHAT.error(player, "That rune change was refused.");
            case CHANGE_PENDING -> CHAT.error(player,
                    "Your last rune change is still being saved. Try again in a moment.");
            case NOT_STORED -> CHAT.error(player, Messages.plain(runeCode)
                    + " was not equipped. Check that /rune list shows it, then try again.");
            case STORAGE_FAILED -> CHAT.error(player,
                    "Rune slot " + slot + " could not be saved. Look at /rune, then try again later.");
        }
    }
}
