---
name: Safe Degradation
description: Fail-soft policy for reads and writes, and fail-loud policy for schema setup.
tags:
  - agents/domain
  - area/architecture
related:
  - "[[hard-dependencies]]"
  - "[[storage-abstraction]]"
source-paths:
  - common/
  - bukkit/
updated: 2027-01-01
---

# Safe Degradation

## Reads fail soft, writes report

A database that is briefly unreachable must not break the game:

* A failed read resolves to its neutral fallback — an empty map or an empty
  optional — and logs. The player sees an empty GUI, not an error screen.
* A failed write fails its future. `MCIdentityRuneService` logs it and answers
  `STORAGE_FAILED`, so the player is never told that a lost change was saved.
* Never retry in a tight loop, and never block a region thread waiting.

## Schema setup fails loud

Schema initialization is the exception. A server whose tables do not exist
cannot store anything, so initialization failure is reported and retried rather
than swallowed.

## Never show the wrong data

A player who is not loaded, or whose worn profession cannot be read from an installed
MCIdentityProfessions, is treated as unknown: the GUI shows nothing and nothing is written. An empty GUI is
correct; another player's data is not.

## Startup

The server does not load this plugin without MCLibs or MCIdentity. An MCIdentity
older than 9.0.0, an unknown `database.type` and a `central_server.url` that is not
https (http is allowed only to this machine) each disable it with a severe log message.
