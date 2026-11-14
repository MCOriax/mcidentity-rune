/**
 * Read-only MCAgents AI tools that let a player ask about the runes on the
 * player, whichever profession they wear.
 *
 * <p>Pure Java only: nothing in this package may import a Bukkit, Paper, Spigot,
 * Folia, or MCAgents type. Each tool reads the server through
 * {@link io.github.mcoriax.mcidentityrune.tools.RuneToolPort}, which the bukkit
 * module implements, and {@link io.github.mcoriax.mcidentityrune.tools.MCAgentsToolAdapter}
 * exposes the tools to MCAgents by reflection, so MCAgents stays optional.</p>
 */
package io.github.mcoriax.mcidentityrune.tools;
