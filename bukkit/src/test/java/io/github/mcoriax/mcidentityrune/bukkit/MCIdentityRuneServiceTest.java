package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.api.IdentitySource;
import io.github.mcoriax.mcidentityrune.api.RuneProvider;
import io.github.mcoriax.mcidentityrune.api.model.ActiveIdentity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * Tests the two rules that make a rune assignment stick.
 *
 * <p>A rune is described everywhere in this repository as a <em>permanent</em>
 * slot assignment, so the cases asserted here are the ones where the write must
 * not happen: a slot that is already filled, and a rune the identity already
 * holds somewhere else.</p>
 *
 * <p>Each case is decided before the change event is fired, which is what makes
 * them testable without a running server — firing the event needs one.</p>
 */
class MCIdentityRuneServiceTest {

    private static final UUID PLAYER = UUID.fromString("00000000-0000-0000-0000-0000000000a1");
    private static final UUID IDENTITY = UUID.fromString("00000000-0000-0000-0000-0000000000b2");

    /**
     * Builds a player the identity source can be asked about.
     *
     * @return The stubbed player.
     */
    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(PLAYER);
        return player;
    }

    /**
     * Builds an identity source reporting one fixed identity.
     *
     * @param profession The profession code the worn identity plays.
     * @return The source under test.
     */
    private static IdentitySource wearing(String profession) {
        ActiveIdentity identity = new ActiveIdentity(IDENTITY, profession);
        return uuid -> Optional.of(identity);
    }

    /**
     * Builds a provider reporting a fixed set of filled slots.
     *
     * @param equipped Slot number to rune code.
     * @return The stubbed provider.
     */
    private static RuneProvider holding(Map<Integer, String> equipped) {
        RuneProvider provider = mock(RuneProvider.class);
        when(provider.getEquippedRunes(any(UUID.class)))
                .thenReturn(CompletableFuture.completedFuture(equipped));
        return provider;
    }

    /**
     * Builds the service under test.
     *
     * @param identitySource The identity lookup.
     * @param provider       The storage facade.
     * @return The service.
     */
    private static MCIdentityRuneService service(IdentitySource identitySource, RuneProvider provider) {
        return new MCIdentityRuneService(mock(Plugin.class), provider, identitySource);
    }

    @Test
    @DisplayName("A filled slot is never replaced, and storage is never written")
    void testOccupiedSlotRefused() {
        RuneProvider provider = holding(Map.of(3, "ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 3, "frost").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.SLOT_OCCUPIED, result);
        verify(provider, never()).setEquippedRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A rune already held in another slot is refused")
    void testDuplicateRuneRefused() {
        RuneProvider provider = holding(Map.of(2, "ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 5, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.DUPLICATE_RUNE, result);
        verify(provider, never()).setEquippedRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A rune already held is refused whatever casing either side was typed in")
    void testDuplicateRuneRefusedAcrossCasing() {
        // A row written before codes were normalised, or edited straight in the
        // database, keeps whatever casing it was given.
        RuneProvider provider = holding(Map.of(2, "Ember"));
        MCIdentityRuneService service = service(wearing("miner"), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 5, "  EMBER ").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.DUPLICATE_RUNE, result);
        verify(provider, never()).setEquippedRune(any(UUID.class), anyInt(), anyString());
    }

    @Test
    @DisplayName("A player wearing no identity is refused before storage is read")
    void testNoIdentityRefused() {
        RuneProvider provider = mock(RuneProvider.class);
        MCIdentityRuneService service = service(uuid -> Optional.empty(), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 1, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.NO_IDENTITY, result);
        verify(provider, never()).getEquippedRunes(any(UUID.class));
    }

    @Test
    @DisplayName("The base profession is refused whatever casing MCIdentity reports it in")
    void testBaseProfessionRefused() {
        RuneProvider provider = mock(RuneProvider.class);
        MCIdentityRuneService service = service(wearing("  PLAYER "), provider);

        MCIdentityRuneService.RuneSetResult result =
                service.setRune(player(), 1, "ember").join();

        assertEquals(MCIdentityRuneService.RuneSetResult.BASE_PROFESSION, result);
        verify(provider, never()).getEquippedRunes(any(UUID.class));
    }
}
