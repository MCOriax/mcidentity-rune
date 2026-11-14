package io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.AbstractMCIdentityRunePlugin;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;
import io.github.mcoriax.mcidentityrune.tools.RuneToolPort;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The live server behind the MCAgents rune tools.
 *
 * <p>MCAgents may run a tool on any thread. The worn profession is therefore
 * read on the player's own thread through {@link Schedulers#runForEntity}, which
 * is where every listener already reads it, and the rune reads go through the
 * plugin's asynchronous provider. Nothing here blocks or touches a player off
 * its owning thread.</p>
 *
 * <p>The service is looked up on every call, so a tool called after this plugin
 * disabled answers with an error instead of reading stale state.</p>
 */
final class BukkitRuneToolPort implements RuneToolPort {

    private final AbstractMCIdentityRunePlugin plugin;

    /**
     * @param plugin This plugin.
     */
    BukkitRuneToolPort(AbstractMCIdentityRunePlugin plugin) {
        this.plugin = Objects.requireNonNull(plugin, "plugin");
    }

    @Override
    public boolean isOnlinePlayer(UUID playerUuid) {
        return playerUuid != null && plugin.getServer().getPlayer(playerUuid) != null;
    }

    @Override
    public CompletableFuture<Optional<ActiveProfession>> activeProfession(UUID playerUuid) {
        MCIdentityRuneService service = plugin.getRuneService();
        Player player = playerUuid == null ? null : plugin.getServer().getPlayer(playerUuid);
        if (service == null || player == null) {
            return CompletableFuture.completedFuture(Optional.empty());
        }
        CompletableFuture<Optional<ActiveProfession>> result = new CompletableFuture<>();
        Schedulers.runForEntity(player, () -> {
            try {
                result.complete(service.activeProfession(player));
            } catch (RuntimeException e) {
                result.complete(Optional.empty());
            }
        }, () -> result.complete(Optional.empty()));
        return result;
    }

    @Override
    public CompletableFuture<Map<Integer, String>> equippedRunes(UUID playerUuid) {
        MCIdentityRuneService service = plugin.getRuneService();
        if (service == null) {
            return notRunning();
        }
        return service.provider().getEquippedRunes(playerUuid);
    }

    @Override
    public CompletableFuture<Collection<Rune>> runeTypes() {
        MCIdentityRuneService service = plugin.getRuneService();
        if (service == null) {
            return notRunning();
        }
        return service.provider().getRunes();
    }

    @Override
    public int slotCount() {
        return RuneGuiLayout.slotCount();
    }

    @Override
    public int ultimateSlot() {
        return RuneGuiLayout.ULTIMATE_SLOT;
    }

    /**
     * A read made while the plugin is not running.
     * @param <T> The result type.
     * @return A future failed with the reason.
     */
    private static <T> CompletableFuture<T> notRunning() {
        return CompletableFuture.failedFuture(new IllegalStateException("MCIdentityRune is not running"));
    }
}
