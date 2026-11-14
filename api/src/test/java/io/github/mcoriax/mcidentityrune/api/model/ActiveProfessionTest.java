package io.github.mcoriax.mcidentityrune.api.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link ActiveProfession}, the pair every row in this plugin is keyed
 * and gated by.
 */
class ActiveProfessionTest {

    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-0000000000b1");

    @Test
    @DisplayName("The profession code is trimmed and lower-cased")
    void testProfessionNormalized() {
        assertEquals("miner", new ActiveProfession(ID, "  MiNeR ").professionCode());
    }

    @Test
    @DisplayName("An absent profession stays absent rather than becoming a blank code")
    void testNullProfessionKept() {
        assertNull(new ActiveProfession(ID, null).professionCode());
    }

    @Test
    @DisplayName("The base profession is recognised regardless of case")
    void testBaseProfessionDetected() {
        assertTrue(new ActiveProfession(ID, "player").isBaseProfession());
        assertTrue(new ActiveProfession(ID, "PLAYER").isBaseProfession());
        assertTrue(new ActiveProfession(ID, " Player ").isBaseProfession());
    }

    @Test
    @DisplayName("Any other profession is not the base profession")
    void testOtherProfessions() {
        assertFalse(new ActiveProfession(ID, "miner").isBaseProfession());
        assertFalse(new ActiveProfession(ID, "players").isBaseProfession());
        assertFalse(new ActiveProfession(ID, null).isBaseProfession());
    }

    @Test
    @DisplayName("The player UUID is required, because it is the storage key")
    void testPlayerUuidRequired() {
        assertThrows(NullPointerException.class, () -> new ActiveProfession(null, "miner"));
    }
}
