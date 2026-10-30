package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /rune clear <slot>}: empties a slot of the identity the sender is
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
            Messages.error(sender, "Only a player can clear a rune slot.");
            return;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /rune clear <slot>");
            return;
        }
        int slot = slotChange.parseSlot(player, args[1]);
        if (slot > 0) {
            slotChange.apply(player, slot, null);
        }
    }
}
