package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;

import java.util.logging.Level;
import java.util.logging.Logger;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune delete <code>}: deletes a rune type and empties every slot that holds it.
 */
final class DeleteRuneSubcommand implements RuneSubcommand {

    private static final Logger LOGGER = Logger.getLogger(DeleteRuneSubcommand.class.getName());

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    DeleteRuneSubcommand(MCIdentityRuneService service) {
        this.service = service;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.DELETE;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (args.length < 2) {
            CHAT.error(sender, "Usage: /rune delete <code>");
            return;
        }
        String code = args[1];
        service.provider().deleteRune(code).whenComplete((deleted, error) -> {
            if (error != null) {
                LOGGER.log(Level.WARNING, "A rune type could not be deleted", error);
                CHAT.error(sender, "The rune type could not be deleted.");
            } else if (!deleted) {
                CHAT.error(sender, "No rune type has the code " + Messages.plain(code) + ".");
            } else {
                CHAT.success(sender, "Deleted rune type " + Messages.plain(code) + ".");
            }
        });
    }
}
