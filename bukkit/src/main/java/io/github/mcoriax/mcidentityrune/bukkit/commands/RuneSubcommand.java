package io.github.mcoriax.mcidentityrune.bukkit.commands;

import org.bukkit.command.CommandSender;

/**
 * One {@code /rune} subcommand: the node it requires and what it does.
 *
 * <p>{@link MCIdentityRuneCommand} checks {@link #permission()} before calling
 * {@link #execute}, so a handler is never reached without its node.</p>
 */
interface RuneSubcommand {

    /**
     * @return The permission node this subcommand requires.
     */
    String permission();

    /**
     * Runs the subcommand for a sender already known to hold its node.
     *
     * @param sender The command sender.
     * @param args   The raw arguments, the subcommand name included.
     */
    void execute(CommandSender sender, String[] args);
}
