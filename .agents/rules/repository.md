---
name: Repository Rules
description: Rules specific to the MCIdentityRune add-on plugin repository.
---

# Repository-specific rules — mcidentity-rune

This repository is the **MCIdentityRune Minecraft plugin**: a Gradle multi-project
build (`api`, `common`, `bukkit`, `platforms:*`) that ships runes across
SpigotMC, PaperMC, and Folia. It is an **add-on** to the core MCIdentity plugin,
not a fork of it. Read
[`../../wiki/information/architecture.md`](../../wiki/information/architecture.md)
for the module and package layout before making changes.

## Build and test commands

| Command | Purpose |
|---|---|
| `./gradlew build` | Compile every module and run the test suite. |
| `./gradlew :common:test` | Run the data-layer tests. |
| `./gradlew :platforms:engine:shadowJar` | Build the universal shaded jar. |

The Gradle wrapper is committed; never invoke a system-installed `gradle`.

## Rules

* **Own your tables, only your tables.** This plugin creates and owns `identity_runes` and `identity_equipped_runes`.
  Never read or write a table belonging to the core plugin, the skill add-on, or
  any sibling. See
  [`../architecture/storage-ownership.md`](../architecture/storage-ownership.md).
* **Key by identity.** A rune is a permanent slot assignment on an identity. Every row is keyed by an identity UUID, never
  a player UUID.
* **Module boundaries.** Keep `api` and `common` pure Java; confine platform
  types to `bukkit` and `platforms:*`. See
  [`../architecture/module-isolation.md`](../architecture/module-isolation.md).
* **Async + Folia.** Never block the game thread; route persistence through the
  async executor and world work through the `PlatformScheduler`. See
  [`../performance/async-first-policy.md`](../performance/async-first-policy.md).
* **Bottom-up changes.** Define contracts in `api` before implementing in
  `common`/`bukkit`. See
  [`../planning/feature-implementation-steps.md`](../planning/feature-implementation-steps.md).
* **Docs and index.** Keep the `wiki/` pages current with any structural or
  user-facing change, and update the index that owns the changed scope in the
  same commit. See `{shared}/creators/index-creator.md`.
* **Versions.** Never edit a version carrier on your own initiative — the rule is
  `{shared}/rules/versioning.md`; the carriers in this repository are the table
  below.
* **Blast radius.** Tag every branch and pull request with the change category it
  falls into. See [`../git/change-tags.md`](../git/change-tags.md).

## Version carriers

Every carrier the shared versioning rule gates in this repository:

| Carrier | Where |
|---|---|
| `project-version` | `gradle.properties` |
| Gradle wrapper and plugin versions | `gradle/`, `build.gradle`, `settings.gradle` |
| `plugin.yml` version fields | `platforms/*/src/main/resources/plugin.yml` (resolved from `project-version` as `${version}`, so the bump happens in `gradle.properties` alone) |
| Log directories | `wiki/logs/{Major}/{Minor}/{Patch}/` |
| Git tags and release drafts | GitHub releases |

Creating a `wiki/logs/{Major}/{Minor}/{Patch}/` directory **is** a version claim and
needs the same approval as editing `gradle.properties`.

## Commit scopes used here

The format is the shared set's; these are the scopes this repository uses:
`feat(rune):`, `feat(database):`, `fix(gui):`, `fix(folia):`, `perf(cache):`,
`docs(wiki):`, `chore(agents):`, `chore(deps):`.
