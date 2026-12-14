---
name: Repository Map
description: Orientation for an agent starting work here, where each concern lives in the source tree, which command verifies it, and which page holds the human-facing detail.
tags:
  - agents/domain
  - area/architecture
related:
  - "[Build and Test MCIdentityRune](../skills/build-and-test/SKILL.md)"
source-paths:
  - settings.gradle
  - platforms/
updated: 2026-12-05
---

# Repository Map

Where each class lives. What the plugin does for players lives once in `wiki/`, and this page names the page.

## Modules

`settings.gradle` includes `api`, `common`, `bukkit`, `tools`,
`platforms:spigotmc`, `platforms:papermc`, `platforms:foliamc` and
`platforms:engine`. The root `build.gradle` applies the
`io.github.mcengine.build-logic` convention plugin. `.github/workflows/` holds
`publish.yml` and `release.yml` (see [[ci-pipeline|CI Pipeline]]).

Build and test commands are in [Build and Test MCIdentityRune](../skills/build-and-test/SKILL.md). The Gradle wrapper is committed; the toolchain is Java 25 ([[java-25-toolchain]]).

Tests live in every module: `api` (1 class), `common` (3), `bukkit` (5), `tools` (2), and one each in `platforms/spigotmc`, `papermc`, `foliamc` and `engine`.

## Where each concern lives

Root package for every module: `io.github.mcoriax.mcidentityrune`.

| Concern | Module and path | Detail for humans |
|---|---|---|
| Published contracts — `RuneProvider`, `ProfessionSource`, `IMCIdentityRuneDB`, `Rune`, `ActiveProfession` | `api/src/main/java/…/api/` | `wiki/reference/api.md` |
| Backend factory, keyed on `database.type` | `common/…/common/MCIdentityRuneManager.java` | `wiki/reference/database.md` |
| Storage backends — SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server | `common/…/common/db/`, `common/…/common/central/` | `wiki/reference/database.md` |
| Shared SQL implementation every relational backend extends | `common/…/common/db/AbstractSqlRuneDB.java` | — |
| The worker pool and read/write failure semantics every backend shares; the stored rune shape every backend returns | `common/…/common/db/AsyncDbWorker.java`, `common/…/common/db/StoredRune.java` | — |
| Reading `database.*` connection settings, and creating the schema on enable with its retry ticker | `bukkit/…/bukkit/config/DatabaseOptions.java`, `bukkit/…/bukkit/storage/RuneStorageInitializer.java` | `wiki/reference/database.md` |
| The runtime facade (`MCIdentityRuneService`) and the two equip rules it applies (`RuneSlotRules`) | `bukkit/…/bukkit/` | `wiki/information/runes.md` |
| Commands and tab completion — `MCIdentityRuneCommand` dispatches and checks the node; one `RuneSubcommand` class per subcommand | `bukkit/…/bukkit/commands/`, `bukkit/…/bukkit/tabcompleter/` | `wiki/reference/commands.md` |
| Permission nodes | `bukkit/…/bukkit/permission/Permissions.java` | `wiki/reference/commands.md` |
| Rune menu — layout, opening, click handling | `bukkit/…/bukkit/gui/`, `bukkit/…/bukkit/listeners/` | `wiki/information/runes.md` |
| Reading the player's worn profession from the core plugin | `bukkit/…/bukkit/identity/MCIdentityProfessionSource.java` | `wiki/information/overview.md` |
| MCAgents AI tools — the tools, the `PluginTool` contract, and the reflective `AITool` adapter | `tools/…/tools/` | `wiki/reference/agent-tools.md` |
| Registering the tools with MCAgents, and the live port they read | `bukkit/…/bukkit/bridge/mcagents/` | `wiki/reference/agent-tools.md` |
| Scheduler registry and Folia scheduler (the interface and Bukkit scheduler come from the core) | `bukkit/…/bukkit/scheduler/`, `platforms/foliamc/…/scheduler/` | `wiki/information/architecture.md` |
| Per-platform plugin entry points, `plugin.yml`, `config.yml` | `platforms/{spigotmc,papermc,foliamc,engine}/src/main/resources/` | `wiki/environments/env.md` |

`api` and `common` are pure Java and must never import a platform type. See
[[module-isolation]].

## Facts that change how you work

* **Two tables, and only two.** See [[storage-ownership|Storage Ownership]].
* **MCIdentity is a hard dependency.** See [[hard-dependencies|Hard Dependencies]].
* **The plugin is off by default.** `enable: false` in `config.yml` means it
  registers nothing and creates no data files until an operator turns it on, so
  "nothing happened" is a valid, expected first run.
* **Five backends, one contract.** A change to the persistence contract is a change to
  all five. The dialect-parity gate in
  [[ci-pipeline]] exists to catch
  the one you forgot.
* **The version lives in `project-version`** in `gradle.properties`. The full list
  of carriers is in [[repository-rules#Version carriers|Repository Rules]].
