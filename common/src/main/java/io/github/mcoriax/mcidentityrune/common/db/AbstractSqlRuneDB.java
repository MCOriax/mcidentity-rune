package io.github.mcoriax.mcidentityrune.common.db;

import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * Base class for JDBC-backed {@link IMCIdentityRuneDB} implementations.
 *
 * <p>All query logic shared by the SQLite, MySQL, and PostgreSQL backends lives
 * here; concrete subclasses supply only their connection and the handful of
 * statements whose syntax genuinely differs (schema DDL, insert-ignore, and the
 * upsert). Every operation runs asynchronously on a dedicated daemon executor
 * and opens a short-lived connection, so no external connection pool is
 * required and the game thread is never blocked.</p>
 *
 * <p>Failure semantics: reads resolve to their neutral fallback after logging
 * and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally so callers can retry.</p>
 */
public abstract class AbstractSqlRuneDB implements IMCIdentityRuneDB {

    /**
     * Logger for connection and statement failures.
     */
    private static final Logger LOGGER = Logger.getLogger(AbstractSqlRuneDB.class.getName());

    /**
     * Equips into an empty slot in one statement, so two servers cannot both
     * fill it: the primary key refuses the second one.
     */
    private static final String EQUIP_SQL =
            "INSERT INTO identity_equipped_runes (player_uuid, rune_id, slot_number) "
            + "SELECT ?, r.id, ? FROM identity_runes r WHERE r.system_code = ? AND NOT EXISTS "
            + "(SELECT 1 FROM identity_equipped_runes e WHERE e.player_uuid = ? "
            + "AND (e.slot_number = ? OR e.rune_id = r.id))";

    /**
     * Runs every database operation off the game thread.
     */
    private final DatabaseWorker worker;

    /**
     * Creates the backend with its own asynchronous executor.
     * @param poolSize The number of worker threads. SQLite must use 1 so file
     *                 writes never contend; client-server databases may use more.
     * @param poolName The base name given to the worker threads.
     */
    protected AbstractSqlRuneDB(int poolSize, String poolName) {
        this.worker = new DatabaseWorker(poolSize, poolName, LOGGER, SQLException.class);
    }

    /**
     * Opens a new connection to the database.
     * @return The open connection; the caller closes it after the operation.
     * @throws SQLException If the connection cannot be established.
     */
    protected abstract Connection openConnection() throws SQLException;

    /**
     * Registers a JDBC driver class, logging a warning when it is missing so
     * misconfigured servers get an actionable message instead of a later
     * "no suitable driver" failure.
     * @param driverClassName The fully qualified driver class name.
     */
    protected static void loadDriver(String driverClassName) {
        try {
            Class.forName(driverClassName);
        } catch (ClassNotFoundException e) {
            LOGGER.warning("JDBC driver " + driverClassName
                    + " is not on the classpath; database calls will fail until it is provided");
        }
    }

    // --- Dialect hooks ---

    /**
     * Supplies the ordered DDL statements creating this plugin's schema.
     * @return The dialect-specific schema statements.
     */
    protected abstract String[] schemaStatements();

    /**
     * Supplies the insert-if-absent statement for runes with
     * (system_code, display_name, item) parameters.
     * @return The dialect-specific SQL.
     */
    protected abstract String insertRuneIgnoreSql();

    /**
     * Supplies the equipped-rune upsert with (player_uuid, rune system_code,
     * slot_number) parameters.
     * @return The dialect-specific SQL.
     */
    protected abstract String upsertEquippedRuneSql();

    // --- IMCIdentityRuneDB ---

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return worker.writeOrThrow(() -> withConnection(conn -> {
            for (String sql : schemaStatements()) {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.executeUpdate();
                }
            }
        }), "Failed to initialize the rune database schema");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createRune(String systemCode, String displayName, String item) {
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(insertRuneIgnoreSql())) {
                ps.setString(1, systemCode);
                ps.setString(2, displayName);
                ps.setString(3, item);
                ps.executeUpdate();
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return read(List.of(), conn -> {
            List<Rune> runes = new ArrayList<>();
            String sql = "SELECT system_code, display_name, item FROM identity_runes";
            try (PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String code = rs.getString("system_code");
                    String name = rs.getString("display_name");
                    String item = rs.getString("item");
                    runes.add(new StoredRune(code, name, item));
                }
            }
            return runes;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
        return read(Map.of(), conn -> {
            String sql = "SELECT r.system_code, ir.slot_number FROM identity_equipped_runes ir "
                       + "JOIN identity_runes r ON ir.rune_id = r.id WHERE ir.player_uuid = ?";
            Map<Integer, String> slots = new HashMap<>();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        slots.put(rs.getInt("slot_number"), rs.getString("system_code"));
                    }
                }
            }
            return slots;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode) {
        AtomicBoolean equipped = new AtomicBoolean();
        return write(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(EQUIP_SQL)) {
                ps.setString(1, playerUuid.toString());
                ps.setInt(2, slot);
                ps.setString(3, runeCode);
                ps.setString(4, playerUuid.toString());
                ps.setInt(5, slot);
                equipped.set(ps.executeUpdate() == 1);
            }
        }).thenApply(done -> equipped.get());
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode) {
        return write(conn -> {
            if (runeCode == null) {
                String sql = "DELETE FROM identity_equipped_runes WHERE player_uuid = ? AND slot_number = ?";
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, playerUuid.toString());
                    ps.setInt(2, slot);
                    ps.executeUpdate();
                }
            } else {
                try (PreparedStatement ps = conn.prepareStatement(upsertEquippedRuneSql())) {
                    ps.setString(1, playerUuid.toString());
                    ps.setString(2, runeCode);
                    ps.setInt(3, slot);
                    ps.executeUpdate();
                }
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        worker.shutdown();
    }

    // --- Internal helpers ---

    private CompletableFuture<Void> write(SqlConsumer action) {
        return worker.write(() -> withConnection(action));
    }

    private <T> CompletableFuture<T> read(T fallback, SqlFunction<T> action) {
        return worker.read(fallback, () -> {
            try (Connection conn = openConnection()) {
                return action.apply(conn);
            }
        });
    }

    private void withConnection(SqlConsumer action) throws SQLException {
        try (Connection conn = openConnection()) {
            action.accept(conn);
        }
    }

    /** A statement that returns nothing. */
    @FunctionalInterface
    private interface SqlConsumer {
        void accept(Connection connection) throws SQLException;
    }

    /** A statement that returns a result. */
    @FunctionalInterface
    private interface SqlFunction<T> {
        T apply(Connection connection) throws SQLException;
    }
}
