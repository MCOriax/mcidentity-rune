package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune set <slot> <code> [player]}: equips a rune into an empty slot of the
 * sender's own runes, or of a named online player with its own node.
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
        if (args.length < 3) {
            CHAT.error(sender, "Usage: /rune set <slot> <code>");
            return;
        }
        slotChange.run(sender, args[1], args[2], args.length > 3 ? args[3] : null, Permissions.SET_OTHERS);
    }
}
