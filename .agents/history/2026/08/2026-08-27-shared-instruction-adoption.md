---
name: 2026-08-27 Shared Instruction Adoption
description: Task record for removing the instructions duplicated from the shared set, adopting the connector as the single source, and releasing 0.1.1.
tags:
  - agents/history
  - area/tasks
date: 2026-08-27
---

# 2026-08-27 Shared Instruction Adoption

Status: done

The confirmed task list for the duplicate-instruction audit and the 0.1.1 release,
written before the work was built.

## Goal

Make the `lxagents-agents-base` connector the single source for the shared
conventions. Eleven files under `.agents/` shadow a shared file by `name`, so they
override it whole-file and never receive shared fixes.

## Objective

The eleven stale copies are deleted, `AGENTS.md` and `.agents/INDEX.md` point at
`agents://` for every convention they no longer hold, the repository-specific content
those files carried survives locally, and `project-version` is `0.1.1` with a log
directory to match.

## Audit result

Forty candidates scanned under `.agents/`, excluding `memory/`, every `INDEX.md`, and
`rules/repository.md` per the audit's never-a-candidate table. Eleven shadow a shared
file; all match by `name`, none is byte-identical, and none had a declared override
row — so all eleven are stale copies.

| Local file | Shadows |
|---|---|
| `.agents/creators/changelog-creator.md` | `agents://creators/changelog-creator.md` |
| `.agents/creators/index-creator.md` | `agents://creators/index-creator.md` |
| `.agents/creators/information-creator.md` | `agents://creators/information-creator.md` |
| `.agents/creators/instruction-creator.md` | `agents://creators/instruction-creator.md` |
| `.agents/git/branching-strategy.md` | `agents://git/branching-strategy.md` |
| `.agents/git/commit-conventions.md` | `agents://git/commit-conventions.md` |
| `.agents/git/pull-request-template.md` | `agents://git/pull-request-template.md` |
| `.agents/planning/task-workflow.md` | `agents://planning/task-workflow.md` |
| `.agents/prompts/branch-and-commit.md` | `agents://prompts/branch-and-commit.md` |
| `.agents/rules/directories.md` | `agents://rules/directories.md` |
| `.agents/rules/versioning.md` | `agents://rules/versioning.md` |

The other twenty-nine candidates are local-only and stay.

## What the drift already cost

* Local `task-workflow.md` has no reserved record or release slot, so planned work
  produced no task record and no logged release.
* Local `branching-strategy.md` has no rule against a generated branch suffix, so a
  branch carrying a session identifier passed review against it.

## Content kept rather than deleted

Three of the eleven hold repository-specific content that is not upstream. Deleting
them without relocating it would lose it, so it moves to local-only homes:

* the change-tag / blast-radius categories (`identity_runes`, `platforms:*`, pure
  API) → `.agents/git/change-tags.md`;
* the version carrier table (`gradle.properties`, `plugin.yml`, `wiki/logs/`) →
  `.agents/rules/repository.md`;
* the repository commit scopes (`feat(rune):`, `fix(folia):`) →
  `.agents/rules/repository.md`.

## Tasks

| # | Title | Scope | Branch | Files / areas | PR |
|---|---|---|---|---|---|
| 1 | Task record | This file — the confirmed list, written before the work | `chore/shared-instruction-adoption-plan` | `.agents/memory/tasks/`, `.agents/INDEX.md` | 12 |
| 2 | Delete the duplicates and adopt the connector | Remove the eleven stale copies, keep what was local, re-point the routing | `chore/shared-instruction-adoption` | eleven deletions, `AGENTS.md`, `.agents/INDEX.md`, `.agents/git/change-tags.md`, `.agents/wiki/context/repository-map.md`, `.agents/rules/repository.md` | 13 |
| 3 | Release 0.1.1 | Version carrier, changelog, logs index, close this record | `chore/release-0-1-1` | `gradle.properties`, `wiki/logs/0/1/1/`, `wiki/logs/INDEX.md` | 14 |

The chain merges into the SonarQube literal fix on `refactor/duplicated-literals`,
which is pull request 11 and merges first.

Task 1 branches from `refactor/duplicated-literals`, which carries the SonarQube
literal fix and has not merged yet, so the 0.1.1 release covers both changes. Task
`k` branches from task `k-1`.

## 2026-08-27

### Task 1 — chore/shared-instruction-adoption-plan

Created this record with the audit result and the confirmed three-task list, and
registered `.agents/memory/` in `.agents/INDEX.md`. Nothing else was written; task 2
performs the deletions.

Depends on nothing. Task 2 depends on the file list above being the approved one.

### Task 2 — chore/shared-instruction-adoption

Deleted the eleven stale copies listed above. Kept the repository-specific content
they carried: `.agents/git/change-tags.md` is new and holds the blast-radius
categories; the version carrier table and the repository's commit scopes moved into
`.agents/rules/repository.md`.

Re-pointed the routing. `AGENTS.md` now carries the connector bootstrap block and a
trigger table that mirrors `{shared}/rules/auto-activation.md` row-for-row, followed
by a row per local instruction — without those rows the local conventions never fire.
`.agents/INDEX.md` lost its Creators section and the rows for every deleted file, and
gained an Overrides table, currently empty: this repository declares no override.

Two links pointed at deleted files and were repaired — `.agents/rules/repository.md`
and `wiki/logs/INDEX.md`. `wiki/logs/0/1/0/CHANGELOG.md` still names the deleted
files, and stays as written: a released log is never rewritten, and the removal is
recorded in the next version's log instead.

Then added `.agents/wiki/context/repository-map.md`, on request, closing the one gap
this task had left: the mirrored trigger row for project orientation pointed at a path
that did not exist. It is a navigation table — where each concern sits in the source
tree, which command verifies it, and which `wiki/` page carries the detail — and it
links to `wiki/` rather than repeating it, because a fact is never mirrored between the
two trees. `.agents/wiki/` is new here, so it gained a section in `.agents/INDEX.md`,
and `AGENTS.md` lost the note saying the tree was absent.

Task 3 depends on this: the 0.1.1 changelog's Removed section is the record of these
deletions, and its Added section now also covers the repository map.

### Task 3 — chore/release-0-1-1

Released 0.1.1. `project-version` in `gradle.properties` went from `0.1.0` to
`0.1.1` — a patch: an internal refactor plus an instruction and documentation
restructure, with no behavior, API, schema or configuration change. It is the only
carrier that needed editing; every `plugin.yml` resolves `${version}` from it.
`wiki/logs/0/1/1/CHANGELOG.md` records the release and `wiki/logs/INDEX.md` carries
its row.

Filled the `PR` column above and marked this record done. Four pull requests were
opened on request, one per branch, each targeting the branch below it: 11 for the
literal fix into the default branch, then 12, 13 and 14. They merge in that order.

Nothing is outstanding. The audit re-run reports zero of thirty candidates under
`.agents/` shadowing a shared name and no duplicate `name` values, `./gradlew build`
passes with 40 tests across 8 suites, and the exported jar carries the new version.
