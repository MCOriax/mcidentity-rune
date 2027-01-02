package io.github.mcoriax.mcidentityrune.bukkit.tabcompleter;

import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Tab completion for {@code /rune}.
 *
 * <p>Suggestions are filtered by permission, so a player is never offered a
 * subcommand they would only be refused. That is a usability choice rather than
 * a security one — the command itself re-checks the same node, because tab
 * completion is a hint and never the thing enforcing access.</p>
 */
public final class MCIdentityRuneTabCompleter implements TabCompleter {

    /** {@inheritDoc} */
    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            List<String> subCommands = new ArrayList<>();
            if (sender.hasPermission(Permissions.LIST)) {
                subCommands.add("list");
            }
            if (sender.hasPermission(Permissions.REGISTER)) {
                subCommands.add("register");
            }
            if (sender.hasPermission(Permissions.RENAME)) {
                subCommands.add("rename");
            }
            if (sender.hasPermission(Permissions.DELETE)) {
                subCommands.add("delete");
            }
            if (sender.hasPermission(Permissions.SET)) {
                subCommands.add("set");
            }
            if (sender.hasPermission(Permissions.CLEAR)) {
                subCommands.add("clear");
            }
            return matching(subCommands, args[0]);
        }

        if (args.length == 2 && slotArgumentAllowed(sender, args[0])) {
            List<String> slots = new ArrayList<>();
            for (int slot = 1; slot <= RuneGuiLayout.slotCount(); slot++) {
                slots.add(String.valueOf(slot));
            }
            return matching(slots, args[1]);
        }

        // Null makes the server complete player names.
        if (args.length == 4 && args[0].equalsIgnoreCase("set") && sender.hasPermission(Permissions.SET_OTHERS)
                || args.length == 3 && args[0].equalsIgnoreCase("clear") && sender.hasPermission(Permissions.CLEAR_OTHERS)) {
            return null;
        }
        return List.of();
    }

    /**
     * Whether the sender may be offered slot numbers after a subcommand: only
     * after {@code set} or {@code clear}, and only with that subcommand's own node.
     *
     * @param sender     The sender completing.
     * @param subCommand The first argument typed.
     * @return True when slot numbers should be suggested.
     */
    private static boolean slotArgumentAllowed(CommandSender sender, String subCommand) {
        if (subCommand.equalsIgnoreCase("set")) {
            return sender.hasPermission(Permissions.SET);
        }
        if (subCommand.equalsIgnoreCase("clear")) {
            return sender.hasPermission(Permissions.CLEAR);
        }
        return false;
    }

    /**
     * Filters candidates by the prefix typed so far, ignoring case.
     *
     * @param candidates The possible completions.
     * @param typed      What the sender has typed for this argument.
     * @return The matching completions.
     */
    private static List<String> matching(List<String> candidates, String typed) {
        String prefix = typed == null ? "" : typed.toLowerCase(Locale.ROOT);
        List<String> matches = new ArrayList<>();
        for (String candidate : candidates) {
            if (candidate.toLowerCase(Locale.ROOT).startsWith(prefix)) {
                matches.add(candidate);
            }
        }
        return matches;
    }
}
