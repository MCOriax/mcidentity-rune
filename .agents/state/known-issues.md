---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-rune repository.
tags:
  - agents/state
updated: 2026-12-25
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
