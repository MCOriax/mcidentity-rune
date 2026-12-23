---
name: Repository Rules
description: The standing rules for any change in the MCIdentityRune add-on, with links to the files that hold each rule in detail.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[repository-map]]"
source-paths:
  - gradle.properties
updated: 2026-12-22
---

# Repository Rules

MCIdentityRune is an add-on to the core MCIdentity plugin, not a fork of it.
Layout and commands live in the [[repository-map|Repository Map]].

## Rules

* **Own your tables, only your tables.** This plugin owns `identity_runes` and
  `identity_equipped_runes`. See [[storage-ownership|Storage Ownership]].
* **Key by the player.** Every equipped-rune row is keyed by the player's own
  UUID (`player_uuid`). See [[rune-data-model|Rune Data Model]].
* **Module boundaries.** `api` and `common` stay pure Java. See
  [[module-isolation|Module Isolation]].
* **Async and Folia.** Never block the game thread. See
  [[async-first-policy|Async-First Policy]] and
  [[folia-threading-model|Folia Threading Model]].
* **Bottom-up changes.** See
  [Feature Implementation Steps](../skills/feature-implementation-steps/SKILL.md).
* **Docs.** A user-facing change updates its `wiki/` page in the same pull
  request. See [[wiki-sync-rules|Wiki Sync Rules]].
* **Blast radius.** Every pull request names its change category. See
  [[change-tags|Change Tags]].

## Verify

A change is verified when `./gradlew build` passes.

## Version carriers

Never change any of these without explicit approval from the owner.

| Carrier | Where |
|---|---|
| `project-version` | `gradle.properties` |
| Minimum core version | `mcidentity-core-version` in `gradle.properties`, `MINIMUM_CORE_VERSION` in `AbstractMCIdentityRunePlugin`, and the `plugin.yml` comments |
| Gradle wrapper and plugin versions | `gradle/`, `build.gradle`, `settings.gradle` |
| `plugin.yml` version | `platforms/engine/src/main/resources/plugin.yml`, resolved from `project-version` as `${version}` |
| Log directories | `wiki/logs/{Major}/{Minor}/{Patch}/` |
| Git tags `v{Major}.{Minor}.{Patch}` | Created by `.github/workflows/publish.yml` |
