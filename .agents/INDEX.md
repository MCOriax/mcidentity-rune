---
name: agents-index
description: Sole authority indexing and managing the .agents/ instruction set for the MCIdentityRune repository.
---

# Agents Index

This file is the primary directory structure and index for all agent
instructions used alongside the MCIdentityRune repository. It is the sole authority
for the `.agents/` instruction set.

Agents MUST read the root `AGENTS.md`, then the root `INDEX.md`, then this file
before acting. The root `INDEX.md` must NEVER be used to dictate or write files
inside `.agents/`; management of `.agents/` is delegated exclusively here.

These instructions describe **MCIdentityRune only** — the rune add-on, which owns
its own tables and keys every row by identity. They are not the core plugin's
instructions, not the skill add-on's, and must never be merged with either.

## Rules

| File | Purpose |
|---|---|
| [`rules/repository.md`](rules/repository.md) | Rules specific to this repository (own your tables, key by identity). |
| [`rules/directories.md`](rules/directories.md) | Agent directory architecture and strict isolation rules for the `.agents/` tree. |

## Architecture

| File | Purpose |
|---|---|
| [`architecture/storage_ownership.md`](architecture/storage_ownership.md) | This plugin owns `identity_runes` and `identity_equipped_runes` and touches nothing else. |
| [`architecture/storage_abstraction.md`](architecture/storage_abstraction.md) | Keep every backend behind one persistence facade. |
| [`architecture/module_isolation.md`](architecture/module_isolation.md) | `api`/`common` must never import a platform type. |

## Knowledge

| File | Purpose |
|---|---|
| [`knowledge/rune_data_model.md`](knowledge/rune_data_model.md) | Rune registry, slot assignments, and identity scoping. |
| [`knowledge/mcidentity_integration.md`](knowledge/mcidentity_integration.md) | Reading the player's active identity from the core plugin. |
| [`knowledge/folia_threading_model.md`](knowledge/folia_threading_model.md) | Folia regions and the `PlatformScheduler` abstraction. |

## Skills

| File | Purpose |
|---|---|
| [`skills/add_storage_backend.md`](skills/add_storage_backend.md) | Implement a new storage backend. |
| [`skills/add_rune_field.md`](skills/add_rune_field.md) | Add a field to the rune schema compatibly. |

## Tools

| File | Purpose |
|---|---|
| [`tools/schema_parity_validator.json`](tools/schema_parity_validator.json) | Validate every backend implements the same schema and operations. |
| [`tools/identity_scope_linter.json`](tools/identity_scope_linter.json) | Catch persistence keyed by player instead of identity. |

## Personas

| File | Purpose |
|---|---|
| [`personas/mc_plugin_architect.md`](personas/mc_plugin_architect.md) | Senior cross-platform Minecraft plugin developer persona. |
| [`personas/database_specialist.md`](personas/database_specialist.md) | DBA persona for dialect-agnostic, injection-safe queries. |

## Ethics

| File | Purpose |
|---|---|
| [`ethics/safe_degradation.md`](ethics/safe_degradation.md) | Reads and writes fail soft; schema setup fails loud; never show the wrong identity's data. |

## Git

| File | Purpose |
|---|---|
| [`git/commit_conventions.md`](git/commit_conventions.md) | Conventional commit formatting rules. |
| [`git/branching_strategy.md`](git/branching_strategy.md) | Branch off `master`; tag schema and cross-platform changes. |

## Dependencies

| File | Purpose |
|---|---|
| [`dependencies/hard_dependencies.md`](dependencies/hard_dependencies.md) | The MCIdentity hard dependency and its minimum version. |
| [`dependencies/gradle_multi_project_rules.md`](dependencies/gradle_multi_project_rules.md) | `compileOnly` scoping and shading rules. |
| [`dependencies/java_25_toolchain.md`](dependencies/java_25_toolchain.md) | Java 25 features and the Foojay toolchain. |

## Planning

| File | Purpose |
|---|---|
| [`planning/feature_implementation_steps.md`](planning/feature_implementation_steps.md) | Bottom-up implementation planning template. |

## API

| File | Purpose |
|---|---|
| [`api/provider_contract.md`](api/provider_contract.md) | Design standards for the published contracts. |

## Database

| File | Purpose |
|---|---|
| [`database/schema_migrations.md`](database/schema_migrations.md) | Idempotent schema creation and compatible evolution. |
| [`database/sql_injection_prevention.md`](database/sql_injection_prevention.md) | Bound parameters and identifier allow-lists. |

## Security

| File | Purpose |
|---|---|
| [`security/secret_management.md`](security/secret_management.md) | Credentials from config and environment only, never logged. |
| [`security/dependency_supply_chain.md`](security/dependency_supply_chain.md) | Dependency sourcing and shaded-jar integrity. |

## Performance

| File | Purpose |
|---|---|
| [`performance/async_first_policy.md`](performance/async_first_policy.md) | Never issue a database call on a game thread. |
| [`performance/ram_caching_rules.md`](performance/ram_caching_rules.md) | Cache by identity, drop on swap and disconnect. |

## Compliance

| File | Purpose |
|---|---|
| [`compliance/license_headers.md`](compliance/license_headers.md) | License headers and no source copying between repositories. |

## Deploy

| File | Purpose |
|---|---|
| [`deploy/github_packages_publishing.md`](deploy/github_packages_publishing.md) | Publish the library jars to the GitHub Maven registry. |
| [`deploy/engine_jar_export.md`](deploy/engine_jar_export.md) | Export the shaded universal jar to a test server. |

## Workflows

| File | Purpose |
|---|---|
| [`workflows/ci_pipeline.md`](workflows/ci_pipeline.md) | Build, test, dialect parity, shading, and documentation gates. |

## Prompts

| File | Purpose |
|---|---|
| [`prompts/folia_compatibility_check.md`](prompts/folia_compatibility_check.md) | Region-threading violation review template. |

## Docs

| File | Purpose |
|---|---|
| [`docs/wiki_sync_rules.md`](docs/wiki_sync_rules.md) | Keep `wiki/` in sync with user-facing changes. |
| [`docs/index_maintenance.md`](docs/index_maintenance.md) | Keep `INDEX.md` current with root structure changes. |
