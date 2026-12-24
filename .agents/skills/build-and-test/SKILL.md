---
name: build-and-test
description: Build every module, run the tests and build the universal jar with the committed Gradle wrapper. Use before reporting any code change complete.
metadata:
  tags: agents/skill area/build
  related: "gradle-multi-project-rules server-jar-export"
  updated: "2026-12-24"
---

# Build and Test MCIdentityRune

Compiles the four modules (`api`, `common`, `tools`, `bukkit`), runs the JUnit suites and produces the server jar.

## When to Use

- After any change under `api/`, `common/`, `tools/` or `bukkit/`.

## Prerequisites

- The committed wrapper `./gradlew`, never a system `gradle`.
- `GITHUB_ACTOR` and `GITHUB_TOKEN` exported, with `read:packages`.

## Steps

1. Build and test everything, including the server jar (`shadowJar`).
   ```bash
   ./gradlew build
   ```
2. No workflow builds a pull request, so this local run is the gate.
3. The released jar is in `build/libs/`. It holds one `plugin.yml` and no server, MCLibs, MCIdentity or database driver classes.

## Verification

- `BUILD SUCCESSFUL`. A 401 or 403 while resolving means the credentials are missing or too weak.
