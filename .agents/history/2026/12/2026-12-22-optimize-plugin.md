---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentityRune from one platform module, taking shared code from MCLibs and MCIdentity 6.0.0, and fixing the rune slot race; closes with release 0.8.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** in progress

## Goal

Less code to maintain with the same behaviour: the build comes from the convention plugin, one platform module is left, and the code that MCIdentity, MCLibs and this add-on each carried comes from the first two.

## Tasks

| # | Title | Branch | Scope |
|---|---|---|---|
| 1 | Build with the convention plugin only | `build/convention-plugin` | Gradle files, one `platforms/engine` module with the only resources |
| 2 | Use MCLibs and the MCIdentity 6.0.0 helpers | `refactor/single-responsibility` | Scheduler, AI tools, storage start-up, database worker, central client, plugin class |
| 3 | Fix the rune slot race | `fix/rune-slot-race` | `/rune set` run twice at once, and its answer when nothing was stored |
| 4 | Release 0.8.0 | `release/0.8.0` | Version, changelog, human docs, closing this record |

## Progress

### Task 1: build/convention-plugin

- `io.github.mcengine.build-logic` 0.3.0 comes from the Gradle Plugin Portal and supplies the dependencies, `plugin.yml` expansion and the shaded jar that each module configured before.
- `platforms/spigotmc`, `platforms/papermc` and `platforms/foliamc` are gone. Only the engine jar was ever shipped, and their `config.yml` copies were identical. The Folia scheduler moved to `platforms/engine`.
- `common` now exposes `api` to its consumers instead of hiding it.
- `exportJar` and `ENGINE_PLUGIN_JAR_PATH` are gone, and with them the known issue about the old jar; the GitHub release ships the jar.
- `./gradlew build` passes, and the engine jar holds the same resources and classes as before apart from the removed entry points.
