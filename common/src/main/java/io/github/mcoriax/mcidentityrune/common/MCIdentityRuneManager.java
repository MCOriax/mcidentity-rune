package io.github.mcoriax.mcidentityrune.common;

import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.common.central.MCIdentityRuneCentralServer;
import io.github.mcoriax.mcidentityrune.common.db.MongoDB;
import io.github.mcoriax.mcidentityrune.common.db.MySQLDB;
import io.github.mcoriax.mcidentityrune.common.db.PostgreSQLDB;
import io.github.mcoriax.mcidentityrune.common.db.SQLiteDB;

import java.util.Locale;
import java.util.Map;

/**
 * In-memory state and the storage backend factory.
 *
 * <p>Pure Java: it takes the connection settings as a plain map so the bukkit
 * layer can read them from {@code config.yml} without this module ever seeing a
 * Bukkit type.</p>
 */
public final class MCIdentityRuneManager {

    /**
     * The setting naming the schema or database this plugin connects to.
     */
    private static final String DATABASE_KEY = "database";

    /**
     * The schema or database name used when the setting is absent.
     */
    private static final String DEFAULT_DATABASE = "mcidentityrune";

    private MCIdentityRuneManager() {
    }

    /**
     * Creates the storage backend named by {@code database.type}.
     *
     * @param type The configured backend type.
     * @param options The connection settings for that backend.
     * @return The backend.
     * @throws IllegalArgumentException If the type is not one this plugin supports.
     */
    public static IMCIdentityRuneDB createDatabase(String type, Map<String, Object> options) {
        String normalized = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
        return switch (normalized) {
            case "", "sqlite" -> new SQLiteDB(string(options, "file", "mcidentityrune.db"));
            case "mysql", "mariadb" -> new MySQLDB(
                    string(options, "host", "localhost"),
                    integer(options, "port", 3306),
                    string(options, DATABASE_KEY, DEFAULT_DATABASE),
                    string(options, "username", "root"),
                    string(options, "password", ""));
            case "postgresql", "postgres" -> new PostgreSQLDB(
                    string(options, "host", "localhost"),
                    integer(options, "port", 5432),
                    string(options, DATABASE_KEY, DEFAULT_DATABASE),
                    string(options, "username", "postgres"),
                    string(options, "password", ""));
            case "mongodb", "mongo" -> new MongoDB(
                    string(options, "uri", "mongodb://localhost:27017"),
                    string(options, DATABASE_KEY, DEFAULT_DATABASE));
            case "central", "central_server" -> createCentral(options);
            default -> throw new IllegalArgumentException("Unknown database type: " + type);
        };
    }

    /**
     * Builds the central server backend. Its HTTP transport is provided by the
     * core plugin, so a core older than 4.7.0 does not have the class and the
     * link failure is reported as a configuration problem instead of a crash.
     * @param options The settings map.
     * @return The central server backend.
     * @throws IllegalArgumentException If the installed core plugin is too old to provide the transport.
     */
    private static IMCIdentityRuneDB createCentral(Map<String, Object> options) {
        try {
            return new MCIdentityRuneCentralServer(
                    string(options, "url", ""),
                    string(options, "token", ""),
                    integer(options, "timeout_seconds", 10));
        } catch (LinkageError e) {
            throw new IllegalArgumentException(
                    "Database type central needs MCIdentity 4.7.0 or newer", e);
        }
    }

    /**
     * Reads a string setting.
     * @param options The settings map.
     * @param key The setting name.
     * @param fallback The value used when the setting is absent.
     * @return The setting value.
     */
    private static String string(Map<String, Object> options, String key, String fallback) {
        Object value = options == null ? null : options.get(key);
        return value == null ? fallback : value.toString();
    }

    /**
     * Reads an integer setting, falling back when it is absent or unparseable.
     * @param options The settings map.
     * @param key The setting name.
     * @param fallback The value used when the setting is absent or invalid.
     * @return The setting value.
     */
    private static int integer(Map<String, Object> options, String key, int fallback) {
        Object value = options == null ? null : options.get(key);
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value == null) {
            return fallback;
        }
        try {
            return Integer.parseInt(value.toString().trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }
}
