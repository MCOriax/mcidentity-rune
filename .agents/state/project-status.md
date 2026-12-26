---
name: Project Status
description: Current state of the mcidentity-rune repository, including implemented capabilities, build and test health, and versions, as last verified.
tags:
  - agents/state
updated: 2026-12-26
---

# Project Status

> [!abstract] Snapshot
> `mcidentity-rune` is at version 0.14.0. It adds runes with per-player equip slots to the MCIdentity core plugin on SpigotMC, PaperMC and Folia from one universal jar. It needs the MCLibs and MCIdentity plugins. The build and tests pass; 0.12.0 has not been run on a live server.

## Implemented Capabilities

- `MCIdentityRuneProvider`, the one API file, from the services manager: complete, see [[provider-contract]]
- Rune registry and per-player slots keyed by player UUID: complete, see [[rune-data-model]]
- Storage on SQLite, MySQL, PostgreSQL, MongoDB and the central server: complete, see [[storage-abstraction]]
- `/rune` command with one subcommand class per action and per-subcommand permission nodes, plus the rune menu: complete, see [[repository-map]]
- MCAgents AI tools with their own permission nodes: complete, see [[hard-dependencies]]
- Self-contained skills: six under `skills/`, and the repository skills: complete
- Publish and Release workflows: complete, see [Publish a Release](../skills/publish-release/SKILL.md)
- `/rune version check` and one check after every server start, through `PluginVersions` of MCLibs.
- `/rune ask` and `/rune chat`, and settings in the database of MCLibs: complete, see [[0008-settings-from-mclibs]]

## Build and Test Health

| Check | Command | Last Result | Verified |
|-------|---------|-------------|----------|
| Build and tests | `./gradlew build` | passed, 75 tests | 2026-12-26 |

## Versions and Environment

- Project version 0.14.0: `project-version` in `gradle.properties`.
- Core plugin compiled against, 7.4.1: `mcidentity-core-version` in `gradle.properties`.
- Convention plugin `io.github.mcengine.build-logic` 0.5.1: `build.gradle`. It brings Shadow.
- MCLibs libraries 0.9.0: the module `build.gradle` files.
- Java 25 toolchain ([[java-25-toolchain]]).

## Last Change

- [[2026-12-26-settings-and-ask|Settings in the Database, Ask and Chat]]
