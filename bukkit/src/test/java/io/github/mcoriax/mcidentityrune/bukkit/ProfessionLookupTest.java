package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentity.api.model.IdentitySession;
import io.github.mcoriax.mcidentity.common.MCIdentityProvider;
import io.github.mcoriax.mcidentityprofessions.common.MCIdentityProfessionsProvider;
import org.bukkit.Server;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.ServicesManager;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** The worn profession rule applies only where MCIdentityProfessions is installed. */
class ProfessionLookupTest {

    private static final UUID PLAYER = UUID.randomUUID();

    private final Plugin plugin = mock(Plugin.class);
    private final Server server = mock(Server.class);
    private final PluginManager plugins = mock(PluginManager.class);
    private final ServicesManager services = mock(ServicesManager.class);
    private final MCIdentityProvider identity = mock(MCIdentityProvider.class);

    ProfessionLookupTest() {
        when(plugin.getServer()).thenReturn(server);
        when(server.getPluginManager()).thenReturn(plugins);
        when(server.getServicesManager()).thenReturn(services);
    }

    @Test
    void withoutProfessionsALoadedPlayerMayUseRunes() {
        assertEquals(Optional.empty(), ProfessionLookup.create(plugin, identity).apply(PLAYER));

        when(identity.getSession(PLAYER)).thenReturn(Optional.of(mock(IdentitySession.class)));

        assertEquals(Optional.of(ProfessionLookup.NONE), ProfessionLookup.create(plugin, identity).apply(PLAYER));
    }

    @Test
    void withProfessionsTheWornOneIsRead() {
        when(plugins.getPlugin("MCIdentityProfessions")).thenReturn(mock(Plugin.class));
        assertEquals(Optional.empty(), ProfessionLookup.create(plugin, identity).apply(PLAYER));

        MCIdentityProfessionsProvider professions = mock(MCIdentityProfessionsProvider.class);
        when(professions.getActiveProfession(PLAYER)).thenReturn(Optional.of("miner"));
        when(services.load(MCIdentityProfessionsProvider.class)).thenReturn(professions);

        assertEquals(Optional.of("miner"), ProfessionLookup.create(plugin, identity).apply(PLAYER));
    }
}
