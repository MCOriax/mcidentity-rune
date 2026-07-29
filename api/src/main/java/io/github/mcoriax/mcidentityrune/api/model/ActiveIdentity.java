package io.github.mcoriax.mcidentityrune.api.model;

import java.util.Locale;
import java.util.UUID;

/**
 * The identity a player is currently wearing.
 *
 * <p>Read from the core MCIdentity plugin and carried through this plugin as an
 * opaque pair: the UUID every row is keyed by, and the profession code the base
 * profession restriction is checked against. Nothing else about the identity is
 * this plugin's business.</p>
 *
 * @param identityUuid   The UUID of the identity, and the key for every row this
 *                       plugin stores.
 * @param professionCode The profession system code of that identity, lower-cased.
 */
public record ActiveIdentity(UUID identityUuid, String professionCode) {

    /**
     * The permanent built-in profession reserved for a player's primary
     * identity. It is restricted from runes, matching the core plugin's rule
     * that the base profession may wear cosmetics but not equip runes.
     */
    public static final String BASE_PROFESSION = "player";

    /**
     * Normalises the profession code so comparisons are case-insensitive.
     * @throws NullPointerException if the identity UUID is null.
     */
    public ActiveIdentity {
        if (identityUuid == null) {
            throw new NullPointerException("identityUuid");
        }
        professionCode = professionCode == null
                ? null : professionCode.trim().toLowerCase(Locale.ROOT);
    }

    /**
     * Whether this identity is the base "player" profession, which may not
     * equip runes.
     * @return True when the identity is the base profession.
     */
    public boolean isBaseProfession() {
        return BASE_PROFESSION.equals(professionCode);
    }
}
