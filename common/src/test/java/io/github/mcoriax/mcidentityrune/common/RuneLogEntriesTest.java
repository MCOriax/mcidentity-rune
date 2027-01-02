package io.github.mcoriax.mcidentityrune.common;

import io.github.mcengine.mclibs.api.log.LogEntry;
import io.github.mcengine.mclibs.common.log.PluginLog;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks which changes reach the log, and that nothing secret does. */
class RuneLogEntriesTest {

    private static final UUID PLAYER = new UUID(0, 1);

    private final List<String> written = new ArrayList<>();
    private final IMCIdentityRuneDB storage = PluginLog.to(this::write).observe(IMCIdentityRuneDB.class, fake(), RuneLogEntries::describe);
    private Object answer;

    @Test
    void changesAreWrittenAndReadsAreNot() {
        answer = true;
        storage.createRune("might", "Might", "SECRET");
        answer = false;
        storage.equipRune(PLAYER, 2, "might");
        answer = true;
        storage.equipRune(PLAYER, 2, "might");
        answer = null;
        storage.setEquippedRune(PLAYER, 2, "might");
        storage.setEquippedRune(PLAYER, 2, null);
        answer = false;
        storage.renameRune("might", "Power");
        answer = true;
        storage.deleteRune("might");
        answer = Map.of();
        storage.getEquippedRunes(PLAYER);

        assertEquals(String.join("\n",
            "rune.created {rune=might, name=Might, result=done}",
            "rune.equipped player {slot=2, rune=might, result=refused}",
            "rune.equipped player {slot=2, rune=might, result=done}",
            "rune.set player {slot=2, rune=might, result=done}",
            "rune.removed player {slot=2, result=done}",
            "rune.renamed {rune=might, name=Power, result=refused}",
            "rune.deleted {rune=might, result=done}"), String.join("\n", written));
    }

    /** A storage that answers every call with {@link #answer}. */
    private IMCIdentityRuneDB fake() {
        return (IMCIdentityRuneDB) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[]{IMCIdentityRuneDB.class},
            (proxy, method, arguments) -> method.getReturnType() == CompletableFuture.class
                ? CompletableFuture.completedFuture(answer) : answer);
    }

    private void write(LogEntry entry) {
        String player = PLAYER.equals(entry.playerId()) ? " player" : "";
        written.add(entry.type() + player + " " + entry.attributes());
    }
}
