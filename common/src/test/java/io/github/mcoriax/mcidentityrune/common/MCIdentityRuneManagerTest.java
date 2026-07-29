package io.github.mcoriax.mcidentityrune.common;

import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.common.central.MCIdentityRuneCentralServer;
import io.github.mcoriax.mcidentityrune.common.db.MySQLDB;
import io.github.mcoriax.mcidentityrune.common.db.PostgreSQLDB;
import io.github.mcoriax.mcidentityrune.common.db.SQLiteDB;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the backend factory, which turns {@code database.type} into a
 * concrete storage implementation.
 */
class MCIdentityRuneManagerTest {

    @Test
    @DisplayName("Each supported type creates its own backend")
    void testSupportedTypes(@TempDir Path tempDir) {
        String file = tempDir.resolve("runes.db").toString();

        assertInstanceOf(SQLiteDB.class,
                MCIdentityRuneManager.createDatabase("sqlite", Map.of("file", file)));
        assertInstanceOf(MySQLDB.class,
                MCIdentityRuneManager.createDatabase("mysql", Map.of()));
        assertInstanceOf(PostgreSQLDB.class,
                MCIdentityRuneManager.createDatabase("postgresql", Map.of()));
        assertInstanceOf(MCIdentityRuneCentralServer.class,
                MCIdentityRuneManager.createDatabase("central", Map.of("url", "https://example.test")));
    }

    @Test
    @DisplayName("Aliases resolve to the same backend as their canonical name")
    void testAliases() {
        assertInstanceOf(MySQLDB.class,
                MCIdentityRuneManager.createDatabase("mariadb", Map.of()));
        assertInstanceOf(PostgreSQLDB.class,
                MCIdentityRuneManager.createDatabase("postgres", Map.of()));
        assertInstanceOf(MCIdentityRuneCentralServer.class,
                MCIdentityRuneManager.createDatabase("central_server", Map.of("url", "https://example.test")));
    }

    @Test
    @DisplayName("The type is matched case-insensitively and ignoring whitespace")
    void testTypeNormalized(@TempDir Path tempDir) {
        String file = tempDir.resolve("runes.db").toString();
        assertInstanceOf(SQLiteDB.class,
                MCIdentityRuneManager.createDatabase("  SQLite ", Map.of("file", file)));
    }

    @Test
    @DisplayName("An absent type falls back to the zero-configuration SQLite default")
    void testDefaultsToSqlite(@TempDir Path tempDir) {
        IMCIdentityRuneDB database = MCIdentityRuneManager.createDatabase(
                null, Map.of("file", tempDir.resolve("runes.db").toString()));
        assertInstanceOf(SQLiteDB.class, database);
    }

    @Test
    @DisplayName("An unknown type is rejected rather than silently defaulted")
    void testUnknownTypeRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> MCIdentityRuneManager.createDatabase("cassandra", Map.of()));
    }

    @Test
    @DisplayName("Absent connection settings fall back instead of throwing")
    void testMissingOptionsFallBack() {
        assertDoesNotThrow(() -> MCIdentityRuneManager.createDatabase("mysql", Map.of()));
        assertDoesNotThrow(() -> MCIdentityRuneManager.createDatabase("mysql", null));
    }

    @Test
    @DisplayName("A port given as text is parsed, and nonsense falls back")
    void testPortParsing() {
        assertDoesNotThrow(() ->
                MCIdentityRuneManager.createDatabase("mysql", Map.of("port", "3307")));
        assertDoesNotThrow(() ->
                MCIdentityRuneManager.createDatabase("mysql", Map.of("port", "not-a-number")));
    }
}
