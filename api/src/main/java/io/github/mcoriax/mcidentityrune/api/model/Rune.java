package io.github.mcoriax.mcidentityrune.api.model;

/**
 * A rune type registered on the server.
 *
 * <p>Registering a type does not give it to anybody: it only declares that the
 * type exists, so an identity can later be assigned it. Which identity holds
 * which rune is a separate concern, keyed by identity UUID.</p>
 */
public interface Rune {

    /**
     * Gets the unique system code.
     * @return The system code, always lower-cased.
     */
    String getSystemCode();

    /**
     * Gets the display name.
     * @return The display name.
     */
    String getDisplayName();

    /**
     * Gets the item template for this rune type, serialised to Base64.
     *
     * <p>Optional, and separate from the slot assignments: registering a type
     * with an item declares what the rune <em>looks like</em>, so a rune can be
     * handed out, inspected, or browsed as a real item later. It is not what an
     * identity has equipped — that stays a slot-to-code mapping.</p>
     *
     * @return The Base64 item, or null when the type has no item template.
     */
    String getItem();
}
