package io.github.mcoriax.mcidentityrune.common;

import io.github.mcoriax.mcidentityrune.api.RuneProvider;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The facade every caller goes through, and the singleton integrating plugins
 * resolve.
 *
 * <p>It normalises rune codes and delegates to whichever backend the server
 * configured, so nothing above it ever sees SQL, Mongo, or HTTP.</p>
 *
 * <p>Every method takes an <strong>identity</strong> UUID. There is deliberately
 * no player-keyed overload: runes belong to identities, and offering a
 * convenience method keyed by player would make the most damaging mistake in
 * this plugin the easiest one to write.</p>
 */
public class MCIdentityRuneProvider implements RuneProvider {

    /**
     * The singleton instance, published for integrating plugins.
     */
    public static MCIdentityRuneProvider instance;

    /**
     * The configured storage backend.
     */
    private final IMCIdentityRuneDB database;

    /**
     * Creates the provider and publishes it as the singleton.
     * @param database The configured storage backend.
     */
    public MCIdentityRuneProvider(IMCIdentityRuneDB database) {
        this.database = Objects.requireNonNull(database, "database");
        instance = this;
    }

    /**
     * Whether a provider with a backend has been created.
     * @return True once the plugin has wired its storage.
     */
    public static boolean hasDatabase() {
        return instance != null && instance.database != null;
    }

    /**
     * @return The configured storage backend.
     */
    public IMCIdentityRuneDB getDatabase() {
        return database;
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createRune(String systemCode, String displayName, String item) {
        return database.createRune(lower(systemCode), displayName, item);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return database.getRunes();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID identityUuid) {
        return database.getEquippedRunes(identityUuid);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID identityUuid, int slot, String runeCode) {
        return database.setEquippedRune(identityUuid, slot, lower(runeCode));
    }

    /**
     * Releases the backend's resources.
     */
    public void shutdown() {
        database.shutdown();
    }

    /**
     * Lower-cases a code, preserving null so a clear stays a clear.
     * @param value The raw code.
     * @return The lower-cased code, or null.
     */
    private static String lower(String value) {
        return value == null ? null : value.toLowerCase(Locale.ROOT);
    }
}
