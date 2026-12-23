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
updated: 2026-12-23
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
  subclass supplies only its connection and the handful of statements whose
  syntax genuinely differs (schema DDL, insert-ignore, upserts).
* Reads resolve to a neutral fallback on failure — an empty map, an empty
  optional — and log. Writes complete after logging. Only schema initialization
  fails loudly, because a server with no schema cannot work.
* `DatabaseWorker` and `CentralStorageClient` from the core own the threads, the
  fallbacks and the wait on shutdown; a backend holds only its queries.
* Never leak a JDBC or Mongo type out of the storage package.
* Adding a column means updating every backend in the same change, including
  MongoDB's document shape.
