package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcengine.mclibs.bukkit.message.PlayerAlerts;
import io.github.mcengine.mclibs.bukkit.scheduler.PlatformScheduler;
import io.github.mcoriax.mcidentityrune.common.MCIdentityRuneProvider;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.PluginManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * Tests the two rules that make a rune assignment stick.
 *
 * <p>A rune is described everywhere in this repository as a <em>permanent</em>
 * slot assignment, so the cases asserted here are the ones where the write must
 * not happen: a slot that is already filled, and a rune the player already
 * holds somewhere else.</p>
 *
 * <p>Each case is decided before the change event is fired, which is what makes
 * them testable without a running server — firing the event needs one.</p>
 */
class MCIdentityRuneServiceTest {

    private final PlayerAlerts alerts = mock(PlayerAlerts.class);

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");

    /**
     * Builds a player the profession lookup can be asked about.
     *
     * @return The stubbed player.
     */
    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER);
        return player;
    }

    /**
     * Builds a lookup reporting one fixed worn profession.
     *
     * @param profession The profession code the player wears.
     * @return The lookup.
     */
    private static Function<UUID, Optional<String>> wearing(String profession) {
        return uuid -> PLAYER.equals(uuid) ? Optional.of(profession) : Optional.empty();
    }

    /**
     * Builds a provider reporting a fixed set of filled slots.
     *
     * @param equipped Slot number to rune code.
     * @return The stubbed provider.
     */
    private static MCIdentityRuneProvider holding(Map<Integer, String> equipped) {
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        when(provider.getEquippedRunes(any(UUID.class)))
                .thenReturn(CompletableFuture.completedFuture(equipped));
        return provider;
    }

    /**
     * Builds the service under test.
     *
     * @param wornProfession The worn profession lookup.
     * @param provider       The storage facade.
     * @return The service.
     */
    private static MCIdentityRuneService service(Function<UUID, Optional<String>> wornProfession,
                                                 MCIdentityRuneProvider provider) {
        return new MCIdentityRuneService(mock(PlatformScheduler.class), provider, wornProfession, mock(PlayerAlerts.class));
    }

    /**
     * Runs a slot change to its end: the scheduler runs at once and no listener cancels.
     *
     * @param change The change to make.
     */
    private static void onServer(Consumer<PlatformScheduler> change) {
        PlatformScheduler scheduler = mock(PlatformScheduler.class);
        doAnswer(call -> {
            call.<Runnable>getArgument(1).run();
            return null;
        }).when(scheduler).runForEntity(any(), any(), any());
        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getPluginManager).thenReturn(mock(PluginManager.class));
            change.accept(scheduler);
        }
    }

    @Test
    @DisplayName("Two changes at once never both write")
    void testConcurrentChangesWriteOnce() {
        CompletableFuture<Map<Integer, String>> slots = new CompletableFuture<>();
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        when(provider.getEquippedRunes(PLAYER)).thenReturn(slots);
        when(provider.equipRune(any(), anyInt(), any())).thenReturn(CompletableFuture.completedFuture(true));

        onServer(scheduler -> {
            MCIdentityRuneService service = new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts);
            var first = service.setRune(player(), 3, "ember");
            var second = service.setRune(player(), 3, "frost");
            slots.complete(Map.of());

            assertEquals(MCIdentityRuneService.RuneSetResult.SET, first.join());
            assertEquals(MCIdentityRuneService.RuneSetResult.CHANGE_PENDING, second.join());
            assertEquals(MCIdentityRuneService.RuneSetResult.SET, service.setRune(player(), 4, "frost").join(),
                    "the next change is taken once the first is stored");
        });
    }

    @Test
    @DisplayName("A rune that was not stored is not reported as equipped")
    void testUnstoredRuneIsReported() {
        MCIdentityRuneProvider provider = holding(Map.of());
        when(provider.equipRune(any(), anyInt(), any())).thenReturn(CompletableFuture.completedFuture(false));

        onServer(scheduler -> assertEquals(MCIdentityRuneService.RuneSetResult.NOT_STORED,
                new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts)
                        .setRune(player(), 3, "unregistered").join()));
    }

    @Test
    @DisplayName("A failed write is reported, and the next change is taken")
    void testFailedWriteIsReported() {
        MCIdentityRuneProvider provider = holding(Map.of(3, "ember"));
        when(provider.setEquippedRune(PLAYER, 3, null))
                .thenReturn(CompletableFuture.failedFuture(new IllegalStateException("down")))
                .thenReturn(CompletableFuture.completedFuture(null));

        onServer(scheduler -> {
            MCIdentityRuneService service = new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts);
            assertEquals(MCIdentityRuneService.RuneSetResult.STORAGE_FAILED, service.setRune(player(), 3, null).join());
            assertEquals(MCIdentityRuneService.RuneSetResult.CLEARED, service.setRune(player(), 3, null).join());
        });
    }

    @Test
    @DisplayName("A slot another server filled first is reported as filled")
    void testSlotFilledByAnotherServer() {
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        when(provider.getEquippedRunes(PLAYER)).thenReturn(CompletableFuture.completedFuture(Map.of()))
                .thenReturn(CompletableFuture.completedFuture(Map.of(3, "ember")));
        when(provider.equipRune(any(), anyInt(), any())).thenReturn(CompletableFuture.completedFuture(false));

        onServer(scheduler -> assertEquals(MCIdentityRuneService.RuneSetResult.SLOT_OCCUPIED,
                new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts)
                        .setRune(player(), 3, "frost").join()));
    }

    @Test
    @DisplayName("Clearing a slot skips the rules and ends the change")
    void testClear() {
        MCIdentityRuneProvider provider = holding(Map.of(3, "ember"));
        when(provider.setEquippedRune(PLAYER, 3, null)).thenReturn(CompletableFuture.completedFuture(null));

        onServer(scheduler -> {
            MCIdentityRuneService service = new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts);
            assertEquals(MCIdentityRuneService.RuneSetResult.CLEARED, service.setRune(player(), 3, null).join());
            assertEquals(MCIdentityRuneService.RuneSetResult.CLEARED, service.setRune(player(), 3, null).join());
        });
    }

    @Test
    @DisplayName("A filled slot is never replaced, and storage is never written")
    void testOccupiedSlotRefused() {
        MCIdentityRuneProvider provider = holding(Map.of(3, "ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 3, "frost").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.SLOT_OCCUPIED, result);
        verify(provider, never()).equipRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A rune already held in another slot is refused")
    void testDuplicateRuneRefused() {
        MCIdentityRuneProvider provider = holding(Map.of(2, "ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 5, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.DUPLICATE_RUNE, result);
        verify(provider, never()).equipRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A rune already held is refused whatever casing either side was typed in")
    void testDuplicateRuneRefusedAcrossCasing() {
        // A row written before codes were normalised, or edited straight in the
        // database, keeps whatever casing it was given.
        MCIdentityRuneProvider provider = holding(Map.of(2, "Ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 5, "  EMBER ").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.DUPLICATE_RUNE, result);
        verify(provider, never()).equipRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A player wearing no profession is refused before storage is read")
    void testNoProfessionRefused() {
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        MCIdentityRuneService service = service(uuid -> Optional.empty(), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 1, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.NO_PROFESSION, result);
        verify(provider, never()).getEquippedRunes(any(UUID.class));
    }

    @Test
    @DisplayName("The base profession is refused whatever casing MCIdentity reports it in")
    void testBaseProfessionRefused() {
        MCIdentityRuneProvider provider = mock(MCIdentityRuneProvider.class);
        MCIdentityRuneService service = service(wearing("  PLAYER "), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 1, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.BASE_PROFESSION, result);
        verify(provider, never()).getEquippedRunes(any(UUID.class));
    }

    @Test
    @DisplayName("A player is told what somebody else did to their runes, and nothing about a refusal")
    void testAChangeBySomebodyElseIsTold() {
        MCIdentityRuneProvider provider = holding(Map.of(3, "ember"));
        when(provider.equipRune(any(), anyInt(), any())).thenReturn(CompletableFuture.completedFuture(true));
        when(provider.setEquippedRune(PLAYER, 3, null)).thenReturn(CompletableFuture.completedFuture(null));

        onServer(scheduler -> {
            MCIdentityRuneService service = new MCIdentityRuneService(scheduler, provider, wearing("miner"), alerts);
            service.setRuneOf(player(), 3, "frost").join();
            verifyNoInteractions(alerts);

            service.setRuneOf(player(), 4, "frost").join();
            verify(alerts).good(PLAYER, "rune_changed", "You got the rune frost in rune slot 4.");
            service.setRuneOf(player(), 3, null).join();
            verify(alerts).warning(PLAYER, "rune_changed", "Your rune slot 3 was emptied.");
        });
    }
}
