package io.github.mcoriax.mcidentityrune.common.central;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sun.net.httpserver.HttpServer;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ConcurrentLinkedQueue;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Exercises {@link MCIdentityRuneCentralServer} against a stub HTTP server,
 * verifying the request lines, JSON payloads and response parsing of the rune
 * endpoints. The transport itself is covered by the core plugin's tests.
 */
class MCIdentityRuneCentralServerTest {

    /**
     * One request captured by the stub server.
     * @param method The HTTP method.
     * @param path The request path.
     * @param body The request body.
     */
    record CapturedRequest(String method, String path, String body) {}

    /**
     * The stub server standing in for the central server.
     */
    private HttpServer server;

    /**
     * Requests received by the stub server, in arrival order.
     */
    private final ConcurrentLinkedQueue<CapturedRequest> requests = new ConcurrentLinkedQueue<>();

    /**
     * The status the stub refuses every request with, or 0 to answer it.
     */
    private volatile int refusal;

    /**
     * Client under test, pointed at the stub server.
     */
    private MCIdentityRuneCentralServer client;

    /**
     * Starts a stub that records each request and answers the two read paths.
     * @throws IOException If the stub cannot bind.
     */
    @BeforeEach
    void setUp() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        server.createContext("/", exchange -> {
            String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String path = exchange.getRequestURI().getPath();
            requests.add(new CapturedRequest(exchange.getRequestMethod(), path, body));
            String response = path.equals("/v1/runes")
                    ? "[{\"systemCode\":\"frost\",\"displayName\":\"Frost\",\"item\":null}]"
                    : path.endsWith("/runes") ? "{\"1\":\"frost\"}" : "";
            int status = refusal != 0 ? refusal : path.equals("/health") || !response.isEmpty() ? 200 : 204;
            byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(status, status == 204 ? -1 : bytes.length);
            if (status != 204) {
                try (OutputStream out = exchange.getResponseBody()) {
                    out.write(bytes);
                }
            }
            exchange.close();
        });
        server.start();
        client = new MCIdentityRuneCentralServer("http://127.0.0.1:" + server.getAddress().getPort(), "secret", 5);
    }

    /**
     * Stops the stub.
     */
    @AfterEach
    void tearDown() {
        client.shutdown();
        server.stop(0);
    }

    /**
     * Registering a rune posts its code, name and item template.
     * @throws Exception On a transport failure.
     */
    @Test
    void createRunePostsTheDefinition() throws Exception {
        assertEquals(true, client.createRune("ember", "Ember", null).get());
        CapturedRequest request = requests.stream().filter(r -> r.method().equals("POST")).findFirst().orElseThrow();
        assertEquals("/v1/runes", request.path());
        JsonObject json = JsonParser.parseString(request.body()).getAsJsonObject();
        assertEquals("ember", json.get("systemCode").getAsString());
        assertEquals("Ember", json.get("displayName").getAsString());
        assertEquals(true, json.get("item").isJsonNull());
    }

    /**
     * A code the server knows is kept as it is.
     */
    @Test
    void createRuneKeepsAKnownCode() {
        assertEquals(false, client.createRune("frost", "New name", null).join());
        assertEquals(1, requests.size());
    }

    /**
     * Reading the registry parses codes, names and a null item.
     * @throws Exception On a transport failure.
     */
    @Test
    void getRunesParsesTheRegistry() throws Exception {
        Collection<Rune> runes = client.getRunes().get();
        Rune rune = runes.iterator().next();
        assertEquals("frost", rune.getSystemCode());
        assertEquals("Frost", rune.getDisplayName());
        assertNull(rune.getItem());
    }

    /**
     * Deleting a type sends its code, and an unknown one is answered with false.
     */
    @Test
    void deleteRuneUsesTheCode() {
        assertEquals(true, client.deleteRune("ember").join());
        assertEquals("DELETE", requests.peek().method());
        assertEquals("/v1/runes/ember", requests.peek().path());

        refusal = 404;
        assertEquals(false, client.deleteRune("ember").join());
    }

    /**
     * Equipped runes round-trip through the slot endpoints.
     * @throws Exception On a transport failure.
     */
    @Test
    void equippedRunesUseTheSlotEndpoints() throws Exception {
        UUID playerUuid = UUID.randomUUID();
        Map<Integer, String> slots = client.getEquippedRunes(playerUuid).get();
        assertEquals(Map.of(1, "frost"), slots);

        client.setEquippedRune(playerUuid, 2, null).get();
        CapturedRequest put = requests.stream().filter(r -> r.method().equals("PUT")).findFirst().orElseThrow();
        assertEquals("/v1/identities/" + playerUuid + "/runes/2", put.path());
        assertEquals(true, JsonParser.parseString(put.body()).getAsJsonObject().get("runeCode").isJsonNull());
    }

    /**
     * The server decides whether the slot is free.
     */
    @Test
    void equipRuneAsksForAnEmptySlot() {
        assertEquals(true, client.equipRune(UUID.randomUUID(), 2, "ember").join());
        assertEquals(true, JsonParser.parseString(requests.peek().body()).getAsJsonObject()
                .get("expect_empty").getAsBoolean());

        refusal = 409;
        assertEquals(false, client.equipRune(UUID.randomUUID(), 1, "ember").join());
    }

    /**
     * A write the server did not make is not reported as done.
     */
    @Test
    void failedWritesFail() {
        refusal = 500;
        assertThrows(CompletionException.class, () -> client.createRune("ember", "Ember", null).join());
        assertThrows(CompletionException.class, () -> client.equipRune(UUID.randomUUID(), 1, "ember").join());
        assertThrows(CompletionException.class, () -> client.setEquippedRune(UUID.randomUUID(), 1, null).join());
    }

    /**
     * The schema check is the health probe.
     * @throws Exception On a transport failure.
     */
    @Test
    void initializeSchemaChecksHealth() throws Exception {
        client.initializeSchema().get();
        assertEquals("/health", requests.peek().path());
    }
}
