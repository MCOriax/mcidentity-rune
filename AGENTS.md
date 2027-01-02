---
name: Agent Entry File
description: Entry point for AI agents working in mcidentity-rune. Summarizes the repository and links to detailed docs, skills, current state, and history.
tags:
  - agents/entry
updated: 2027-01-01
---

# Agent Entry File

> [!info] Audience
> This file and everything under `.agents/` are written for AI agents working in this repository. Human-facing documentation lives in `README.md` and `wiki/`.

`mcidentity-rune` builds MCIdentityRune, an add-on to the MCIdentity core plugin that gives players permanent rune slots on SpigotMC, PaperMC and Folia from one universal jar. It owns two tables, `identity_runes` and `identity_equipped_runes`, and reads only whether a player is loaded from the core, and the worn profession from MCIdentityProfessions when installed.

## Tech Stack

- Java 25 toolchain, Gradle multi-project with the committed wrapper (`gradlew`, `settings.gradle`)
- Shared build logic from the `io.github.mcengine.build-logic` 0.5.1 plugin (`build.gradle`), which also builds the shaded jar
- Storage: SQLite (default), MySQL, PostgreSQL, MongoDB and the central server
- Version 0.20.0 in `project-version` of `gradle.properties`, group `io.github.mcoriax`

## Repository Map

| Path | Purpose |
|------|---------|
| `api/` | Pure Java contracts: `IMCIdentityRuneDB`, `Rune`. Published. |
| `common/` | `MCIdentityRuneProvider` (the one API file), storage backends and `MCIdentityRuneManager`. Published. |
| `bukkit/` | The plugin on every server: plugin class, runtime service, commands, rune menu, tool registration. Published. Holds `plugin.yml` and the setting defaults (`DefaultSettings`), and builds the server jar. |
| `tools/` | MCAgents AI tools. Bundled, not published. |
| `.github/workflows/` | `publish.yml` and `release.yml`. |
| `skills/` | Published skills for developers of other plugins, one job per folder. |
| `wiki/` | Human documentation and release logs. |

## Key Boundaries

- `MCIdentityRuneProvider` is the whole API and only delegates; commands, menus and tools go through it. See [Decision 0006](.agents/decisions/0006-one-api-file.md).
- `MCIdentityRunePlugin` holds only what the server calls and hands it to `MCIdentityRuneLifecycle`. Put API in `MCIdentityRuneProvider`, never in the plugin class.
- Touch only `identity_runes` and `identity_equipped_runes`, keyed by the player UUID. See [Storage Ownership](.agents/storage/storage-ownership.md) and [Rune Data Model](.agents/storage/rune-data-model.md).
- `api` and `common` never import a platform type. See [Module Isolation](.agents/architecture/module-isolation.md).
- Nothing blocks a game or region thread. See [Folia Threading Model](.agents/threading/folia-threading-model.md).
- Never change `project-version` without the owner's approval. See [Repository Rules](.agents/architecture/repository-rules.md).
- Every change is written to the log of MCLibs: `RuneLogEntries` says what a call of `IMCIdentityRuneDB` changed. Give a new storage function that changes something a case there, with a test, and never log a secret, chat text, a place or an item.

## External Integrations

- MCIdentity core, hard dependency (10.0.0 or newer, never shaded): loaded players and the storage helpers, see [MCIdentity Integration](.agents/integrations/mcidentity-integration.md).
- MCLibs (`MCEngine/mclibs`), hard dependency: the scheduler, the agent contract and chat messages, never copied or shaded, see [Hard Dependencies](.agents/integrations/hard-dependencies.md).
- MCIdentityProfessions, MCAgents, MCMultiverse and MCRealm, soft dependencies: [Hard Dependencies](.agents/integrations/hard-dependencies.md).

## Documentation

### Architecture and API

