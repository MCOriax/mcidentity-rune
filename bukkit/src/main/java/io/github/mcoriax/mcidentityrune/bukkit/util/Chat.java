package io.github.mcoriax.mcidentityrune.bukkit.util;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import org.bukkit.ChatColor;

/**
 * The chat voice of this plugin.
 */
public final class Chat {

    /** Sends messages behind the {@code [Rune]} prefix. */
    public static final Messages CHAT = Messages.of(ChatColor.DARK_PURPLE, "Rune");

    private Chat() {
    }
}
