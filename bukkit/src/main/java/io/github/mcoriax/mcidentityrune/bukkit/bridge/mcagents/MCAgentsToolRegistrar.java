package io.github.mcoriax.mcidentityrune.bukkit.bridge.mcagents;

import io.github.mcoriax.mcidentityrune.bukkit.AbstractMCIdentityRunePlugin;
import io.github.mcoriax.mcidentityrune.tools.GetMyRunesTool;
import io.github.mcoriax.mcidentityrune.tools.ListRuneTypesTool;
import io.github.mcoriax.mcidentityrune.tools.MCAgentsToolAdapter;
import io.github.mcoriax.mcidentityrune.tools.PluginTool;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Registers this plugin's AI tools with MCAgents, when MCAgents is installed.
 *
 * <p>MCAgents is an optional soft dependency. It is bound by reflection through
 * its own classloader rather than compiled against, so this jar builds and runs
 * without it: an absent MCAgents costs one info line, and any reflective failure
 * costs one warning, after which this plugin carries on without the tools.</p>
 */
public final class MCAgentsToolRegistrar {

    /**
     * The MCAgents plugin name, as declared in {@code softdepend}.
     */
    public static final String MCAGENTS_PLUGIN_NAME = "MCAgents";

    private MCAgentsToolRegistrar() {
    }

    /**
     * Registers every rune tool with MCAgents. Call once, at the end of enable,
     * after the rune service exists.
     *
     * @param plugin This plugin.
     * @return The number of tools registered, zero when MCAgents is absent or
     *         could not be bound.
     */
    public static int registerAll(AbstractMCIdentityRunePlugin plugin) {
        BukkitRuneToolPort port = new BukkitRuneToolPort(plugin);
        return register(plugin, List.of(new GetMyRunesTool(port), new ListRuneTypesTool(port)));
    }

    /**
     * Registers the given tools with MCAgents.
     *
     * @param plugin This plugin, for the server and logger.
     * @param tools  The tools to register.
     * @return The number of tools registered.
     */
    static int register(Plugin plugin, List<PluginTool> tools) {
        Plugin mcAgents = plugin.getServer().getPluginManager().getPlugin(MCAGENTS_PLUGIN_NAME);
        if (mcAgents == null || !mcAgents.isEnabled()) {
            plugin.getLogger().info(MCAGENTS_PLUGIN_NAME + " is not installed; the rune AI tools are not registered.");
            return 0;
        }

        List<String> registered = new ArrayList<>();
        try {
            Object provider = mcAgents.getClass().getMethod("getProvider").invoke(mcAgents);
            if (provider == null) {
                throw new IllegalStateException(MCAGENTS_PLUGIN_NAME + " has no provider yet");
            }
            Class<?> aiTool = Class.forName(MCAgentsToolAdapter.AI_TOOL_CLASS, false,
                    mcAgents.getClass().getClassLoader());
            Method registerTool = provider.getClass().getMethod("registerTool", aiTool);
            for (PluginTool tool : tools) {
                registerTool.invoke(provider, MCAgentsToolAdapter.adapt(aiTool, tool));
                registered.add(tool.getName());
            }
        } catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
            plugin.getLogger().warning("Could not register the rune AI tools with " + MCAGENTS_PLUGIN_NAME
                    + " (" + e.getClass().getSimpleName() + ": " + e.getMessage() + ")."
                    + " The installed " + MCAGENTS_PLUGIN_NAME + " version may be incompatible;"
                    + " runes keep working without the tools."
                    + (registered.isEmpty() ? "" : " Registered before the failure: " + registered + "."));
            return registered.size();
        }
        plugin.getLogger().info("Registered " + registered.size() + " AI tools with "
                + MCAGENTS_PLUGIN_NAME + ": " + String.join(", ", registered));
        return registered.size();
    }
}
