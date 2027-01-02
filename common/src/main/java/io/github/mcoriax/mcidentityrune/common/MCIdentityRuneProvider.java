package io.github.mcoriax.mcidentityrune.common;

import io.github.mcengine.mclibs.api.agent.AgentAccess;
import io.github.mcengine.mclibs.api.agent.AgentsSettings;
import io.github.mcengine.mclibs.api.agent.Modality;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.api.model.Rune;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * The whole API of MCIdentityRune. Get it from Bukkit's services manager under
 * this class.
 *
 * <p>A rune type has a code, a name and an optional item. A player holds runes
 * in numbered slots, keyed by their player UUID, whichever profession they wear.
 * The plugin's menu shows slots 1 to 10, and slot 10 is the ultimate. A rune is
 * only a stored code: MCIdentityRune gives it no effect. Rune codes ignore letter
 * case and are returned in lower case.</p>
 *
 * <p>Every function may be called on any thread and none blocks. A future
 * completes on a storage thread, so go back to the player's thread before you use
 * the server API. When storage fails, a read gives an empty result and logs a
 * warning, and the future of a write fails.</p>
 *
 * <p>These functions check no permission, no worn profession and no slot number,
 * and fire no event. Only the {@code /rune} command does.</p>
 */
public class MCIdentityRuneProvider {

    private final IMCIdentityRuneDB database;
    private final AgentAccess agents;

    /**
     * Creates the provider over a storage backend. Only MCIdentityRune does this.
     * @param database The storage backend.
     * @param agents The {@code agents} block of the settings.
     */
    public MCIdentityRuneProvider(IMCIdentityRuneDB database, AgentAccess agents) {
        this.database = Objects.requireNonNull(database, "database");
        this.agents = Objects.requireNonNull(agents, "agents");
    }

    /**
     * Registers a rune type. A code that already exists is kept as it is.
     * @param systemCode The unique code, not null.
     * @param displayName The name players see, not null.
     * @param item The Base64 item of the type, or null when it has none.
     * @return A future with true when registered, and false when the code already exists. Fails
     *         when storage fails.
     */
    public CompletableFuture<Boolean> createRune(String systemCode, String displayName, String item) {
        return database.createRune(RuneCodes.lower(systemCode), displayName, item);
    }

    /**
     * Changes the display name of a rune type.
     * @param systemCode The rune system code.
     * @param displayName The new display name.
     * @return A future containing false when no type has the code.
     */
    public CompletableFuture<Boolean> renameRune(String systemCode, String displayName) {
        return database.renameRune(RuneCodes.lower(Objects.requireNonNull(systemCode, "systemCode")), displayName);
    }

    /**
     * Deletes a rune type and empties every slot that holds it.
     * @param systemCode The rune system code.
     * @return A future containing false when no type has the code.
     */
    public CompletableFuture<Boolean> deleteRune(String systemCode) {
        return database.deleteRune(RuneCodes.lower(Objects.requireNonNull(systemCode, "systemCode")));
    }

    /**
     * Reads every registered rune type from storage.
     * @return A future with the types, in no fixed order.
     */
    public CompletableFuture<Collection<Rune>> getRunes() {
        return database.getRunes();
    }

    /**
     * Reads the runes a player holds from storage, online or not.
     * @param playerUuid The player's UUID, not null.
     * @return A future with slot number to rune code, empty when the player holds none.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Map<Integer, String>> getEquippedRunes(UUID playerUuid) {
        return database.getEquippedRunes(Objects.requireNonNull(playerUuid, "playerUuid"));
    }

    /**
     * Puts a registered rune into an empty slot. A filled slot is refused, and so is a rune the
     * player holds in another slot.
     * @param playerUuid The player's UUID, not null.
     * @param slot The slot number.
     * @param runeCode The rune code, not null.
     * @return A future with true when the slot now holds the rune, false when it was refused or
     *         the code is not registered. Fails when storage fails.
     * @throws NullPointerException When {@code playerUuid} or {@code runeCode} is null.
     */
    public CompletableFuture<Boolean> equipRune(UUID playerUuid, int slot, String runeCode) {
        return database.equipRune(Objects.requireNonNull(playerUuid, "playerUuid"), slot,
                RuneCodes.lower(Objects.requireNonNull(runeCode, "runeCode")));
    }

    /**
     * Overwrites a slot, or clears it. Give a registered code: what an unregistered one does
     * depends on the storage. Clear a rune from its other slot first: a SQL database refuses the
     * same rune twice.
     * @param playerUuid The player's UUID, not null.
     * @param slot The slot number.
     * @param runeCode The rune code, or null to clear the slot.
     * @return A future that completes once the slot is stored. Fails when storage fails or refuses.
     * @throws NullPointerException When {@code playerUuid} is null.
     */
    public CompletableFuture<Void> setEquippedRune(UUID playerUuid, int slot, String runeCode) {
        return database.setEquippedRune(Objects.requireNonNull(playerUuid, "playerUuid"), slot,
                RuneCodes.lower(runeCode));
    }

    /**
     * Gets the {@code agents} block of the settings as it is written.
     *
     * @return The settings; {@code global} values are not resolved.
     */
    public AgentsSettings getAgentsSettings() {
        return agents.settings();
    }

    /**
     * Gets the model the agent work of this plugin runs on: {@code agents.text}, or the one of
     * MCAgents when it is {@code global}.
     *
     * @return The model, blank when it is global and MCAgents has none.
     */
    public String getAgentsModel() {
        return agents.model(Modality.TEXT);
    }

    /**
     * Gets the API key the agent work of this plugin spends: {@code agents.token}, or the
     * one of MCAgents when it is {@code global}. Never log or show it.
     *
     * @return The key, blank when it is global and MCAgents has none.
     */
    public String getAgentsToken() {
        return agents.token();
    }
}
