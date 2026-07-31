package io.github.mcoriax.mcidentityrune.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL implementation of the rune persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. The driver is downloaded at runtime
 * through the plugin.yml libraries section rather than shaded.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlRuneDB}.</p>
 */
public class PostgreSQLDB extends AbstractSqlRuneDB {

    /**
     * The JDBC connection URL.
     */
    private final String url;

    /**
     * The connection username.
     */
    private final String username;

    /**
     * The connection password.
     */
    private final String password;

    /**
     * @param host The server host.
     * @param port The server port.
     * @param database The database name.
     * @param username The connection username.
     * @param password The connection password.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentityRune-PostgreSQL");
        this.url = "jdbc:postgresql://" + host + ":" + port + "/" + database;
        this.username = username;
        this.password = password;
        loadDriver("org.postgresql.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * PostgreSQL raises a duplicate-object error when a concurrent start has
     * already created a table; re-running the schema is meant to be harmless, so
     * that specific state is ignored.
     * @param e The schema failure.
     * @return True when the failure only means the object already exists.
     */
    @Override
    protected boolean isIgnorableSchemaError(SQLException e) {
        return "42P07".equals(e.getSQLState()) || "42710".equals(e.getSQLState());
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_runes (id SERIAL PRIMARY KEY, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item TEXT)",
            // IF NOT EXISTS makes this a no-op on a current table, so no
            // error code needs ignoring here.
            "ALTER TABLE identity_runes ADD COLUMN IF NOT EXISTS item TEXT",
            "CREATE TABLE IF NOT EXISTS identity_equipped_runes (identity_uuid VARCHAR(36) NOT NULL, rune_id INT NOT NULL, slot_number INT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number), FOREIGN KEY (rune_id) REFERENCES identity_runes(id))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertRuneIgnoreSql() {
        return "INSERT INTO identity_runes (system_code, display_name, item) VALUES (?, ?, ?) ON CONFLICT (system_code) DO NOTHING";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedRuneSql() {
        return "INSERT INTO identity_equipped_runes (identity_uuid, rune_id, slot_number) "
             + "VALUES (?, (SELECT id FROM identity_runes WHERE system_code = ?), ?) "
             + "ON CONFLICT (identity_uuid, slot_number) DO UPDATE SET rune_id = EXCLUDED.rune_id";
    }
}
