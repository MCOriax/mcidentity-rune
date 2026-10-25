package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for the MCAgents tools and the reflective adapter, with stand-ins for
 * the MCAgents types so no MCAgents jar is needed.
 */
class RuneToolsTest {

    /** Same shape as {@code io.github.mcpaimon.mcagents.tools.AITool}. */
    public interface FakeAITool {
        String getName();
        String getDescription();
        String getParametersJsonSchema();
        List<String> getCategories();
        CompletableFuture<String> execute(Map<String, Object> arguments, FakeAccount account);
    }

    /** Same accessors as {@code io.github.mcpaimon.mcagents.api.model.AIAccount}. */
    public record FakeAccount(String accountType, String accountUuid) {
    }

    private record SimpleRune(String getSystemCode, String getDisplayName, String getItem) implements Rune {
    }

    private static final UUID PLAYER = UUID.randomUUID();
    private static final UUID IDENTITY = UUID.randomUUID();

    /** A port with one online player wearing one identity. */
    private static class FakePort implements RuneToolPort {
        Optional<ActiveIdentity> identity = Optional.of(new ActiveIdentity(IDENTITY, "warrior"));
        Map<Integer, String> equipped = Map.of(1, "fire", 10, "storm");
        UUID lastIdentityRead;

        @Override
        public boolean isOnlinePlayer(UUID playerUuid) {
            return PLAYER.equals(playerUuid);
        }

        @Override
        public CompletableFuture<Optional<ActiveIdentity>> activeIdentity(UUID playerUuid) {
            return CompletableFuture.completedFuture(PLAYER.equals(playerUuid) ? identity : Optional.empty());
        }

        @Override
        public CompletableFuture<Map<Integer, String>> equippedRunes(UUID identityUuid) {
            lastIdentityRead = identityUuid;
            return CompletableFuture.completedFuture(equipped);
        }

        @Override
        public CompletableFuture<Collection<Rune>> runeTypes() {
            return CompletableFuture.completedFuture(List.of(
                    new SimpleRune("storm", "Storm Rune", null),
                    new SimpleRune("fire", "Fire Rune", null)));
        }

        @Override
        public int slotCount() {
            return 10;
        }

        @Override
        public int ultimateSlot() {
            return 10;
        }
    }

    private static FakeAITool adapt(PluginTool tool) {
        return (FakeAITool) MCAgentsToolAdapter.adapt(FakeAITool.class, tool);
    }

    @Test
    @DisplayName("The adapter forwards every AITool method to the plugin tool")
    void adapterMapsCalls() {
        GetMyRunesTool tool = new GetMyRunesTool(new FakePort());
        FakeAITool proxy = adapt(tool);

        assertEquals("get_my_runes", proxy.getName());
        assertEquals(tool.getDescription(), proxy.getDescription());
        assertEquals(tool.getParametersJsonSchema(), proxy.getParametersJsonSchema());
        assertEquals(tool.getCategories(), proxy.getCategories());
        // Proxy identity: equal to itself, never to another proxy of the same tool.
        Object self = proxy;
        Object other = adapt(tool);
        assertTrue(proxy.equals(self));
        assertFalse(proxy.equals(other));
        assertEquals(System.identityHashCode(proxy), proxy.hashCode());
        assertTrue(proxy.toString().contains("get_my_runes"));

        String result = proxy.execute(Map.of(), new FakeAccount("player", PLAYER.toString())).join();
        assertTrue(result.contains("2 of 10 slots filled"), result);
        assertTrue(result.contains("Slot 1: Fire Rune (fire)"), result);
        assertTrue(result.contains("Slot 10 (ultimate): Storm Rune (storm)"), result);
    }

    @Test
    @DisplayName("The account fields are read reflectively into a caller")
    void callerFromAccount() {
        ToolCaller caller = MCAgentsToolAdapter.toCaller(new FakeAccount("player", PLAYER.toString()));
        assertTrue(caller.isPlayer());
        assertEquals(Optional.of(PLAYER), caller.playerUuid());

        ToolCaller none = MCAgentsToolAdapter.toCaller(null);
        assertFalse(none.isPlayer());
        assertTrue(none.playerUuid().isEmpty());
    }

