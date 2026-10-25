package io.github.mcoriax.mcidentityrune.tools;

import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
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
 * Reports the rune slots of the identity the calling player is wearing.
 *
 * <p>Read-only. The identity is resolved from the caller, so the tool can only
 * ever describe the caller's own active identity.</p>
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
        return "Shows the rune slots of the identity the calling player is currently wearing:"
                + " which rune is equipped in each slot, which slots are still empty, and which slot"
                + " is the ultimate slot. Runes belong to the active MCIdentity identity, so a different"
                + " identity shows different runes. Read-only; takes no arguments.";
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
        return port.activeIdentity(playerUuid).thenCompose(identity -> {
            if (identity.isEmpty()) {
                return CompletableFuture.completedFuture(
                        "You are not wearing an identity right now, so there are no runes to show."
                                + " Choose an identity with MCIdentity first.");
            }
            ActiveIdentity active = identity.get();
            if (active.isBaseProfession()) {
                return CompletableFuture.completedFuture(
                        "Your active identity plays the base '" + ActiveIdentity.BASE_PROFESSION
                                + "' profession, which cannot equip runes. Switch to another identity to use runes.");
            }
            CompletableFuture<Map<Integer, String>> equipped = port.equippedRunes(active.identityUuid());
            // A missing catalogue only costs the display names, not the answer.
            CompletableFuture<Collection<Rune>> types = port.runeTypes()
                    .exceptionally(error -> List.of());
            return equipped.thenCombine(types, (slots, runes) -> format(active, slots, runes));
        });
    }

    /**
     * Formats the slot table for the AI.
     *
     * @param identity The active identity.
     * @param equipped Slot number to rune code.
     * @param runes    The registered rune types, used for display names.
     * @return The text sent back to the AI.
     */
    private String format(ActiveIdentity identity, Map<Integer, String> equipped, Collection<Rune> runes) {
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
        out.append("Runes on your active identity");
        if (identity.professionCode() != null) {
            out.append(" (profession: ").append(identity.professionCode()).append(')');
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
