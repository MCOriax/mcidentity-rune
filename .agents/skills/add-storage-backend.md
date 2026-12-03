---
name: Add Storage Backend
description: Steps for implementing a new storage backend for this plugin.
---

# Skill: Add a Storage Backend

## Steps

1. **Implement the persistence contract** for the new engine. If it is SQL,
   extend the shared abstract base and supply only the dialect-specific
   statements; do not re-implement the query logic.
2. **Add the schema DDL** idempotently, matching the shape every other backend
   already creates.
3. **Register the type** in the backend factory so `database.type` selects it.
4. **Match the failure semantics**: reads fall back and log, writes complete
   after logging, schema initialization fails loudly.
5. **Declare the driver** `compileOnly` and add it to the `plugin.yml`
   `libraries` list so it is downloaded rather than shaded.
6. **Test it.** Round-trip every operation. A driver that cannot run in CI is
   covered over mocks.
7. **Document it** in `wiki/reference/database.md` and `wiki/environments/env.md`.

## Never

* Widen the contract for one backend's convenience.
* Leak a driver type out of the storage package.
