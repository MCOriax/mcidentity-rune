package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune clear <slot>}: empties a slot of the player the sender is
 * wearing — the only way an assignment is ever removed.
 */
final class ClearRuneSubcommand implements RuneSubcommand {

    private final RuneSlotChange slotChange;

    /**
     * @param slotChange The shared slot parsing and write.
     */
    ClearRuneSubcommand(RuneSlotChange slotChange) {
        this.slotChange = slotChange;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.CLEAR;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            CHAT.error(sender, "Only a player can clear a rune slot.");
            return;
        }
        if (args.length < 2) {
            CHAT.error(player, "Usage: /rune clear <slot>");
            return;
        }
        int slot = slotChange.parseSlot(player, args[1]);
        if (slot > 0) {
            slotChange.apply(player, slot, null);
        }
    }
}
