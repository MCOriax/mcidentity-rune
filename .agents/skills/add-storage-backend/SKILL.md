---
name: add-storage-backend
description: Add a new database type behind the persistence contract and make database.type select it. Use when a new persistence backend is required.
metadata:
  tags: agents/skill area/storage
  related: "storage-abstraction sql-injection-prevention"
  updated: "2026-12-25"
---

# Add a Storage Backend

Adds a backend that satisfies `api/db/IMCIdentityRuneDB` and is selectable through `database.type`.

## When to Use

- A new database type must store runes.

## Steps

1. Implement `IMCIdentityRuneDB` in `common/db/`. For SQL, extend `AbstractSqlRuneDB` and supply only the dialect statements. Run work on MCIdentity's `DatabaseWorker`.
2. Keep the failure rules: reads fall back to empty and log, writes and `initializeSchema()` fail their future. `shutdown()` finishes queued writes first.
3. `equipRune` fills only an empty slot, refuses a rune the player holds in another slot and an unregistered code, and answers whether it did, also when two servers write at once. `createRune` never changes a code that exists and answers whether it created it.
4. Create the tables idempotently with the shape of the other backends: `identity_runes` (unique `system_code`, `display_name`, `item`) and `identity_equipped_runes` (key `player_uuid`, `slot_number`; unique `player_uuid`, `rune_id`). Touch no other table.
5. Register the type in `common/MCIdentityRuneManager.createDatabase` and add its section to `bukkit/src/main/resources/config.yml`.
6. A driver that MCLibs does not list yet goes into the `plugin.yml` of MCLibs (`MCEngine/plugin-libs`) first, and MCLibs is released. Then declare it `compileOnly` in `common/build.gradle`, at the version MCLibs lists. Never add a `libraries` block here and never shade a driver.
7. Test every operation; mock a driver that cannot run offline.
8. Document it in `wiki/reference/database.md` and `wiki/environments/env.md`.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
