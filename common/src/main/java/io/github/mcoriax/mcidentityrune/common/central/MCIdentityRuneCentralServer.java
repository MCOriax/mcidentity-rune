package io.github.mcoriax.mcidentityrune.common.central;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.github.mcoriax.mcidentity.common.central.CentralStorageClient;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.common.db.StoredRune;

import java.net.http.HttpResponse;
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
 * neutral fallback, and writes and {@link #initializeSchema()} complete
 * exceptionally.</p>
 */
public class MCIdentityRuneCentralServer implements IMCIdentityRuneDB {

    private static final int NOT_FOUND = 404;

    private static final int CONFLICT = 409;

    private static final String RUNES = "/v1/runes";

    /**
     * The client shared with the core plugin and the other add-ons.
     */
    private final CentralStorageClient http;

    /**
     * Creates a client for the given central server.
     * @param baseUrl The base URL of the central server, e.g. {@code https://server.com}.
     * @param token An issued {@code mcc_} key, or the master key.
     * @param timeoutSeconds The connect and request timeout in seconds.
     * @throws IllegalArgumentException When the URL is not https, except http to this machine.
     */
    public MCIdentityRuneCentralServer(String baseUrl, String token, int timeoutSeconds) {
        this.http = new CentralStorageClient(baseUrl, token, timeoutSeconds);
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> initializeSchema() {
        return http.checkHealth();
    }

    /**
     * {@inheritDoc}
     *
     * <p>The route replaces a rune with the same code, so the registry is read first.</p>
     */
    @Override
    public CompletableFuture<Boolean> createRune(String systemCode, String displayName, String item) {
        return http.send("GET", RUNES, null).thenCompose(response -> {
            requireSuccess("GET", RUNES, response);
            boolean known = parseRunes(JsonParser.parseString(response.body())).stream()
                    .anyMatch(rune -> rune.getSystemCode().equals(systemCode));
            if (known) {
                return CompletableFuture.completedFuture(false);
            }
            JsonObject body = new JsonObject();
            body.addProperty("systemCode", systemCode);
            body.addProperty("displayName", displayName);
            body.addProperty("item", item);
            return change("POST", RUNES, body).thenApply(done -> true);
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> renameRune(String systemCode, String displayName) {
        return http.send("GET", RUNES, null).thenCompose(response -> {
            requireSuccess("GET", RUNES, response);
            Rune known = parseRunes(JsonParser.parseString(response.body())).stream()
                    .filter(rune -> rune.getSystemCode().equals(systemCode)).findFirst().orElse(null);
            if (known == null) {
                return CompletableFuture.completedFuture(false);
            }
            // The server replaces the whole type, so the stored item is sent again.
            JsonObject body = new JsonObject();
            body.addProperty("systemCode", systemCode);
            body.addProperty("displayName", displayName);
            body.addProperty("item", known.getItem());
            return change("POST", RUNES, body).thenApply(done -> true);
        });
    }

    @Override
    public CompletableFuture<Boolean> deleteRune(String systemCode) {
        String path = RUNES + "/" + systemCode;
        return http.send("DELETE", path, null).thenApply(response -> {
            if (response.statusCode() == NOT_FOUND) {
                return false;
            }
            requireSuccess("DELETE", path, response);
            return true;
        });
    }

    @Override
    public CompletableFuture<Collection<Rune>> getRunes() {
        return http.read(RUNES, List.of(), MCIdentityRuneCentralServer::parseRunes);
    }

    private static Collection<Rune> parseRunes(JsonElement json) {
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
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
        return http.read("/v1/identities/" + playerUuid + "/runes", Map.of(), json -> {
            Map<Integer, String> slots = new HashMap<>();
            for (Map.Entry<String, JsonElement> entry : json.getAsJsonObject().entrySet()) {
                slots.put(Integer.valueOf(entry.getKey()), entry.getValue().getAsString());
            }
            return slots;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode) {
        JsonObject body = new JsonObject();
        body.addProperty("runeCode", runeCode);
        body.addProperty("expect_empty", true);
        String path = slot(playerUuid, slot);
        return http.send("PUT", path, body).thenApply(response -> {
            if (response.statusCode() == CONFLICT) {
                return false;
            }
            requireSuccess("PUT", path, response);
            return true;
        });
    }

    /** {@inheritDoc} */
    @Override
    public CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode) {
        JsonObject body = new JsonObject();
        body.addProperty("runeCode", runeCode);
        return change("PUT", slot(playerUuid, slot), body);
    }

    private static String slot(UUID playerUuid, int slot) {
        return "/v1/identities/" + playerUuid + "/runes/" + slot;
    }

    private CompletableFuture<Void> change(String method, String path, JsonObject body) {
        return http.send(method, path, body).thenAccept(response -> requireSuccess(method, path, response));
    }

    private static void requireSuccess(String method, String path, HttpResponse<String> response) {
        if (response.statusCode() / 100 != 2) {
            throw new IllegalStateException(method + " " + path + " answered HTTP " + response.statusCode());
        }
    }

    /** {@inheritDoc} */
    @Override
    public void shutdown() {
        // Waits for the requests still running, so the last writes arrive.
        http.close();
    }
}
