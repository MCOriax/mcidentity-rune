package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.api.ProfessionSource;
import io.github.mcoriax.mcidentityrune.api.RuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the worn profession lookup, so callers
 * pass a {@link Player} and this class checks the profession they wear before
 * reading or writing the runes keyed by their own UUID.</p>
 */
public final class MCIdentityRuneService {

    private final Plugin plugin;
    private final RuneProvider provider;
    private final ProfessionSource professionSource;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param provider       The storage facade.
     * @param professionSource Resolves which identity a player is wearing.
     */
    public MCIdentityRuneService(Plugin plugin, RuneProvider provider, ProfessionSource professionSource) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.professionSource = Objects.requireNonNull(professionSource, "professionSource");
    }

    /**
     * @return The storage facade.
     */
    public RuneProvider provider() {
        return provider;
    }

    /**
     * Resolves the profession a player is currently wearing.
     *
     * <p>Empty means "show nothing": no rune is read or written while the worn
     * profession is unknown.</p>
     *
     * @param player The player.
     * @return The worn profession, or empty when there is none.
     */
    public Optional<ActiveProfession> activeProfession(Player player) {
        if (player == null) {
            return Optional.empty();
        }
        UUID playerUuid = player.getUniqueId();
        return professionSource.activeProfession(playerUuid)
                .map(code -> new ActiveProfession(playerUuid, code));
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
     * @param player   The player performing the change.
     * @param slot     The rune slot number.
     * @param runeCode The rune code to equip, or null to clear the slot.
     * @return A future completing with the outcome.
     */
    public CompletableFuture<RuneSetResult> setRune(Player player, int slot, String runeCode) {
        ActiveProfession worn = activeProfession(player).orElse(null);
        if (worn == null) {
            return CompletableFuture.completedFuture(RuneSetResult.NO_PROFESSION);
        }
        if (worn.isBaseProfession()) {
            return CompletableFuture.completedFuture(RuneSetResult.BASE_PROFESSION);
        }

        UUID playerUuid = worn.playerUuid();
        String code = RuneSlotRules.normalise(runeCode);

        // Clearing skips both rules deliberately. It is the administrative way
        // to correct a bad row, and the only way a slot is ever emptied.
        if (code == null) {
            return announceAndWrite(player, playerUuid, slot, null, RuneSetResult.CLEARED);
        }

        return provider.getEquippedRunes(playerUuid).thenCompose(equipped ->
                RuneSlotRules.refusal(equipped, slot, code)
                        .map(CompletableFuture::completedFuture)
                        .orElseGet(() -> announceAndWrite(player, playerUuid, slot, code, RuneSetResult.SET)));
    }

    /**
     * Fires the change event and writes when nothing cancelled it.
     *
     * <p>The event is fired on the thread that owns the player, so a listener
     * runs where it always has even though the checks before it completed on a
     * storage thread. It is also fired only once the change is going to happen,
     * so a listener is never told about a write that a rule already refused.</p>
     *
     * <p>A player whose thread has retired counts as a cancel: there is nobody
     * left to have asked for the change.</p>
     *
     * @param player       The player performing the change.
     * @param playerUuid   The player the change applies to.
     * @param slot         The rune slot number.
     * @param runeCode     The normalised rune code, or null to clear.
     * @param success      The outcome to report once written.
     * @return A future completing with the outcome.
     */
    private CompletableFuture<RuneSetResult> announceAndWrite(Player player, UUID playerUuid,
                                                              int slot, String runeCode,
                                                              RuneSetResult success) {
        CompletableFuture<Boolean> allowed = new CompletableFuture<>();
        Schedulers.runForEntity(player, () -> {
            MCIdentityRuneSetEvent event =
                    new MCIdentityRuneSetEvent(player, playerUuid, slot, runeCode);
            plugin.getServer().getPluginManager().callEvent(event);
            allowed.complete(!event.isCancelled());
        }, () -> allowed.complete(false));

        return allowed.thenCompose(ok -> {
            if (!ok) {
                return CompletableFuture.completedFuture(RuneSetResult.CANCELLED);
            }
            return provider.setEquippedRune(playerUuid, slot, runeCode)
                    .thenApply(ignored -> success);
        });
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
        /** The worn profession wears the base profession, which uses no runes. */
        BASE_PROFESSION,
        /** A listener cancelled the change. */
        CANCELLED
    }
}
