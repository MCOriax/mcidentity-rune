# System Architecture

## Module layout

The build is a Gradle multi project. Pure Java modules never import a platform
type; server code lives in `bukkit`. All
packages sit under `io.github.mcoriax.mcidentityrune`.

| Module | Role |
|---|---|
| `api` | Pure Java contracts: the rune model and the persistence interface. |
| `common` | Pure Java logic and the storage backends. |
| `bukkit` | The plugin on every server: `MCIdentityRuneLifecycle`, the Rune GUI, listeners, and commands. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `tools` | Pure Java MCAgents AI tools, run by the optional MCAgents plugin. See [`agent-tools.md`](../reference/agent-tools.md). |

## Storage architecture

This plugin **owns its own database**. That is a deliberate contrast with the
skill add-on, which is storage free:

* A skill *is* an item you hold, so the item can carry it.
* A rune is a permanent slot assignment on a player. Equipped state has to survive a relog and follow the player, which
  an item cannot do.

It creates and owns `identity_runes` and `identity_equipped_runes`, selected with `database.type` in the settings
across SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server.

```text
   bukkit (GUI, commands, listeners)
        │
        ▼
   MCIdentityRuneProvider  ──▶  SQLite | MySQL | PostgreSQL | MongoDB | central server
        │
        ▼
   identity_runes, identity_equipped_runes
```

## Player scoping

Every row is keyed by the player's own UUID. A player has
one character, so their runes stay the same whatever profession they wear.
With MCIdentityProfessions, a player needs a profession other than `player` to use runes; without it, every player may.

## Integration boundary

```text
  MCIdentity ──(is this player loaded?)──▶ MCIdentityRune ◀──(worn profession, optional)── MCIdentityProfessions
   identities, stats                        runes, keyed by the player UUID
```

MCIdentity is a **hard dependency**, verified at enable time. From its data this
plugin reads only whether a player is loaded. MCIdentityProfessions is a soft dependency, asked only for the worn
profession. This plugin never reads or writes a table of either. It also uses the storage helpers MCIdentity publishes for its
add-ons: the database worker, the central server client, and the start-up that
retries until the database answers.

MCLibs is the second **hard dependency**. It supplies the scheduler, the contract
the AI tools implement, and chat messages.

## Threading

`bukkit` targets the plain spigot-api and schedules through the
`PlatformScheduler` of MCLibs, which uses the region schedulers on Folia and the
classic Bukkit scheduler elsewhere. Database work runs on the
plugin's own threads and hops back onto the owning thread before touching a
player.
