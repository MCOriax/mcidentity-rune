---
name: repository-index
description: Entry-point index of the MCIdentityRune repository's source modules, documentation, and tooling.
---

# Repository Index

This file is the entry point for understanding the project structure. Agents
MUST read it first, and keep it updated whenever the structure or indexed
content of this repository changes. It reflects only the files and directories
that exist in this repository.

Agent rules are not kept in the root of this repository. They live in the
portable `.agents` instruction set used alongside it, indexed by
[`.agents/INDEX.md`](.agents/INDEX.md).

This repository is **MCIdentityRune**, a standalone add-on to the core MCIdentity
plugin. A rune is a permanent slot assignment on an identity. It owns its own database and its own tables, and every row is
keyed by an identity UUID.

## Root Files

| Directory / File | Purpose |
|---|---|
| [`./`](./) | Repository root directory. |
| [`INDEX.md`](INDEX.md) | This project structure index. |
| [`README.md`](README.md) | Human facing project overview. |
| [`AGENTS.md`](AGENTS.md) | Universal entry point and reading order for agents. |
| [`.agents/`](.agents/) | Portable agent instruction set for this repository. |
| [`build.gradle`](build.gradle) | Root Gradle build: toolchain, group, version, and publishing. |
| [`settings.gradle`](settings.gradle) | Multi project module inclusion. |
| [`gradle.properties`](gradle.properties) | Project identity and the Semantic Version. |
| [`gradlew`](gradlew), [`gradlew.bat`](gradlew.bat), [`gradle/`](gradle/) | Gradle wrapper. |
| [`.gitattributes`](.gitattributes), [`.gitignore`](.gitignore) | Git configuration. |

## Source Modules

The build is a Gradle multi project defined in `settings.gradle`
(`rootProject.name = mcidentity-rune`). Pure Java modules (`api`, `common`) never import
a platform type; platform code lives in `bukkit` and the four `platforms:*`
entry points. All packages sit under `io.github.mcoriax.mcidentityrune`.

### `api` — [`api/`](api/)

Pure Java contracts: interfaces and models only, no implementation.

| Package | Purpose |
|---|---|
| `api` | Root contracts consumed by integrating plugins. |
| `api/model` | Domain model types describing runes. |

### `common` — [`common/`](common/)

Cross platform logic and the selectable storage backends.

| Package | Purpose |
|---|---|
| `common` | The provider facade, the in-memory manager, and the backend factory. |
| `common/db` | The shared SQL base and the SQLite, MySQL, PostgreSQL, and MongoDB backends. |
| `common/central` | The client for the MCIdentity central REST server. |

### `bukkit` — [`bukkit/`](bukkit/)

Shared Bukkit platform core reused by every platform entry point.

| Package | Purpose |
|---|---|
| `bukkit` | `AbstractMCIdentityRunePlugin`, the shared enable/disable lifecycle, config loading, and hard dependency verification, and `MCIdentityRuneService`, which owns the rules a slot change must pass. |
| `bukkit/commands` | The `/rune` command executor. |
| `bukkit/gui` | `RuneGuiLayout` (the slot map) and `OpenRuneGui`, which renders the menu. |
| `bukkit/listeners` | `RuneGuiListener`, which cancels every menu click so the display-only menu cannot be looted. |
| `bukkit/event` | `MCIdentityRuneSetEvent`, fired once a slot change has passed every rule. |
| `bukkit/identity` | `MCIdentityBridge`, binding to the core plugin's session cache. |
| `bukkit/permission` | `Permissions`, every node declared once. |
| `bukkit/tabcompleter` | Tab completion for `/rune`. |
| `bukkit/util` | `Messages` and `ItemStackSerializer`. |
| `bukkit/scheduler` | The `PlatformScheduler` abstraction, `Schedulers` registry, and the Bukkit implementation. |

Tests live under `bukkit/src/test/java` and cover the menu slot layout and the
rules refusing a filled slot and a rune the identity already holds.

### Platform entry points — [`platforms/`](platforms/)

Each module supplies a concrete plugin entry extending the bukkit core, plus its
`plugin.yml` and `config.yml`.

| Module | Path | Purpose |
|---|---|---|
| `platforms:spigotmc` | [`platforms/spigotmc/`](platforms/spigotmc/) | SpigotMC entry point (`spigotmc` package) and resources. |
| `platforms:papermc` | [`platforms/papermc/`](platforms/papermc/) | PaperMC entry point (`papermc` package) and resources. |
| `platforms:foliamc` | [`platforms/foliamc/`](platforms/foliamc/) | Folia entry point (`foliamc` package), its regionized scheduler under `foliamc/scheduler`, and resources. |
| `platforms:engine` | [`platforms/engine/`](platforms/engine/) | Universal entry point (`engine` package). `MCIdentityRuneEnginePlugin` detects the running server at enable time and installs the matching scheduler, so a single shaded jar supports SpigotMC, PaperMC, and Folia. Bundles the other three platform modules and carries only its own `plugin.yml`. |

## Owned Tables

This plugin creates and owns these tables and no others.

| Table | Contents |
|---|---|
| `identity_runes` | The registry of rune types: a unique system code and a display name. |
| `identity_equipped_runes` | Which rune an identity holds in which slot. |

## Documentation

| Directory / File | Purpose |
|---|---|
| [`wiki/`](wiki/) | Human facing documentation root directory. |
| [`wiki/requirements.md`](wiki/requirements.md) | What the plugin must do, and what is out of scope. |
| [`wiki/system.md`](wiki/system.md) | Module layout and architecture. |
| [`wiki/runes.md`](wiki/runes.md) | How runes are registered, equipped, and cleared. |
| [`wiki/database.md`](wiki/database.md) | Storage backends and the schema. |
| [`wiki/commands.md`](wiki/commands.md) | Command usage and permissions. |
| [`wiki/api.md`](wiki/api.md) | Published artifacts and the developer API contract. |
| [`wiki/installation.md`](wiki/installation.md) | Server requirements, installing, and building from source. |
| [`wiki/environment.md`](wiki/environment.md) | Configuration file and build environment variables. |
| [`wiki/testing.md`](wiki/testing.md) | Running the unit test suite and what each module covers. |
