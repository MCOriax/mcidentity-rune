package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.OpenRuneGui;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import io.github.mcoriax.mcidentityrune.bukkit.util.ItemStackSerializer;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import java.io.IOException;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;

/**
 * Executor for {@code /rune}.
 *
 * <p>With no arguments it opens the rune menu for the identity the player is
 * wearing. The administrative subcommands register rune types and assign them
 * to that identity's slots.</p>
 */
public final class MCIdentityRuneCommand implements CommandExecutor {

    /**
     * Permission required by the administrative subcommands.
     */
    public static final String ADMIN_PERMISSION = Permissions.ADMIN;

    private final Plugin plugin;
    private final MCIdentityRuneService service;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    public MCIdentityRuneCommand(Plugin plugin, MCIdentityRuneService service) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.service = Objects.requireNonNull(service, "service");
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            return require(sender, Permissions.USE) && handleOpen(sender);
        }

        return switch (args[0].toLowerCase()) {
            case "list" -> require(sender, Permissions.LIST) && handleList(sender);
            case "register" -> require(sender, Permissions.REGISTER) && handleRegister(sender, args);
            case "set" -> require(sender, Permissions.SET) && handleSet(sender, args);
            case "clear" -> require(sender, Permissions.CLEAR) && handleClear(sender, args);
            default -> {
                sendHelp(sender);
                yield true;
            }
        };
    }

    /**
     * Opens the rune menu.
     * @param sender The command sender.
     * @return Always true.
     */
    private boolean handleOpen(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the rune menu.");
            return true;
        }
        OpenRuneGui.execute(plugin, service, player);
        return true;
    }

    /**
     * Lists every registered rune type.
     * @param sender The command sender.
     * @return Always true.
     */
    private boolean handleList(CommandSender sender) {
        service.provider().getRunes().thenAccept(runes -> {
            if (runes.isEmpty()) {
                Messages.info(sender, "No rune types are registered.");
                return;
            }
            Messages.info(sender, runes.size() + " registered rune type(s):");
            for (Rune rune : runes) {
                sender.sendMessage(ChatColor.GRAY + "  " + Messages.sanitize(rune.getSystemCode())
                        + ChatColor.DARK_GRAY + " — " + ChatColor.WHITE
                        + Messages.sanitize(rune.getDisplayName()));
            }
        });
        return true;
    }

    /**
     * Registers a rune type.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true.
     */
    private boolean handleRegister(CommandSender sender, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(sender, "You do not have permission to register rune types.");
            return true;
        }
        if (args.length < 3) {
            Messages.error(sender, "Usage: /rune register <code> <display name>");
            return true;
        }

        String code = args[1];
        String displayName = String.join(" ", java.util.Arrays.copyOfRange(args, 2, args.length));

        // Registering while holding an item stores it as the type's template,
        // so the rune can be handed out or browsed as a real item later. An
        // empty hand registers the type without one, exactly as before.
        String item = null;
        if (sender instanceof Player player) {
            ItemStack held = player.getInventory().getItemInMainHand();
            if (held != null && held.getType() != Material.AIR) {
                try {
                    item = ItemStackSerializer.serialize(held);
                } catch (IOException e) {
                    Messages.error(sender, "That item could not be stored; registering without it.");
                }
            }
        }

        String template = item;
        service.provider().createRune(code, displayName, template).thenRun(() ->
                Messages.success(sender, "Registered rune type " + Messages.sanitize(code)
                        + (template == null ? "." : " with an item template.")));
        return true;
    }

    /**
     * Assigns a rune to one of the wearer's slots.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true.
     */
    private boolean handleSet(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can equip a rune.");
            return true;
        }
        if (!player.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(player, "You do not have permission to equip runes.");
            return true;
        }
        if (args.length < 3) {
            Messages.error(player, "Usage: /rune set <slot> <code>");
            return true;
        }

        int slot = parseSlot(player, args[1]);
        if (slot < 0) {
            return true;
        }

        applyRune(player, slot, args[2]);
        return true;
    }

    /**
     * Clears one of the wearer's slots.
     * @param sender The command sender.
     * @param args The raw arguments.
     * @return Always true.
     */
    private boolean handleClear(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can clear a rune slot.");
            return true;
        }
        if (!player.hasPermission(ADMIN_PERMISSION)) {
            Messages.error(player, "You do not have permission to clear rune slots.");
            return true;
        }
        if (args.length < 2) {
            Messages.error(player, "Usage: /rune clear <slot>");
            return true;
        }

        int slot = parseSlot(player, args[1]);
        if (slot < 0) {
            return true;
        }

        applyRune(player, slot, null);
        return true;
    }

    /**
     * Applies a slot change and reports the outcome on the player's own thread.
     * @param player The player.
     * @param slot The rune slot.
     * @param runeCode The rune code, or null to clear.
     */
    private void applyRune(Player player, int slot, String runeCode) {
        // The service refuses both of these too. Answering them here as well
        // keeps the message immediate rather than arriving after a storage
        // round trip that was never going to write anything.
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to change runes.");
            return;
        }
        if (identity.isBaseProfession()) {
            Messages.error(player, "The base Player profession cannot use runes.");
            return;
        }

        service.setRune(player, slot, runeCode).thenAccept(result ->
                Schedulers.runForEntity(player, () -> {
                    switch (result) {
                        case SET -> Messages.success(player, "Equipped "
                                + Messages.sanitize(runeCode) + " into rune slot " + slot + ".");
                        case CLEARED -> Messages.success(player, "Cleared rune slot " + slot + ".");
                        case SLOT_OCCUPIED -> Messages.error(player, "Rune slot " + slot
                                + " already holds a rune. An assignment is permanent, so clear the"
                                + " slot before setting it.");
                        case DUPLICATE_RUNE -> Messages.error(player, "This identity already holds "
                                + Messages.sanitize(runeCode) + " in another slot. A rune is held"
                                + " in one slot or none.");
                        case NO_IDENTITY -> Messages.error(player,
                                "You must be wearing an identity to change runes.");
                        case BASE_PROFESSION -> Messages.error(player,
                                "The base Player profession cannot use runes.");
                        case CANCELLED -> Messages.error(player, "That rune change was refused.");
                    }
                }, null));
    }

    /**
     * Parses and range-checks a slot argument.
     * @param player The player to report a bad value to.
     * @param raw The raw argument.
     * @return The slot number, or {@code -1} when invalid.
     */
    private int parseSlot(Player player, String raw) {
        int slot;
        try {
            slot = Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            Messages.error(player, "Slot must be a number between 1 and "
                    + RuneGuiLayout.slotCount() + ".");
            return -1;
        }
        if (slot < 1 || slot > RuneGuiLayout.slotCount()) {
            Messages.error(player, "Slot must be between 1 and " + RuneGuiLayout.slotCount() + ".");
            return -1;
        }
        return slot;
    }

    /**
     * Sends the usage summary.
     * @param sender The recipient.
     */
    private void sendHelp(CommandSender sender) {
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

    /**
     * Checks a permission, telling the sender when they lack it.
     *
     * <p>Returns true on success so a dispatch arm can read
     * {@code require(...) && handle(...)} and short-circuit cleanly.</p>
     *
     * @param sender The command sender.
     * @param node   The permission node required.
     * @return True when the sender holds the node.
     */
    private boolean require(CommandSender sender, String node) {
        if (sender.hasPermission(node)) {
            return true;
        }
        Messages.error(sender, "You do not have permission to do that.");
        return true;
    }
}
