---
name: Secret Management
description: Rules for handling database credentials and build tokens.
tags:
  - agents/domain
  - area/security
related:
  - "[[gradle-multi-project-rules]]"
source-paths:
  - bukkit/
  - gradle.properties
updated: 2026-12-26
---

# Secret Management

* Database credentials and the central server token live in the settings of MCLibs and are
  read at enable time. Never hardcode them and never commit a filled-in config.
* `central_server.token` should hold an issued key (`mcc_...`), one per game server. MCLibs
  signs the requests with it and does not send it. The master key also works.
* Never log a connection string, a password, or a bearer token — not even at
  debug level, and not inside an exception message that gets logged.
* The only build credentials are the GitHub Packages ones, read from the
  `GITHUB_ACTOR` and `GITHUB_TOKEN` environment variables.
* Do not create a `.env.example`. Document environment variables in
  `wiki/environments/env.md` using placeholder values such as `your_github_token`.
