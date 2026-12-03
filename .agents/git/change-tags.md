---
name: Change Tags
description: The blast-radius categories a change in this repository falls into, and where each one must be called out.
---

# Git: Change Tags

Branch naming, commit format and pull request shape are the shared set's —
`{shared}/git/branching-strategy.md`, `{shared}/git/commit-conventions.md`, and
`{shared}/git/pull-request-template.md`. This file holds only what is specific to
**this** repository: how much blast radius a change carries, so a reviewer knows what
they are being asked to approve.

Tag every branch and every pull request body with the category it falls into.

## Schema changes

Anything touching `identity_runes` or `identity_equipped_runes`.

The highest risk in this repository: live servers already hold rows in the old shape,
so a change here is not revertible by rolling back the jar. Call it out explicitly at
the top of the pull request body, and say what happens to existing rows.

## Engine and cross-platform adjustments

Changes touching the schedulers or any `platforms:*` module. These affect the shaded
universal jar, so they are only validated once
`./gradlew :platforms:engine:shadowJar` has run — say in the pull request whether it
was.

## Pure API additions

Changes confined to `api` and `common` with no platform impact. Lower risk, and
reviewable on their own. `api` and `common` are pure Java, so a platform type
appearing in this category is itself the finding — see
[`../architecture/module-isolation.md`](../architecture/module-isolation.md).

## Where the tag goes

* In the pull request body, in the section the shared template puts it in.
* In the branch name only where it falls out naturally — the shared
  `{type}/{primary-noun}` convention governs the name, and a tag never becomes a
  prefix.
