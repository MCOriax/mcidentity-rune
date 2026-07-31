package io.github.mcoriax.mcidentityrune.bukkit.gui;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link RuneGuiLayout}.
 *
 * <p>The layout maps between an inventory position and a stored slot number.
 * Getting one direction wrong while the other stays right would silently equip
 * runes into the wrong slot, so the round trip is asserted in both directions.</p>
 */
class RuneGuiLayoutTest {

    @Test
    @DisplayName("Every rune slot maps to an inventory slot and back unchanged")
    void testRoundTrip() {
        for (int runeSlot = 1; runeSlot <= RuneGuiLayout.slotCount(); runeSlot++) {
            int inventorySlot = RuneGuiLayout.inventorySlot(runeSlot);
            assertEquals(runeSlot, RuneGuiLayout.runeSlot(inventorySlot),
                    "rune slot " + runeSlot + " did not round trip");
        }
    }

    @Test
    @DisplayName("No two rune slots share an inventory position")
    void testPositionsUnique() {
        Set<Integer> seen = new HashSet<>();
        for (int runeSlot = 1; runeSlot <= RuneGuiLayout.slotCount(); runeSlot++) {
            assertTrue(seen.add(RuneGuiLayout.inventorySlot(runeSlot)),
                    "duplicate inventory slot for rune slot " + runeSlot);
        }
    }

    @Test
    @DisplayName("Every inventory position sits inside the menu")
    void testPositionsInRange() {
        for (int runeSlot = 1; runeSlot <= RuneGuiLayout.slotCount(); runeSlot++) {
            int inventorySlot = RuneGuiLayout.inventorySlot(runeSlot);
            assertTrue(inventorySlot >= 0 && inventorySlot < RuneGuiLayout.SIZE,
                    "inventory slot out of range: " + inventorySlot);
        }
    }

    @Test
    @DisplayName("The close button does not collide with a rune slot")
    void testCloseSlotFree() {
        assertEquals(-1, RuneGuiLayout.runeSlot(RuneGuiLayout.CLOSE_SLOT));
    }

    @Test
    @DisplayName("A position that is not a rune slot reports -1")
    void testUnmappedPosition() {
        assertEquals(-1, RuneGuiLayout.runeSlot(0));
        assertEquals(-1, RuneGuiLayout.runeSlot(RuneGuiLayout.SIZE - 2));
    }

    @Test
    @DisplayName("An out of range rune slot is rejected rather than silently clamped")
    void testOutOfRangeRejected() {
        assertThrows(IllegalArgumentException.class, () -> RuneGuiLayout.inventorySlot(0));
        assertThrows(IllegalArgumentException.class,
                () -> RuneGuiLayout.inventorySlot(RuneGuiLayout.slotCount() + 1));
    }

    @Test
    @DisplayName("The last slot is the ultimate slot and is labelled as such")
    void testUltimateSlot() {
        assertEquals(RuneGuiLayout.slotCount(), RuneGuiLayout.ULTIMATE_SLOT);
        assertEquals("Rune slot ultimate", RuneGuiLayout.label(RuneGuiLayout.ULTIMATE_SLOT));
        assertEquals("Rune slot 1", RuneGuiLayout.label(1));
    }

    @Test
    @DisplayName("The map view agrees with the accessors")
    void testMapView() {
        var map = RuneGuiLayout.asMap();
        assertEquals(RuneGuiLayout.slotCount(), map.size());
        map.forEach((runeSlot, inventorySlot) ->
                assertEquals(RuneGuiLayout.inventorySlot(runeSlot), inventorySlot));
    }
}
