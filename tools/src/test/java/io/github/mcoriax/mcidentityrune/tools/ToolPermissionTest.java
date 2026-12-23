package io.github.mcoriax.mcidentityrune.tools;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Proves the nodes the tools ask for, which server owners grant by name. */
class ToolPermissionTest {

    private final RuneToolPort port = new RuneToolsTest.FakePort();

    @Test
    void getMyRunesHasItsOwnNode() {
        assertEquals("mcoriax.mcidentity.rune.tool.get_my_runes", new GetMyRunesTool(port).getPermission());
    }

    @Test
    void listRuneTypesHasItsOwnNode() {
        assertEquals("mcoriax.mcidentity.rune.tool.list_rune_types", new ListRuneTypesTool(port).getPermission());
    }
}
