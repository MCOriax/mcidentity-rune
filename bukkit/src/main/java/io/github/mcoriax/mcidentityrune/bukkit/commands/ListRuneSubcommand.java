package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * {@code /rune list}: lists every registered rune type.
 */
final class ListRuneSubcommand implements RuneSubcommand {

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    ListRuneSubcommand(MCIdentityRuneService service) {
        this.service = service;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.LIST;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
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
    }
}
