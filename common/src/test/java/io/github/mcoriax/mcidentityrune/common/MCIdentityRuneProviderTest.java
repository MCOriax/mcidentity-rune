package io.github.mcoriax.mcidentityrune.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MCIdentityRuneProviderTest {

    private static final Path SOURCE = Path.of(
            "src/main/java/io/github/mcoriax/mcidentityrune/common/MCIdentityRuneProvider.java");
    private static final Pattern WORK = Pattern.compile(
            "\\bfor \\(|\\bwhile \\(|\\.stream\\(\\)|\\bsynchronized\\b|new Thread|static [^;(]*\\binstance\\b");

    @Test
    void theProviderIsOnlyAnApiFile() throws IOException {
        assertFalse(WORK.matcher(Files.readString(SOURCE)).find(),
                "MCIdentityRuneProvider only calls other classes; move the work to one of them");
    }

    @Test
    void codesReachStorageInLowerCase() {
        IMCIdentityRuneDB database = mock(IMCIdentityRuneDB.class);
        UUID player = UUID.randomUUID();
        MCIdentityRuneProvider provider = new MCIdentityRuneProvider(database,
                new AgentAccess(new AgentsSettings(null, null), Optional::empty));

        provider.equipRune(player, 1, "EmBer");
        provider.setEquippedRune(player, 1, null);

        verify(database).equipRune(player, 1, "ember");
        verify(database).setEquippedRune(player, 1, null);
    }
}
