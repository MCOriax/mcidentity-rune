package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.item.StoredItems;
import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune register <code> <display name>}: registers a rune type.
 */
final class RegisterRuneSubcommand implements RuneSubcommand {

    private static final Logger LOGGER = Logger.getLogger(RegisterRuneSubcommand.class.getName());

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    RegisterRuneSubcommand(MCIdentityRuneService service) {
        this.service = service;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.REGISTER;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 3) {
            CHAT.error(sender, "Usage: /rune register <code> <display name>");
            return;
        }

        String code = args[1];
        String displayName = String.join(" ", Arrays.copyOfRange(args, 2, args.length));
        String template = heldTemplate(sender);
        service.provider().createRune(code, displayName, template).whenComplete((created, error) -> {
            if (error != null) {
                LOGGER.log(Level.WARNING, "A rune type could not be saved", error);
                CHAT.error(sender, "The rune type could not be saved. Try again later.");
            } else if (!created) {
                CHAT.error(sender, "Rune type " + Messages.plain(code) + " already exists and was not changed.");
            } else {
                CHAT.success(sender, "Registered rune type " + Messages.plain(code)
                        + (template == null ? "." : " with an item template."));
            }
        });
    }

    /**
     * Serializes the item the sender holds as the type's template.
     *
     * <p>Registering while holding an item stores it as the type's template, so
     * the rune can be handed out or browsed as a real item later. An empty hand
     * registers the type without one, exactly as before.</p>
     *
     * @param sender The command sender.
     * @return The serialized item, or null when there is none to store.
     */
    private static String heldTemplate(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            return null;
        }
        ItemStack held = player.getInventory().getItemInMainHand();
        if (held == null || held.getType() == Material.AIR) {
            return null;
        }
        try {
            return StoredItems.encode(new ItemStack[] {held});
        } catch (IllegalStateException e) {
            CHAT.error(sender, "That item could not be stored; registering without it.");
            return null;
        }
    }
}
