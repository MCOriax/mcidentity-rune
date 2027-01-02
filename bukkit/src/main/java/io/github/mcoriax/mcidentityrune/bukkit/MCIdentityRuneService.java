package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcengine.mclibs.bukkit.message.Messages;
import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the worn profession lookup, so callers
 * pass a {@link Player} and this class checks the profession they wear before
 * reading or writing the runes keyed by their own UUID.</p>
 */
public final class MCIdentityRuneService {

    private static final Logger LOGGER = Logger.getLogger(MCIdentityRuneService.class.getName());

    private final PlatformScheduler scheduler;
    private final MCIdentityRuneProvider provider;
    private final Function<UUID, Optional<String>> wornProfession;

    /** Players with a slot change that is not finished, so two changes never check the same slots. */
    private final Set<UUID> changing = ConcurrentHashMap.newKeySet();

    /** Tells a player what was done to their runes. */
    private final PlayerAlerts alerts;

    /**
     * @param scheduler      The plugin's scheduler.
     * @param provider       The storage facade.
     * @param wornProfession Reads, from RAM, the profession code an online player wears;
     *                       see {@link ProfessionLookup}.
     * @param alerts         Tells a player what was done to their runes.
     */
    public MCIdentityRuneService(PlatformScheduler scheduler, MCIdentityRuneProvider provider,
                                 Function<UUID, Optional<String>> wornProfession,
                                 PlayerAlerts alerts) {
        this.scheduler = Objects.requireNonNull(scheduler, "scheduler");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.wornProfession = Objects.requireNonNull(wornProfession, "wornProfession");
        this.alerts = Objects.requireNonNull(alerts, "alerts");
    }

    /** {@return the storage facade} */
    public MCIdentityRuneProvider provider() {
        return provider;
    }

