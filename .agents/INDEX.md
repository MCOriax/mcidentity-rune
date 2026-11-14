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

**This index lists local content only.** The shared conventions — branching,
commits, pull requests, task workflow, directory placement, versioning, and the
creators — are served by the `lxagents-agents-base` MCP connector and are read as
`agents://{folder}/{file}.md`. They are never copied here; see the resolution steps
in [`../AGENTS.md`](../AGENTS.md).

## Overrides

| Local file | Shadows | Reason |
|---|---|---|

None. Every file below is local-only content whose `name` collides with nothing in
the shared set. A file added here that shadows a shared `name` is an override and
gets a row in this table with its reason, or it does not belong in this repository.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](rules/repository.md) | Rules specific to this repository (own your tables, key by identity). |

## Git

| File | Purpose |
|---|---|
| [`git/change-tags.md`](git/change-tags.md) | The blast-radius categories a change here falls into, and where to call each one out. |

## Planning

| File | Purpose |
|---|---|
| [`planning/feature-implementation-steps.md`](planning/feature-implementation-steps.md) | Bottom-up implementation planning template. |

## Agent Wiki

| File | Purpose |
|---|---|
| [`wiki/context/repository-map.md`](wiki/context/repository-map.md) | Where each concern lives in the source tree, which command verifies it, and which `wiki/` page holds the human-facing detail. |

Agent knowledge exists so an agent behaves correctly. Facts a human contributor
would read live once in `wiki/` and are linked from here, never mirrored.

## Memory

| File | Purpose |
|---|---|
| [`memory/tasks/shared-instruction-adoption.md`](memory/tasks/shared-instruction-adoption.md) | Task record for the duplicate-instruction audit and the 0.1.1 release. |
| [`memory/tasks/plugin-unification.md`](memory/tasks/plugin-unification.md) | Record of the shared release workflows, Minecraft 26.3 support, the MCAgents tools sub-project, the release-branch gate, and the 0.2.0 release — closed. |
| [`memory/tasks/agents-config.md`](memory/tasks/agents-config.md) | Record of the `agents` block (model and token, `global` by default) resolved against MCAgents' own settings; closed by release 0.3.0. |
| [`memory/tasks/plugin-refactor.md`](memory/tasks/plugin-refactor.md) | Record of the `/rune` permission audit, the single-responsibility split, and the 0.5.0 release. |
| [`memory/decisions/shared-scheduler.md`](memory/decisions/shared-scheduler.md) | Why the add-on shares the core's scheduler types but keeps its own `Schedulers` registry. |
| [`memory/tasks/gradle-plugin-adoption.md`](memory/tasks/gradle-plugin-adoption.md) | Record of moving the root build onto the shared `io.github.mcengine.build-logic` convention plugin; closes with release 0.5.1. |
| [`memory/tasks/tool-permissions.md`](memory/tasks/tool-permissions.md) | Record of giving every AI tool a permission node for MCAgents to filter by; closes with release 0.6.0. |
| [`memory/tasks/profession-wearing.md`](memory/tasks/profession-wearing.md) | Record of keying equipped runes by the player UUID for MCIdentity 5.0.0 profession wearing; closes with release 0.7.0. |
| [`memory/tasks/softdepend-universe.md`](memory/tasks/softdepend-universe.md) | Record of listing MCMultiverse and MCRealm under `softdepend` in every `plugin.yml`; closes with release 0.7.1. |

Memory is always local and is never an override of anything shared. It records what
happened; it never states a rule.

## Prompts

| File | Purpose |
|---|---|
| [`prompts/folia-compatibility-check.md`](prompts/folia-compatibility-check.md) | Region-threading violation review template. |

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
