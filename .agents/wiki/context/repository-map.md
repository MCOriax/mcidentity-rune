---
name: Repository Map
description: Orientation for an agent starting work here, where each concern lives in the source tree, which command verifies it, and which page holds the human-facing detail.
---

# Repository Map

The trigger row "need project facts, commands, or orientation" resolves here. This
page is a **lookup table for navigation**, not a description of the plugin: the facts
about what the plugin *does* live once in `wiki/`, and this page links to them rather
than repeating them.

Start here to find the file you need, then open that file.

## Commands

| Command | Use it when |
|---|---|
| `./gradlew build` | The default verification. Compiles every module and runs the whole test suite. Nothing is "done" until this passes. |
| `./gradlew :common:test` | Iterating on the data layer alone — faster than a full build. |
| `./gradlew :platforms:engine:shadowJar` | The change touches the schedulers or any `platforms:*` module, so the shaded universal jar has to be rebuilt to be validated. |

The Gradle wrapper is committed. Never invoke a system-installed `gradle`; the
toolchain is Java 25, resolved by the foojay plugin declared in `settings.gradle`.

## Where each concern lives

Root package for every module: `io.github.mcoriax.mcidentityrune`.

| Concern | Module and path | Detail for humans |
|---|---|---|
| Published contracts — `RuneProvider`, `ProfessionSource`, `IMCIdentityRuneDB`, `Rune`, `ActiveProfession` | `api/src/main/java/…/api/` | [`wiki/reference/api.md`](../../../wiki/reference/api.md) |
| Backend factory, keyed on `database.type` | `common/…/common/MCIdentityRuneManager.java` | [`wiki/reference/database.md`](../../../wiki/reference/database.md) |
| Storage backends — SQLite, MySQL, PostgreSQL, MongoDB, and the central REST server | `common/…/common/db/`, `common/…/common/central/` | [`wiki/reference/database.md`](../../../wiki/reference/database.md) |
| Shared SQL implementation every relational backend extends | `common/…/common/db/AbstractSqlRuneDB.java` | — |
| The worker pool and read/write failure semantics every backend shares; the stored rune shape every backend returns | `common/…/common/db/AsyncDbWorker.java`, `common/…/common/db/StoredRune.java` | — |
| Reading `database.*` connection settings, and creating the schema on enable with its retry ticker | `bukkit/…/bukkit/config/DatabaseOptions.java`, `bukkit/…/bukkit/storage/RuneStorageInitializer.java` | [`wiki/reference/database.md`](../../../wiki/reference/database.md) |
| The runtime facade (`MCIdentityRuneService`) and the two equip rules it applies (`RuneSlotRules`) | `bukkit/…/bukkit/` | [`wiki/information/runes.md`](../../../wiki/information/runes.md) |
| Commands and tab completion — `MCIdentityRuneCommand` dispatches and checks the node; one `RuneSubcommand` class per subcommand | `bukkit/…/bukkit/commands/`, `bukkit/…/bukkit/tabcompleter/` | [`wiki/reference/commands.md`](../../../wiki/reference/commands.md) |
| Permission nodes | `bukkit/…/bukkit/permission/Permissions.java` | [`wiki/reference/commands.md`](../../../wiki/reference/commands.md) |
| Rune menu — layout, opening, click handling | `bukkit/…/bukkit/gui/`, `bukkit/…/bukkit/listeners/` | [`wiki/information/runes.md`](../../../wiki/information/runes.md) |
| Reading the player's worn profession from the core plugin | `bukkit/…/bukkit/identity/MCIdentityProfessionSource.java` | [`wiki/information/overview.md`](../../../wiki/information/overview.md) |
| MCAgents AI tools — the tools, the `PluginTool` contract, and the reflective `AITool` adapter | `tools/…/tools/` | [`wiki/reference/agent-tools.md`](../../../wiki/reference/agent-tools.md) |
| Registering the tools with MCAgents, and the live port they read | `bukkit/…/bukkit/bridge/mcagents/` | [`wiki/reference/agent-tools.md`](../../../wiki/reference/agent-tools.md) |
| Scheduler registry and Folia scheduler (the interface and Bukkit scheduler come from the core) | `bukkit/…/bukkit/scheduler/`, `platforms/foliamc/…/scheduler/` | [`wiki/information/architecture.md`](../../../wiki/information/architecture.md) |
| Per-platform plugin entry points, `plugin.yml`, `config.yml` | `platforms/{spigotmc,papermc,foliamc,engine}/src/main/resources/` | [`wiki/environments/env.md`](../../../wiki/environments/env.md) |

`api` and `common` are pure Java and must never import a platform type — that
boundary is a rule, not a habit. See
[`../../architecture/module-isolation.md`](../../architecture/module-isolation.md).

## Facts that change how you work

* **Two tables, and only two.** This plugin owns `identity_runes` and
  `identity_equipped_runes`. Any other table belongs to the core plugin or a sibling
  add-on and is never read or written from here.
* **Keyed by the player.** A rune is a permanent slot assignment on a player, so
  every row is keyed by the player's own UUID (MCIdentity 5.0.0 profession wearing).
* **MCIdentity is a hard dependency**, 5.0.0 or newer: the first release with
  profession wearing, which also exports the scheduler types this add-on shares. Declared in each `plugin.yml`.
* **The plugin is off by default.** `enable: false` in `config.yml` means it
  registers nothing and creates no data files until an operator turns it on, so
  "nothing happened" is a valid, expected first run.
* **Five backends, one contract.** A change to the persistence contract is a change to
  all five. The dialect-parity gate in
  [`../../workflows/ci-pipeline.md`](../../workflows/ci-pipeline.md) exists to catch
  the one you forgot.
* **The version lives in one place.** `project-version` in `gradle.properties`; every
  `plugin.yml` resolves it as `${version}`. Changing it needs explicit approval —
  `{shared}/rules/versioning.md`.

## Where to write what

| You are writing | It goes |
|---|---|
| A rule specific to this repository | `.agents/{folder}/{file}.md` — but propose it first, never write it yourself |
| A universal convention | The shared set, as a proposal. Never a file in this repository. |
| Documentation a human contributor reads | `wiki/{folder}/{file}.md` |
| Orientation only an agent needs | `.agents/wiki/{type}/{file}.md`, beside this page |
| What happened, or what was decided | `.agents/memory/{type}/{file}.md` |

Placement authority is `{shared}/rules/directories.md`; the routing tables are
[`.agents/index/root-index.md`](../../index/root-index.md) and [`wiki/INDEX.md`](../../../wiki/INDEX.md).