    @Test
    @DisplayName("Tools refuse anyone who is not an online player")
    void rejectsNonPlayer() {
        FakePort port = new FakePort();
        for (PluginTool tool : List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port))) {
            FakeAITool proxy = adapt(tool);
            String expected = "Error: " + tool.getName() + " is only available to an in-game player.";
            assertEquals(expected, proxy.execute(Map.of(), new FakeAccount("server", PLAYER.toString())).join());
            assertEquals(expected, proxy.execute(Map.of(), new FakeAccount("player", "not-a-uuid")).join());
            assertEquals(expected, proxy.execute(Map.of(),
                    new FakeAccount("player", UUID.randomUUID().toString())).join());
            assertEquals(expected, proxy.execute(null, null).join());
        }
        assertNull(port.lastIdentityRead, "no data may be read for a refused caller");
    }

    @Test
    @DisplayName("Runes are read for the active identity, never the player UUID")
    void readsByIdentity() {
        FakePort port = new FakePort();
        new GetMyRunesTool(port).execute(Map.of(), new ToolCaller("player", PLAYER.toString())).join();
        assertEquals(IDENTITY, port.lastIdentityRead);
    }

    @Test
    @DisplayName("No active identity and the base profession show no runes")
    void noIdentityOrBaseProfession() {
        FakePort port = new FakePort();
        ToolCaller caller = new ToolCaller("player", PLAYER.toString());

        port.identity = Optional.empty();
        assertTrue(new GetMyRunesTool(port).execute(Map.of(), caller).join().contains("not wearing an identity"));

        port.identity = Optional.of(new ActiveIdentity(IDENTITY, "player"));
        assertTrue(new GetMyRunesTool(port).execute(Map.of(), caller).join().contains("cannot equip runes"));
        assertNull(port.lastIdentityRead);
    }

    @Test
    @DisplayName("A failed read answers with an error, not an empty list")
    void failedReadIsAnError() {
        FakePort port = new FakePort() {
            @Override
            public CompletableFuture<Collection<Rune>> runeTypes() {
                return CompletableFuture.failedFuture(new IllegalStateException("down"));
            }
        };
        String result = new ListRuneTypesTool(port)
                .execute(Map.of(), new ToolCaller("player", PLAYER.toString())).join();
        assertEquals(PlayerRuneTool.READ_FAILED, result);
    }

    @Test
    @DisplayName("The rune catalogue is listed sorted by code")
    void listsRuneTypes() {
        String result = new ListRuneTypesTool(new FakePort())
                .execute(Map.of(), new ToolCaller("player", PLAYER.toString())).join();
        assertEquals("Registered rune types (2):\n- fire: Fire Rune\n- storm: Storm Rune", result);
    }

    @Test
    @DisplayName("Every tool has a snake_case name and an object JSON schema")
    void schemaIsValid() {
        FakePort port = new FakePort();
        for (PluginTool tool : List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port))) {
            assertTrue(tool.getName().matches("[a-z]+(_[a-z]+)*"), tool.getName());
            assertFalse(tool.getDescription().isBlank());
            assertFalse(tool.getCategories().isEmpty());
            assertJsonObject(tool.getParametersJsonSchema());
            assertTrue(tool.getParametersJsonSchema().contains("\"type\":\"object\""));
        }
    }

    /**
     * A minimal structural JSON check: an object whose braces, brackets and
     * strings balance. Enough to catch a broken schema literal without a JSON
     * library on the test classpath.
     */
    private static void assertJsonObject(String json) {
        String trimmed = json.trim();
        assertTrue(trimmed.startsWith("{") && trimmed.endsWith("}"), json);
        int depth = 0;
        boolean inString = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (inString) {
                if (c == '\\') {
                    i++;
                } else if (c == '"') {
                    inString = false;
                }
                continue;
            }
            switch (c) {
                case '"' -> inString = true;
                case '{', '[' -> depth++;
                case '}', ']' -> depth--;
                default -> { }
            }
            assertTrue(depth >= 0, json);
            if (depth == 0) {
                assertEquals(trimmed.length() - 1, i, "trailing content in " + json);
            }
        }
        assertFalse(inString, json);
        assertEquals(0, depth, json);
    }
}
