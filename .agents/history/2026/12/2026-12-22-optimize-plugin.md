---
name: 2026-12-22 Optimize Plugin
description: Task record for building MCIdentityRune from one platform module, taking shared code from MCLibs and MCIdentity 6.0.0, and fixing the rune slot race; closes with release 0.8.0.
tags:
  - agents/history
  - area/architecture
date: 2026-12-22
---

# Optimize Plugin

**Status:** done, merged through release 0.8.0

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

### Task 2: refactor/single-responsibility

- The scheduler, the `agents` block, the tool contract and registration, messages and error text come from MCLibs. The database worker, the central client, the connection settings and the schema retry come from MCIdentity 6.0.0: [[0005-shared-code-from-mclibs]]. The local copies and their tests are gone.
- `MCIdentityRunePlugin` in `bukkit` is the only plugin class; `platforms/engine` holds resources only. Classes get the scheduler from it instead of a static registry.
- The worn profession is a direct call to the core instead of reflection, so `ProfessionSource` is gone.
- The `ALTER TABLE` that added the `item` column on every start is gone; every released version created the column.
- `ItemStackSerializer.deserialize`, `RuneGuiLayout.asMap` and `MCIdentityRuneProvider.getDatabase` had no caller and are gone.
- Stopping the plugin waits for queued writes. `SQLiteRuneRoundTripTest` proves it and failed on the old worker.
- New tests cover the plugin class beside an older core, and `plugin.yml` and `config.yml` against the code they name.

### Task 3: fix/rune-slot-race

- Two `/rune set` run at once both read the slots before either wrote, so the second replaced a permanent rune. A player now has one change at a time, and storage fills a slot only when it is empty (`equipRune`).
- The same write answers whether it stored the rune. Before, an unregistered code or a failed write was reported as equipped, and a failed read of the slots let the write replace a filled one.
- The tests of the race and of the wrong answer failed before the fix.
- Left open: [[known-issues#^cross-server-duplicate]].

### Task 4: release/0.8.0

- `project-version` is 0.8.0, with `wiki/logs/0/8/0/CHANGELOG.md`. Published library classes are gone, and MCLibs and MCIdentity 6.0.0 are required.
- `./gradlew build` passes. Not run on a live server, and not against MySQL, PostgreSQL or MongoDB.