    /**
     * Reads a slot number.
     * @param raw The text.
     * @return The slot, or -1 when it is not a slot number.
     */
    public int parseSlot(String raw) {
        try {
            int slot = Integer.parseInt(raw.trim());
            return slot >= 1 && slot <= RuneGuiLayout.slotCount() ? slot : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /**
     * Says how a slot change of another player ended, for the one who asked for it.
     * @param result The outcome.
     * @param playerName The player whose slot it is.
     * @param slot The rune slot.
     * @param runeCode The rune code, or null for a clear.
     * @return One plain sentence.
     */
    public String describe(RuneSetResult result, String playerName, int slot, String runeCode) {
        String rune = Messages.plain(runeCode == null ? "" : runeCode);
        return switch (result) {
            case SET -> "Equipped " + rune + " into rune slot " + slot + " of " + playerName + ".";
            case CLEARED -> "Cleared rune slot " + slot + " of " + playerName + ".";
            case SLOT_OCCUPIED -> "Rune slot " + slot + " of " + playerName + " already holds a rune. Clear it first.";
            case DUPLICATE_RUNE -> playerName + " already holds " + rune + " in another slot.";
            case NO_PROFESSION -> "The runes of " + playerName + " are not ready yet. Try again in a moment.";
            case BASE_PROFESSION -> playerName + " wears the base Player profession, which cannot use runes.";
            case CANCELLED -> "That rune change was refused.";
            case CHANGE_PENDING -> "The last rune change of " + playerName + " is still being saved.";
            case NOT_STORED -> rune + " was not equipped. Check that /rune list shows it.";
            case STORAGE_FAILED -> "Rune slot " + slot + " of " + playerName + " could not be saved.";
        };
    }

    /**
     * Changes a rune slot of a player for somebody else, and tells the player.
     *
     * @param target   The player.
     * @param slot     The slot.
     * @param runeCode The rune, or null to empty the slot.
     * @return A future with what happened, for the one who asked.
     */
    public CompletableFuture<String> setRuneOf(Player target, int slot, String runeCode) {
        return setRune(target, slot, runeCode).thenApply(result -> {
            if (result == RuneSetResult.SET) {
                alerts.good(target.getUniqueId(), "rune_changed",
                        "You got the rune " + Messages.plain(runeCode) + " in rune slot " + slot + ".");
            } else if (result == RuneSetResult.CLEARED) {
                alerts.warning(target.getUniqueId(), "rune_changed", "Your rune slot " + slot + " was emptied.");
            }
            return describe(result, target.getName(), slot, runeCode);
        });
    }

    /**
     * Resolves the profession a player is currently wearing.
     *
     * <p>Empty means "show nothing": no rune is read or written while the worn
     * profession is unknown.</p>
     *
     * @param playerUuid The UUID of the player.
     * @return The worn profession, or empty when there is none.
     */
    public Optional<ActiveProfession> activeProfession(UUID playerUuid) {
        return wornProfession.apply(playerUuid).map(code -> new ActiveProfession(playerUuid, code));
    }

    /**
     * Equips a rune into a slot, or clears it, for the player.
     *
     * <p>The worn profession is resolved once, up front, and the write is made
     * against the player's own UUID. The base profession has no rune slots.</p>
     *
     * <p>Two rules govern equipping, decided by {@link RuneSlotRules} here rather
     * than at the command so a future menu or API caller inherits them:</p>
     *
     * <ul>
     *   <li><strong>An assignment is permanent.</strong> A rune may fill an
     *       empty slot and may never replace a filled one. Clearing is the only
     *       way a slot is emptied, and it is administrative.</li>
     *   <li><strong>A rune is held once.</strong> A player may not hold the
     *       same rune code in two slots.</li>
     * </ul>
     *
     * <p>A player has one change at a time: a second one is refused until the
     * first is stored, because both would check the same slots.</p>
     *
     * @param player   The player performing the change.
     * @param slot     The rune slot number.
     * @param runeCode The rune code to equip, or null to clear the slot.
     * @return A future completing with the outcome. It never fails.
     */
    public CompletableFuture<RuneSetResult> setRune(Player player, int slot, String runeCode) {
        ActiveProfession worn = activeProfession(player.getUniqueId()).orElse(null);
        if (worn == null) {
            return CompletableFuture.completedFuture(RuneSetResult.NO_PROFESSION);
        }
        if (worn.isBaseProfession()) {
            return CompletableFuture.completedFuture(RuneSetResult.BASE_PROFESSION);
        }

        UUID playerUuid = worn.playerUuid();
        if (!changing.add(playerUuid)) {
            return CompletableFuture.completedFuture(RuneSetResult.CHANGE_PENDING);
        }
        return CompletableFuture.completedFuture(playerUuid)
                .thenCompose(uuid -> change(player, uuid, slot, RuneSlotRules.normalise(runeCode)))
                .exceptionally(error -> {
                    LOGGER.log(Level.WARNING, "A rune slot could not be saved", error);
                    return RuneSetResult.STORAGE_FAILED;
                })
                .whenComplete((result, error) -> changing.remove(playerUuid));
    }

    /**
     * Checks the rules, announces the change and writes it.
     *
     * @param player     The player performing the change.
     * @param playerUuid The player the change applies to.
     * @param slot       The rune slot number.
     * @param code       The normalised rune code, or null to clear.
     * @return A future completing with the outcome.
     */
    private CompletableFuture<RuneSetResult> change(Player player, UUID playerUuid, int slot, String code) {

        // Clearing skips both rules deliberately. It is the administrative way
        // to correct a bad row, and the only way a slot is ever emptied.
        if (code == null) {
            return announceAndWrite(player, playerUuid, slot, null,
                    () -> provider.setEquippedRune(playerUuid, slot, null).thenApply(done -> RuneSetResult.CLEARED));
        }

        return provider.getEquippedRunes(playerUuid).thenCompose(equipped ->
                RuneSlotRules.refusal(equipped, slot, code)
                        .map(CompletableFuture::completedFuture)
                        .orElseGet(() -> announceAndWrite(player, playerUuid, slot, code,
                                () -> equip(playerUuid, slot, code))));
    }

    /**
     * Fills an empty slot. When storage did not, reads the slots again for the reason,
     * because another server may have filled one since the first check.
     *
     * @param playerUuid The player.
     * @param slot       The rune slot number.
     * @param code       The normalised rune code.
     * @return A future completing with the outcome.
     */
    private CompletableFuture<RuneSetResult> equip(UUID playerUuid, int slot, String code) {
        return provider.equipRune(playerUuid, slot, code).thenCompose(stored -> stored
                ? CompletableFuture.completedFuture(RuneSetResult.SET)
                : provider.getEquippedRunes(playerUuid).thenApply(equipped ->
                        RuneSlotRules.refusal(equipped, slot, code).orElse(RuneSetResult.NOT_STORED)));
    }

    /**
     * Fires the change event and writes when nothing cancelled it.
     *
     * <p>The event is fired on the thread that owns the player, so a listener
     * runs where it always has even though the checks before it completed on a
     * storage thread. It is also fired only once the change is going to happen,
     * so a listener is never told about a write that a rule already refused.</p>
     *
     * <p>A player who has left counts as a cancel: there is nobody
     * left to have asked for the change.</p>
     *
     * @param player       The player performing the change.
     * @param playerUuid   The player the change applies to.
     * @param slot         The rune slot number.
     * @param runeCode     The normalised rune code, or null to clear.
     * @param write        Writes the change and answers its outcome.
     * @return A future completing with the outcome.
     */
    private CompletableFuture<RuneSetResult> announceAndWrite(Player player, UUID playerUuid,
                                                              int slot, String runeCode,
                                                              Supplier<CompletableFuture<RuneSetResult>> write) {
        CompletableFuture<Boolean> allowed = new CompletableFuture<>();
        scheduler.runForEntity(player, () -> {
            MCIdentityRuneSetEvent event =
                    new MCIdentityRuneSetEvent(player, playerUuid, slot, runeCode);
            Bukkit.getPluginManager().callEvent(event);
            allowed.complete(!event.isCancelled());
        }, () -> allowed.complete(false));

        return allowed.thenCompose(ok -> ok
                ? write.get()
                : CompletableFuture.completedFuture(RuneSetResult.CANCELLED));
    }

    /**
     * The outcome of a rune slot change.
     */
    public enum RuneSetResult {
        /** The rune was written to the slot. */
        SET,
        /** The slot was emptied. */
        CLEARED,
        /** The slot already holds a rune, and an assignment is permanent. */
        SLOT_OCCUPIED,
        /** The player already holds this rune in another slot. */
        DUPLICATE_RUNE,
        /** The player is not wearing a profession to change runes on. */
        NO_PROFESSION,
        /** The player wears the base profession, which uses no runes. */
        BASE_PROFESSION,
        /** A listener cancelled the change. */
        CANCELLED,
        /** Another change of this player is not finished yet. */
        CHANGE_PENDING,
        /** The rune is not registered. */
        NOT_STORED,
        /** Storage failed, so nothing is known to be changed. */
        STORAGE_FAILED
    }
}
