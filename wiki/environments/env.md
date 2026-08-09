# Environment & Configuration

## Build and release environment variables

```text
# Path to a test server's plugins folder. When set, `./gradlew build` copies the
# universal jar there and removes older jars of this project first. Optional.
ENGINE_PLUGIN_JAR_PATH=/path/to/server/plugins

# Credentials for publishing the api, common, and bukkit jars to the GitHub
# Maven registry. Required only when running the publish task.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## config.yml

Written to `plugins/MCIdentityRune/config.yml` on first start.

```yaml
# Master switch. The plugin generates no data files and registers nothing
# until this is turned on.
enable: false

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
  postgresql:
    host: "localhost"
    port: 5432
    database: "mcidentityrune"
    username: "postgres"
    password: "password"
  mongodb:
    uri: "mongodb://localhost:27017"
    database: "mcidentityrune"

# Central server owning all rune data, used when database.type is
# "central". Every game server on the network points at the same deployment.
central_server:
  # Base URL of the central server (no trailing slash)
  url: "https://server.com"
  # Bearer token matching the central server SERVER_API_TOKEN value
  token: ""
  # HTTP request timeout in seconds
  timeout_seconds: 10
```

## Notes

* This plugin's database is **its own**. Pointing it at the same server as the
  core plugin is fine — it still only creates and touches its own tables — but
  it is never required to share one.
* The central server token is a secret. Never commit a filled-in `config.yml`.
