package io.github.mcoriax.mcidentityrune.bukkit.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;

/**
 * Player facing messages.
 */
public final class Messages {

    /**
     * Prefix shown before every message this plugin sends.
     */
    public static final String PREFIX = ChatColor.DARK_PURPLE + "[Rune] " + ChatColor.RESET;

    private Messages() {
    }

    /**
     * Sends an informational message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void info(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.GRAY + message);
    }

    /**
     * Sends a success message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void success(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.GREEN + message);
    }

    /**
     * Sends an error message.
     * @param sender The recipient.
     * @param message The message body.
     */
    public static void error(CommandSender sender, String message) {
        sender.sendMessage(PREFIX + ChatColor.RED + message);
    }

    /**
     * Strips formatting codes from a value that came from storage, so a crafted
     * display name cannot inject colour into somebody else's screen.
     * @param value The raw value; may be null.
     * @return The sanitised value, or {@code unknown} when absent.
     */
    public static String sanitize(String value) {
        if (value == null || value.isEmpty()) {
            return "unknown";
        }
        return ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', value));
    }
}
