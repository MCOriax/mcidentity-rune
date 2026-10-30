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
| `common` | The provider facade, the backend factory, the SQLite backend against a real database file, and the MySQL, PostgreSQL, and MongoDB dialects over mocked drivers. |
| `bukkit` | Logic that does not need a live server, with Bukkit value types mocked: the menu slot layout, and the rules refusing a filled slot and a rune the identity already holds, and the `agents` block — `global` and blank values deferring to MCAgents, explicit values used as written (`AgentsSettingsTest`). `/rune` permission gating — each subcommand refused without its own node, `set` allowed with its node alone, and tab completion hiding refused subcommands (`MCIdentityRuneCommandPermissionTest`). |
| `platforms:*` | Structural contract of each entry point: a concrete public `JavaPlugin` with lifecycle hooks. |

## Why no server is booted

The decision logic and the persistence layer are pure Java, so they can be
exercised directly. Tests that need Bukkit value types mock them rather than
starting a server.

## What a change must add

* A storage change needs a test that fails without it, covering every backend —
  not just the default SQLite one.
* A new column needs three tests: the round trip, the absent-value fallback, and
  a malformed value.
* A new platform needs the entry point structure test.
