package io.github.mcoriax.mcidentityrune.bukkit;

/** Every setting of this plugin with its default. The database of MCLibs holds what differs. */
public final class DefaultSettings {

    /** YAML with a comment above each setting, which the AI reads. */
    public static final String YAML = """
        # What players are told in the chat. A change counts without a restart.
        alerts:
          # true or false: an operator or a reward gave them a rune or emptied a slot.
          rune_changed: true

        # Storage backend for runes.
        # type: sqlite (default, zero configuration local file), mysql, postgresql,
        # mongodb, or central (the MCIdentity central REST server configured below).
        database:
          type: sqlite
          sqlite:
            # File name inside the plugin data folder
            file: "mcidentityrune.db"
          mysql:
            host: "localhost"
            port: 3306
            database: "mcidentityrune"
            username: "root"
            password: "password"
            # false encrypts the connection when the server can. true also refuses a server
            # without a valid certificate for the host above; use it for a remote database.
            ssl: false
          postgresql:
            host: "localhost"
            port: 5432
            database: "mcidentityrune"
            username: "postgres"
            password: "password"
            # As for mysql.
            ssl: false
          mongodb:
            uri: "mongodb://localhost:27017"
            database: "mcidentityrune"

        # Central server owning all rune data, used when database.type is
        # "central". Every game server on the network points at the same deployment.
        central_server:
          # Base URL of the central server (no trailing slash). https only, except http to this machine
          url: "https://server.com"
          # An issued key of the central server (mcc_...), recommended: one per game server, with
          # only the scope it needs. The master key (MCCENTRAL_SERVER_API_KEY) works too.
          token: ""
          # HTTP request timeout in seconds
          timeout_seconds: 10
        """;

    private DefaultSettings() {
    }
}
