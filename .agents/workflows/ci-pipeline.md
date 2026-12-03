---
name: CI Pipeline
description: What the two GitHub Actions workflows in MCIdentityRune do, and the checks to run before review because no workflow does.
---

# CI Pipeline

`.github/workflows/` holds two workflows. Both call shared workflows in
`MCEngine/actions`.

| Workflow | Trigger | What it does |
|---|---|---|
| `publish.yml` (Publish) | A merged pull request from a `release/{version}` branch into `master`, or `workflow_dispatch` | Builds, tests, publishes the library modules, then tags `v{version}`. See [GitHub Packages Publishing](../deploy/github-packages-publishing.md). |
| `release.yml` (Release) | A completed Publish run, or `workflow_dispatch` | Builds the engine jar and attaches it to the GitHub release for the tag. |

## Checks before review

No workflow runs on an ordinary push or pull request, so run these yourself:

1. `./gradlew build` passes on the Java 25 toolchain, including the engine jar.
2. A storage change has a test that fails without it.
3. A schema or query change covers every backend, not only SQLite. SQLite runs
   against a real file; MySQL, PostgreSQL and MongoDB over mocked drivers.
4. The engine jar carries one `plugin.yml` and none of the `compileOnly`
   dependencies (see [Engine Jar Export](../deploy/engine-jar-export.md)).
