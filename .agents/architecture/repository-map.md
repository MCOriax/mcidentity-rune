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
  - bukkit/
  - platforms/
updated: 2026-12-24
---

# Repository Map

Where each class lives. What the plugin does for players lives once in `wiki/`, and this page names the page.

## Modules

`settings.gradle` includes `api`, `common`, `tools`, `bukkit` and
`platforms:engine`. The root `build.gradle` applies the
`io.github.mcengine.build-logic` convention plugin. `.github/workflows/` holds
`publish.yml` and `release.yml` (see [[ci-pipeline|CI Pipeline]]).

Build and test commands are in [Build and Test MCIdentityRune](../skills/build-and-test/SKILL.md). The Gradle wrapper is committed; the toolchain is Java 25 ([[java-25-toolchain]]).

Tests: `api` (1 class), `common` (4), `bukkit` (5) and `tools` (2).

## Where each concern lives

Root package for every module: `io.github.mcoriax.mcidentityrune`.

| Concern | Module and path | Detail for humans |
|---|---|---|
| Published contracts — `IMCIdentityRuneDB`, `Rune`, `ActiveProfession` | `api/src/main/java/…/api/` | `wiki/reference/api.md` |
| The API (`MCIdentityRuneProvider`) | `common/…/common/MCIdentityRuneProvider.java` | `wiki/reference/api.md` |
| Backend factory, keyed on `database.type` | `common/…/common/MCIdentityRuneManager.java` | `wiki/reference/database.md` |
| Storage backends — SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server | `common/…/common/db/`, `common/…/common/central/` | `wiki/reference/database.md` |
| Shared SQL implementation every relational backend extends | `common/…/common/db/AbstractSqlRuneDB.java` | — |
| The stored rune shape every backend returns | `common/…/common/db/StoredRune.java` | — |
| Plugin class: start and stop order, storage start-up, the core version check | `bukkit/…/bukkit/MCIdentityRunePlugin.java` | `wiki/information/architecture.md` |
| The runtime facade (`MCIdentityRuneService`) and the two equip rules it applies (`RuneSlotRules`) | `bukkit/…/bukkit/` | `wiki/information/runes.md` |
| Commands and tab completion — `MCIdentityRuneCommand` dispatches and checks the node; one `RuneSubcommand` class per subcommand | `bukkit/…/bukkit/commands/`, `bukkit/…/bukkit/tabcompleter/` | `wiki/reference/commands.md` |
| Permission nodes | `bukkit/…/bukkit/permission/Permissions.java` | `wiki/reference/commands.md` |
| Rune menu — layout, opening, click handling | `bukkit/…/bukkit/gui/`, `bukkit/…/bukkit/listeners/` | `wiki/information/runes.md` |
| MCAgents AI tools and the port they read through | `tools/…/tools/` | `wiki/reference/agent-tools.md` |
| The live side of that port | `bukkit/…/bukkit/bridge/mcagents/` | `wiki/reference/agent-tools.md` |
| `plugin.yml`, `config.yml` | `platforms/engine/src/main/resources/` | `wiki/environments/env.md` |

`api` and `common` are pure Java and must never import a platform type. See
[[module-isolation]].

## Facts that change how you work

* **Two tables, and only two.** See [[storage-ownership|Storage Ownership]].
* **Scheduling, the agent contract, the database worker, the central client and the storage start-up are not here.** They come from MCLibs and MCIdentity. See [[hard-dependencies|Hard Dependencies]].
* **The plugin is off by default.** `enable: false` in `config.yml` means it
  registers nothing and creates no data files until an operator turns it on, so
  "nothing happened" is a valid, expected first run.
* **Five backends, one contract.** A change to the persistence contract is a change to
  all five. The dialect-parity gate in
  [[ci-pipeline]] exists to catch
  the one you forgot.
* **The version lives in `project-version`** in `gradle.properties`. The full list
  of carriers is in [[repository-rules#Version carriers|Repository Rules]].
