package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentityprofessions.common.MCIdentityProfessionsProvider;
import org.bukkit.plugin.Plugin;

import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;

/**
 * Chooses how the worn profession is read. MCIdentityProfessions is optional,
 * so its classes are only touched when it is installed.
 */
final class ProfessionLookup {

    /** The code of a loaded player on a server without professions: no profession, and not the base one. */
    static final String NONE = "";

    private ProfessionLookup() {
    }

    /**
     * @param plugin   The plugin asking.
     * @param identity The core, which knows whether a player is loaded.
     * @return Reads, from RAM, the profession code of a loaded player; empty means show and write nothing.
     */
    static Function<UUID, Optional<String>> create(Plugin plugin, MCIdentityProvider identity) {
        if (plugin.getServer().getPluginManager().getPlugin("MCIdentityProfessions") == null) {
            return uuid -> identity.isLoaded(uuid) ? Optional.of(NONE) : Optional.empty();
        }
        // Installed but not started: refuse rather than lift the profession rule.
        MCIdentityProfessionsProvider professions =
                plugin.getServer().getServicesManager().load(MCIdentityProfessionsProvider.class);
        if (professions == null) {
            return uuid -> Optional.empty();
        }
        // A loaded player without an identity key has no profession, which is not the same as not loaded.
        return uuid -> professions.getActiveProfession(uuid).or(() ->
                identity.isLoaded(uuid) && identity.getSession(uuid).isEmpty() ? Optional.of(NONE) : Optional.empty());
    }
}
