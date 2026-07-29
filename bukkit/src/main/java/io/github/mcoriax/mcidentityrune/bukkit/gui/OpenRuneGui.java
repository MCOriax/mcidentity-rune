package io.github.mcoriax.mcidentityrune.bukkit.gui;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.Plugin;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * Renders the rune menu for the identity a player is currently wearing.
 *
 * <p>The registry and the identity's slot assignments are independent reads, so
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
     * @param plugin  The owning plugin, used for scheduling.
     * @param service The runtime facade.
     * @param player  The player to open the menu for.
     */
    public static void execute(Plugin plugin, MCIdentityRuneService service, Player player) {
        ActiveIdentity identity = service.activeIdentity(player).orElse(null);
        if (identity == null) {
            Messages.error(player, "You must be wearing an identity to manage runes.");
            return;
        }
        if (identity.isBaseProfession()) {
            Messages.error(player, "The base Player profession cannot use runes.");
            return;
        }

        CompletableFuture<Map<Integer, String>> equippedFuture =
                service.provider().getEquippedRunes(identity.identityUuid());
        CompletableFuture<Collection<Rune>> runesFuture = service.provider().getRunes();

        CompletableFuture.allOf(equippedFuture, runesFuture).thenAccept(ignored ->
                Schedulers.runForEntity(player, () -> {
                    Map<Integer, String> equipped = equippedFuture.join();
                    Map<String, String> names = new HashMap<>();
                    for (Rune rune : runesFuture.join()) {
                        names.put(rune.getSystemCode(), rune.getDisplayName());
                    }
                    player.openInventory(build(equipped, names));
                }, null));
    }

    /**
     * Builds the menu contents.
     *
     * @param equipped The identity's slot assignments.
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
                        ChatColor.GREEN + Messages.sanitize(names.get(code)));
            } else if (code != null) {
                // Assigned, but the registry no longer knows the code. Show it
                // rather than pretending the slot is empty, so an admin can see
                // what needs re-registering.
                item = pane(Material.YELLOW_STAINED_GLASS_PANE,
                        ChatColor.YELLOW + Messages.sanitize(code) + ChatColor.GRAY + " (unregistered)");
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
