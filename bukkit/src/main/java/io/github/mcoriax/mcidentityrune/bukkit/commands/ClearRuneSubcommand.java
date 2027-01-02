package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune clear <slot> [player]}: empties a slot of the sender,
 * or of a named online player with its own node; the only way an assignment is ever removed.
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
        if (args.length < 2) {
            CHAT.error(sender, "Usage: /rune clear <slot>");
            return;
        }
        slotChange.run(sender, args[1], null, args.length > 2 ? args[2] : null, Permissions.CLEAR_OTHERS);
    }
}
