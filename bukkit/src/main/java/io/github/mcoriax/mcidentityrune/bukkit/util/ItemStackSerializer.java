package io.github.mcoriax.mcidentityrune.bukkit.util;

import org.bukkit.inventory.ItemStack;
import org.bukkit.util.io.BukkitObjectOutputStream;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;

/**
 * Serialises a rune item to Base64.
 *
 * <p>A rune type may carry an item template so the rune can be handed out or
 * browsed as a real item later. The whole {@link ItemStack} is stored,
 * including anything in its persistent data container.</p>
 *
 * <p>Bukkit's own object streams are used rather than a hand-rolled format, so
 * the encoding tracks whatever the server version stores on an item and no
 * field can be quietly dropped. The JDK's own Base64 codec wraps them, so the
 * plugin carries no extra dependency for this.</p>
 */
public final class ItemStackSerializer {

    private ItemStackSerializer() {
    }

    /**
     * Encodes an item to Base64.
     *
     * @param item The item to encode.
     * @return The Base64 payload.
     * @throws IOException If the item could not be written.
     */
    public static String serialize(ItemStack item) throws IOException {
        try (ByteArrayOutputStream bytes = new ByteArrayOutputStream();
             BukkitObjectOutputStream out = new BukkitObjectOutputStream(bytes)) {
            out.writeObject(item);
            return Base64.getEncoder().encodeToString(bytes.toByteArray());
        }
    }
}
