/**
 * Read-only AI tools that let a player ask about their own runes, whichever
 * profession they wear.
 *
 * <p>Pure Java only: nothing in this package may import a server type. Each tool
 * implements the MCLibs {@code AgentTool} contract and reads the server through
 * {@link io.github.mcoriax.mcidentityrune.tools.RuneToolPort}, which the bukkit
 * module implements.</p>
 */
package io.github.mcoriax.mcidentityrune.tools;
