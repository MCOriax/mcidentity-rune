---
name: Repository Rules
description: The standing rules for any change in the MCIdentityRune add-on, with links to the files that hold each rule in detail.
---

# Repository Rules

MCIdentityRune is an add-on to the core MCIdentity plugin, not a fork of it.
Layout and commands live in the [Repository Map](../wiki/context/repository-map.md).

## Rules

* **Own your tables, only your tables.** This plugin owns `identity_runes` and
  `identity_equipped_runes`. See [Storage Ownership](../architecture/storage-ownership.md).
* **Key by the player.** Every equipped-rune row is keyed by the player's own
  UUID (`player_uuid`). See [Rune Data Model](../knowledge/rune-data-model.md).
* **Module boundaries.** `api` and `common` stay pure Java. See
  [Module Isolation](../architecture/module-isolation.md).
* **Async and Folia.** Never block the game thread. See
  [Async-First Policy](../performance/async-first-policy.md) and
  [Folia Threading Model](../knowledge/folia-threading-model.md).
* **Bottom-up changes.** See
  [Feature Implementation Steps](../planning/feature-implementation-steps.md).
* **Docs.** A user-facing change updates its `wiki/` page in the same pull
  request. See [Wiki Sync Rules](../docs/wiki-sync-rules.md).
* **Blast radius.** Every pull request names its change category. See
  [Change Tags](../git/change-tags.md).

## Verify

A change is verified when `./gradlew build` passes.

## Version carriers

Never change any of these without explicit approval from the owner.

| Carrier | Where |
|---|---|
| `project-version` | `gradle.properties` |
| Minimum core version | `mcidentity-core-version` in `gradle.properties`, `MINIMUM_CORE_VERSION` in `AbstractMCIdentityRunePlugin`, and the `plugin.yml` comments |
| Gradle wrapper and plugin versions | `gradle/`, `build.gradle`, `settings.gradle` |
| `plugin.yml` version | `platforms/*/src/main/resources/plugin.yml`, resolved from `project-version` as `${version}` |
| Log directories | `wiki/logs/{Major}/{Minor}/{Patch}/` |
| Git tags `v{Major}.{Minor}.{Patch}` | Created by `.github/workflows/publish.yml` |
