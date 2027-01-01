# Runes

A **rune** is a permanent slot assignment on a player. It is not an item. A
player has one character, keyed by their own UUID, so their
runes stay the same whatever profession they wear.

## The two halves

| Concept | Stored in | Meaning |
|---|---|---|
| The **registry** | `identity_runes` | Which rune types exist on this server: a unique system code, a display name, and an optional item template. |
| The **assignments** | `identity_equipped_runes` | Which rune a given player holds in a given slot. |

Registering a rune type does not give it to anybody. It only declares that the
type exists, so a player can later be assigned it.

## Slots

* A player holds **one rune per slot**.
* An assignment is **permanent**. Equipping into an occupied slot is refused,
  not silently replaced.
* A player holds a given rune **once**. Equipping a rune they already hold in
  another slot is refused.
* A player has one rune change at a time. A second one is refused until the first
  is stored.
* Clearing a slot removes just that assignment; the player's other slots are
  untouched. Clearing is the only way a slot is ever emptied, and it is
  administrative — it exists to correct a bad row, not to swap runes around.
* Slot numbers are stable — a rune stays where it was put until an administrator
  clears it.

The filled slot and the held rune are checked in `MCIdentityRuneService`, before
the change event is fired, so a listener is never told about a write that a rule already refused.

### Codes are compared normalised

A rune code is trimmed and lower-cased before it is compared, so `Ember` and
`ember` are one rune rather than two. Rows written before codes were normalised,
or edited straight in the database, are compared the same way — a rule a
different casing slips past is not a rule.

## Keyed by the player

```text
player (UUID)  ──holds──▶  runes
       │
       └──wears──▶  profession  (only with MCIdentityProfessions; its base profession has no rune slots)
```

Every row is stored against the player's own UUID, and the API takes the player
UUID everywhere. Wearing another profession does not change which runes the
player holds. With MCIdentityProfessions, a player needs a profession other than `player` to use runes; without it, every player may.

## Registering rune types

Rune types are registered idempotently at startup, so declaring the same type on
every boot is harmless and is how a server keeps its catalogue in sync with its
configuration.

## When a rune cannot be shown

If MCIdentity has not loaded the player yet, or MCIdentityProfessions is installed and cannot say what they wear, it shows
**nothing** and writes nothing.

## What runes are not

* **Not items.** Unlike a skill item, a rune is not something you hold, trade, or
  drop. It is state attached to the player.
* **Not profession restricted.** With professions, any profession other than the base one may hold
  any registered rune; the per-profession restriction belongs to the skill
  add-on, not here.
* **Not behaviour.** This plugin records which rune a player holds. What a
  rune *does* is up to whatever reads that assignment.
