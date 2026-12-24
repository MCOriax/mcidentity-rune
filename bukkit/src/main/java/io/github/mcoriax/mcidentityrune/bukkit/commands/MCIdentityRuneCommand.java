package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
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
     * Sends the usage summary.
     * @param sender The recipient.
     */
    private static void sendHelp(CommandSender sender) {
        CHAT.info(sender, "Runes belong to you, whichever profession you wear.");
        sender.sendMessage(ChatColor.GRAY + "  /rune"
                + ChatColor.DARK_GRAY + " — open the rune menu");
        sender.sendMessage(ChatColor.GRAY + "  /rune list"
                + ChatColor.DARK_GRAY + " — list registered rune types");
        sender.sendMessage(ChatColor.GRAY + "  /rune register <code> <display name>"
                + ChatColor.DARK_GRAY + " — register a rune type");
        sender.sendMessage(ChatColor.GRAY + "  /rune set <slot> <code>"
                + ChatColor.DARK_GRAY + " — equip a rune");
        sender.sendMessage(ChatColor.GRAY + "  /rune clear <slot>"
                + ChatColor.DARK_GRAY + " — clear a slot");
        sender.sendMessage(ChatColor.GRAY + "  /rune version check"
                + ChatColor.DARK_GRAY + " — check for a newer version");
    }
}
