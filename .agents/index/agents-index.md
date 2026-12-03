---
name: Agents Index
description: Lists every instruction, knowledge, skill and tool file in the MCIdentityRune .agents/ set, except memory.
---

# Agents Index

Scope: `.agents/` except `.agents/memory/` and `.agents/index/`.
Parent: [Root Index](root-index.md).

Every file added to or removed from this scope gets its row here in the same commit.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](../rules/repository.md) | Rules specific to this repository (own your tables, key by identity). |

## Git

| File | Purpose |
|---|---|
| [`git/change-tags.md`](../git/change-tags.md) | The blast-radius categories a change here falls into, and where to call each one out. |

## Planning

| File | Purpose |
|---|---|
| [`planning/feature-implementation-steps.md`](../planning/feature-implementation-steps.md) | Bottom-up implementation planning template. |

## Agent Wiki

| File | Purpose |
|---|---|
| [`wiki/context/repository-map.md`](../wiki/context/repository-map.md) | Where each concern lives in the source tree, which command verifies it, and which `wiki/` page holds the human-facing detail. |

Agent knowledge exists so an agent behaves correctly. Facts a human contributor
would read live once in `wiki/` and are linked from here, never mirrored.

## Prompts

| File | Purpose |
|---|---|
| [`prompts/folia-compatibility-check.md`](../prompts/folia-compatibility-check.md) | Region-threading violation review template. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/storage-ownership.md`](../architecture/storage-ownership.md) | This plugin owns `identity_runes` and `identity_equipped_runes` and touches nothing else. |
| [`architecture/storage-abstraction.md`](../architecture/storage-abstraction.md) | Keep every backend behind one persistence facade. |
| [`architecture/module-isolation.md`](../architecture/module-isolation.md) | `api`/`common` must never import a platform type. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/rune-data-model.md`](../knowledge/rune-data-model.md) | Rune registry, slot assignments, and identity scoping. |
| [`knowledge/mcidentity-integration.md`](../knowledge/mcidentity-integration.md) | Reading the player's active identity from the core plugin. |
| [`knowledge/folia-threading-model.md`](../knowledge/folia-threading-model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`skills/add-storage-backend.md`](../skills/add-storage-backend.md) | Implement a new storage backend. |
| [`skills/add-rune-field.md`](../skills/add-rune-field.md) | Add a field to the rune schema compatibly. |

## API

| File | Purpose |
|---|---|
| [`api/provider-contract.md`](../api/provider-contract.md) | Design standards for the published contracts. |

## Database

| File | Purpose |
|---|---|
| [`database/schema-migrations.md`](../database/schema-migrations.md) | Idempotent schema creation and compatible evolution. |
| [`database/sql-injection-prevention.md`](../database/sql-injection-prevention.md) | Bound parameters and identifier allow-lists. |

## Security

| File | Purpose |
|---|---|
| [`security/secret-management.md`](../security/secret-management.md) | Credentials from config and environment only, never logged. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async-first-policy.md`](../performance/async-first-policy.md) | Never issue a database call on a game thread. |
| [`performance/ram-caching-rules.md`](../performance/ram-caching-rules.md) | Cache by identity, drop on swap and disconnect. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/hard-dependencies.md`](../dependencies/hard-dependencies.md) | The MCIdentity hard dependency and its minimum version. |
| [`dependencies/gradle-multi-project-rules.md`](../dependencies/gradle-multi-project-rules.md) | `compileOnly` scoping and shading rules. |
| [`dependencies/java-25-toolchain.md`](../dependencies/java-25-toolchain.md) | Java 25 features and the Foojay toolchain. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github-packages-publishing.md`](../deploy/github-packages-publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`deploy/engine-jar-export.md`](../deploy/engine-jar-export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci-pipeline.md`](../workflows/ci-pipeline.md) | Build, test, dialect parity, shading, and documentation gates. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki-sync-rules.md`](../docs/wiki-sync-rules.md) | Keep `wiki/` in sync with user-facing changes. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe-degradation.md`](../ethics/safe-degradation.md) | Reads and writes fail soft; schema setup fails loud; never show the wrong identity's data. |

## Tools

| File | Purpose |
|---|---|
| [`tools/schema-parity-validator.json`](../tools/schema-parity-validator.json) | Validate every backend implements the same schema and operations. |
| [`tools/identity-scope-linter.json`](../tools/identity-scope-linter.json) | Catch persistence keyed by player instead of identity. |
