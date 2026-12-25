---
name: Storage Abstraction
description: Keeping every backend behind one persistence facade.
tags:
  - agents/domain
  - area/storage
related:
  - "[[storage-ownership]]"
  - "[[safe-degradation]]"
source-paths:
  - api/
  - common/
updated: 2026-12-25
---

# Storage Abstraction

## Rule

All persistence goes through this plugin's single database contract. Callers —
the GUI, the command, the listeners — never see which backend is configured.

## Backends

SQLite (the default), MySQL, PostgreSQL, MongoDB, and the MCIdentity central
REST server. Every one of them implements the same contract, so adding a backend
never changes a caller.

## Rules

* The three SQL dialects share their query logic in one abstract base; a
  subclass supplies only its connection and the statements whose syntax genuinely
  differs (schema DDL, insert-ignore).
* Reads resolve to a neutral fallback on failure — an empty map, an empty
  optional — and log. A failed write and a failed schema setup fail their future.
* `DatabaseWorker` and `CentralStorageClient` from the core own the threads, the
  fallbacks and the wait on shutdown; a backend holds only its queries.
* The JDBC addresses come from `MCLibsProvider.mysqlUrl` and `postgresqlUrl`, which set
  the time limits and TLS. MongoDB has a 30 second read limit, which the URI can change.
* Never leak a JDBC or Mongo type out of the storage package.
* Adding a column means updating every backend in the same change, including
  MongoDB's document shape.
