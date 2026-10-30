package io.github.mcoriax.mcidentityrune.common.db;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import org.bson.Document;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * MongoDB implementation of the rune persistence contract.
 *
 * <p>The rune registry is its own collection keyed by a unique system code.
 * Slot assignments are one document per identity, holding a
 * {@code equipped_runes} sub-document of slot number to rune code — the natural
 * document shape for data that is always read whole, for one identity at a
 * time.</p>
 *
 * <p>Failure semantics mirror the SQL backends: reads resolve to their neutral
 * fallback and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally.</p>
 */
public class MongoDB implements IMCIdentityRuneDB {

    /**
     * The registry collection name.
     */
    private static final String RUNES = "identity_runes";

    /**
     * The per-identity slot assignment collection name.
     */
    private static final String EQUIPPED = "identity_equipped_runes";

    /**
     * The sub-document holding slot number to rune code.
     */
    private static final String SLOTS_FIELD = "equipped_runes";

    /**
     * The unique rune code field, indexed on the registry collection.
     */
    private static final String SYSTEM_CODE = "system_code";

    /**
     * Logger for driver and command failures.
     */
    private static final Logger LOGGER = Logger.getLogger(MongoDB.class.getName());

    /**
     * The client owning the connection pool, or null when a database handle was
     * injected directly for tests.
     */
    private final MongoClient mongoClient;

    /**
     * The database holding this plugin's collections.
     */
    private final MongoDatabase database;

    /**
     * Runs every database operation off the game thread.
     */
    private final AsyncDbWorker worker;

    /**
     * Creates a MongoDB backend for the given connection string.
     * @param uri The MongoDB connection URI.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        this.mongoClient = MongoClients.create(uri);
        this.database = this.mongoClient.getDatabase(dbName);
        this.worker = createWorker();
    }

    /**
     * Creates a backend around an existing database handle, used by tests.
     * @param database The database handle.
     */
    protected MongoDB(MongoDatabase database) {
        this.mongoClient = null;
        this.database = database;
        this.worker = createWorker();
    }

    /**
     * Builds the daemon worker pool shared by every operation.
     * @return The worker.
     */
    private static AsyncDbWorker createWorker() {
        return new AsyncDbWorker(4, "MCIdentityRune-MongoDB", LOGGER, RuntimeException.class);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return worker.runUnguarded(
                () -> database.getCollection(RUNES).createIndex(
                        new Document(SYSTEM_CODE, 1), new IndexOptions().unique(true)));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createRune(String systemCode, String displayName, String item) {
        return runAsync(() -> database.getCollection(RUNES).updateOne(
                Filters.eq(SYSTEM_CODE, systemCode),
                Updates.combine(
                        Updates.setOnInsert(SYSTEM_CODE, systemCode),
                        Updates.set("display_name", displayName),
                        Updates.set("item", item)),
                new UpdateOptions().upsert(true)));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return supplyAsync(Collections.emptyList(), () -> {
            List<Rune> runes = new ArrayList<>();
            for (Document doc : database.getCollection(RUNES).find()) {
                String code = doc.getString(SYSTEM_CODE);
                String name = doc.getString("display_name");
                String item = doc.getString("item");
                runes.add(new StoredRune(code, name, item));
            }
            return runes;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID identityUuid) {
        return supplyAsync(Collections.emptyMap(), () -> {
            Map<Integer, String> slots = new HashMap<>();
            Document doc = database.getCollection(EQUIPPED)
                    .find(Filters.eq("_id", identityUuid.toString())).first();
            if (doc != null && doc.containsKey(SLOTS_FIELD)) {
                Document equipped = doc.get(SLOTS_FIELD, Document.class);
                for (String key : equipped.keySet()) {
                    Object value = equipped.get(key);
                    if (value instanceof String runeCode) {
                        slots.put(Integer.parseInt(key), runeCode);
                    }
                }
            }
            return slots;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID identityUuid, int slot, String runeCode) {
        return runAsync(() -> {
            MongoCollection<Document> equipped = database.getCollection(EQUIPPED);
            String field = SLOTS_FIELD + "." + slot;
            if (runeCode == null) {
                equipped.updateOne(Filters.eq("_id", identityUuid.toString()), Updates.unset(field));
            } else {
                equipped.updateOne(Filters.eq("_id", identityUuid.toString()),
                        Updates.set(field, runeCode), new UpdateOptions().upsert(true));
            }
        });
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        worker.shutdown();
        if (mongoClient != null) {
            mongoClient.close();
        }
    }

    // --- Internal helpers ---

    /**
     * Runs a write, logging any driver failure without failing the returned future.
     * @param action The action to run.
     * @return A future that completes once the write finishes.
     */
    private CompletableFuture<Void> runAsync(Runnable action) {
        return worker.write(action::run);
    }

    /**
     * Supplies a read, returning a fallback on failure.
     * @param fallback The value to return if the read fails.
     * @param action The action producing the result.
     * @param <T> The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    private <T> CompletableFuture<T> supplyAsync(T fallback, Supplier<T> action) {
        return worker.read(fallback, action::get);
    }
}
