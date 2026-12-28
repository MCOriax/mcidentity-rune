package io.github.mcoriax.mcidentityrune.bukkit.commands;

import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import io.github.mcoriax.mcidentityrune.bukkit.tabcompleter.MCIdentityRuneTabCompleter;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests that every {@code /rune} subcommand is gated by its own node.
 *
 * <p>The cases asserted are the refusals: a sender without the node must never
 * reach the handler, and tab completion must not offer what the command would
 * refuse. One case asserts the opposite — that a subcommand's own node is enough,
 * without the {@code .admin} parent.</p>
 */
class MCIdentityRuneCommandPermissionTest {

    /**
     * Builds a player holding exactly the given nodes.
     *
     * @param nodes The nodes the player holds.
     * @return The stubbed player.
     */
    private static Player holding(String... nodes) {
        Set<String> granted = Set.of(nodes);
        Player player = mock(Player.class);
        when(player.hasPermission(anyString())).thenAnswer(call -> granted.contains(call.getArgument(0)));
        return player;
    }

    /**
     * Runs {@code /rune} with the given arguments.
     *
     * @param service The runtime facade the command uses.
     * @param sender  The sender.
     * @param args    The arguments.
     * @return What the executor returned.
     */
    private static boolean run(MCIdentityRuneService service, CommandSender sender, String... args) {
        return new MCIdentityRuneCommand(service, mock(PlatformScheduler.class))
                .onCommand(sender, mock(Command.class), "rune", args);
    }

    @Test
    @DisplayName("/rune list without its node never reads the registry")
    void testListRefusedWithoutNode() {
        MCIdentityRuneService service = mock(MCIdentityRuneService.class);
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        when(service.provider()).thenReturn(provider);

        assertTrue(run(service, holding(), "list"));
        verify(provider, never()).getRunes();
    }

    @Test
    @DisplayName("/rune register without its node never writes the registry")
    void testRegisterRefusedWithoutNode() {
        MCIdentityRuneService service = mock(MCIdentityRuneService.class);
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        when(service.provider()).thenReturn(provider);

        assertTrue(run(service, holding(Permissions.ADMIN), "register", "ember", "Ember"));
        verify(provider, never()).createRune(anyString(), anyString(), any());
    }

    @Test
    @DisplayName("/rune set and /rune clear without their nodes never resolve a profession")
    void testSlotChangesRefusedWithoutNode() {
        MCIdentityRuneService service = mock(MCIdentityRuneService.class);
        Player player = holding(Permissions.CLEAR);

        assertTrue(run(service, player, "set", "1", "ember"));
        assertTrue(run(service, holding(Permissions.SET), "clear", "1"));
        verify(service, never()).activeProfession(any());
    }

    @Test
    @DisplayName("/rune set needs only its own node, not the admin parent")
    void testSetAllowedWithOwnNode() {
        MCIdentityRuneService service = mock(MCIdentityRuneService.class);
        Player player = holding(Permissions.SET);
        UUID uuid = UUID.randomUUID();
        when(player.getUniqueId()).thenReturn(uuid);

        assertTrue(run(service, player, "set", "1", "ember"));
        verify(service).activeProfession(uuid);
    }

    @Test
    @DisplayName("/rune help names only the commands the sender holds")
    void testHelpHidesRefusedSubcommands() {
        Player player = holding(Permissions.USE, Permissions.LIST);

        assertTrue(run(mock(MCIdentityRuneService.class), player, "help"));
        verify(player).sendMessage(contains("/rune list"));
        verify(player, never()).sendMessage(contains("/rune register"));
        verify(player, never()).sendMessage(contains("/rune set"));
        verify(player, never()).sendMessage(contains("/rune clear"));
        verify(player, never()).sendMessage(contains("version"));
    }

    @Test
    @DisplayName("Tab completion offers only the subcommands the sender holds")
    void testTabCompletionHidesRefusedSubcommands() {
        MCIdentityRuneTabCompleter completer = new MCIdentityRuneTabCompleter();
        Command command = mock(Command.class);

        assertEquals(List.of("list"),
                completer.onTabComplete(holding(Permissions.LIST), command, "rune", new String[]{""}));
        assertEquals(List.of(),
                completer.onTabComplete(holding(Permissions.SET), command, "rune", new String[]{"clear", ""}));
        assertEquals("1",
                completer.onTabComplete(holding(Permissions.CLEAR), command, "rune", new String[]{"clear", ""})
                        .get(0));
    }
}
