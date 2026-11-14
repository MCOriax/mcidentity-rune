package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Reports the calling player's own rune slots.
 *
 * <p>Read-only. The player is resolved from the caller, so the tool can only
 * ever describe the caller's own worn profession.</p>
 */
public final class GetMyRunesTool extends PlayerRuneTool {

    /**
     * The name the AI calls this tool by.
     */
    public static final String NAME = "get_my_runes";

    /**
     * @param port The server the tool reads from.
     */
    public GetMyRunesTool(RuneToolPort port) {
        super(port);
    }

    @Override
    public String getName() {
        return NAME;
    }

    @Override
    public String getDescription() {
        return "Shows the calling player's rune slots: which rune is equipped in each slot,"
                + " which slots are still empty, and which slot is the ultimate slot. Runes belong"
                + " to the player, with the MCIdentity profession they wear. Read-only; takes no arguments.";
    }

    @Override
    public String getParametersJsonSchema() {
        return "{\"type\":\"object\",\"properties\":{},\"additionalProperties\":false}";
    }

    @Override
    public List<String> getCategories() {
        return List.of("rune", "player_info");
    }

    @Override
    CompletableFuture<String> executeFor(UUID playerUuid) {
        return port.activeProfession(playerUuid).thenCompose(worn -> {
            if (worn.isEmpty()) {
                return CompletableFuture.completedFuture(
                        "You are not wearing a profession right now, so there are no runes to show."
                                + " Choose a profession with MCIdentity first.");
            }
            ActiveProfession active = worn.get();
            if (active.isBaseProfession()) {
                return CompletableFuture.completedFuture(
                        "You wear the base '" + ActiveProfession.BASE_PROFESSION
                                + "' profession, which cannot equip runes. Wear another profession to use runes.");
            }
            CompletableFuture<Map<Integer, String>> equipped = port.equippedRunes(active.playerUuid());
            // A missing catalogue only costs the display names, not the answer.
            CompletableFuture<Collection<Rune>> types = port.runeTypes()
                    .exceptionally(error -> List.of());
            return equipped.thenCombine(types, (slots, runes) -> format(active, slots, runes));
        });
    }

    /**
     * Formats the slot table for the AI.
     *
     * @param worn The worn profession.
     * @param equipped Slot number to rune code.
     * @param runes    The registered rune types, used for display names.
     * @return The text sent back to the AI.
     */
    private String format(ActiveProfession worn, Map<Integer, String> equipped, Collection<Rune> runes) {
        Map<String, String> names = new HashMap<>();
        for (Rune rune : runes) {
            if (rune != null && rune.getSystemCode() != null) {
                names.put(rune.getSystemCode().toLowerCase(Locale.ROOT), rune.getDisplayName());
            }
        }

        int slotCount = port.slotCount();
        int ultimate = port.ultimateSlot();
        int filled = 0;
        List<String> lines = new ArrayList<>();
        List<String> empty = new ArrayList<>();
        for (int slot = 1; slot <= slotCount; slot++) {
            String label = slot == ultimate ? "Slot " + slot + " (ultimate)" : "Slot " + slot;
            String code = equipped.get(slot);
            if (code == null || code.isBlank()) {
                empty.add(label);
                continue;
            }
            filled++;
            String name = names.get(code.trim().toLowerCase(Locale.ROOT));
            lines.add("- " + label + ": " + (name == null || name.isBlank() ? code : name + " (" + code + ")"));
        }

        StringBuilder out = new StringBuilder();
        out.append("Your runes");
        if (worn.professionCode() != null) {
            out.append(" (profession: ").append(worn.professionCode()).append(')');
        }
        out.append(": ").append(filled).append(" of ").append(slotCount).append(" slots filled.\n");
        for (String line : lines) {
            out.append(line).append('\n');
        }
        if (!empty.isEmpty()) {
            out.append("Empty: ").append(String.join(", ", empty)).append(".\n");
        }
        out.append("Rune assignments are permanent: an empty slot can be filled once, and only an"
                + " administrator can clear a slot.");
        return out.toString();
    }
}
