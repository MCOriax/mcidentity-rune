package io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.tools.RuneToolPort;
import org.bukkit.Server;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/**
 * The live server behind the MCAgents rune tools.
 *
 * <p>MCAgents may run a tool on any thread. The worn profession comes from
 * MCIdentity's concurrent session cache and the runes from the asynchronous
 * provider, so nothing here blocks or touches a player off its owning thread.</p>
 *
 * <p>The service is looked up on every call, so a tool called after this plugin
 * disabled answers with an error instead of reading stale state.</p>
 */
public final class BukkitRuneToolPort implements RuneToolPort {

    private final Server server;
    private final Supplier<MCIdentityRuneService> running;

    /**
     * @param server  The running server.
     * @param running The runtime facade, or null while the plugin is not running.
     */
    public BukkitRuneToolPort(Server server, Supplier<MCIdentityRuneService> running) {
        this.server = Objects.requireNonNull(server, "server");
        this.running = Objects.requireNonNull(running, "running");
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        return server.getPlayer(playerUuid) != null;
    }

    @Override
    public Optional<ActiveProfession> activeProfession(UUID playerUuid) {
        return service().activeProfession(playerUuid);
    }

    @Override
    public CompletableFuture<Map<Integer, String>> equippedRunes(UUID playerUuid) {
        return service().provider().getEquippedRunes(playerUuid);
    }

    @Override
    public CompletableFuture<Collection<Rune>> runeTypes() {
        return service().provider().getRunes();
    }

    @Override
    public int slotCount() {
        return RuneGuiLayout.slotCount();
    }

    @Override
    public int ultimateSlot() {
        return RuneGuiLayout.ULTIMATE_SLOT;
    }

    /** The tools turn the exception into their error answer. */
    private MCIdentityRuneService service() {
        MCIdentityRuneService service = running.get();
        if (service == null) {
            throw new IllegalStateException("MCIdentityRune is not running");
        }
        return service;
    }
}
