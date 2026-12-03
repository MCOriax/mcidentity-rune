---
name: Agent Entry File
description: Summary of the MCIdentityRune repository for agents, with links to the detailed files under .agents/.
---

# MCIdentityRune

MCIdentityRune is an add-on to the core MCIdentity plugin that gives players
permanent rune slots, on SpigotMC, PaperMC and Folia from one universal jar. It
owns two tables, `identity_runes` and `identity_equipped_runes`, and reads only
the worn profession from the core.

## Modules

| Module | Role |
|---|---|
| `api` | Pure Java contracts: `RuneProvider`, `ProfessionSource`, `IMCIdentityRuneDB`. Published. |
| `common` | Storage backends (SQLite, MySQL, PostgreSQL, MongoDB, central) and `MCIdentityRuneManager`. Published. |
| `bukkit` | Runtime service, commands, rune menu, scheduler registry, MCAgents bridge. Published. |
| `tools` | MCAgents tool definitions. Bundled, not published. |
| `platforms:spigotmc`, `papermc`, `foliamc` | Per-platform entry points. Bundled into engine. |
| `platforms:engine` | The universal entry point and the only distributed jar. |

## Key boundaries

* MCIdentity 5.0.0 or newer is a hard dependency; it is never shaded.
* Equipped runes are keyed by the player's own UUID. No other plugin's table is touched.
* `api` and `common` never import a platform type, and nothing blocks the game thread.
* Never change `project-version` in `gradle.properties` without the owner's approval.

Branching, commits, pull requests and the plan workflow follow the owner's shared
conventions and are not restated in this repository.

## Where to read next

| Need | File |
|---|---|
| Every agent file, by topic | [`.agents/index/root-index.md`](.agents/index/root-index.md) |
| Layout, commands, where each concern lives | [`.agents/wiki/context/repository-map.md`](.agents/wiki/context/repository-map.md) |
| Rules for any change | [`.agents/rules/repository.md`](.agents/rules/repository.md) |
| Tables and keys | [`.agents/knowledge/rune-data-model.md`](.agents/knowledge/rune-data-model.md) |
| What the core provides | [`.agents/dependencies/hard-dependencies.md`](.agents/dependencies/hard-dependencies.md) |
| Threading on Folia | [`.agents/knowledge/folia-threading-model.md`](.agents/knowledge/folia-threading-model.md) |
| Prior work and decisions | [`.agents/index/memory-index.md`](.agents/index/memory-index.md) |
