---
name: 2026-12-05 Update Agent Docs
description: Rebuilt the agent docs of mcidentity-rune into the domain, skill, state, decision and history layout.
tags:
  - agents/history
  - area/agent-docs
date: 2026-12-05
related:
  - "[Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md)"
---

# 2026-12-05 Update Agent Docs

## Summary

Reorganized `AGENTS.md` and `.agents/` into domain folders, skills, state, decisions and history. Docs only: no code, build or version change.

## Changes

- `.gitignore`: ignore `.agents/plans/` and re-include `.agents/build/`.
- `AGENTS.md`: rewritten as the entry summary and index.

## Verification

- `./gradlew build`: not run.
- Duplicate name, frontmatter, wikilink and `AGENTS.md` link checks: pass.

## Agent Docs Updated

- Created: [Maintain Agent Docs](../../../skills/maintain-agent-docs/SKILL.md), [Build and Test MCIdentityRune](../../../skills/build-and-test/SKILL.md), [Publish a Release](../../../skills/publish-release/SKILL.md), [[project-status]], [[open-work]], [[known-issues]], [[decisions-index]] with records 0001 to 0004, [[history-index]].
- Moved and rewritten: [[storage-abstraction]], [[storage-ownership]], [[schema-migrations]], [[sql-injection-prevention]], [[rune-data-model]], [[ram-caching-rules]], [[mcidentity-integration]], [[hard-dependencies]], [[folia-threading-model]], [[async-first-policy]], [[safe-degradation]], [[repository-map]], [[repository-rules]], [[gradle-multi-project-rules]], [[java-25-toolchain]], [[engine-jar-export]], [[ci-pipeline]], [[wiki-sync-rules]], [[change-tags]].
- Updated in place: [[provider-contract]], [[module-isolation]], [[secret-management]].
- Updated skills: [Implement a Feature](../../../skills/feature-implementation-steps/SKILL.md), [Check Folia Compatibility](../../../skills/folia-compatibility-check/SKILL.md), [Add a Rune Field](../../../skills/add-rune-field/SKILL.md), [Add a Storage Backend](../../../skills/add-storage-backend/SKILL.md).
- Migrated task records from `.agents/memory/tasks/` into history: [[2026-08-27-shared-instruction-adoption]], [[2026-10-25-agents-config]], [[2026-10-25-plugin-unification]], [[2026-10-30-plugin-refactor]], [[2026-11-08-gradle-plugin-adoption]], [[2026-11-12-tool-permissions]], [[2026-11-14-profession-wearing]], [[2026-11-14-softdepend-universe]].
- Removed: `.agents/index/`, `.agents/tools/*.json` (no implementation; their checks moved into [[ci-pipeline]]), `.agents/memory/decisions/shared-scheduler.md` (folded into decision 0001), `.agents/deploy/github-packages-publishing.md` (folded into [Publish a Release](../../../skills/publish-release/SKILL.md)), and the emptied `database/`, `dependencies/`, `deploy/`, `docs/`, `ethics/`, `git/`, `knowledge/`, `performance/`, `planning/`, `prompts/`, `rules/`, `workflows/`, `memory/` folders.

## Follow-ups

- [ ] Review the pull request, tracked in [[open-work]].
