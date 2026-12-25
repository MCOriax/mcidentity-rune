# Changelog: 0.13.0

**Released:** 2026-12-25

Fixes from a security check of the plugin. A rune can no longer be in two slots, and a failed save is told to the player.

## Fixed

- The same rune could be put into two slots, or a second server could replace a filled slot.
- A save that failed was shown as done. The player now reads that it could not be saved.
- `/rune register` said "Registered" for a code that already existed. It now says that nothing changed.

## Changed

- MySQL and PostgreSQL connections are encrypted when the database can do it. The new key `ssl: true` also checks the certificate.
- The central server must have an `https` address, unless it runs on the same machine. An issued key (`mcc_...`) signs each request and is never sent.

## Upgrading

Needs MCLibs 0.8.0 and MCIdentity 7.0.0 or newer. Update them first, then replace the jar and restart. Drop the rune tables of a test server once, because they have new rules.
