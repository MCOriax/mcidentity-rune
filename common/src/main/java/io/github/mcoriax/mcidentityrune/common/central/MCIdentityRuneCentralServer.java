package io.github.mcoriax.mcidentityrune.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.common.db.StoredRune;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Central server implementation of the rune persistence contract.
 *
 * <p>Instead of opening a database connection, every operation is a JSON call to
 * the MCIdentity central REST server, which owns rune data for the whole
 * network. A single pooled {@link CentralStorageClient} with keep-alive connections is
 * reused for all requests, and every call stays fully asynchronous, so the game
 * thread is never blocked.</p>
 *
 * <p>Failure semantics mirror the database backends: reads resolve to their
 * neutral fallback and writes complete normally after logging, while
 * {@link #initializeSchema()} completes exceptionally so callers can retry.</p>
 */
public class MCIdentityRuneCentralServer implements IMCIdentityRuneDB {

    /**
     * The client shared with the core plugin and the other add-ons.
     */
    private final CentralStorageClient http;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token The bearer token matching the server's read-write credential.
     * @param timeoutSeconds The connect and request timeout in seconds.
     * @throws IllegalArgumentException When the URL does not start with http:// or https://.
     */
    public MCIdentityRuneCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralStorageClient(baseUrl, token, timeoutSeconds);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> createRune(String systemCode, String displayName, String item) {
        JsonObject body = new JsonObject();
        body.addProperty("systemCode", systemCode);
        body.addProperty("displayName", displayName);
        body.addProperty("item", item);
        return http.write("POST", "/v1/runes", body);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return http.read("/v1/runes", List.of(), json -> {
            List<Rune> runes = new ArrayList<>();
            for (JsonElement element : json.getAsJsonArray()) {
                JsonObject o = element.getAsJsonObject();
                String code = o.get("systemCode").getAsString();
                String name = o.get("displayName").getAsString();
                String item = o.has("item") && !o.get("item").isJsonNull()
                        ? o.get("item").getAsString() : null;
                runes.add(new StoredRune(code, name, item));
            }
            return runes;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
        return readSlots(playerUuid, Map.of());
    }

    /** Reads the slots, or answers the fallback when the server did not. */
    private CompletableFuture<Map<Integer, String>> readSlots(UUID playerUuid, Map<Integer, String> fallback) {
        return http.read("/v1/identities/" + playerUuid + "/runes", fallback, json -> {
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    /**
     * {@inheritDoc}
     *
     * <p>The route replaces whatever the slot holds, so the slots are read first. Two
     * game servers equipping the same player at the same moment are not told apart.</p>
     */
    @Override
    public CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode) {
        return readSlots(playerUuid, null).thenCompose(held -> {
            // Null: the slots could not be read, so writing could replace a rune.
            if (held == null || held.containsKey(slot) || held.containsValue(runeCode)) {
                return CompletableFuture.completedFuture(false);
            }
            // A failed write is only logged, so the slot is read back.
            return setEquippedRune(playerUuid, slot, runeCode)
                    .thenCompose(done -> getEquippedRunes(playerUuid))
                    .thenApply(slots -> runeCode.equalsIgnoreCase(slots.get(slot)));
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode) {
        JsonObject body = new JsonObject();
        body.addProperty("runeCode", runeCode);
        return http.write("PUT", "/v1/identities/" + playerUuid + "/runes/" + slot, body);
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        // Waits for the requests still running, so the last writes arrive.
        http.close();
    }
}
