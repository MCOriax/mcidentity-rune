---
name: memory-task-plugin-unification
description: Record of the cross-plugin unification — shared Publish/Release workflows from MCEngine/actions, Minecraft 26.3 support, and a tools/ sub-project for MCAgents.
---

# Task — Plugin Unification

*Opened on project version 0.1.1. The version is unchanged by this work.*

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
* The same branch names are used in every plugin repository; `MCEngine/actions` merges
  first, and the tools task waits for `MCPaimon/mcagents`.

## Tasks

| # | Title | Branch | PR |
|---|---|---|---|
| 1 | Task record | `chore/plugin-unification-plan` | |
| 2 | Shared Publish and Release callers | `ci/release-workflows` | |
| 3 | Minecraft 26.3 support | `build/minecraft-26-3` | |
| 4 | MCAgents tools sub-project | `feat/agent-tools` | |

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
