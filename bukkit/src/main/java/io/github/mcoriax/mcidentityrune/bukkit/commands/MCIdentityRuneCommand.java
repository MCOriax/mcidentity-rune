package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

import java.util.Map;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * Executor for {@code /rune}.
 *
 * <p>With no arguments it opens the rune menu for the player. The administrative
 * subcommands register rune types and assign them to that player's slots. This
 * class only dispatches: each subcommand is its own {@link RuneSubcommand}, and
 * its node is checked here before it runs.</p>
 */
public final class MCIdentityRuneCommand implements CommandExecutor {

    private final RuneSubcommand open;
    private final Map<String, RuneSubcommand> subcommands;

    /**
     * @param service   The runtime facade.
     * @param scheduler The plugin's scheduler.
     */
    public MCIdentityRuneCommand(MCIdentityRuneService service, PlatformScheduler scheduler) {
        RuneSlotChange slotChange = new RuneSlotChange(service, scheduler);
        this.open = new OpenRuneSubcommand(service, scheduler);
        this.subcommands = Map.of(
                "list", new ListRuneSubcommand(service),
                "register", new RegisterRuneSubcommand(service),
                "rename", new RenameRuneSubcommand(service),
                "delete", new DeleteRuneSubcommand(service),
                "set", new SetRuneSubcommand(slotChange),
                "clear", new ClearRuneSubcommand(slotChange));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        RuneSubcommand subcommand = args.length == 0 ? open : subcommands.get(args[0].toLowerCase());
        if (subcommand == null) {
            sendHelp(sender);
            return true;
        }
        // A refused check ends the command: the handler is never reached without its node.
        if (!sender.hasPermission(subcommand.permission())) {
            CHAT.error(sender, "You do not have permission to do that.");
            return true;
        }
        subcommand.execute(sender, args);
        return true;
    }

    /**
     * Sends the usage summary, with the commands the recipient may run.
     * @param sender The recipient.
     */
    private static void sendHelp(CommandSender sender) {
        CHAT.info(sender, "Runes belong to you and stay with you.");
        line(sender, Permissions.USE, "/rune", "open the rune menu");
        line(sender, Permissions.LIST, "/rune list", "list registered rune types");
        line(sender, Permissions.REGISTER, "/rune register <code> <display name>", "register a rune type");
        line(sender, Permissions.RENAME, "/rune rename <code> <display name>", "rename a rune type");
        line(sender, Permissions.DELETE, "/rune delete <code>", "delete a rune type and empty its slots");
        line(sender, Permissions.SET, "/rune set <slot> <code>", "equip a rune");
        line(sender, Permissions.SET_OTHERS, "/rune set <slot> <code> <player>", "equip a rune for a player");
        line(sender, Permissions.CLEAR, "/rune clear <slot>", "clear a slot");
        line(sender, Permissions.CLEAR_OTHERS, "/rune clear <slot> <player>", "clear a slot of a player");
        line(sender, Permissions.VERSION, "/rune version check", "check for a newer version");
    }

    /**
     * Sends one help line, only to a sender holding its node.
     * @param sender      The recipient.
     * @param node        The node the command checks.
     * @param usage       The command syntax.
     * @param description What the command does.
     */
    private static void line(CommandSender sender, String node, String usage, String description) {
        if (sender.hasPermission(node)) {
            sender.sendMessage(ChatColor.GRAY + "  " + usage + ChatColor.DARK_GRAY + " — " + description);
        }
    }
}
