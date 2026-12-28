# Changelog: 0.15.0

**Released:** 2026-12-28

MCIdentityRune keeps an event log and an audit log.

## Added

- `/rune log events` shows what happened, and `/rune log audit` who changed what, with filters for the player, the type, the severity, the time and the server. Both need `mcoriax.mcidentity.rune.command.log`, which operators have. Whoever has it can also ask the AI, with `/rune ask`.
- Entries of MCIdentityRune itself:
  - `rune.equipped`: A rune went into a slot, or was refused.
  - `rune.created`: A rune type was registered.
  - `rune.set`: A slot was set to a rune.
  - `rune.removed`: A slot was cleared.
- Every use of a command, every menu, every use of an AI tool, each changed setting, failed and slow database calls, warnings, the start and the stop are recorded too.

The log never holds chat, passwords, tokens, keys, addresses, coordinates or items.

## Upgrading

Stop the server, update MCLibs to 0.14.0 or newer, replace the jar and start the server. Permissions you set stay as they are. With `database.type: central` in MCLibs, the central server needs 1.8.0 or newer.
