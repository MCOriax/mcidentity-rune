---
name: commit-conventions
description: Conventional Commits formatting rules for commit messages.
---

# Git: Commit Conventions

Use Conventional Commits: `type(optional scope): description`.

## Types

`feat`, `fix`, `docs`, `style`, `refactor`, `perf`, `test`, `build`, `ci`,
`chore`, `revert`.

## Scopes

Prefer a module or subsystem scope, e.g. `feat(rune):`, `feat(database):`,
`fix(gui):`, `fix(folia):`, `perf(cache):`, `docs(wiki):`.

## Rules

* Subject line in plain text, imperative mood, no trailing period.
* No links and no issue-tracker IDs in the message.
* Body (optional) explains what and why as short bullet points.
* Commit each change or group of related changes; do not batch an entire
  session into one commit. Always review the diff before committing.

## Examples

```
feat(database): add the PostgreSQL backend

- Implement the persistence contract via the shared SQL base
- Register the type in the backend factory
```

```
fix(folia): open the rune GUI on the owning region thread
```

## Scope

**This format applies to commit messages only. Pull request titles use a
different format** — a plain, human-readable phrase with no `feat:` / `fix:` /
`chore:` prefix. See
[`pull-request-template.md`](pull-request-template.md).
