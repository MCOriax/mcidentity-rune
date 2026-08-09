---
name: folia-compatibility-check
description: Review template for finding region-threading violations in a change.
---

# Prompt: Folia Compatibility Check

Use this template when reviewing a change that touches storage, GUIs, or
scheduling.

```text
Review the diff for Folia region-threading violations.

For each changed file, answer:
1. Does it issue a database call? If so, is it on the plugin's executor rather
   than the calling thread?
2. Does a database callback touch a Player, an Inventory, or the world? If so,
   is it wrapped in Schedulers.runForEntity(player, ...)?
3. Does anything call join(), get(), or block on a future from a listener,
   command, or click handler?
4. Does anything reference Bukkit.getScheduler() or Bukkit.getOnlinePlayers()
   directly instead of the PlatformScheduler?
5. Is any lock held across a database call?

Report each violation with the file, the line, and the correct scheduling call.
```
