package io.github.mcoriax.mcidentityrune.common;

import io.github.mcengine.mclibs.common.log.LogDraft;

import java.util.UUID;

/** Says what a change of the runes writes to the log. */
public final class RuneLogEntries {

    private RuneLogEntries() {
    }

    /**
     * Describes a call of the storage.
     *
     * @param method    The function of the storage.
     * @param arguments What it was called with.
     * @param answer    What it answered; null when it answered nothing or failed.
     * @return What changed, or null when the call only reads.
     */
    public static LogDraft describe(String method, Object[] arguments, Object answer) {
        return switch (method) {
            case "createRune" -> LogDraft.audit("rune.created").with("rune", arguments[0]).with("name", arguments[1])
                    .with("result", refused(answer));
            case "renameRune" -> LogDraft.audit("rune.renamed").with("rune", arguments[0]).with("name", arguments[1])
                    .with("result", refused(answer));
            case "deleteRune" -> LogDraft.audit("rune.deleted").with("rune", arguments[0]).with("result", refused(answer));
            case "equipRune" -> LogDraft.activity("rune.equipped").player((UUID) arguments[0]).with("slot", arguments[1])
                    .with("rune", arguments[2]).with("result", refused(answer));
            case "setEquippedRune" -> LogDraft.audit(arguments[2] == null ? "rune.removed" : "rune.set")
                    .player((UUID) arguments[0]).with("slot", arguments[1]).with("rune", arguments[2]);
            default -> null;
        };
    }

    private static String refused(Object answer) {
        return Boolean.FALSE.equals(answer) ? "refused" : null;
    }
}
