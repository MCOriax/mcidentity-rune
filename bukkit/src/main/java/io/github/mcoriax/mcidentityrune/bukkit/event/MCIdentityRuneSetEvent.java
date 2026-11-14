package io.github.mcoriax.mcidentityrune.bukkit.event;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.UUID;

/**
 * Fired when a rune is about to be equipped into a slot, or cleared from one.
 *
 * <p>Fired after the plugin has resolved the player's worn profession and
 * confirmed it may use runes, so a listener never has to repeat that check. Cancelling stops the write.</p>
 *
 * <p>Supports Folia's asynchronous execution context.</p>
 */
public class MCIdentityRuneSetEvent extends Event implements Cancellable {

    /**
     * The handlers for this event.
     */
    private static final HandlerList handlers = new HandlerList();

    /**
     * The player making the change.
     */
    private final Player player;

    /**
     * The player the change applies to.
     */
    private final UUID playerUuid;

    /**
     * The rune slot being changed.
     */
    private final int slot;

    /**
     * The rune code being equipped, or null when the slot is being cleared.
     */
    private final String runeCode;

    /**
     * Whether the event is cancelled.
     */
    private boolean cancelled;

    /**
     * Creates a new rune set event.
     * Automatically determines if the event is asynchronous based on the current thread.
     * @param player The player making the change.
     * @param playerUuid The player the change applies to.
     * @param slot The rune slot being changed.
     * @param runeCode The rune code being equipped, or null to clear.
     */
    public MCIdentityRuneSetEvent(Player player, UUID playerUuid, int slot, String runeCode) {
        super(!Bukkit.isPrimaryThread());
        this.player = player;
        this.playerUuid = playerUuid;
        this.slot = slot;
        this.runeCode = runeCode;
    }

    /**
     * Gets the player making the change.
     * @return The player.
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Gets the player the change applies to.
     *
     * @return The player's UUID.
     */
    public UUID getPlayerUuid() {
        return playerUuid;
    }

    /**
     * Gets the rune slot being changed.
     * @return The slot number.
     */
    public int getSlot() {
        return slot;
    }

    /**
     * Gets the rune code being equipped.
     * @return The rune code, or null when the slot is being cleared.
     */
    public String getRuneCode() {
        return runeCode;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    /**
     * Gets the handlers for this event.
     * @return The handler list.
     */
    @Override
    public HandlerList getHandlers() {
        return handlers;
    }

    /**
     * Gets the handler list for this event.
     * @return The handler list.
     */
    public static HandlerList getHandlerList() {
        return handlers;
    }
}
