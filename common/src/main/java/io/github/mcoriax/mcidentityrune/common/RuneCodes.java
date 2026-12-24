package io.github.mcoriax.mcidentityrune.common;

import java.util.Locale;

/** How a rune code is written in storage. */
final class RuneCodes {

    private RuneCodes() {
    }

    /**
     * Lower-cases a code.
     * @param code The code, or null.
     * @return The code in lower case, or null.
     */
    static String lower(String code) {
        return code == null ? null : code.toLowerCase(Locale.ROOT);
    }
}
