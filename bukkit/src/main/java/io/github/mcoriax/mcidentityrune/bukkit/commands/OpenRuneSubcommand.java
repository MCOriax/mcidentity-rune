package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.OpenRuneGui;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * {@code /rune} with no arguments: opens the rune menu.
 */
final class OpenRuneSubcommand implements RuneSubcommand {

    private final MCIdentityRuneService service;
    private final PlatformScheduler scheduler;

    /**
     * @param service   The runtime facade.
     * @param scheduler The plugin's scheduler.
     */
    OpenRuneSubcommand(MCIdentityRuneService service, PlatformScheduler scheduler) {
        this.service = service;
        this.scheduler = scheduler;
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
            CHAT.error(sender, "Only a player can open the rune menu.");
            return;
        }
        OpenRuneGui.execute(service, scheduler, player);
    }
}
