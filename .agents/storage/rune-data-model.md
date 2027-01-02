---
name: Rune Data Model
description: Rune registry, slot assignments, and how they are keyed by the player UUID.
tags:
  - agents/domain
  - area/storage
related:
  - "[[mcidentity-integration]]"
  - "[[schema-migrations]]"
source-paths:
  - common/
updated: 2026-12-25
---

# Rune Data Model

Two tables, both owned by this plugin and nothing else.

## `identity_runes` — the registry

The set of rune *types* that exist on the server: an `id`, a unique
`system_code`, a `display_name`, and an optional `item` (a Base64 item template
that says what the rune looks like, not what it does). Registration is idempotent, so re-running it on every start is
safe and is how the server declares its rune catalogue. `createRune` answers false for a
code that exists and changes nothing. `renameRune` changes only `display_name`: the code is the stable
id. `deleteRune` removes the type and the slots that hold it; the central server has no route for it,
so that backend fails.

## `identity_equipped_runes` — the slot assignments

Which rune a player has in which slot. Keyed by `(player_uuid,
slot_number)`, unique by `(player_uuid, rune_id)`, with `rune_id` a foreign key onto the registry and an
`updated_at` timestamp.

## Rules

* **Keyed by the player.** Every row is keyed by the player's own UUID; the
  runes stay the same whichever profession the player wears.
* **Slots are exclusive.** One rune per slot. `equipRune` fills an empty slot in one
  conditional write and answers whether it did; `/rune set` uses only this one. The two
  keys, or `expect_empty` on the central server, decide between two servers.
  `setEquippedRune` replaces whatever the slot held. Clearing a slot means passing a null rune code, not deleting the
  player's row set.
* **Codes are lower-cased** on the way in, because they are authored by hand in
  commands and config.
* **An unknown rune code is a failed write, not a silent no-op.** `equipRune`
  answers false for it and the service reports `NOT_STORED`. A storage failure is
  `STORAGE_FAILED`.
* **One change per player at a time.** `MCIdentityRuneService` answers
  `CHANGE_PENDING` until the first change is stored.
