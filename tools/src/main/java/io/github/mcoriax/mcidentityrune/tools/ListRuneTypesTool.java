package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Lists the rune types registered on the server, the same catalogue
 * {@code /rune list} shows every player.
 *
 * <p>Read-only, and it reveals nothing about any identity: it says which runes
 * exist, not who holds them.</p>
 */
public final class ListRuneTypesTool extends PlayerRuneTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "list_rune_types";

    /**
     * @param port The server the tool reads from.
     */
    public ListRuneTypesTool(RuneToolPort port) {
        super(port);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Lists every rune type registered on this server, with its code and display name."
                + " Use it to explain what a rune code means or which runes exist. It does not say who"
                + " holds a rune. Read-only; takes no arguments.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return List.of("rune", "server_info");
    }

    @Override
    CompletableFuture<String> executeFor(UUID playerUuid) {
        return port.runeTypes().thenApply(ListRuneTypesTool::format);
    }

    /**
     * Formats the catalogue for the AI, sorted by code.
     * @param runes The registered rune types.
     * @return The text sent back to the AI.
     */
    private static String format(Collection<Rune> runes) {
        List<Rune> sorted = new ArrayList<>();
        for (Rune rune : runes) {
            if (rune != null && rune.getSystemCode() != null) {
                sorted.add(rune);
            }
        }
        if (sorted.isEmpty()) {
            return "No rune types are registered on this server yet.";
        }
        sorted.sort(Comparator.comparing(Rune::getSystemCode));

        StringBuilder out = new StringBuilder("Registered rune types (")
                .append(sorted.size()).append("):");
        for (Rune rune : sorted) {
            out.append("\n- ").append(rune.getSystemCode());
            String name = rune.getDisplayName();
            if (name != null && !name.isBlank()) {
                out.append(": ").append(name);
            }
        }
        return out.toString();
    }
}
