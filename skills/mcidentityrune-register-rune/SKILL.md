---
name: mcidentityrune-register-rune
description: Lets another plugin register its own rune types in MCIdentityRune. Use it when your plugin brings runes that players can equip.
metadata:
  tags: agents/skill plugin/mcidentityrune
  updated: "2026-12-24"
---

# Register a Rune Type

A rune type is a code, a display name and an optional item.

## When to Use

- Your plugin adds rune types to the server. Registering gives a rune no effect; your plugin does that itself.

## Prerequisites

- Java 25, and a plugin for SpigotMC, PaperMC or Folia that already has the server API.
- The server runs MCIdentityRune 0.9.0 with MCLibs and MCIdentity 7.0.0 or newer.
- `plugin.yml` of your plugin:

```yaml
softdepend: [MCIdentityRune]
```

- `build.gradle` of your plugin. The environment variables `GITHUB_ACTOR` and `GITHUB_TOKEN` hold a
  GitHub account and a token that can read packages. The account needs access to the repositories.

```groovy
repositories {
    maven {
        url = 'https://maven.pkg.github.com/MCOriax/mcidentity-rune'
        credentials {
            username = System.getenv('GITHUB_ACTOR')
            password = System.getenv('GITHUB_TOKEN')
        }
    }
}

dependencies {
    compileOnly 'io.github.mcoriax:mcidentity-rune-api:0.11.1'
    compileOnly 'io.github.mcoriax:mcidentity-rune-common:0.11.1'
}
```

- Never shade these libraries into your jar. The server already runs them.

## Steps

1. Add the class. It uses `io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider`, from Bukkit's services manager:

```java
package com.example.yourplugin;

import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;

import java.util.logging.Logger;

import org.bukkit.Bukkit;

/** Registers the runes of this plugin. Create it only when MCIdentityRune runs. */
public final class RuneRegistrar {

    private final MCIdentityRuneProvider runes =
            Bukkit.getServicesManager().load(MCIdentityRuneProvider.class);

    public void register(Logger logger) {
        if (runes == null) {
            return;
        }
        runes.createRune("strength", "Rune of Strength", null)
                .thenCompose(done -> runes.getRunes())
                .thenAccept(types -> types.forEach(
                        type -> logger.info(type.getSystemCode() + ": " + type.getDisplayName())));
    }
}
```

2. Call it in `onEnable`:

```java
if (getServer().getPluginManager().isPluginEnabled("MCIdentityRune")) {
    new RuneRegistrar().register(getLogger());
}
```

3. Know the contract:

   - `CompletableFuture<Void> createRune(String systemCode, String displayName, String item)`. The code is stored in
     lower case. A code that exists is kept as it is, so calling this on every start is safe and never renames a rune.
   - `item` is a Base64 `ItemStack` written with `BukkitObjectOutputStream`, or `null`. It describes how the rune looks.
   - `CompletableFuture<Collection<Rune>> getRunes()`, in no fixed order.
     `io.github.mcoriax.mcidentityrune.api.model.Rune` has `getSystemCode()`, `getDisplayName()`, `getItem()`.
   - The tables are created just after the server starts. A write made before that, or while storage is down, is
     logged as a warning and still completes. Check with `getRunes()` and register again if the code is missing.
   - Call it from any thread. The future completes on a storage thread, so go back to the player's thread (on Folia the
     entity scheduler) before you use the server API. Never `join()` it on a game thread.

## Without MCIdentityRune

The class is never created. `load` gives `null` while MCIdentityRune is not enabled. Its `config.yml` ships with `enable: false`, so that
is the default.

## Verification

1. Start the server and run `/rune list`. It shows `strength`.
