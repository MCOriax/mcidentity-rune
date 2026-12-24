# Changelog — 0.9.0

**Released:** 2026-12-24

One class now holds the whole API of MCIdentityRune. It requires MCIdentity 7.0.0. Commands,
permissions, settings and stored data did not change.

## Added

- `MCIdentityRuneProvider` in Bukkit's services manager, with `createRune`, `getRunes`,
  `getEquippedRunes`, `equipRune` and `setEquippedRune`.
- Skills under `skills/` that show other plugins how to register, read and equip runes, guard
  a change and give runes an effect.

## Changed

- MCIdentityRune needs MCIdentity 7.0.0 or newer. On an older one it logs one message and
  disables itself.
- A null player UUID, and a null rune code for `equipRune`, throw `NullPointerException`.

## Removed

- The `RuneProvider` interface.
- `MCIdentityRuneProvider.instance` and `MCIdentityRuneProvider.shutdown`.

## Upgrading

1. Install MCIdentity 7.0.0 or newer.
2. Replace the MCIdentityRune jar and restart. Stored data is unchanged.
3. A plugin that used `RuneProvider` or `MCIdentityRuneProvider.instance` must load
   `MCIdentityRuneProvider` from the services manager and be rebuilt.
