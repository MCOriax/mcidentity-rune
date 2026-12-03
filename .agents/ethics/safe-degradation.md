---
name: Safe Degradation
description: Fail-soft policy for reads and writes, and fail-loud policy for schema setup.
---

# Ethics: Safe Degradation

## Reads and writes fail soft

A database that is briefly unreachable must not break the game:

* A failed read resolves to its neutral fallback — an empty map or an empty
  optional — and logs. The player sees an empty GUI, not an error screen.
* A failed write logs and completes. It never throws into a listener.
* Never retry in a tight loop, and never block a region thread waiting.

## Schema setup fails loud

Schema initialization is the exception. A server whose tables do not exist
cannot store anything, so initialization failure is reported and retried rather
than swallowed.

## Never show the wrong data

Failing to resolve the player's active identity means showing **nothing**, never
falling back to another identity's runes or to a player-keyed lookup. An empty
GUI is correct; someone else's data is not.

## Startup

A missing MCIdentity disables this plugin with a severe log message. Running
without it would mean runes attached to nothing.
