# Changelog: 0.11.0

**Released:** 2026-12-24

MCIdentityRune can tell you when a newer version exists.

## Added

- `/rune version check` tells you whether a newer version of MCIdentityRune exists. It needs
  `mcoriax.mcidentity.rune.command.version`, which operators have by default.
- MCIdentityRune makes the same check once after every server start and writes the result to the
  server log.
- `version_check.token` in `config.yml`: a GitHub token that may read the private repository.
  Blank uses the environment variable `GITHUB_TOKEN`.

## Changed

- Needs MCLibs 0.5.0 or newer.
- For developers: `getAgentsSettings`, `getAgentsModel` and `getAgentsToken` moved from
  `MCIdentityRunePlugin` to `MCIdentityRuneProvider`, which the services manager gives.

## Upgrading

Update MCLibs to 0.5.0 or newer together with MCIdentityRune, then restart. Data and existing
commands and permissions did not change. An existing `config.yml` keeps working; add
`version_check.token` to it for the version check.
