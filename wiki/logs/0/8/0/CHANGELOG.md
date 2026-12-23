# Changelog — 0.8.0

**Released:** 2026-12-23

A smaller MCIdentityRune with the same commands, permissions and stored data, and a fix for
permanent runes that could be replaced. The code it shared with other plugins now comes from
the MCLibs plugin and MCIdentity 6.0.0, and both are required.

## Added

- `RuneProvider#equipRune(playerUuid, slot, runeCode)` fills an empty slot and says whether
  the slot now holds the rune. See [Developer API](../../../../reference/api.md).

## Changed

- MCIdentityRune needs the MCLibs plugin and MCIdentity 6.0.0 or newer. The AI tools and
  `global` AI settings need MCAgents 7.0.0 or newer.
- A `central_server.url` that does not start with `http://` or `https://` disables the
  plugin with a message.
- A failed central server request logs one line instead of a stack trace.
- Gson comes from the server; the plugin no longer downloads it.

## Removed

- The `agents.model` key of old `config.yml` files is no longer read. Use `agents.text`.
- The `ALTER TABLE` that added the `item` column on every start. Every released version
  creates the column.
- From `mcidentity-rune-api`: `ProfessionSource`.
- From `mcidentity-rune-common`: `AsyncDbWorker`, and
  `MCIdentityRuneProvider#hasDatabase` and `#getDatabase`.
- From `mcidentity-rune-bukkit`: `AbstractMCIdentityRunePlugin` (now `MCIdentityRunePlugin`),
  the `config`, `identity`, `scheduler` and `storage` packages, `Messages`,
  `MCAgentsToolRegistrar`, `ItemStackSerializer#deserialize`, `RuneGuiLayout#asMap` and
  `MCIdentityRuneCommand.ADMIN_PERMISSION`. MCLibs and MCIdentity have the shared ones.
- The `exportJar` task and `ENGINE_PLUGIN_JAR_PATH`. Download the jar from the GitHub
  release, or take it from `platforms/engine/build/libs/` after a build.

## Fixed

- Two `/rune set` run at once, or one while the database could not be read, could replace a
  permanent rune or store the same rune twice. A player now has one change at a time, and a
  slot is only filled while it is empty.
- `/rune set` with a code nobody registered, or while the database was down, said the rune
  was equipped. It now says that it was not.
- Stopping the server waits up to ten seconds for storage writes that are still queued.
  Before, the last changes could be lost.

## Upgrading

1. Install MCLibs 0.1.0 or newer.
2. Update MCIdentity to 6.0.0 or newer.
3. If `config.yml` still has `agents.model`, move its value to `agents.text`.
4. Replace the MCIdentityRune jar and restart. Stored data is unchanged.
