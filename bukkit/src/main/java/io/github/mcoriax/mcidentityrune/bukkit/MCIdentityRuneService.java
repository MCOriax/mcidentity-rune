package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.api.IdentitySource;
import io.github.mcoriax.mcidentityrune.api.RuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.bukkit.event.MCIdentityRuneSetEvent;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The runtime facade every listener and command goes through.
 *
 * <p>It pairs the storage provider with the identity lookup, so callers never
 * have to remember that a rune belongs to an identity rather than a player —
 * they pass a {@link Player}, and this class resolves which identity that
 * currently means.</p>
 */
public final class MCIdentityRuneService {

    private final Plugin plugin;
    private final RuneProvider provider;
    private final IdentitySource identitySource;

    /**
     * @param plugin         The owning plugin, used to fire events.
     * @param provider       The storage facade.
     * @param identitySource Resolves which identity a player is wearing.
     */
    public MCIdentityRuneService(Plugin plugin, RuneProvider provider, IdentitySource identitySource) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
        this.provider = Objects.requireNonNull(provider, "provider");
        this.identitySource = Objects.requireNonNull(identitySource, "identitySource");
    }

    /**
     * @return The storage facade.
     */
    public RuneProvider provider() {
        return provider;
    }

    /**
     * Resolves the identity a player is currently wearing.
     *
     * <p>Empty means "show nothing". Never substitute a player-keyed lookup:
     * runes belong to identities.</p>
     *
     * @param player The player.
     * @return The active identity, or empty when there is none.
     */
    public Optional<ActiveIdentity> activeIdentity(Player player) {
        return player == null ? Optional.empty() : identitySource.activeIdentity(player.getUniqueId());
    }

    /**
     * Equips a rune into a slot, or clears it, for the identity the player is
     * currently wearing.
     *
     * <p>The identity is resolved once, up front, and the write is made against
     * that UUID. A player who swaps identity mid-interaction therefore cannot
     * write to the identity they just left.</p>
     *
     * <p>Two rules govern equipping, and both live here rather than at the
     * command so a future menu or API caller inherits them:</p>
     *
     * <ul>
     *   <li><strong>An assignment is permanent.</strong> A rune may fill an
     *       empty slot and may never replace a filled one. Clearing is the only
     *       way a slot is emptied, and it is administrative.</li>
     *   <li><strong>A rune is held once.</strong> An identity may not hold the
     *       same rune code in two slots.</li>
     * </ul>
     *
     * @param player   The player performing the change.
     * @param slot     The rune slot number.
     * @param runeCode The rune code to equip, or null to clear the slot.
     * @return A future completing with the outcome.
     */
    public CompletableFuture<RuneSetResult> setRune(Player player, int slot, String runeCode) {
        ActiveIdentity identity = activeIdentity(player).orElse(null);
        if (identity == null) {
            return CompletableFuture.completedFuture(RuneSetResult.NO_IDENTITY);
        }
        if (identity.isBaseProfession()) {
            return CompletableFuture.completedFuture(RuneSetResult.BASE_PROFESSION);
        }

        UUID identityUuid = identity.identityUuid();
        String code = normalise(runeCode);

        // Clearing skips both rules deliberately. It is the administrative way
        // to correct a bad row, and the only way a slot is ever emptied.
        if (code == null) {
            return announceAndWrite(player, identityUuid, slot, null, RuneSetResult.CLEARED);
        }

        return provider.getEquippedRunes(identityUuid).thenCompose(equipped -> {
            if (equipped.containsKey(slot)) {
                return CompletableFuture.completedFuture(RuneSetResult.SLOT_OCCUPIED);
            }
            if (holdsRune(equipped, code)) {
                return CompletableFuture.completedFuture(RuneSetResult.DUPLICATE_RUNE);
            }
            return announceAndWrite(player, identityUuid, slot, code, RuneSetResult.SET);
        });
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
     * @param identityUuid The identity the change applies to.
     * @param slot         The rune slot number.
     * @param runeCode     The normalised rune code, or null to clear.
     * @param success      The outcome to report once written.
     * @return A future completing with the outcome.
     */
    private CompletableFuture<RuneSetResult> announceAndWrite(Player player, UUID identityUuid,
                                                              int slot, String runeCode,
                                                              RuneSetResult success) {
        CompletableFuture<Boolean> allowed = new CompletableFuture<>();
        Schedulers.runForEntity(player, () -> {
            MCIdentityRuneSetEvent event =
                    new MCIdentityRuneSetEvent(player, identityUuid, slot, runeCode);
            plugin.getServer().getPluginManager().callEvent(event);
            allowed.complete(!event.isCancelled());
        }, () -> allowed.complete(false));

        return allowed.thenCompose(ok -> {
            if (!ok) {
                return CompletableFuture.completedFuture(RuneSetResult.CANCELLED);
            }
            return provider.setEquippedRune(identityUuid, slot, runeCode)
                    .thenApply(ignored -> success);
        });
    }

    /**
     * Whether an identity already holds a rune code in any slot.
     *
     * <p>Compared case-insensitively rather than by a plain lookup: the provider
     * lower-cases what it writes, but a row predating that — or edited straight
     * in the database — may not be, and a rule that a different casing slips
     * past is not a rule.</p>
     *
     * @param equipped Slot number to rune code.
     * @param runeCode The normalised code being equipped.
     * @return True when the rune is already held.
     */
    private static boolean holdsRune(Map<Integer, String> equipped, String runeCode) {
        for (String held : equipped.values()) {
            if (runeCode.equals(normalise(held))) {
                return true;
            }
        }
        return false;
    }

    /**
     * Trims and lower-cases a rune code, preserving null so a clear stays a clear.
     *
     * @param value The raw code.
     * @return The normalised code, or null.
     */
    private static String normalise(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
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
        /** The identity already holds this rune in another slot. */
        DUPLICATE_RUNE,
        /** The player is not wearing an identity to change runes on. */
        NO_IDENTITY,
        /** The worn identity plays the base profession, which uses no runes. */
        BASE_PROFESSION,
        /** A listener cancelled the change. */
        CANCELLED
    }
}
