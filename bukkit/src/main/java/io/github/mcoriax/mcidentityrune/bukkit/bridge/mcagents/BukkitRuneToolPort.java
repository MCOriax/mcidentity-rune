package io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityrune.api.model.ActiveProfession;
import io.github.mcoriax.mcidentityrune.api.model.Rune;
import io.github.mcoriax.mcidentityrune.bukkit.MCIdentityRuneService;
import io.github.mcoriax.mcidentityrune.bukkit.gui.RuneGuiLayout;
import io.github.mcoriax.mcidentityrune.tools.RuneToolPort;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import java.util.stream.Collectors;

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

    /**
     * Writes the runes of any player for an operator, also of an offline one.
     *
     * @param player The player.
     * @return A future with one line for each filled slot.
     */
    public CompletableFuture<String> describe(UUID player) {
        return equippedRunes(player).thenCombine(runeTypes(), (slots, types) -> {
            Map<String, String> names = new HashMap<>();
            types.forEach(type -> names.put(type.getSystemCode().toLowerCase(Locale.ROOT), type.getDisplayName()));
            return slots.isEmpty() ? "No rune slot is filled." : slots.entrySet().stream().sorted(Map.Entry.comparingByKey())
                    .map(slot -> "- Slot " + slot.getKey() + ": " + names.getOrDefault(slot.getValue().toLowerCase(Locale.ROOT), slot.getValue())
                            + " (" + slot.getValue() + ")")
                    .collect(Collectors.joining("\n"));
        });
    }

    @Override
    public Optional<UUID> findOnline(String nameOrUuid) {
        Player player = server.getPlayerExact(nameOrUuid);
        if (player == null) {
            try {
                player = server.getPlayer(UUID.fromString(nameOrUuid));
            } catch (IllegalArgumentException e) {
                return Optional.empty();
            }
        }
        return Optional.ofNullable(player).map(Player::getUniqueId);
    }

    @Override
    public CompletableFuture<String> changeSlot(UUID playerUuid, int slot, String runeCode) {
        Player player = server.getPlayer(playerUuid);
        if (player == null) {
            return CompletableFuture.completedFuture("Error: that player is not online.");
        }
        return service().setRuneOf(player, slot, runeCode);
    }

    @Override
    public CompletableFuture<Boolean> registerRune(String code, String displayName) {
        return service().provider().createRune(code, displayName, null);
    }

    @Override
    public CompletableFuture<Boolean> renameRune(String code, String displayName) {
        return service().provider().renameRune(code, displayName);
    }

    @Override
    public CompletableFuture<Boolean> deleteRune(String code) {
        return service().provider().deleteRune(code);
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
