---
name: CI Pipeline
description: What the two GitHub Actions workflows in MCIdentityRune do, and the checks to run before review because no workflow does.
tags:
  - agents/domain
  - area/ci
related:
  - "[Publish a Release](../skills/publish-release/SKILL.md)"
source-paths:
  - .github/workflows/
updated: 2026-12-24
---

# CI Pipeline

`.github/workflows/` holds two workflows. Both call shared workflows in
`MCEngine/actions`.

| Workflow | Trigger | What it does |
|---|---|---|
| `publish.yml` (Publish) | A merged pull request from a `release/{version}` branch into `master`, or `workflow_dispatch` | Builds, tests, publishes the library modules, then tags `v{version}`. See [Publish a Release](../skills/publish-release/SKILL.md). |
| `release.yml` (Release) | A completed Publish run, or `workflow_dispatch` | Builds the server jar and attaches it to the GitHub release for the tag. |

## Checks before review

No workflow runs on an ordinary push or pull request, so run these yourself:

1. `./gradlew build` passes on the Java 25 toolchain, including the server jar ([Build and Test MCIdentityRune](../skills/build-and-test/SKILL.md)).
2. A storage change has a test that fails without it.
3. A schema or query change covers every backend, not only SQLite. SQLite runs against a real file; MySQL, PostgreSQL and MongoDB have no test ([[known-issues#^untested-backends]]). Check that:
   - every contract method is implemented by every backend;
   - every backend creates the same tables and columns;
   - no SQL names a table other than `identity_runes` and `identity_equipped_runes`, and none joins onto another plugin's table ([[storage-ownership]]);
   - every value is a bound parameter and every identifier comes from a constant ([[sql-injection-prevention]]);
   - reads fall back to a neutral value on failure while schema initialization does not ([[safe-degradation]]).
4. Player keying holds:
   - every slot method in the storage contract takes a `playerUuid`;
   - no query binds to an `identity_uuid` column, the key column is `player_uuid`;
   - no row is keyed by the worn profession code;
   - a GUI write path uses the player captured when the GUI opened;
   - failing to resolve the worn profession yields empty, never another player's data ([[rune-data-model]]).
5. The server jar carries one `plugin.yml` and none of the `compileOnly` dependencies ([[server-jar-export]]).
