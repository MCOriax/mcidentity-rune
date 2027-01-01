# Data Storage

## Choosing a backend

Selected with `database.type` in the settings:

- **SQLite** (default) — a zero-configuration local file; works out of the box.
- **MySQL** / MariaDB — for networks with an existing MySQL-compatible server.
- **PostgreSQL** — for networks that prefer PostgreSQL.
- **MongoDB** — document-oriented storage.
- **Central server** — the MCIdentity central REST server, sharing one
  authenticated API across a whole network.

See [`environment.md`](../environments/env.md) for the settings each one takes.

## Schema

Created automatically on first start, and re-run harmlessly on every start. When the
database cannot be reached at start, the plugin tries again until it can.

| Table | Contents |
|---|---|
| `identity_runes` | The registry of rune types: a unique system code, a display name, and an optional Base64 `item` template. |
| `identity_equipped_runes` | Which rune a player holds in which slot, keyed by `(player_uuid, slot_number)`. A player holds a rune in one slot only, also when two servers write at once. |

Every row is keyed by the player's own UUID. The tables are created with
`player_uuid` from the start; there is no migration from the old
`identity_uuid` column, because nothing was in production.

## What this plugin does not touch

It owns `identity_runes` and `identity_equipped_runes` and nothing else. It never reads or writes a table
belonging to the core plugin, and never joins onto one. Storing the player UUID
as an opaque key is what lets the two plugins upgrade independently.

Uninstalling this plugin means dropping only its own tables; the data of the core and of other add-ons
is untouched.

## Stopping the server

The plugin waits up to ten seconds for writes that are still queued, so the last
changes before a stop are stored.

## Drivers

The SQLite and MySQL JDBC drivers ship with SpigotMC, PaperMC, and Folia. The
PostgreSQL driver and the MongoDB client come with MCLibs: the server downloads
them on the first start. No backend requires a manual download, and no driver is
shaded into the jar.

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
