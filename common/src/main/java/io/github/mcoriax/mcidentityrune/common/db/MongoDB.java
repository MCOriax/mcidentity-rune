package io.github.mcoriax.mcidentityrune.common.db;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.IndexOptions;
import com.mongodb.client.model.UpdateOptions;
import com.mongodb.client.model.Updates;
import io.github.mcoriax.mcidentity.common.db.DatabaseWorker;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import org.bson.Document;
import org.bson.conversions.Bson;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.util.logging.Logger;

/**
 * MongoDB implementation of the rune persistence contract.
 *
 * <p>The rune registry is its own collection keyed by a unique system code.
 * Slot assignments are one document per player, holding a
 * {@code equipped_runes} sub-document of slot number to rune code — the natural
 * document shape for data that is always read whole, for one player at a
 * time.</p>
 *
 * <p>Failure semantics mirror the SQL backends: reads resolve to their neutral
 * fallback, and writes and {@link #initializeSchema()} complete exceptionally.</p>
 */
public class MongoDB implements IMCIdentityRuneDB {

    /**
     * The registry collection name.
     */
    private static final String RUNES = "identity_runes";

    /**
     * The per-player slot assignment collection name.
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
    private final DatabaseWorker worker;

    /**
     * Creates a MongoDB backend for the given connection string.
     * @param uri The MongoDB connection URI.
     * @param dbName The database name.
     */
    public MongoDB(String uri, String dbName) {
        // A connection that stopped answering must not hold a worker thread. The URI may set its own limit.
        this.mongoClient = MongoClients.create(MongoClientSettings.builder()
                .applyToSocketSettings(socket -> socket.readTimeout(30, TimeUnit.SECONDS))
                .applyConnectionString(new ConnectionString(uri)).build());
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
    private static DatabaseWorker createWorker() {
        return new DatabaseWorker(4, "MCIdentityRune-MongoDB", LOGGER, RuntimeException.class);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return worker.writeOrThrow(
                () -> database.getCollection(RUNES).createIndex(
                        new Document(SYSTEM_CODE, 1), new IndexOptions().unique(true)),
                "Failed to initialize the rune collections");
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> createRune(String systemCode, String displayName, String item) {
        return change(() -> database.getCollection(RUNES).updateOne(
                Filters.eq(SYSTEM_CODE, systemCode),
                Updates.combine(
                        Updates.setOnInsert("display_name", displayName),
                        Updates.setOnInsert("item", item)),
                new UpdateOptions().upsert(true)).getUpsertedId() != null);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> renameRune(String systemCode, String displayName) {
        return change(() -> database.getCollection(RUNES).updateOne(Filters.eq(SYSTEM_CODE, systemCode),
                Updates.set("display_name", displayName)).getMatchedCount() == 1);
    }

    @Override
    public CompletableFuture<Boolean> deleteRune(String systemCode) {
        return change(() -> {
            // The slots hold the code, and a document cannot be searched by a value under any key.
            MongoCollection<Document> players = database.getCollection(EQUIPPED);
            for (Document player : players.find()) {
                Document slots = player.get(SLOTS_FIELD, Document.class);
                if (slots == null) {
                    continue;
                }
                for (Map.Entry<String, Object> slot : slots.entrySet()) {
                    if (systemCode.equals(slot.getValue())) {
                        players.updateOne(Filters.eq("_id", player.get("_id")),
                                Updates.unset(SLOTS_FIELD + "." + slot.getKey()));
                    }
                }
            }
            return database.getCollection(RUNES).deleteOne(Filters.eq(SYSTEM_CODE, systemCode)).getDeletedCount() == 1;
        });
    }

    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return worker.read(List.of(), () -> {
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
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
        return worker.read(Map.of(), () -> {
            Map<Integer, String> slots = new HashMap<>();
            Document doc = database.getCollection(EQUIPPED)
                    .find(Filters.eq("_id", playerUuid.toString())).first();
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
    public CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode) {
        return change(() -> {
            if (database.getCollection(RUNES).find(Filters.eq(SYSTEM_CODE, runeCode)).first() == null) {
                return false;
            }
            MongoCollection<Document> players = database.getCollection(EQUIPPED);
            Bson player = Filters.eq("_id", playerUuid.toString());
            String field = SLOTS_FIELD + "." + slot;
            // $expr is not allowed in an upsert, so the player's document is created first.
            players.updateOne(player, Updates.setOnInsert(SLOTS_FIELD, new Document()), new UpdateOptions().upsert(true));
            return players.updateOne(
                    Filters.and(player, Filters.exists(field, false), Filters.expr(holdsNo(runeCode))),
                    Updates.set(field, runeCode)).getModifiedCount() == 1;
        });
    }

    /** Builds the condition that no slot of the matched player holds the rune. */
    private static Document holdsNo(String runeCode) {
        Document slots = new Document("$objectToArray", "$" + SLOTS_FIELD);
        Document codes = new Document("$map", new Document("input", slots).append("in", "$$this.v"));
        return new Document("$not", List.of(new Document("$in", List.of(new Document("$literal", runeCode), codes))));
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode) {
        return change(() -> {
            MongoCollection<Document> equipped = database.getCollection(EQUIPPED);
            String field = SLOTS_FIELD + "." + slot;
            if (runeCode == null) {
                equipped.updateOne(Filters.eq("_id", playerUuid.toString()), Updates.unset(field));
            } else {
                equipped.updateOne(Filters.eq("_id", playerUuid.toString()),
                        Updates.set(field, runeCode), new UpdateOptions().upsert(true));
            }
            return null;
        });
    }

    /** Runs a write whose failure reaches the caller. */
    private <T> CompletableFuture<T> change(Supplier<T> action) {
        AtomicReference<T> result = new AtomicReference<>();
        return worker.writeOrThrow(() -> result.set(action.get()), "The runes could not be saved")
                .thenApply(done -> result.get());
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        worker.shutdown();
        if (mongoClient != null) {
            mongoClient.close();
        }
    }
}
