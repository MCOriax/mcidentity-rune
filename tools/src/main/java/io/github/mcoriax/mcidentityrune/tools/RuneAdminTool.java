package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;
import io.github.mcengine.mclibs.api.agent.ToolCaller;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;

/**
 * An operator tool that changes runes. It always waits for a confirmation, and its node is an operator node.
 * It takes the player as an argument, so the server can run it as a reward.
 */
final class RuneAdminTool implements AgentTool {

    static final String CHANGE_FAILED = "Error: Rune data could not be changed right now.";

    private final String name;
    private final String description;
    private final String schema;
    private final List<String> categories;
    private final Function<Map<String, Object>, CompletableFuture<String>> action;

    RuneAdminTool(String name, String description, String schema, List<String> categories,
                  Function<Map<String, Object>, CompletableFuture<String>> action) {
        this.name = name;
        this.description = description;
        this.schema = schema;
        this.categories = categories;
        this.action = action;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public String getParametersJsonSchema() {
        return schema;
    }

    @Override
    public List<String> getCategories() {
        return categories;
    }

    @Override
    public String getPermission() {
        return "mcoriax.mcidentity.rune.tool." + name;
    }

    @Override
    public boolean needsConfirmation() {
        return true;
    }

    @Override
    public CompletableFuture<String> execute(Map<String, Object> arguments, ToolCaller caller) {
        try {
            return action.apply(arguments).exceptionally(error -> CHANGE_FAILED);
        } catch (RuntimeException e) {
            return CompletableFuture.completedFuture(CHANGE_FAILED);
        }
    }
}
