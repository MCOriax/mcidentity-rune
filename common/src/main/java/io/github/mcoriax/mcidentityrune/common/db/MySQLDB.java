package io.github.mcoriax.mcidentityrune.common.db;

import io.github.mcengine.mclibs.common.MCLibsProvider;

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
     * @param verifyTls Whether to refuse a server without a valid certificate.
     */
    public MySQLDB(String host, int port, String database, String username, String password,
                   boolean verifyTls) {
        super(4, "MCIdentityRune-MySQL");
        this.url = MCLibsProvider.mysqlUrl(host, port, database, verifyTls);
        this.username = username;
        this.password = password;
        loadDriver("com.mysql.cj.jdbc.Driver");
    }

    /** {@inheritDoc} */
    @Override
    protected Connection openConnection() throws SQLException {
        return DriverManager.getConnection(url, username, password);
    }

    /** {@inheritDoc} */
    @Override
    protected String[] schemaStatements() {
        return new String[] {
            "CREATE TABLE IF NOT EXISTS identity_runes (id INT PRIMARY KEY AUTO_INCREMENT, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item LONGTEXT)",
            "CREATE TABLE IF NOT EXISTS identity_equipped_runes (player_uuid VARCHAR(36) NOT NULL, rune_id INT NOT NULL, slot_number INT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (player_uuid, slot_number), UNIQUE (player_uuid, rune_id), FOREIGN KEY (rune_id) REFERENCES identity_runes(id))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertRuneIgnoreSql() {
        return "INSERT IGNORE INTO identity_runes (system_code, display_name, item) VALUES (?, ?, ?)";
    }
}
