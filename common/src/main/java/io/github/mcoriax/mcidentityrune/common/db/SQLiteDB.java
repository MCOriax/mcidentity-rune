package io.github.mcoriax.mcidentityrune.common.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * SQLite implementation of the rune persistence contract.
 *
 * <p>The default backend: a zero-configuration local file, so a standalone server
 * works with no external database at all. The pool is fixed at one worker
 * because SQLite serialises writes and concurrent connections only contend.</p>
 *
 * <p>Only the dialect-specific statements live here; every query is inherited
 * from {@link AbstractSqlRuneDB}.</p>
 */
public class SQLiteDB extends AbstractSqlRuneDB {

    /**
     * The absolute path of the database file.
     */
    private final String file;

    /**
     * @param file The absolute path of the SQLite database file.
     */
    public SQLiteDB(String file) {
        super(1, "MCIdentityRune-SQLite");
        this.file = file;
        loadDriver("org.sqlite.JDBC");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection("jdbc:sqlite:" + file);
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    /**
     * {@inheritDoc}
     *
     * <p>SQLite reports a duplicate column as a generic error, so the message is
     * matched: it is the only signal the driver gives.</p>
     */
    @Override
    protected boolean isIgnorableSchemaError(SQLException e) {
        String message = e.getMessage();
        return message != null && message.toLowerCase().contains("duplicate column");
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_runes (id INTEGER PRIMARY KEY AUTOINCREMENT, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item TEXT)",
            // Adds the column to a table created before it existed; the
            // duplicate-column failure on a current table is ignorable.
            "ALTER TABLE identity_runes ADD COLUMN item TEXT",
            "CREATE TABLE IF NOT EXISTS identity_equipped_runes (identity_uuid VARCHAR(36) NOT NULL, rune_id INT NOT NULL, slot_number INT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (identity_uuid, slot_number), FOREIGN KEY (rune_id) REFERENCES identity_runes(id))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertRuneIgnoreSql() {
        return "INSERT OR IGNORE INTO identity_runes (system_code, display_name, item) VALUES (?, ?, ?)";
    }

    /** {@inheritDoc} */
    @Override
    protected String upsertEquippedRuneSql() {
        return "INSERT OR REPLACE INTO identity_equipped_runes (identity_uuid, rune_id, slot_number) "
             + "VALUES (?, (SELECT id FROM identity_runes WHERE system_code = ?), ?)";
    }
}
