---
name: add-storage-backend
description: Add a new database type behind the persistence contract and make database.type select it. Use when a new persistence backend is required.
metadata:
  tags: agents/skill area/storage
  related: "storage-abstraction sql-injection-prevention"
  updated: "2026-12-14"
---

# Add a Storage Backend

Adds a backend that satisfies the persistence contract and is selectable through `database.type`.

## When to Use

- A new database type must store runes.

## Prerequisites

- Read [[storage-abstraction]] for the contract and failure rules.

## Steps

1. Implement `IMCIdentityRuneDB` for the new engine in `common/`. For SQL, extend `AbstractSqlRuneDB` and supply only the dialect-specific statements; do not re-implement the query logic.
2. Add the schema DDL idempotently, matching the shape every other backend creates ([[schema-migrations]]).
3. Register the type in `MCIdentityRuneManager.createDatabase` so `database.type` selects it.
4. Match the failure semantics: reads fall back and log, writes complete after logging, schema initialization fails loudly ([[safe-degradation]]).
5. Declare the driver `compileOnly` and add it to the `plugin.yml` `libraries` list so it is downloaded rather than shaded.
6. Test every operation. A driver that cannot run in CI is covered over mocks.
7. Document it in `wiki/reference/database.md` and `wiki/environments/env.md`.

## Verification

```bash
./gradlew :common:test
```

## Troubleshooting

> [!warning] Do not widen the contract or leak a driver type
> Never widen the contract for one backend's convenience, and never leak a driver type out of the storage package.

## Related

- [Add a Rune Field](../add-rune-field/SKILL.md)
