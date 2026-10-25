# MCOriax Identity Rune Plugin

Permanent rune slots for MCIdentity identities. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

A rune is a permanent slot assignment on an identity — not an item, not a player
property. Swap identity and your runes change with it.

## Key features

- A registry of rune types plus per-identity slot assignments.
- Its own `/rune` command and GUI.
- Owns `identity_runes` and `identity_equipped_runes`, and never touches a
  core-plugin table.
- Selectable storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the
  MCIdentity central REST server.
- Fully asynchronous persistence, cached per identity and dropped on swap.
- Optional read-only MCAgents AI tools — see [`wiki/reference/agent-tools.md`](wiki/reference/agent-tools.md).

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :platforms:engine:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCIdentity and restart. The
default SQLite backend needs no configuration.

## Documentation

Full documentation lives in [`wiki/INDEX.md`](wiki/INDEX.md).

Start here:

- [Project Overview](wiki/information/overview.md) — what the add-on owns and
  what it leaves to the core plugin.
- [How runes work](wiki/information/runes.md) — the registry, slots, and the
  equip model.
- [Installation](wiki/environments/installation.md) — installing and building.

The project website is <https://mcoriax.github.io/>.

## License

See [`LICENSE`](LICENSE).
