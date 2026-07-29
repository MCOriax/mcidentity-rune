package io.github.mcoriax.mcidentityrune.bukkit.gui;

import java.util.Map;

/**
 * The fixed layout of the rune menu: which inventory slot shows which rune slot.
 *
 * <p>Kept apart from the rendering code so the mapping between an inventory
 * position and a stored slot number is written down exactly once. Getting it
 * wrong in one direction and right in the other would silently equip runes into
 * the wrong slot, so both directions are derived from a single table.</p>
 */
public final class RuneGuiLayout {

    /**
     * The menu size, in inventory slots.
     */
    public static final int SIZE = 54;

    /**
     * The inventory slot holding the close button.
     */
    public static final int CLOSE_SLOT = 45;

    /**
     * The menu title, also used to recognise the menu on click.
     */
    public static final String TITLE = "Rune GUI";

    /**
     * Inventory slots in rune slot order: index 0 is rune slot 1.
     *
     * <p>The last entry is the ultimate slot. This ordering is the stored slot
     * numbering and must not be reordered — existing rows reference it.</p>
     */
    private static final int[] SLOT_ORDER = {10, 12, 14, 16, 29, 31, 33, 48, 50, 53};

    /**
     * The rune slot number reserved for the ultimate rune.
     */
    public static final int ULTIMATE_SLOT = SLOT_ORDER.length;

    private RuneGuiLayout() {
    }

    /**
     * @return The number of rune slots an identity has.
     */
    public static int slotCount() {
        return SLOT_ORDER.length;
    }

    /**
     * Maps a rune slot number to its inventory position.
     * @param runeSlot The rune slot number, starting at 1.
     * @return The inventory slot.
     * @throws IllegalArgumentException If the rune slot is out of range.
     */
    public static int inventorySlot(int runeSlot) {
        if (runeSlot < 1 || runeSlot > SLOT_ORDER.length) {
            throw new IllegalArgumentException("Rune slot out of range: " + runeSlot);
        }
        return SLOT_ORDER[runeSlot - 1];
    }

    /**
     * Maps an inventory position back to its rune slot number.
     * @param inventorySlot The inventory slot clicked.
     * @return The rune slot number starting at 1, or {@code -1} when the
     *         position is not a rune slot.
     */
    public static int runeSlot(int inventorySlot) {
        for (int i = 0; i < SLOT_ORDER.length; i++) {
            if (SLOT_ORDER[i] == inventorySlot) {
                return i + 1;
            }
        }
        return -1;
    }

    /**
     * The human facing label for a rune slot.
     * @param runeSlot The rune slot number.
     * @return The label shown on an empty slot.
     */
    public static String label(int runeSlot) {
        return runeSlot == ULTIMATE_SLOT ? "Rune slot ultimate" : "Rune slot " + runeSlot;
    }

    /**
     * Every rune slot number mapped to its inventory position.
     * @return An unmodifiable view of the layout.
     */
    public static Map<Integer, Integer> asMap() {
        return java.util.stream.IntStream.rangeClosed(1, SLOT_ORDER.length)
                .boxed()
                .collect(java.util.stream.Collectors.toUnmodifiableMap(
                        slot -> slot, RuneGuiLayout::inventorySlot));
    }
}
