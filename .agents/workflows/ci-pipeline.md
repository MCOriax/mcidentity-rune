---
name: ci-pipeline
description: What continuous integration must verify for every change.
---

# Workflows: CI Pipeline

Every pull request must pass these gates.

## Gates

1. **Build.** `./gradlew build` succeeds on the Java 25 toolchain, including the
   engine module's shaded jar.
2. **Tests.** The unit suites in `common`, `bukkit`, and the platform modules
   pass. A storage change requires a test that fails without it.
3. **Dialect parity.** A schema or query change is covered for every backend,
   not just the default SQLite one.
4. **Shading validation.** The engine jar carries a single `plugin.yml` and none
   of the compile-only dependencies.
5. **Docs.** `INDEX.md` and the affected `wiki/` pages were updated, and the
   version in `gradle.properties` was bumped.

## Notes

* The SQLite backend is exercised against a real database file, so CI needs no
  external service. MySQL, PostgreSQL, and MongoDB are covered over mocked
  drivers.
