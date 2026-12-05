---
name: Wiki Sync Rules
description: Mandate to update the matching wiki/ page for any user-facing change in the same pull request.
tags:
  - agents/domain
  - area/wiki
related:
  - "[[repository-rules]]"
source-paths:
  - wiki/
  - README.md
updated: 2026-12-05
---

# Wiki Sync Rules

## Mandate

Any change to a user-facing surface MUST update the matching `wiki/` page in the
same pull request:

| Change | Update |
|---|---|
| Rune behaviour or the rune menu | `wiki/information/runes.md` |
| Database schema or backends | `wiki/reference/database.md` |
| Commands or permission nodes | `wiki/reference/commands.md` |
| Public API | `wiki/reference/api.md` |
| MCAgents tools | `wiki/reference/agent-tools.md` |
| Config settings | `wiki/environments/env.md` |
| Install steps or platforms | `wiki/environments/installation.md` |
| Architecture or modules | `wiki/information/architecture.md` |
| Tests | `wiki/guides/testing.md` |

## Rules

* The root `README.md` holds only an overview — detailed docs live in `wiki/`.
* Config settings and environment variables belong exclusively in
  `wiki/environments/env.md`; do not create a `.env.example`.
* A page added to or removed from `wiki/` updates `wiki/INDEX.md` in the same
  commit.
* A user-visible change may also need mirroring on the project website, which lives in a separate repository. Never edit that repository from a branch of this one.
