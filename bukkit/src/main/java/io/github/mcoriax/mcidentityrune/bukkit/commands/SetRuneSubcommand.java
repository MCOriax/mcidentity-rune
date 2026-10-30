package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * {@code /rune set <slot> <code>}: equips a rune into an empty slot of the
 * identity the sender is wearing.
 */
final class SetRuneSubcommand implements RuneSubcommand {

    private final RuneSlotChange slotChange;

    /**
     * @param slotChange The shared slot parsing and write.
     */
    SetRuneSubcommand(RuneSlotChange slotChange) {
        this.slotChange = slotChange;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.SET;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can equip a rune.");
            return;
        }
        if (args.length < 3) {
            Messages.error(player, "Usage: /rune set <slot> <code>");
            return;
        }
        int slot = slotChange.parseSlot(player, args[1]);
        if (slot > 0) {
            slotChange.apply(player, slot, args[2]);
        }
    }
}
