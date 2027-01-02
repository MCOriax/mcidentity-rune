package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import java.util.Arrays;
import java.util.logging.Level;
import java.util.logging.Logger;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune rename <code> <display name>}: renames a rune type; its code and the equipped runes stay.
 */
final class RenameRuneSubcommand implements RuneSubcommand {

    private static final Logger LOGGER = Logger.getLogger(RenameRuneSubcommand.class.getName());

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    RenameRuneSubcommand(MCIdentityRuneService service) {
        this.service = service;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.RENAME;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 3) {
            CHAT.error(sender, "Usage: /rune rename <code> <display name>");
            return;
        }
        String code = args[1];
        service.provider().renameRune(code, String.join(" ", Arrays.copyOfRange(args, 2, args.length))).whenComplete((renamed, error) -> {
            if (error != null) {
                LOGGER.log(Level.WARNING, "A rune type could not be renamed", error);
                CHAT.error(sender, "The rune type could not be renamed.");
            } else if (!renamed) {
                CHAT.error(sender, "No rune type has the code " + Messages.plain(code) + ".");
            } else {
                CHAT.success(sender, "Renamed rune type " + Messages.plain(code) + ".");
            }
        });
    }
}
