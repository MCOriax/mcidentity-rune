package io.github.mcoriax.mcidentityrune.bukkit.listeners;

import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.bukkit.util.Messages;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;

import java.util.Objects;

/**
 * Handles clicks in the rune menu.
 *
 * <p>The menu is display-only: every click is cancelled so its panes can never
 * be taken out, dragged around, or shift-clicked into the player's inventory.
 * That matters because the panes are ordinary items — without the cancel, a
 * player could walk away with a stack of stained glass.</p>
 */
public final class RuneGuiListener implements Listener {

    private final MCIdentityRuneService service;

    /**
     * @param service The runtime facade.
     */
    public RuneGuiListener(MCIdentityRuneService service) {
        this.service = Objects.requireNonNull(service, "service");
    }

    /**
     * Cancels interaction with the rune menu and applies the close button.
     * @param event The inventory click.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryClick(InventoryClickEvent event) {
        if (!isRuneGui(event.getView().getTitle())) {
            return;
        }
        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        int slot = event.getRawSlot();
        if (slot == RuneGuiLayout.CLOSE_SLOT) {
            player.closeInventory();
            return;
        }

        // Clicks land on a rune slot, but choosing which rune to equip is an
        // admin action performed elsewhere; the menu itself only reports state.
        int runeSlot = RuneGuiLayout.runeSlot(slot);
        if (runeSlot > 0) {
            Messages.info(player, "Rune slot " + runeSlot
                    + ". Runes are assigned by a server administrator.");
        }
    }

    /**
     * Cancels dragging across the rune menu.
     * @param event The inventory drag.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (isRuneGui(event.getView().getTitle())) {
            event.setCancelled(true);
        }
    }

    /**
     * Whether an inventory title identifies the rune menu.
     * @param title The inventory title.
     * @return True when this listener owns the menu.
     */
    private boolean isRuneGui(String title) {
        return RuneGuiLayout.TITLE.equals(title);
    }
}
