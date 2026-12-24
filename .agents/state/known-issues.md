---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-rune repository.
tags:
  - agents/state
updated: 2026-12-24
---

# Known Issues

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the checks locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## MySQL, PostgreSQL and MongoDB are untested ^untested-backends

- **Where:** `common/src/test/`
- **Symptom:** Only SQLite has a round-trip test (`SQLiteRuneRoundTripTest`). The shared SQL runs there; the MySQL and PostgreSQL statements and the MongoDB calls do not run in any test.
- **Workaround:** Review backend parity by hand ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## Two servers can equip the same rune twice ^cross-server-duplicate

- **Where:** `AbstractSqlRuneDB.equipRune`, `MongoDB.equipRune`, `MCIdentityRuneCentralServer.equipRune`
- **Symptom:** When one player changes runes on two servers at the same moment, MySQL, PostgreSQL and MongoDB can store the same rune in two slots; the key only protects one slot. With `central`, the later change also replaces the slot, because the route `PUT /v1/identities/{uuid}/runes/{slot}` has no condition.
- **Workaround:** Clear one of the slots with `/rune clear <slot>`. A player is on one server at a time, so this needs a switch in the middle of a change.
- **Evidence:** the SQL in `AbstractSqlRuneDB`, [[2026-12-22-optimize-plugin]]

## equipRune differs by backend ^equip-backend-difference

- **Where:** `MongoDB.equipRune`, `MCIdentityRuneCentralServer.equipRune`
- **Symptom:** MongoDB does not refuse a rune the player holds in another slot. The central server overwrites a filled slot and answers true. The `/rune set` command checks both first, so this shows through the API.
- **Workaround:** Read `getEquippedRunes` before calling `equipRune`.
- **Evidence:** the two methods
