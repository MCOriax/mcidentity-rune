# Changelog — 0.10.0

**Released:** 2026-12-24

MCIdentityRune supports Minecraft 26.4 and needs MCLibs 0.4.0.

## Changed

- MCIdentityRune is built and tested against the Minecraft 26.4 API. The same jar still runs on 26.3. Folia
  has no 26.4 version yet.
- Every library is at its newest release, which removes versions with known vulnerabilities.
- MCLibs now downloads the database drivers for every plugin, so MCIdentityRune no longer downloads its own.

## Fixed

- `equipRune` no longer replaces a rune with `database.type: central`, and no longer puts a rune into a
  second slot with `central` or MongoDB.

## Upgrading

Update MCLibs to 0.4.0 or newer together with MCIdentityRune, then restart. Data, commands, permissions and
config did not change.
