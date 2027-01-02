package io.github.mcoriax.mcidentityrune.bukkit;

import io.github.mcoriax.mcidentityrune.bukkit.permission.Permissions;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Checks the plugin resources, which live in another module, against the code they name. */
class PluginDescriptorTest {

    private static YamlConfiguration resource(String name) {
        YamlConfiguration yaml = new YamlConfiguration();
        // A permission node contains dots, the default path separator.
        yaml.options().pathSeparator('/');
        assertDoesNotThrow(() -> yaml.load(new File("src/main/resources", name)));
        return yaml;
    }

    private final YamlConfiguration plugin = resource("plugin.yml");

    @Test
    void mainNamesThePluginClass() {
        assertEquals(MCIdentityRunePlugin.class.getName(), plugin.getString("main"));
    }

    @Test
    void dependenciesAreDeclared() {
        assertEquals(List.of("MCLibs", "MCIdentity"), plugin.getStringList("depend"));
        assertEquals(List.of("MCIdentityProfessions", "MCAgents", "MCMultiverse", "MCRealm"), plugin.getStringList("softdepend"));
    }

    @Test
    void everyCommandAndToolNodeIsDeclared() {
        assertEquals(Set.of(Permissions.ALL, Permissions.ADMIN, Permissions.USE, Permissions.LIST,
                        Permissions.REGISTER, Permissions.SET, Permissions.CLEAR, Permissions.VERSION,
                        Permissions.SET_OTHERS, Permissions.CLEAR_OTHERS, Permissions.RENAME, Permissions.DELETE,
                        Permissions.ROOT + ".tool.get_player_runes",
                        Permissions.ROOT + ".tool.equip_rune", Permissions.ROOT + ".tool.clear_rune_slot",
                        Permissions.ROOT + ".tool.register_rune", Permissions.ROOT + ".tool.rename_rune",
                        Permissions.ROOT + ".tool.delete_rune",
                        Permissions.ROOT + ".command.ask", Permissions.ROOT + ".command.chat",
                        Permissions.ROOT + ".command.settings", Permissions.ROOT + ".command.log",
                        Permissions.ROOT + ".tool.*",
                        Permissions.ROOT + ".tool.get_my_runes",
                        Permissions.ROOT + ".tool.list_rune_types"),
                plugin.getConfigurationSection("permissions").getKeys(false));
    }
}
