# 0.18.0

## Added

- `/rune set <slot> <code> <player>` and `/rune clear <slot> <player>` change the runes of an online player. Each needs its own operator permission.
- `/rune rename <code> <display name>` and `/rune delete <code>`. Deleting a type also empties the slots that hold it.
- Operator AI tools to equip, clear, register, rename and delete runes. Each change waits for a confirmation. Other plugins can give a rune as a reward.
- The log records renamed and deleted rune types.

## Changed

- MCIdentityRune needs MCLibs 0.16.0 or newer.

## Known limits

- With the central server database, deleting a rune type needs server-axum 1.9.0.
