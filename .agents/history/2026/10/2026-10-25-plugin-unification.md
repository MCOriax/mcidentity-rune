---
name: 2026-10-25 Plugin Unification
description: Record of the cross-plugin unification, shared Publish/Release workflows from MCEngine/actions, Minecraft 26.3 support, and a tools/ sub-project for MCAgents.
tags:
  - agents/history
  - area/tasks
date: 2026-10-25
---

# 2026-10-25 Plugin Unification

*Opened on project version 0.1.1. The version is unchanged by this work.*
*Closed on version 0.2.0.*

## Goal

Every MCEngine-family plugin releases the same way, builds against the latest Minecraft
release, and exposes its features to MCAgents as AI tools — without each repository
carrying its own copy of the logic.

## Objective

* `.github/workflows/publish.yml` and `release.yml` exist here and only call the shared
  workflows in `MCEngine/actions`.
* The platform modules compile against the Minecraft 26.3 server APIs, and
  `./gradlew build` passes.
* A `tools/` sub-project at the repository root provides MCAgents `AITool`s, following
  `MCPaimon/mcagents/TOOL_CREATOR.md`.

## Detail and constraints

* The `platforms/engine` universal-jar architecture from MCIdentity is already in place
  here (engine bundles spigotmc, papermc and foliamc and picks the scheduler at runtime),
  so no structural change is made to it.
* `project-version` is not bumped and no `wiki/logs/` directory is created, so there is
  no release task in this chain.
  *Note: the owner later approved a release, so Task 6 cuts version 0.2.0.*
* The same branch names are used in every plugin repository; `MCEngine/actions` merges
  first, and the tools task waits for `MCPaimon/mcagents`.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `chore/plugin-unification-plan` | #18 |
| 2 | Shared Publish and Release callers | `ci/release-workflows` | #19 |
| 2a | Release package access follow-up | `fix/release-package-access` | #20 |
| 3 | Minecraft 26.3 support | `build/minecraft-26-3` | #21 |
| 4 | MCAgents tools sub-project | `feat/agent-tools` | #22 |
| 5 | Publish only after a release branch merges | `ci/release-branch-gate` | #23 |
| 6 | Release 0.2.0 | `release/0.2.0` | #24 |

## Entries

### Task 1 — chore/plugin-unification-plan

Record created before any of the work, with the task list above. Nothing else changed.

### Task 2 — ci/release-workflows

Added `.github/workflows/publish.yml` and `release.yml` as thin callers of
`MCEngine/actions` (merged there first). Release attaches `MCIdentityRune-{version}.jar` from
`platforms/engine`.
The next task depends on nothing from this one.

### Task 2 follow-up — fix/release-package-access

The shared workflows now pass the package token to every Gradle step
(MCEngine/actions#2), and their Release build asks for `packages: read`, so the
Release caller grants it. Without it the run failed to start.

### Task 3 — build/minecraft-26-3

The spigot, paper and folia APIs moved to the 26.3 line (spigot `26.3-R0.1-SNAPSHOT`,
paper `26.3.build`, folia `26.3.build.5-alpha`, because Folia has no stable 26.3 build
yet). The engine layout already matched MCIdentity, so nothing structural changed.
`./gradlew build` passes locally.

* `org.jetbrains:annotations` is now declared `compileOnly` in `bukkit`, because spigot-api 26.3 no longer puts it on the compile classpath.

### Task 4 — feat/agent-tools

Added the pure Java `tools` module (`include 'tools'`) with two read-only tools for
in-game players: `get_my_runes` (the slots of the caller's active identity) and
`list_rune_types` (the registered rune catalogue). Both refuse any caller that is not an
online player and take no target argument, so they only ever answer about the caller.

* MCAgents is bound by reflection, not compiled against: `MCAgentsToolAdapter` builds a
  `Proxy` of `io.github.mcpaimon.mcagents.tools.AITool` from the MCAgents classloader and
  reads `accountType()`/`accountUuid()` off the `AIAccount` record. The MCPaimon package
  registry is another organisation, so this build's token cannot resolve it.
* `bukkit/…/bridge/mcagents/MCAgentsToolRegistrar` registers the tools at the end of
  enable; `BukkitRuneToolPort` reads the identity on the player's thread and the runes
  through the async provider. Absent MCAgents is one info line; a binding failure is one
  warning.
* `bukkit` declares `tools` `compileOnly` and the engine shades it with `implementation`,
  so the published `mcidentity-rune-bukkit` POM does not point at the unpublished module.
* `MCAgents` added to `softdepend` in all four `plugin.yml` files. Human page:
  `wiki/reference/agent-tools.md`.
* Left: no live-server test against a real MCAgents install yet; the categories `rune`,
  `player_info` and `server_info` are not checked against an MCAgents `categories.json`,
  which the MCAgents repository does not ship.

### Task 5 — ci/release-branch-gate

Publish now triggers on a merged `release/{version}` pull request into `master` instead
of every push; `workflow_dispatch` on `master` stays as a retry. Release follows Publish
runs on `release/**` and `master`. The logic that checks `{version}` against the merged
`project-version` lives in the shared workflow (MCEngine/actions#3); the callers here
only changed their triggers.

### Task 6 — release/0.2.0

`project-version` moved from 0.1.1 to 0.2.0 with the owner's approval — a minor bump,
because the MCAgents tools and the new minimum core version 4.2.0 are user-facing.
`wiki/logs/0/2/0/CHANGELOG.md` records everything merged since 0.1.1, including Task 5,
and `wiki/logs/INDEX.md` carries its row. 0.1.1 was never tagged, so merging this branch
is what triggers the first Publish and Release.

## Status

**Done.** Every task landed or is open for review; the chain closes on version 0.2.0.
