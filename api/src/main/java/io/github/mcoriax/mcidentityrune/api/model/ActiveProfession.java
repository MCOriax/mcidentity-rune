package io.github.mcoriax.mcidentityrune.api.model;

import java.util.Locale;
import java.util.UUID;

/**
 * The profession a player is currently wearing, as this plugin needs it.
 *
 * <p>Carries which player owns the runes, and which profession they wear. Since
 * MCIdentity 5.0.0 a player has one character, keyed by their own UUID, and
 * wears one profession at a time. The profession code is what the base
 * profession restriction is checked against.</p>
 *
 * @param playerUuid     The player's own UUID, and the key for every row this
 *                       plugin stores.
 * @param professionCode The worn profession system code, lower-cased.
 */
public record ActiveProfession(UUID playerUuid, String professionCode) {

    /**
     * The permanent built-in profession every player starts in. It is
     * restricted from runes, matching the core plugin's rule that the base
     * profession may wear cosmetics but not equip runes.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons are case-insensitive.
     * @throws NullPointerException if the player UUID is null.
     */
    public ActiveProfession {
        if (playerUuid == null) {
            throw new NullPointerException("playerUuid");
        }
        professionCode = professionCode == null
                ? null : professionCode.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether the worn profession is the base "player" profession, which may
     * not equip runes.
     * @return True when the player wears the base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
