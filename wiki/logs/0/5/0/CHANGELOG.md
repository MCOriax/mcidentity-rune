# Changelog — 0.5.0

**Released:** 2026-10-30

*Every `/rune` subcommand is now actually gated by its own permission node, and the largest
classes are split so each file has one job.*

## Fixed

- **`/rune` permission checks** (PR 1) — a refused node no longer falls through to the
  handler. Before, `/rune` and `/rune list` ran for a sender without their node, and
  `register`, `set` and `clear` checked the `.admin` parent instead of their own nodes.
  Each subcommand now needs exactly its own node; `mcoriax.mcidentity.rune.admin` still
  grants all three administrative ones.
- **Tab completion** (PR 1) — slot numbers after `/rune clear` are offered on the `clear`
  node, not the `set` node.

## Changed

- **Internal structure** (PR 2) — `MCIdentityRuneCommand` dispatches to one class per
  subcommand; storage startup and connection settings moved out of
  `AbstractMCIdentityRunePlugin`; the backends share `AsyncDbWorker` and `StoredRune`; the
  equip rules moved to `RuneSlotRules`. No config key, schema, message or `api` type
  changed.
