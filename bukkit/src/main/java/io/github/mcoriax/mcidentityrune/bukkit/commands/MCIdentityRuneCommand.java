package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.plugin.Plugin;

import java.util.Map;
import java.util.Objects;

/**
 * Executor for {@code /rune}.
 *
 * <p>With no arguments it opens the rune menu for the identity the player is
 * wearing. The administrative subcommands register rune types and assign them
 * to that identity's slots. This class only dispatches: each subcommand is its
 * own {@link RuneSubcommand}, and its node is checked here before it runs.</p>
 */
public final class MCIdentityRuneCommand implements CommandExecutor {

    /**
     * The parent node granting every administrative subcommand.
     *
     * <p>Kept for callers of the published {@code bukkit} module. The command no
     * longer checks it directly: each subcommand checks its own node, and this
     * parent grants all of them through {@code plugin.yml}.</p>
     */
    public static final String ADMIN_PERMISSION = Permissions.ADMIN;

    private final RuneSubcommand open;
    private final Map<String, RuneSubcommand> subcommands;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    public MCIdentityRuneCommand(Plugin plugin, MCIdentityRuneService service) {
        Objects.requireNonNull(plugin, "plugin");
        Objects.requireNonNull(service, "service");
        RuneSlotChange slotChange = new RuneSlotChange(service);
        this.open = new OpenRuneSubcommand(plugin, service);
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
            Messages.error(sender, "You do not have permission to do that.");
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
        Messages.info(sender, "Runes belong to the identity you are wearing.");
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
    }
}
