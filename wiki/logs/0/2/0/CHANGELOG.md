# Changelog — 0.2.0

**Released:** 2026-10-25

Builds the add-on against Minecraft 26.3 and the core plugin's shared scheduler
and central HTTP client, adds two read-only MCAgents tools, and moves releases
onto the shared `MCEngine/actions` workflows, which now publish only when a
`release/{version}` pull request merges.

## Added

- `.github/workflows/publish.yml` and `release.yml`, thin callers of the shared
  `MCEngine/actions` workflows. Release attaches `MCIdentityRune-{version}.jar`
  from `platforms/engine`.
- The pure Java `tools` module with two read-only MCAgents tools for in-game
  players: `get_my_runes` (the slots of the caller's active identity) and
  `list_rune_types` (the registered rune catalogue). MCAgents is bound by
  reflection through `MCAgentsToolAdapter`, and
  `bukkit/.../bridge/mcagents/MCAgentsToolRegistrar.java` registers the tools at
  the end of enable. Every `plugin.yml` soft-depends on `MCAgents`. Documented in
  `wiki/reference/agent-tools.md`.
- `.agents/memory/decisions/shared-scheduler.md`, recording why the add-on shares
  the core's scheduler types but keeps its own `Schedulers` registry.
- `.agents/memory/tasks/plugin-unification.md`, the record of this release's work.

## Changed

- Publish now runs only after a `release/{version}` pull request merges into
  `master`, instead of on every push; `workflow_dispatch` on `master` stays as a
  retry. Release follows Publish runs on `release/**` and `master`. A reader
  cuts every release from a `release/{version}` branch from now on.
- The platform modules compile against the Minecraft 26.3 server APIs (spigot
  `26.3-R0.1-SNAPSHOT`, paper `26.3.build`, folia `26.3.build.5-alpha`);
  `org.jetbrains:annotations` is declared `compileOnly` in `bukkit`.
- The add-on compiles against the core's `mcidentity-bukkit` module and uses its
  shared `PlatformScheduler`, `PlatformTask` and `BukkitPlatformScheduler`; the
  minimum supported MCIdentity version is now 4.2.0.
- `common/.../central/MCIdentityRuneCentralServer.java` reuses the core plugin's
  `CentralHttpClient` instead of its own HTTP code.

## Removed

- The add-on's own copies of `PlatformScheduler`, `PlatformTask` and
  `BukkitPlatformScheduler`, replaced by the core's shared types.

## Fixed

- The Release caller grants `packages: read` and the shared workflows pass the
  package token to every Gradle step (MCEngine/actions#2), so a Release run no
  longer fails to start.
