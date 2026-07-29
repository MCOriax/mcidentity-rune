---
name: rune-data-model
description: Rune registry, slot assignments, and how they are keyed by identity.
---

# Knowledge: Rune Data Model

Two tables, both owned by this plugin and nothing else.

## `identity_runes` — the registry

The set of rune *types* that exist on the server: a unique `system_code` and a
`display_name`. Registration is idempotent, so re-running it on every start is
safe and is how the server declares its rune catalogue.

## `identity_equipped_runes` — the slot assignments

Which rune an identity has in which slot. Keyed by `(identity_uuid,
slot_number)`, with a foreign key onto the registry.

## Rules

* **Keyed by identity, never by player.** A player wearing a different identity
  has different runes. Writing a row against a player UUID is a bug.
* **Slots are exclusive.** One rune per slot; setting a slot replaces whatever
  occupied it. Clearing a slot means passing a null rune code, not deleting the
  identity's row set.
* **Codes are lower-cased** on the way in, because they are authored by hand in
  commands and config.
* **An unknown rune code is a failed write, not a silent no-op.** Report it.
