# MCOriax Identity Rune Plugin

Permanent rune slots for MCIdentity players. A standalone add-on to the core
[MCIdentity](https://github.com/MCOriax/mcidentity) plugin, supporting
**SpigotMC**, **PaperMC**, and **Folia** from a single universal jar.

A rune is a permanent slot assignment on a player, not an item.
[MCIdentityProfessions](https://github.com/MCOriax/mcidentity-professions) is optional: with it, a player needs a
profession other than `player` to use runes; without it, every player may.

## Key features

- A registry of rune types plus per-player slot assignments.
- Its own `/rune` command and GUI.
- Owns `identity_runes` and `identity_equipped_runes`, and never touches a
  core-plugin table.
- Selectable storage: SQLite (default), MySQL, PostgreSQL, MongoDB, or the
  MCIdentity central REST server.
- Fully asynchronous persistence.
- One API class for other plugins, `MCIdentityRuneProvider` — see
  [Developer API](wiki/reference/api.md).
- Optional read-only MCAgents AI tools — see [`wiki/reference/agent-tools.md`](wiki/reference/agent-tools.md).

## Quick start

```bash
./gradlew build                            # compile every module and run tests
./gradlew :bukkit:shadowJar      # build the universal shaded jar
```

Drop the resulting jar into `plugins/` alongside MCLibs and MCIdentity 10.0.0 or newer and restart. The
default SQLite backend needs no configuration.

## Ask the AI

`/rune ask <text>` asks the AI one question, and `/rune chat` starts a conversation. The AI gets only the tools of MCIdentityRune that you
may use, so an answer costs few tokens. Operators can change settings this way too. It needs MCAgents and MCAgentsChat. See
[Ask the AI](wiki/reference/commands.md#ask-the-ai) and [the settings](wiki/environments/env.md).

## Documentation

Full documentation lives in [`wiki/INDEX.md`](wiki/INDEX.md).

Start here:

- [Project Overview](wiki/information/overview.md) — what the add-on owns and
  what it leaves to the core plugin.
- [How runes work](wiki/information/runes.md) — the registry, slots, and the
  equip model.
- [Installation](wiki/environments/installation.md) — installing and building.

The project website is <https://mcengine.github.io/mcoriax/mcidentity-rune/>.

## Skills

[`skills/`](skills/) holds one self-contained guide for each job another plugin has with this
one: registering, reading and equipping runes, refusing a change and giving runes an effect.

## License

MCIdentityRune is open core. You may use, change and sell it under the
[MCOriax Open Core License](LICENSE), which is the MIT License with one added condition: if
you build on it, fork it, distribute it or sell it, say where the original comes from and
link to <https://github.com/MCOriax/mcidentity-rune>.
[Read what this means](https://mcengine.github.io/license/).