- [Repository Map](.agents/architecture/repository-map.md): where each concern lives
- [Repository Rules](.agents/architecture/repository-rules.md): standing rules and version carriers
- [Module Isolation](.agents/architecture/module-isolation.md): pure Java layers
- [Safe Degradation](.agents/architecture/safe-degradation.md): failure handling
- [Provider Contract](.agents/api/provider-contract.md): the API file and the published `api` module

### Storage

- [Storage Abstraction](.agents/storage/storage-abstraction.md): backends and contract rules
- [Storage Ownership](.agents/storage/storage-ownership.md): the two tables this plugin owns
- [Rune Data Model](.agents/storage/rune-data-model.md): tables and keys
- [Schema Migrations](.agents/storage/schema-migrations.md): idempotent schema rules
- [SQL Injection Prevention](.agents/storage/sql-injection-prevention.md): bound values only
- [RAM Caching Rules](.agents/storage/ram-caching-rules.md): current state and rules for a cache

### Integrations and Threading

- [MCIdentity Integration](.agents/integrations/mcidentity-integration.md): the worn-profession lookup
- [Hard Dependencies](.agents/integrations/hard-dependencies.md): declared dependencies
- [Folia Threading Model](.agents/threading/folia-threading-model.md): scheduler abstraction
- [Async-First Policy](.agents/threading/async-first-policy.md): database calls and threads

### Build, CI, Security, Wiki and Review

- [Gradle Multi-Project Rules](.agents/build/gradle-multi-project-rules.md): scoping and shading
- [Java 25 Toolchain](.agents/build/java-25-toolchain.md): language level
- [Server Jar Export](.agents/build/server-jar-export.md): the distributed jar
- [CI Pipeline](.agents/ci/ci-pipeline.md): workflows and local checks
- [Secret Management](.agents/security/secret-management.md): credentials
- [Wiki Sync Rules](.agents/wiki/wiki-sync-rules.md): which wiki page to update
- [Change Tags](.agents/review/change-tags.md): pull request risk categories

## Skills

For changing this repository:

- [Add a Provider Function](.agents/skills/add-provider-function/SKILL.md): add one function to the API
- [Build and Test MCIdentityRune](.agents/skills/build-and-test/SKILL.md): build, test, jar
- [Implement a Feature](.agents/skills/feature-implementation-steps/SKILL.md): layer by layer
- [Add a Rune Field](.agents/skills/add-rune-field/SKILL.md): extend the tables
- [Add a Storage Backend](.agents/skills/add-storage-backend/SKILL.md): new database type
- [Check Folia Compatibility](.agents/skills/folia-compatibility-check/SKILL.md): review a diff
- [Publish a Release](.agents/skills/publish-release/SKILL.md): release branch and publishing
- [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md): keep these docs current

For using the plugin from another one (published, public contract only):

- [mcidentityrune-register-rune](skills/mcidentityrune-register-rune/SKILL.md): register rune types
- [mcidentityrune-read-runes](skills/mcidentityrune-read-runes/SKILL.md): read the equipped runes
- [mcidentityrune-equip-rune](skills/mcidentityrune-equip-rune/SKILL.md): fill an empty slot
- [mcidentityrune-set-slot](skills/mcidentityrune-set-slot/SKILL.md): replace or clear a slot
- [mcidentityrune-guard-rune-change](skills/mcidentityrune-guard-rune-change/SKILL.md): refuse a change made by command
- [mcidentityrune-apply-rune-effects](skills/mcidentityrune-apply-rune-effects/SKILL.md): give runes an effect

## State and History

- [Project Status](.agents/state/project-status.md): current state of the repository
- [Open Work](.agents/state/open-work.md): in-progress and planned work
- [Known Issues](.agents/state/known-issues.md): known bugs and limitations
- [History Index](.agents/history/history-index.md): chronological record of changes
- [Decisions Index](.agents/decisions/decisions-index.md): significant technical decisions

## Working Rules

- Before starting a task, read Project Status and Open Work.
- After changing the repository, update the affected `.agents/` files and add a history entry, as described in [Maintain Agent Docs](.agents/skills/maintain-agent-docs/SKILL.md).
