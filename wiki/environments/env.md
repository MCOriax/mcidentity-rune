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

## AI agent model and key

The `agents` block chooses the AI model and the OpenRouter API key MCIdentityRune's agent
work runs on:

```yaml
agents:
  token: global
  text: global
  image: global
  video: global
  speech: global
  decisions: global
  embeddings: global
  rerank: global
  transcription: global
  audio: global
```

The nine modality keys (`text`, `image`, `video`, `speech`, `decisions`, `embeddings`,
`rerank`, `transcription`, `audio`) ship as `global`. Each is read on its own:
`global` resolves the same key from MCAgents (6.3.0 or later; an older MCAgents
resolves only the text model), and any other value is an OpenRouter model id. An
`agents.model` left over from an older `config.yml` is read as the text model.

- **`global`** (the shipped value of both) means "whatever MCAgents is configured
  with". The value is read at runtime from `agents.model` / `agents.token` in
  `plugins/MCAgents/config.yml`, through the public `getAgentsModel()` and
  `getAgentsToken()` getters MCAgents 6.2.0 added on its plugin class, so the whole
  server shares one model and key and a change in MCAgents applies without touching
  this file.
- **Any other value** is used as written: an OpenRouter model id such as
  `openrouter/free` for `model` (lower-cased on read), or an OpenRouter API key for
  `token`. Use this to run MCIdentityRune on its own model or key while the rest of the
  server shares MCAgents'.
- **Fallback.** A missing or blank value counts as `global`. An MCAgents older than
  6.2.0 is asked through its provider's `getDefaultModel()` / `getServerApiKey()`,
  which hold the same values. Without MCAgents a `global` value resolves blank.

Other plugins read the resolved pair from `AbstractMCIdentityRunePlugin#getAgentsModel()` and
`#getAgentsToken()`; `#getAgentsSettings()` returns the block as configured. On enable
the plugin logs `AI agent model: global (MCAgents)` or the explicit model. The key is
never logged.

## Notes

* This plugin's database is **its own**. Pointing it at the same server as the
  core plugin is fine — it still only creates and touches its own tables — but
  it is never required to share one.
* The central server token is a secret. Never commit a filled-in `config.yml`.
