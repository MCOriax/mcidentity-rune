# Environment & Configuration

## Build and release environment variables

```text
# Credentials for the GitHub Maven registry. The build reads the MCIdentity
# and MCLibs libraries from it, and the publish task writes the api, common, and bukkit jars.
GITHUB_ACTOR=your_github_username
GITHUB_TOKEN=your_github_token
```

Credentials are read from the environment only. Never hardcode them, and never
commit them.

## Settings

MCIdentityRune has no `config.yml`. MCLibs keeps the settings of every plugin in one database, and all servers that
share this database have the same settings. Without any setup, MCIdentityRune runs on the defaults below.

There are two ways to change a setting:

* **Ask the AI:** `/rune chat` or `/rune ask <text>`, such as "keep the runes in MySQL". This needs MCAgents and
  MCAgentsChat, and the node `mcoriax.mcidentity.rune.command.settings`, which operators have. The AI never gets a password, token or key:
  you type it in the chat when you are asked, and it goes straight into the database, encrypted.
* **By command:** `/mclibs settings set MCIdentityRune <setting> <value>`, in the game or in the console, for operators. `/mclibs settings get
  MCIdentityRune` shows every setting. A password, token or key is set with `/mclibs settings secret MCIdentityRune <setting>`: you type it
  after the command, when you are asked. This needs MCLibs 0.13.0 or newer, which ignores a `config.yml` in the folder of a plugin.

A change counts after a restart. [Settings of every plugin](https://github.com/MCEngine/mclibs/blob/master/wiki/guides/settings.md)
explains how servers share settings, the key file, and settings of one server only.

When MCLibs uses a shared database that MCIdentityRune supports, MCIdentityRune keeps its data there too. Set `database.type` only when MCIdentityRune should use
another one.

The defaults:

```yaml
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
```

A database that does not answer is given up after at most 30 seconds, so a stuck connection
cannot block the storage of runes for good.

## AI agent model and key

The `agents` block chooses the AI model and the API key MCIdentityRune's agent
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
`rerank`, `transcription`, `audio`) and `token` ship as `global`. Each is read on its own:

- **`global`** means "whatever MCAgents is configured with", so the whole server shares
  one model and key, and a change in MCAgents applies without a change here. It
  needs MCAgents 9.0.0 or newer; without it a `global` value is blank.
- **Any other value** is used as written: a model such as `openrouter/free`, or `{provider}:{model}` for another provider of MCAgents, or an API key for `token`. Use this to run
  MCIdentityRune on its own model or key.
- A missing or blank value counts as `global`.

Other plugins read the resolved pair from `MCIdentityRuneProvider#getAgentsModel()` and
`#getAgentsToken()`; `#getAgentsSettings()` returns the block as configured. On enable
the plugin logs `AI agent model: global (MCAgents)` or the explicit model. The key is
never logged.

## Notes

* This plugin's database is **its own**. Pointing it at the same server as the
  core plugin is fine — it still only creates and touches its own tables — but
  it is never required to share one.
* The central server token is a secret. Give each game server its own issued key; the plugin
  signs its requests with it and never sends it.
