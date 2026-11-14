# Changelog — 0.7.0

**Released:** 2026-11-14

A minor release with breaking changes. MCIdentity 5.0.0 drops identities: a player has one
character, keyed by their own UUID, and wears one profession at a time. Equipped runes now
belong to the player, and the base `player` profession still has no rune slots.

## Added

- `ProfessionSource` and `ActiveProfession(playerUuid, professionCode)` in the API (#41).
- `MCIdentityProfessionSource`, which reads `MCIdentityProvider#getActiveProfession(UUID)` (#41).

## Changed

- `identity_equipped_runes` is keyed by `player_uuid` on SQLite, MySQL, PostgreSQL and
  MongoDB (#41).
- `RuneProvider`, `IMCIdentityRuneDB`, the central client and `MCIdentityRuneSetEvent`
  (`getPlayerUuid()`) take the player UUID (#41).
- MCIdentity 5.0.0 or newer is required; the enable check probes `ProfessionWearing` (#41).

## Removed

- `IdentitySource`, `ActiveIdentity` and the session cache bridge `MCIdentityBridge` (#41).

## Upgrading

Install MCIdentity 5.0.0 first. There is no migration: the plugin was not in production,
so drop `identity_equipped_runes` (or the MongoDB collection) and let it be created again.
