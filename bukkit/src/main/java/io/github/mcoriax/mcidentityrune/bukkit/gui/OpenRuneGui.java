package io.github.mcoriax.mcidentityrune.bukkit.gui;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import static io.github.mcoriax.mcidentityrune.bukkit.util.Chat.CHAT;

/**
 * Renders the rune menu for a player.
 *
 * <p>The registry and the player's slot assignments are independent reads, so
 * they are fetched concurrently and the menu is built once both complete —
 * back on the thread that owns the player, because opening an inventory is
 * entity-bound work.</p>
 */
public final class OpenRuneGui {

    private OpenRuneGui() {
    }

    /**
     * Opens the rune menu.
     *
     * @param service   The runtime facade.
     * @param scheduler The plugin's scheduler.
     * @param player    The player to open the menu for.
     */
    public static void execute(MCIdentityRuneService service, PlatformScheduler scheduler, Player player) {
        ActiveProfession worn = service.activeProfession(player.getUniqueId()).orElse(null);
        if (worn == null) {
            CHAT.error(player, "Your runes are not ready yet. Try again in a moment.");
            return;
        }
        if (worn.isBaseProfession()) {
            CHAT.error(player, "The base Player profession cannot use runes.");
            return;
        }

        service.provider().getEquippedRunes(worn.playerUuid()).thenAcceptBoth(service.provider().getRunes(),
                (equipped, runes) -> scheduler.runForEntity(player,
                        () -> player.openInventory(build(equipped, displayNames(runes)))));
    }

    private static Map<String, String> displayNames(Collection<Rune> runes) {
        Map<String, String> names = new HashMap<>();
        for (Rune rune : runes) {
            names.put(rune.getSystemCode(), rune.getDisplayName());
        }
        return names;
    }

    /**
     * Builds the menu contents.
     *
     * @param equipped The player's slot assignments.
     * @param names    Rune code to display name, for labelling filled slots.
     * @return The rendered inventory.
     */
    private static Inventory build(Map<Integer, String> equipped, Map<String, String> names) {
        Inventory gui = Bukkit.createInventory(null, RuneGuiLayout.SIZE, RuneGuiLayout.TITLE);

        ItemStack filler = pane(Material.BLACK_STAINED_GLASS_PANE, "");
        for (int i = 0; i < RuneGuiLayout.SIZE; i++) {
            gui.setItem(i, filler);
        }

        for (int runeSlot = 1; runeSlot <= RuneGuiLayout.slotCount(); runeSlot++) {
            String code = equipped.get(runeSlot);
            String label = RuneGuiLayout.label(runeSlot);

            ItemStack item;
            if (code != null && names.containsKey(code)) {
                item = pane(Material.LIME_STAINED_GLASS_PANE,
                        ChatColor.GREEN + Messages.plain(names.get(code)));
            } else if (code != null) {
                // Assigned, but the registry no longer knows the code. Show it
                // rather than pretending the slot is empty, so an admin can see
                // what needs re-registering.
                item = pane(Material.YELLOW_STAINED_GLASS_PANE,
                        ChatColor.YELLOW + Messages.plain(code) + ChatColor.GRAY + " (unregistered)");
            } else {
                item = pane(Material.RED_STAINED_GLASS_PANE, ChatColor.RED + label);
            }
            gui.setItem(RuneGuiLayout.inventorySlot(runeSlot), item);
        }

        gui.setItem(RuneGuiLayout.CLOSE_SLOT,
                pane(Material.BARRIER, ChatColor.RED + "Close"));
        return gui;
    }

    /**
     * Builds a named menu item.
     * @param material The material to use.
     * @param name The display name.
     * @return The item.
     */
    private static ItemStack pane(Material material, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(name);
            item.setItemMeta(meta);
        }
        return item;
    }
}
