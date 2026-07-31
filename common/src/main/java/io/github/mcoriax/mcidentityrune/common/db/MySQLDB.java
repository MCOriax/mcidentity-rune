package io.github.mcoriax.mcidentityrune.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * MySQL implementation of the rune persistence contract.
 *
 * <p>For networks with an existing MySQL or MariaDB deployment. A client-server
 * database handles concurrent connections, so the pool is wider than SQLite's.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlRuneDB}.</p>
 */
public class MySQLDB extends AbstractSqlRuneDB {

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
    public MySQLDB(String host, int port, String database, String username, String password) {
        super(4, "MCIdentityRune-MySQL");
        this.url = "jdbc:mysql://" + host + ":" + port + "/" + database
                 + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8";
        this.username = username;
        this.password = password;
        loadDriver("com.mysql.cj.jdbc.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /**
     * {@inheritDoc}
     *
     * <p>1060 is MySQL's duplicate column error, raised when the ALTER runs
     * against a table that already has the column.</p>
     */
    @Override
    protected boolean isIgnorableSchemaError(SQLException e) {
        return e.getErrorCode() == 1060;
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_runes (id INT PRIMARY KEY AUTO_INCREMENT, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item LONGTEXT)",
            // Adds the column to a table created before it existed; the
            // duplicate-column failure on a current table is ignorable.
            "ALTER TABLE identity_runes ADD COLUMN item LONGTEXT",
            "CREATE TABLE IF NOT EXISTS identity_equipped_runes (identity_uuid VARCHAR(36) NOT NULL, rune_id INT NOT NULL, slot_number INT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number), FOREIGN KEY (rune_id) REFERENCES identity_runes(id))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertRuneIgnoreSql() {
        return "INSERT IGNORE INTO identity_runes (system_code, display_name, item) VALUES (?, ?, ?)";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedRuneSql() {
        return "INSERT INTO identity_equipped_runes (identity_uuid, rune_id, slot_number) "
             + "VALUES (?, (SELECT id FROM identity_runes WHERE system_code = ?), ?) "
             + "ON DUPLICATE KEY UPDATE rune_id = VALUES(rune_id)";
    }
}
