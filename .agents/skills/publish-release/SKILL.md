---
name: publish-release
description: Publish the api, common and bukkit modules to GitHub Packages and create the GitHub release through a release branch. Use only when the owner approves a release.
metadata:
  tags: agents/skill area/release
  related: "ci-pipeline engine-jar-export"
  updated: "2026-12-24"
---

# Publish a Release

Publishes the libraries and tags the version when a `release/*` pull request merges into `master`.

## When to Use

- The owner approved a release and the new `project-version`.

## Steps

1. Check that `./gradlew build` is green. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN`.
2. Branch from `master` as `release/{version}`.
3. Set `project-version` in `gradle.properties`, the only version carrier. Change no other version key.
4. Add `wiki/logs/{Major}/{Minor}/{Patch}/CHANGELOG.md`.
5. Commit as `release: {version}` and open a pull request into `master`.
6. After the merge, `publish.yml` publishes and `release.yml` then creates the GitHub release with the jar. To publish by hand, run the Publish workflow with `workflow_dispatch`, or `./gradlew publish` with a token that can write packages.

## Verification

- Both runs are green.
- Published artifacts are `io.github.mcoriax:mcidentity-rune-{api,common,bukkit}` in `MCOriax/mcidentity-rune`. `tools` and `platforms:engine` are never published.
- If Release does not start, check the Publish run: Release runs only after it succeeds.
