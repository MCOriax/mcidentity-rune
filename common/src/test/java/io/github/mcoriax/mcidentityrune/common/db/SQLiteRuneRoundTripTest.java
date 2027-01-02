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
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Round trip tests for the SQLite backend against a real database file.
 *
 * <p>SQLite needs no external service, so the default backend is exercised for
 * real rather than over mocks. The other SQL dialects share every query with it
 * through the abstract base, so a bug in the shared logic shows up here.</p>
 */
class SQLiteRuneRoundTripTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000c1");
    private static final UUID OTHER_PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000c2");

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
        assertTrue(database.createRune("ember", "Ember", null).join());
        assertFalse(database.createRune("ember", "New name", null).join());

        assertEquals("Ember", database.getRunes().join().iterator().next().getDisplayName());
    }

    @Test
    @DisplayName("Renaming keeps the slot, deleting empties it")
    void testRenameAndDelete() {
        database.createRune("ember", "Ember", null).join();
        database.setEquippedRune(PLAYER, 1, "ember").join();

        assertTrue(database.renameRune("ember", "Cinder").join());
        assertEquals("Cinder", database.getRunes().join().iterator().next().getDisplayName());
        assertTrue(database.deleteRune("ember").join());
        assertFalse(database.deleteRune("ember").join());
        assertTrue(database.getEquippedRunes(PLAYER).join().isEmpty());
        assertTrue(database.getRunes().join().isEmpty());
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
        database.setEquippedRune(PLAYER, 1, "ember").join();

        assertEquals(Map.of(1, "ember"), database.getEquippedRunes(PLAYER).join());
    }

    @Test
    @DisplayName("Equipping into an occupied slot replaces what was there")
    void testEquipReplacesSlot() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();

        database.setEquippedRune(PLAYER, 1, "ember").join();
        database.setEquippedRune(PLAYER, 1, "frost").join();

        assertEquals(Map.of(1, "frost"), database.getEquippedRunes(PLAYER).join());
    }

    @Test
    @DisplayName("Equipping fills an empty slot once and replaces nothing")
    void testEquipRuneFillsAnEmptySlotOnly() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();

        assertTrue(database.equipRune(PLAYER, 1, "ember").join());
        assertFalse(database.equipRune(PLAYER, 1, "frost").join(), "the slot is filled");
        assertFalse(database.equipRune(PLAYER, 2, "ember").join(), "the rune is held in slot 1");
        assertTrue(database.equipRune(OTHER_PLAYER, 1, "ember").join());

        assertEquals(Map.of(1, "ember"), database.getEquippedRunes(PLAYER).join());
    }

    @Test
    @DisplayName("A refused replacement keeps the old rune and fails")
    void testRefusedReplacementChangesNothing() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();
        database.setEquippedRune(PLAYER, 1, "ember").join();
        database.setEquippedRune(PLAYER, 2, "frost").join();

        assertThrows(CompletionException.class, () -> database.setEquippedRune(PLAYER, 2, "ember").join());
        assertThrows(CompletionException.class, () -> database.setEquippedRune(PLAYER, 2, "unknown").join());

        assertEquals(Map.of(1, "ember", 2, "frost"), database.getEquippedRunes(PLAYER).join());
    }

    @Test
    @DisplayName("A write that failed is not reported as done")
    void testFailedWriteReachesTheCaller(@TempDir Path tempDir) {
        SQLiteDB unreachable = new SQLiteDB(tempDir.resolve("missing/runes.db").toString());

        assertThrows(CompletionException.class, () -> unreachable.createRune("ember", "Ember", null).join());
        assertThrows(CompletionException.class, () -> unreachable.equipRune(PLAYER, 1, "ember").join());
        assertThrows(CompletionException.class, () -> unreachable.setEquippedRune(PLAYER, 1, null).join());
    }

    @Test
    @DisplayName("Equipping a rune nobody registered stores nothing and says so")
    void testEquipRuneRefusesAnUnknownCode() {
        assertFalse(database.equipRune(PLAYER, 1, "unknown").join());
        assertTrue(database.getEquippedRunes(PLAYER).join().isEmpty());
    }

    @Test
    @DisplayName("Clearing a slot leaves the other slots untouched")
    void testClearSlotIsolated() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();
        database.setEquippedRune(PLAYER, 1, "ember").join();
        database.setEquippedRune(PLAYER, 2, "frost").join();

        database.setEquippedRune(PLAYER, 1, null).join();

        assertEquals(Map.of(2, "frost"), database.getEquippedRunes(PLAYER).join());
    }

    @Test
    @DisplayName("Two players hold their runes independently")
    void testPlayersIsolated() {
        database.createRune("ember", "Ember", null).join();
        database.createRune("frost", "Frost", null).join();

        database.setEquippedRune(PLAYER, 1, "ember").join();
        database.setEquippedRune(OTHER_PLAYER, 1, "frost").join();

        assertEquals(Map.of(1, "ember"), database.getEquippedRunes(PLAYER).join());
        assertEquals(Map.of(1, "frost"), database.getEquippedRunes(OTHER_PLAYER).join());
    }

    @Test
    @DisplayName("A player with nothing equipped reads back empty, not missing")
    void testEmptyPlayer() {
        assertTrue(database.getEquippedRunes(PLAYER).join().isEmpty());
    }

    @Test
    @DisplayName("Clearing a slot that was never set is harmless")
    void testClearUnsetSlot() {
        assertDoesNotThrow(() -> database.setEquippedRune(PLAYER, 5, null).join());
        assertTrue(database.getEquippedRunes(PLAYER).join().isEmpty());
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
        // Every start creates the schema again, so a second one must tolerate
        // the tables, item column included, already being there.
        assertDoesNotThrow(() -> database.initializeSchema().join());
        assertDoesNotThrow(() -> database.initializeSchema().join());
    }

    @Test
    @DisplayName("Shutdown waits for the writes already queued")
    void testShutdownWaitsForQueuedWrites() {
        CompletableFuture<Boolean> last = null;
        for (int i = 0; i < 40; i++) {
            last = database.createRune("rune" + i, "Rune", null);
        }

        database.shutdown();

        assertTrue(last.isDone());
    }
}
