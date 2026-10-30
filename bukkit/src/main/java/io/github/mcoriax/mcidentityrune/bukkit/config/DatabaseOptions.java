package io.github.mcoriax.mcidentityrune.bukkit.config;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

/**
 * Reads the connection settings of the configured {@code database.type} out of
 * {@code config.yml}, in the shape the backend factory takes.
 */
public final class DatabaseOptions {

    private DatabaseOptions() {
    }

    /**
     * Collects the connection settings of the selected database type.
     *
     * <p>A SQLite file name is resolved against the plugin data folder, which is
     * created here — only once SQLite is actually selected — so a plugin that
     * never opens SQLite never creates the folder.</p>
     *
     * @param config     The plugin configuration.
     * @param dataFolder The plugin data folder.
     * @param type       The configured database type.
     * @return The connection settings passed to the backend factory.
     */
    public static Map<String, Object> read(FileConfiguration config, File dataFolder, String type) {
        String normalized = type == null ? "" : type.trim().toLowerCase();
        String sectionPath = switch (normalized) {
            case "central", "central_server" -> "central_server";
            case "postgres" -> "database.postgresql";
            case "mongo" -> "database.mongodb";
            case "mariadb" -> "database.mysql";
            default -> "database." + normalized;
        };

        ConfigurationSection section = config.getConfigurationSection(sectionPath);
        Map<String, Object> options = section != null
                ? new HashMap<>(section.getValues(false)) : new HashMap<>();

        if (normalized.equals("sqlite") || normalized.isEmpty()) {
            // The configured file name is relative to the plugin data folder.
            if (!dataFolder.exists()) {
                dataFolder.mkdirs();
            }
            String fileName = options.getOrDefault("file", "mcidentityrune.db").toString();
            options.put("file", new File(dataFolder, fileName).getAbsolutePath());
        }
        return options;
    }
}
