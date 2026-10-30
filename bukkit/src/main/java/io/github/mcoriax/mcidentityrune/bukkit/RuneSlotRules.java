package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService.RuneSetResult;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

/**
 * The two rules that make a rune assignment stick, decided against an
 * identity's current slots.
 *
 * <ul>
 *   <li><strong>An assignment is permanent.</strong> A rune may fill an empty
 *       slot and may never replace a filled one.</li>
 *   <li><strong>A rune is held once.</strong> An identity may not hold the same
 *       rune code in two slots.</li>
 * </ul>
 */
final class RuneSlotRules {

    private RuneSlotRules() {
    }

    /**
     * Decides whether equipping a rune into a slot is refused.
     *
     * @param equipped Slot number to rune code, as currently stored.
     * @param slot     The slot being filled.
     * @param runeCode The normalised code being equipped.
     * @return The refusal, or empty when the rune may be equipped.
     */
    static Optional<RuneSetResult> refusal(Map<Integer, String> equipped, int slot, String runeCode) {
        if (equipped.containsKey(slot)) {
            return Optional.of(RuneSetResult.SLOT_OCCUPIED);
        }
        if (holdsRune(equipped, runeCode)) {
            return Optional.of(RuneSetResult.DUPLICATE_RUNE);
        }
        return Optional.empty();
    }

    /**
     * Trims and lower-cases a rune code, preserving null so a clear stays a clear.
     *
     * @param value The raw code.
     * @return The normalised code, or null.
     */
    static String normalise(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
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
}
