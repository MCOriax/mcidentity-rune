package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Shared gate for the read-only player tools.
 *
 * <p>Every tool here answers for the calling player only and takes no target
 * argument, so it cannot be pointed at somebody else's data. The gate fails
 * closed: a caller that is not an online, in-game player gets an error and no
 * data at all.</p>
 */
abstract class PlayerRuneTool implements AgentTool {

    /**
     * The text sent back when a read fails, so a briefly unreachable database
     * reads as "try again", never as "you have no runes".
     */
    static final String READ_FAILED = "Error: Rune data could not be read right now. Please try again later.";

    private static final String PERMISSION_PREFIX = "mcoriax.mcidentity.rune.tool.";

    /**
     * The server the tool reads from.
     */
    final RuneToolPort port;

    /**
     * @param port The server the tool reads from.
     */
    PlayerRuneTool(RuneToolPort port) {
        this.port = Objects.requireNonNull(port, "port");
    }

    @Override
    public final String getPermission() {
        return PERMISSION_PREFIX + getName();
    }

    @Override
    public final String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";
    }

    @Override
    public final CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        Optional<UUID> player = caller.playerUuid();
        try {
            if (player.isEmpty() || !port.isOnlinePlayer(player.get())) {
                return CompletableFuture.completedFuture(
                        "Error: " + getName() + " is only available to an in-game player.");
            }
            return executeFor(player.get()).exceptionally(error -> READ_FAILED);
        } catch (RuntimeException e) {
            return CompletableFuture.completedFuture(READ_FAILED);
        }
    }

    /**
     * Runs the tool for a verified, online player.
     * @param playerUuid The calling player's UUID.
     * @return A future containing the text sent back to the AI.
     */
    abstract CompletableFuture<String> executeFor(UUID playerUuid);
}
