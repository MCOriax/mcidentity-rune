# Changelog — 0.1.1

**Released:** 2026-08-27

Clears the SonarQube duplicated-literal findings in `common`, and makes the
`lxagents-agents-base` MCP connector the single source for the shared agent
conventions by deleting the eleven local copies that shadowed it. No plugin
behavior changed in this release.

## Added

- `.agents/git/change-tags.md` — the blast-radius categories a change in this
  repository falls into (schema changes to `identity_runes` and
  `identity_equipped_runes`, engine and cross-platform adjustments, pure API
  additions) and where each must be called out. This content was previously carried
  by the deleted copies of `branching-strategy.md` and `pull-request-template.md`;
  it is repository-specific, so it stays local rather than being lost with them.
- `.agents/memory/` with `tasks/shared-instruction-adoption.md`, the repository's
  first task record — the audit result, the confirmed task list, and a per-task
  entry written in the same commit as each task's work.
- A version carrier table and the repository's commit scopes in
  `.agents/rules/repository.md`, taking over from the deleted local
  `versioning.md` and `commit-conventions.md`.
- `.agents/wiki/context/repository-map.md` — the repository's first agent-wiki page:
  where each concern lives in the source tree, the command that verifies it, and the
  facts that change how work is done. It links to `wiki/` for anything a human
  contributor reads rather than mirroring it, and it fills the orientation row of the
  new trigger table, which until now pointed at a path that did not exist.
- Constants `DATABASE_KEY` and `DEFAULT_DATABASE` in `MCIdentityRuneManager`, and
  `SYSTEM_CODE` in `MongoDB`.

## Changed

- `common/.../MCIdentityRuneManager.java` — the `"database"` option key and the
  `"mcidentityrune"` default, each repeated once per server-backed backend, now
  resolve through one constant apiece.
- `common/.../db/MongoDB.java` — the `"system_code"` registry field name, used by
  the unique index, the upsert filter, its `setOnInsert`, and the read in
  `getRunes()`, now resolves through one constant. The class already named its other
  Mongo identifiers this way.
- `AGENTS.md` rewritten around the shared set: it carries the connector bootstrap
  block, and a trigger table that mirrors the shared auto-activation table
  row-for-row followed by one row per local instruction. Sixteen shared rules that
  previously had no trigger row now activate.
- `.agents/INDEX.md` gained an Overrides table — empty, because this repository
  declares no override — and lost the rows for every deleted file.
- `wiki/logs/INDEX.md` now points at the shared versioning rule and the local
  carrier table instead of the deleted `.agents/rules/versioning.md`.

## Removed

- Eleven instruction files under `.agents/` that shadowed a shared file by `name`
  and therefore overrode it whole-file while never receiving its fixes:
  `creators/changelog-creator.md`, `creators/index-creator.md`,
  `creators/information-creator.md`, `creators/instruction-creator.md`,
  `git/branching-strategy.md`, `git/commit-conventions.md`,
  `git/pull-request-template.md`, `planning/task-workflow.md`,
  `prompts/branch-and-commit.md`, `rules/directories.md`, and `rules/versioning.md`.
  All eleven are read from `agents://` instead. The `.agents/creators/` folder is
  gone entirely.

  This supersedes what `wiki/logs/0/1/0/CHANGELOG.md` records as added in 0.1.0.
  That log stays as written — a released log is never rewritten, and the correction
  belongs here.

## Fixed

- Two documented drifts the local copies had already caused: the local task workflow
  had no reserved task-record or release slot, so planned work produced neither; and
  the local branching strategy had no rule against a generated branch suffix, so a
  branch carrying a session identifier passed review against it.
