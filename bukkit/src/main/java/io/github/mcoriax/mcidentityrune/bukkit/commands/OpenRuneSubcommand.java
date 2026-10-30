package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.OpenRuneGui;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

/**
 * {@code /rune} with no arguments: opens the rune menu.
 */
final class OpenRuneSubcommand implements RuneSubcommand {

    private final Plugin plugin;
    private final MCIdentityRuneService service;

    /**
     * @param plugin  The owning plugin.
     * @param service The runtime facade.
     */
    OpenRuneSubcommand(Plugin plugin, MCIdentityRuneService service) {
        this.plugin = plugin;
        this.service = service;
    }

    /** {@inheritDoc} */
    @Override
    public String permission() {
        return Permissions.USE;
    }

    /** {@inheritDoc} */
    @Override
    public void execute(CommandSender sender, String[] args) {
        if (!(sender instanceof Player player)) {
            Messages.error(sender, "Only a player can open the rune menu.");
            return;
        }
        OpenRuneGui.execute(plugin, service, player);
    }
}
