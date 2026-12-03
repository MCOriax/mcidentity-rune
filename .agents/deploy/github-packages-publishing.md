---
name: GitHub Packages Publishing
description: How the MCIdentityRune api, common and bukkit jars reach the GitHub Maven registry.
---

# GitHub Packages Publishing

The `api`, `common` and `bukkit` jars are published to GitHub Packages under the
`io.github.mcoriax` group, as `mcidentity-rune-api`, `mcidentity-rune-common` and
`mcidentity-rune-bukkit`, so other plugins can compile against the add-on.
`tools` and the platform modules are not published.

## Procedure

`.github/workflows/publish.yml` publishes; nobody runs it by hand.

1. The approved version is `project-version` in `gradle.properties`.
2. Merge the `release/{version}` pull request into `master`. Only such a merge
   publishes, and the shared workflow checks that `{version}` matches
   `project-version`.
3. If tag `v{version}` already exists the run stops. Otherwise it builds, tests,
   publishes, and only then tags, so a failed run leaves no tag.
4. `workflow_dispatch` on `master` retries a failed release.

Credentials are `GITHUB_ACTOR` and `GITHUB_TOKEN` (see
[Secret Management](../security/secret-management.md)).
