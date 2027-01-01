# Testing

## Running the suite

```bash
./gradlew test
```

Or a single module:

```bash
./gradlew :common:test
```

The full build, including the shaded universal jar, runs with:

```bash
./gradlew build
```

## What is tested where

| Module | Coverage |
|---|---|
| `common` | The provider, the backend factory, the SQLite backend against a real database file, and the central server backend against a stub HTTP server. |
| `bukkit` | Logic that does not need a live server, with Bukkit value types mocked: the menu slot layout, the rules refusing a filled slot and a rune the player already holds. `/rune` permission gating — each subcommand refused without its own node, `set` allowed with its node alone, and tab completion hiding refused subcommands (`MCIdentityRuneCommandPermissionTest`). |
| `bukkit` (plugin) | The plugin class loads beside an MCIdentity that is too old (`MCIdentityRunePluginTest`), and `plugin.yml` and the setting defaults match the code they name (`PluginDescriptorTest`). |
| `tools` | The AI tools: who they answer, what they answer, and their permission nodes. |

## Why no server is booted

The decision logic and the persistence layer are pure Java, so they can be
exercised directly. Tests that need Bukkit value types mock them rather than
starting a server.

## What a change must add

* A storage change needs a test that fails without it, covering every backend —
  not just the default SQLite one.
* A new column needs three tests: the round trip, the absent-value fallback, and
  a malformed value.
