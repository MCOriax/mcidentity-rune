---
name: agents-index
description: Index of .agents/ — the sole authority for the MCIdentityRune agent instruction set.
---

# Agents Index

**Scope:** `.agents/`
**Parent:** [root-index](../INDEX.md)

This index is the sole authority that indexes and manages `.agents/`. Nothing
outside `.agents/` may dictate or write files inside this tree. Any file added to
or removed from `.agents/` is reflected here in the same commit.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](rules/repository.md) | Rules specific to this repository (own your tables, key by identity). |
| [`rules/directories.md`](rules/directories.md) | Placement authority for `.agents/` and `wiki/`, including creating a new folder. |
| [`rules/versioning.md`](rules/versioning.md) | Never change the project version without explicit user approval. |

## Git

| File | Purpose |
|---|---|
| [`git/commit-conventions.md`](git/commit-conventions.md) | Conventional commit formatting rules. |
| [`git/branching-strategy.md`](git/branching-strategy.md) | Branch naming, stacking order, schema and cross-platform change tags. |
| [`git/pull-request-template.md`](git/pull-request-template.md) | Human-readable PR titles and the required body sections. |

## Planning

| File | Purpose |
|---|---|
| [`planning/task-workflow.md`](planning/task-workflow.md) | Intake, task decomposition, stacked branches, in-order merging. |
| [`planning/feature-implementation-steps.md`](planning/feature-implementation-steps.md) | Bottom-up implementation planning template. |

## Memory

| File | Purpose |
|---|---|
| [`memory/tasks/shared-instruction-adoption.md`](memory/tasks/shared-instruction-adoption.md) | Task record for the duplicate-instruction audit and the 0.1.1 release. |

Memory is always local and is never an override of anything shared. It records what
happened; it never states a rule.

## Prompts

| File | Purpose |
|---|---|
| [`prompts/branch-and-commit.md`](prompts/branch-and-commit.md) | Standing prompt applying the branch and commit convention to every task. |
| [`prompts/folia-compatibility-check.md`](prompts/folia-compatibility-check.md) | Region-threading violation review template. |

## Creators

| File | Purpose |
|---|---|
| [`creators/instruction-creator.md`](creators/instruction-creator.md) | Creates and maintains instruction files under `.agents/`. |
| [`creators/information-creator.md`](creators/information-creator.md) | Creates and maintains documentation pages under `wiki/`. |
| [`creators/changelog-creator.md`](creators/changelog-creator.md) | Creates and maintains versioned logs under `wiki/logs/`. |
| [`creators/index-creator.md`](creators/index-creator.md) | Owns the template, split threshold, and audit for every `INDEX.md`. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/storage-ownership.md`](architecture/storage-ownership.md) | This plugin owns `identity_runes` and `identity_equipped_runes` and touches nothing else. |
| [`architecture/storage-abstraction.md`](architecture/storage-abstraction.md) | Keep every backend behind one persistence facade. |
| [`architecture/module-isolation.md`](architecture/module-isolation.md) | `api`/`common` must never import a platform type. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/rune-data-model.md`](knowledge/rune-data-model.md) | Rune registry, slot assignments, and identity scoping. |
| [`knowledge/mcidentity-integration.md`](knowledge/mcidentity-integration.md) | Reading the player's active identity from the core plugin. |
| [`knowledge/folia-threading-model.md`](knowledge/folia-threading-model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`skills/add-storage-backend.md`](skills/add-storage-backend.md) | Implement a new storage backend. |
| [`skills/add-rune-field.md`](skills/add-rune-field.md) | Add a field to the rune schema compatibly. |

## API

| File | Purpose |
|---|---|
| [`api/provider-contract.md`](api/provider-contract.md) | Design standards for the published contracts. |

## Database

| File | Purpose |
|---|---|
| [`database/schema-migrations.md`](database/schema-migrations.md) | Idempotent schema creation and compatible evolution. |
| [`database/sql-injection-prevention.md`](database/sql-injection-prevention.md) | Bound parameters and identifier allow-lists. |

## Security

| File | Purpose |
|---|---|
| [`security/secret-management.md`](security/secret-management.md) | Credentials from config and environment only, never logged. |
| [`security/dependency-supply-chain.md`](security/dependency-supply-chain.md) | Dependency sourcing and shaded-jar integrity. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async-first-policy.md`](performance/async-first-policy.md) | Never issue a database call on a game thread. |
| [`performance/ram-caching-rules.md`](performance/ram-caching-rules.md) | Cache by identity, drop on swap and disconnect. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/hard-dependencies.md`](dependencies/hard-dependencies.md) | The MCIdentity hard dependency and its minimum version. |
| [`dependencies/gradle-multi-project-rules.md`](dependencies/gradle-multi-project-rules.md) | `compileOnly` scoping and shading rules. |
| [`dependencies/java-25-toolchain.md`](dependencies/java-25-toolchain.md) | Java 25 features and the Foojay toolchain. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github-packages-publishing.md`](deploy/github-packages-publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`deploy/engine-jar-export.md`](deploy/engine-jar-export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci-pipeline.md`](workflows/ci-pipeline.md) | Build, test, dialect parity, shading, and documentation gates. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki-sync-rules.md`](docs/wiki-sync-rules.md) | Keep `wiki/` in sync with user-facing changes. |
| [`docs/index-maintenance.md`](docs/index-maintenance.md) | Keep every index current with structural changes. |

## Personas

| File | Purpose |
|---|---|
| [`personas/mc-plugin-architect.md`](personas/mc-plugin-architect.md) | Senior cross-platform Minecraft plugin developer persona. |
| [`personas/database-specialist.md`](personas/database-specialist.md) | DBA persona for dialect-agnostic, injection-safe queries. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe-degradation.md`](ethics/safe-degradation.md) | Reads and writes fail soft; schema setup fails loud; never show the wrong identity's data. |

## Compliance

| File | Purpose |
|---|---|
| [`compliance/license-headers.md`](compliance/license-headers.md) | License headers and no source copying between repositories. |

## Tools

| File | Purpose |
|---|---|
| [`tools/schema-parity-validator.json`](tools/schema-parity-validator.json) | Validate every backend implements the same schema and operations. |
| [`tools/identity-scope-linter.json`](tools/identity-scope-linter.json) | Catch persistence keyed by player instead of identity. |
