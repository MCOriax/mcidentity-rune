package io.github.mcoriax.mcidentityrune.common.db;

import io.github.mcoriax.mcidentityrune.api.model.Rune;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Round trip tests for the SQLite backend against a real database file.
 *
 * <p>SQLite needs no external service, so the default backend is exercised for
 * real rather than over mocks. The other SQL dialects share every query with it
 * through the abstract base, so a bug in the shared logic shows up here.</p>
 */
class SQLiteRuneRoundTripTest {

    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000c1");
    private static final UUID OTHER_IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000c2");

    private SQLiteDB database;

    @BeforeEach
    void setUp(@TempDir Path tempDir) {
        database = new SQLiteDB(tempDir.resolve("runes.db").toString());
        database.initializeSchema().join();
    }

    @Test
    @DisplayName("A registered rune type reads back")
    void testRegistryRoundTrip() {
        database.createRune("ember", "Ember", null).join();

        Collection<Rune> runes = database.getRunes().join();
        assertEquals(1, runes.size());
        Rune rune = runes.iterator().next();
        assertEquals("ember", rune.getSystemCode());
        assertEquals("Ember", rune.getDisplayName());
    }

    @Test
    @DisplayName("Registering the same code twice is harmless")
    void testRegistryIdempotent() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("ember", "Ember", null).join();

        assertEquals(1, database.getRunes().join().size());
    }

    @Test
    @DisplayName("Re-running the schema is harmless")
    void testSchemaIdempotent() {
        assertDoesNotThrow(() -> database.initializeSchema().join());
    }

    @Test
    @DisplayName("An equipped rune reads back in its slot")
    void testEquipRoundTrip() {
        database.createRune("ember", "Ember", null).join();
        database.setEquippedRune(IDENTITY, 1, "ember").join();

        assertEquals(Map.of(1, "ember"), database.getEquippedRunes(IDENTITY).join());
    }

    @Test
    @DisplayName("Equipping into an occupied slot replaces what was there")
    void testEquipReplacesSlot() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();

        database.setEquippedRune(IDENTITY, 1, "ember").join();
        database.setEquippedRune(IDENTITY, 1, "frost").join();

        assertEquals(Map.of(1, "frost"), database.getEquippedRunes(IDENTITY).join());
    }

    @Test
    @DisplayName("Clearing a slot leaves the other slots untouched")
    void testClearSlotIsolated() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();
        database.setEquippedRune(IDENTITY, 1, "ember").join();
        database.setEquippedRune(IDENTITY, 2, "frost").join();

        database.setEquippedRune(IDENTITY, 1, null).join();

        assertEquals(Map.of(2, "frost"), database.getEquippedRunes(IDENTITY).join());
    }

    @Test
    @DisplayName("Two identities hold their runes independently")
    void testIdentitiesIsolated() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();

        database.setEquippedRune(IDENTITY, 1, "ember").join();
        database.setEquippedRune(OTHER_IDENTITY, 1, "frost").join();

        assertEquals(Map.of(1, "ember"), database.getEquippedRunes(IDENTITY).join());
        assertEquals(Map.of(1, "frost"), database.getEquippedRunes(OTHER_IDENTITY).join());
    }

    @Test
    @DisplayName("An identity with nothing equipped reads back empty, not missing")
    void testEmptyIdentity() {
        assertTrue(database.getEquippedRunes(IDENTITY).join().isEmpty());
    }

    @Test
    @DisplayName("Clearing a slot that was never set is harmless")
    void testClearUnsetSlot() {
        assertDoesNotThrow(() -> database.setEquippedRune(IDENTITY, 5, null).join());
        assertTrue(database.getEquippedRunes(IDENTITY).join().isEmpty());
    }

    @Test
    @DisplayName("A rune type carries its item template through the round trip")
    void testItemTemplateRoundTrip() {
        String item = "rO0ABXNyABpvcmcuYnVra2l0".repeat(64);

        database.createRune("ember", "Ember", item).join();

        assertEquals(item, database.getRunes().join().iterator().next().getItem());
    }

    @Test
    @DisplayName("A rune type registered without an item reads back null, not blank")
    void testItemTemplateOptional() {
        database.createRune("frost", "Frost", null).join();

        assertNull(database.getRunes().join().iterator().next().getItem());
    }

    @Test
    @DisplayName("Re-running the schema against an existing table is harmless")
    void testItemColumnMigrationIsIdempotent() {
        // The ALTER that adds the item column runs unconditionally, so the
        // second start must tolerate the column already being there.
        assertDoesNotThrow(() -> database.initializeSchema().join());
        assertDoesNotThrow(() -> database.initializeSchema().join());
    }
}
