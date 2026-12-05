---
name: Known Issues
description: Known bugs, limitations, and technical debt currently present in the mcidentity-rune repository.
tags:
  - agents/state
updated: 2026-12-05
---

# Known Issues

## Old jar is not removed on a case-sensitive file system ^export-jar-case

- **Where:** `platforms/engine/build.gradle` (`exportJar`)
- **Symptom:** `exportJar` deletes old jars whose names start with `mcidentity-rune` (the `rootProject.name`), but the jar it writes is named `MCIdentityRune-...`. On a case-sensitive file system an old jar stays in `ENGINE_PLUGIN_JAR_PATH`.
- **Workaround:** Check the `plugins/` folder by hand.
- **Evidence:** [[engine-jar-export]]

## No pull request build in CI ^no-pr-ci

- **Where:** `.github/workflows/`
- **Symptom:** Only `publish.yml` and `release.yml` exist, so nothing builds or tests a pull request.
- **Workaround:** Run the checks locally ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]

## MySQL, PostgreSQL and MongoDB are tested over mocked drivers ^mocked-backends

- **Where:** `common/src/test/`
- **Symptom:** Only SQLite has a round-trip test against a real file (`SQLiteRuneRoundTripTest`).
- **Workaround:** Review backend parity by hand ([[ci-pipeline]]).
- **Evidence:** [[ci-pipeline]]
