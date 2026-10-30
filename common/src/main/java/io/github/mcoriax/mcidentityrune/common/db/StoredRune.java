package io.github.mcoriax.mcidentityrune.common.db;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

/**
 * A rune type as a backend read it: the three stored columns, held as-is.
 *
 * <p>Every backend — the SQL dialects, MongoDB, and the central server — hands
 * back registry rows in this one shape, so none of them carries its own
 * anonymous {@link Rune}.</p>
 */
public final class StoredRune implements Rune {

    private final String systemCode;
    private final String displayName;
    private final String item;

    /**
     * @param systemCode  The unique rune code.
     * @param displayName The name shown to players.
     * @param item        The serialized item template, or null when none was stored.
     */
    public StoredRune(String systemCode, String displayName, String item) {
        this.systemCode = systemCode;
        this.displayName = displayName;
        this.item = item;
    }

    /** {@inheritDoc} */
    @Override
    public String getSystemCode() {
        return systemCode;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return displayName;
    }

    /** {@inheritDoc} */
    @Override
    public String getItem() {
        return item;
    }
}
