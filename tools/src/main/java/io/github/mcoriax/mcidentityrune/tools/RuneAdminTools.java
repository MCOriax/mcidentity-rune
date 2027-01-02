package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcengine.mclibs.api.agent.AgentTool;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/** The operator tools: equip and clear a rune of a player, and register, rename and delete rune types. */
public final class RuneAdminTools {

    private static final String PLAYER = "\"player\":{\"type\":\"string\",\"description\":\"Name or UUID of an online player\"}";
    private static final String SLOT = "\"slot\":{\"type\":\"integer\",\"minimum\":1}";
    private static final String CODE = "\"code\":{\"type\":\"string\",\"description\":\"Rune code\"}";
    private static final String NAME = "\"name\":{\"type\":\"string\",\"description\":\"Display name\"}";

    private RuneAdminTools() {
    }

    /**
     * @param port The server the tools change.
     * @return Every operator tool.
     */
    public static List<AgentTool> all(RuneToolPort port) {
        return List.of(
                new RuneAdminTool("equip_rune", "Gives a player a rune: equips it into an empty rune slot, permanently.",
                        schema(PLAYER + "," + SLOT + "," + CODE, "\"player\",\"slot\",\"code\""),
                        List.of("rune", AgentTool.REWARD_CATEGORY),
                        arguments -> change(port, arguments, text(arguments, "code"))),
                new RuneAdminTool("clear_rune_slot", "Empties a rune slot of a player.",
                        schema(PLAYER + "," + SLOT, "\"player\",\"slot\""), List.of("rune"),
                        arguments -> change(port, arguments, null)),
                new RuneAdminTool("register_rune", "Registers a new rune type.",
                        schema(CODE + "," + NAME, "\"code\",\"name\""), List.of("rune"),
                        arguments -> done(port.registerRune(text(arguments, "code"), text(arguments, "name")),
                                "Registered the rune type.", "Error: a rune type with that code already exists.")),
                new RuneAdminTool("rename_rune", "Changes the display name of a rune type. The code stays.",
                        schema(CODE + "," + NAME, "\"code\",\"name\""), List.of("rune"),
                        arguments -> done(port.renameRune(text(arguments, "code"), text(arguments, "name")),
                                "Renamed the rune type.", "Error: no rune type has that code.")),
                new RuneAdminTool("delete_rune", "Deletes a rune type and empties every slot that holds it.",
                        schema(CODE, "\"code\""), List.of("rune"),
                        arguments -> done(port.deleteRune(text(arguments, "code")),
                                "Deleted the rune type.", "Error: no rune type has that code.")));
    }

    private static CompletableFuture<String> change(RuneToolPort port, Map<String, Object> arguments, String code) {
        UUID player = port.findOnline(text(arguments, "player")).orElse(null);
        if (player == null) {
            return CompletableFuture.completedFuture("Error: that player is not online.");
        }
        int slot;
        try {
            slot = Integer.parseInt(text(arguments, "slot").replaceFirst("\\.0$", ""));
        } catch (NumberFormatException e) {
            slot = 0;
        }
        if (slot < 1 || slot > port.slotCount()) {
            return CompletableFuture.completedFuture("Error: slot must be between 1 and " + port.slotCount() + ".");
        }
        return port.changeSlot(player, slot, code);
    }

    private static CompletableFuture<String> done(CompletableFuture<Boolean> change, String yes, String no) {
        return change.thenApply(changed -> changed ? yes : no);
    }

    /** A missing argument throws, which the tool answers with its error. */
    private static String text(Map<String, Object> arguments, String name) {
        String value = String.valueOf(arguments.get(name)).trim();
        if (arguments.get(name) == null || value.isEmpty()) {
            throw new IllegalArgumentException("missing " + name);
        }
        return value;
    }

    private static String schema(String properties, String required) {
        return "{\"type\":\"object\",\"properties\":{" + properties + "},\"required\":[" + required
                + "],\"additionalProperties\":false}";
    }
}
