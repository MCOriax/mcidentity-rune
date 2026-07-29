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
}
