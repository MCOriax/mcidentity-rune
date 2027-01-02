package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;
import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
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

/** Tests for the MCAgents tools, called the way MCAgents calls them. */
class RuneToolsTest {

    private record SimpleRune(String getSystemCode, String getDisplayName, String getItem) implements Rune {
    }

    private static final UUID PLAYER = UUID.randomUUID();

    /** A port with one online player wearing one profession. */
    static class FakePort implements RuneToolPort {
        Optional<ActiveProfession> worn = Optional.of(new ActiveProfession(PLAYER, "warrior"));
        Map<Integer, String> equipped = Map.of(1, "fire", 10, "storm");
        UUID lastPlayerRead;

        @Override
        public boolean isOnlinePlayer(UUID playerUuid) {
            return PLAYER.equals(playerUuid);
        }

        @Override
        public Optional<ActiveProfession> activeProfession(UUID playerUuid) {
            return PLAYER.equals(playerUuid) ? worn : Optional.empty();
        }

        @Override
        public CompletableFuture<Map<Integer, String>> equippedRunes(UUID playerUuid) {
            lastPlayerRead = playerUuid;
            return CompletableFuture.completedFuture(equipped);
        }

        @Override
        public CompletableFuture<Collection<Rune>> runeTypes() {
            return CompletableFuture.completedFuture(List.of(
                    new SimpleRune("storm", "Storm Rune", null),
                    new SimpleRune("fire", "Fire Rune", null)));
        }

        String changed;

        @Override
        public Optional<UUID> findOnline(String nameOrUuid) {
            return "Alex".equals(nameOrUuid) ? Optional.of(PLAYER) : Optional.empty();
        }

        @Override
        public CompletableFuture<String> changeSlot(UUID playerUuid, int slot, String runeCode) {
            changed = slot + ":" + runeCode;
            return CompletableFuture.completedFuture("done");
        }

        @Override
        public CompletableFuture<Boolean> registerRune(String code, String displayName) {
            return CompletableFuture.completedFuture(true);
        }

        @Override
        public CompletableFuture<Boolean> renameRune(String code, String displayName) {
            return CompletableFuture.completedFuture(false);
        }

        @Override
        public CompletableFuture<Boolean> deleteRune(String code) {
            return CompletableFuture.completedFuture(true);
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

    private static String run(AgentTool tool, String type, String uuid) {
        return tool.execute(Map.of(), new ToolCaller(type, uuid)).join();
    }

    @Test
    @DisplayName("The equipped runes are listed by slot with their display names")
    void listsEquippedRunes() {
        String result = run(new GetMyRunesTool(new FakePort()), "player", PLAYER.toString());
        assertTrue(result.contains("2 of 10 slots filled"), result);
        assertTrue(result.contains("Slot 1: Fire Rune (fire)"), result);
        assertTrue(result.contains("Slot 10 (ultimate): Storm Rune (storm)"), result);
    }

    @Test
    @DisplayName("Tools refuse anyone who is not an online player")
    void rejectsNonPlayer() {
        FakePort port = new FakePort();
        for (AgentTool tool : List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port))) {
            String expected = "Error: " + tool.getName() + " is only available to an in-game player.";
            assertEquals(expected, run(tool, "server", PLAYER.toString()));
            assertEquals(expected, run(tool, "player", "not-a-uuid"));
            assertEquals(expected, run(tool, "player", UUID.randomUUID().toString()));
            assertEquals(expected, run(tool, null, null));
        }
        assertNull(port.lastPlayerRead, "no data may be read for a refused caller");
    }

    @Test
    @DisplayName("Runes are read by the player UUID")
    void readsByPlayer() {
        FakePort port = new FakePort();
        new GetMyRunesTool(port).execute(Map.of(), new ToolCaller("player", PLAYER.toString())).join();
        assertEquals(PLAYER, port.lastPlayerRead);
    }

    @Test
    @DisplayName("No worn profession and the base profession show no runes")
    void noProfessionOrBaseProfession() {
        FakePort port = new FakePort();
        ToolCaller caller = new ToolCaller("player", PLAYER.toString());

        port.worn = Optional.empty();
        assertTrue(new GetMyRunesTool(port).execute(Map.of(), caller).join().contains("not ready yet"));

        port.worn = Optional.of(new ActiveProfession(PLAYER, "player"));
        assertTrue(new GetMyRunesTool(port).execute(Map.of(), caller).join().contains("cannot equip runes"));
        assertNull(port.lastPlayerRead);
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
    @DisplayName("A server that is not running answers with an error")
    void stoppedServerIsAnError() {
        FakePort port = new FakePort() {
            @Override
            public CompletableFuture<Collection<Rune>> runeTypes() {
                throw new IllegalStateException("not running");
            }
        };
        assertEquals(PlayerRuneTool.READ_FAILED,
                run(new ListRuneTypesTool(port), "player", PLAYER.toString()));
    }

    @Test
    @DisplayName("The rune catalogue is listed sorted by code")
    void listsRuneTypes() {
        String result = new ListRuneTypesTool(new FakePort())
                .execute(Map.of(), new ToolCaller("player", PLAYER.toString())).join();
        assertEquals("Registered rune types (2):\n- fire: Fire Rune\n- storm: Storm Rune", result);
    }

    @Test
    @DisplayName("The server gives a rune as a reward by naming the player, and changes wait for a confirmation")
    void serverGivesARune() {
        FakePort port = new FakePort();
        List<AgentTool> tools = RuneAdminTools.all(port);
        assertTrue(tools.stream().allMatch(AgentTool::needsConfirmation));
        AgentTool equip = tools.get(0);
        assertTrue(equip.getCategories().contains(AgentTool.REWARD_CATEGORY));
        assertEquals("done", equip.execute(Map.of("player", "Alex", "slot", 2.0, "code", "fire"), ToolCaller.SERVER).join());
        assertEquals("2:fire", port.changed);
        port.changed = null;
        equip.execute(Map.of("player", "Alex", "slot", 99, "code", "fire"), ToolCaller.SERVER).join();
        equip.execute(Map.of("player", "Nobody", "slot", 1, "code", "fire"), ToolCaller.SERVER).join();
        assertEquals(RuneAdminTool.CHANGE_FAILED, equip.execute(Map.of(), ToolCaller.SERVER).join());
        assertNull(port.changed);
    }

    @Test
    @DisplayName("Every tool has a snake_case name and an object JSON schema")
    void schemaIsValid() {
        FakePort port = new FakePort();
        for (AgentTool tool : List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port))) {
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
