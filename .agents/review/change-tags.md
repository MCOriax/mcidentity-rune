---
name: Change Tags
description: The blast-radius categories a change in MCIdentityRune falls into, and how each is called out in a pull request.
tags:
  - agents/domain
  - area/review
related:
  - "[[module-isolation]]"
  - "[[storage-ownership]]"
source-paths:
  - .github/
updated: 2026-12-05
---

# Change Tags

Every pull request body names the category its change falls into, so a reviewer
knows how far it reaches.

## Schema changes

Anything touching `identity_runes` or `identity_equipped_runes`.

The highest risk here: live servers already hold rows in the old shape, so a
change is not reverted by rolling back the jar. Call it out at the top of the
pull request body and say what happens to existing rows.

## Engine and cross-platform adjustments

Changes touching the schedulers or any `platforms:*` module. These affect the
shaded universal jar, so they are validated only once
`./gradlew :platforms:engine:shadowJar` has run. Say in the pull request whether
it did.

## Pure API additions

Changes confined to `api` and `common` with no platform impact. Lower risk and
reviewable on their own. A platform type appearing in this category is itself a
finding (see [[module-isolation|Module Isolation]]).
