package io.github.mcoriax.mcidentityrune.common.db;

import io.github.mcengine.mclibs.common.MCLibsProvider;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * PostgreSQL implementation of the rune persistence contract.
 *
 * <p>For networks that prefer PostgreSQL. MCLibs provides
 * the driver, so it is not shaded.</p>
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
     * @param verifyTls Whether to refuse a server without a valid certificate.
     */
    public PostgreSQLDB(String host, int port, String database, String username, String password,
                        boolean verifyTls) {
        super(4, "MCIdentityRune-PostgreSQL");
        this.url = MCLibsProvider.postgresqlUrl(host, port, database, verifyTls);
        this.username = username;
        this.password = password;
        loadDriver("org.postgresql.Driver");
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
            "CREATE TABLE IF NOT EXISTS identity_runes (id SERIAL PRIMARY KEY, system_code VARCHAR(255) UNIQUE NOT NULL, display_name VARCHAR(255) NOT NULL, item TEXT)",
            "CREATE TABLE IF NOT EXISTS identity_equipped_runes (player_uuid VARCHAR(36) NOT NULL, rune_id INT NOT NULL, slot_number INT NOT NULL, updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, PRIMARY KEY (player_uuid, slot_number), UNIQUE (player_uuid, rune_id), FOREIGN KEY (rune_id) REFERENCES identity_runes(id))"
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String insertRuneIgnoreSql() {
        return "INSERT INTO identity_runes (system_code, display_name, item) VALUES (?, ?, ?) ON CONFLICT (system_code) DO NOTHING";
    }
}
