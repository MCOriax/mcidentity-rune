# Data Storage

## Choosing a backend

Selected with `database.type` in `config.yml`:

- **SQLite** (default) — a zero-configuration local file; works out of the box.
- **MySQL** / MariaDB — for networks with an existing MySQL-compatible server.
- **PostgreSQL** — for networks that prefer PostgreSQL.
- **MongoDB** — document-oriented storage.
- **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

See [`environment.md`](../environments/env.md) for the settings each one takes.

## Schema

Created automatically on first start, and re-run harmlessly on every start.

| Table | Contents |
|---|---|
| `identity_runes` | The registry of rune types: a unique system code, a display name, and an optional Base64 `item` template. |
| `identity_equipped_runes` | Which rune a player holds in which slot, keyed by `(player_uuid, slot_number)`. |

Every row is keyed by the player's own UUID. The tables are created with
`player_uuid` from the start; there is no migration from the old
`identity_uuid` column, because nothing was in production.

## What this plugin does not touch

It owns `identity_runes` and `identity_equipped_runes` and nothing else. It never reads or writes a table
belonging to the core plugin, and never joins onto one. Storing the player UUID
as an opaque key is what lets the two plugins upgrade independently.

Uninstalling this plugin means dropping only its own tables; core profession data
is untouched.

## Drivers

The SQLite and MySQL JDBC drivers ship with SpigotMC, PaperMC, and Folia. The
PostgreSQL driver and the MongoDB client are downloaded at runtime through the
`plugin.yml` `libraries` section rather than bundled, so no backend requires a
manual download and no driver is shaded into the jar.

## The rune item template

A registered rune type may carry an `item` column: a whole `ItemStack`
serialised to Base64.

`/rune register` stores whatever the admin is holding, so a rune is registered
by holding what it should look like. An empty hand registers the type without a
template, and the column stays null — absent and blank mean the same thing.

The template describes what a rune **is**, not what anyone has equipped. Slot
assignments stay a slot-to-code mapping in `identity_equipped_runes`; the
template exists so a rune can be handed out, inspected, or browsed as a real
item later.

The column is `TEXT` (`LONGTEXT` on MySQL) because a serialised `ItemStack` runs
to kilobytes.

### Upgrading

The column is added by an `ALTER TABLE` that runs on every start.
`CREATE TABLE IF NOT EXISTS` leaves an existing table alone, so a server that
registered runes on an earlier build would otherwise keep a table with no `item`
column and every read would fail. Running the ALTER unconditionally and ignoring
the duplicate-column error is the idempotent way to add it without tracking a
migration version. Existing rows get a null template.
