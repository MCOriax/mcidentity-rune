---
name: add-provider-function
description: Adds one public function to MCIdentityRuneProvider, the API file of MCIdentityRune, with its test and its user skill. Use when another plugin or a command needs something the provider does not offer yet.
metadata:
  tags: agents/skill area/api
  related: "provider-contract"
  updated: "2026-12-24"
---

# Add a Provider Function

Outcome: one new function in `MCIdentityRuneProvider` that other plugins and this plugin can call.

## When to Use

- Another plugin needs data or an action of MCIdentityRune.

Not for something only one internal class uses.

## Steps

1. **Pick the class that does the work.** Paths are under `src/main/java/io/github/mcoriax/mcidentityrune/` of each module.

   | The function | The work goes in |
   |---|---|
   | reads or writes stored data | a method of `api/db/IMCIdentityRuneDB`, implemented in `common/db/AbstractSqlRuneDB`, `common/db/MongoDB` and `common/central/MCIdentityRuneCentralServer` |
   | needs a rule or a conversion | a class in `common`, such as `RuneCodes` |
   | needs a player or a menu | a small interface in `common`, implemented in `bukkit` and passed to the provider constructor in `MCIdentityRuneLifecycle` |

2. **Add the function** to `common/src/main/java/io/github/mcoriax/mcidentityrune/common/MCIdentityRuneProvider.java`: it checks its arguments, then makes one call. No loop, stream, cache, lock, log, request or scheduling. Example:
   ```java
   public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
       return database.getEquippedRunes(Objects.requireNonNull(playerUuid, "playerUuid"));
   }
   ```
3. **Document it there and nowhere else**: what it does, the parameters and whether they may be null, what the future holds, when it fails, and the thread if it differs from the class comment.
4. **Use it** from commands, the menu and the tools, which reach it through `MCIdentityRuneService#provider()`.
5. **Test the class that does the work** in the test folder of its module. `MCIdentityRuneProviderTest` fails when work is put in the provider.
6. **Update the user skill** in the same commit: `skills/{skill-id}/SKILL.md` with the exact signature, or a new `skills/mcidentityrune-{verb}-{noun}/SKILL.md` for a new job. The website publishes these files, so write only what a caller needs and compile each Java example.
7. **Update** `wiki/reference/api.md`. A changed or removed function breaks other plugins: say so in the history entry.

## Verification

- `./gradlew build` ends with `BUILD SUCCESSFUL`. It needs `GITHUB_ACTOR` and `GITHUB_TOKEN` (read:packages), because MCLibs and MCIdentity come from GitHub Packages.
- Every public function of the provider appears under `skills/` with the same signature.
