package io.github.mcoriax.mcidentityrune.bukkit.permission;

/**
 * Every permission node MCIdentityRune declares, in one place.
 *
 * <p>The nodes are namespaced under {@code mcoriax.mcidentity.rune} so all of the
 * MCIdentity plugins sit under one prefix a server owner can grant or revoke as
 * a group. Each subcommand has its own node, an {@code .admin} parent grants
 * every administrative child at once, and {@code .*} grants everything.</p>
 *
 * <p>Player-facing nodes default to {@code true} in {@code plugin.yml}, so a
 * server that never touches permissions behaves exactly as it did before these
 * nodes existed. Administrative nodes default to operators only.</p>
 *
 * <p>Declared here rather than as string literals at each call site: a typo in a
 * literal fails open or closed silently, whereas a typo in a constant does not
 * compile.</p>
 */
public final class Permissions {

    /**
     * The prefix every node in this plugin shares.
     */
    public static final String ROOT = "mcoriax.mcidentity.rune";

    /**
     * Grants every administrative command in this plugin.
     */
    public static final String ADMIN = ROOT + ".admin";

    /**
     * Grants every command in this plugin, player and administrative alike.
     */
    public static final String ALL = ROOT + ".*";

    /**
     * Permission for {@code command.use}. Granted to every player by default.
     */
    public static final String USE = ROOT + ".command.use";

    /**
     * Permission for {@code command.list}. Granted to every player by default.
     */
    public static final String LIST = ROOT + ".command.list";

    /**
     * Permission for {@code command.register}. Operators only by default.
     */
    public static final String REGISTER = ROOT + ".command.register";

    /**
     * Permission for {@code command.set}. Operators only by default.
     */
    public static final String SET = ROOT + ".command.set";

    /**
     * Permission for {@code command.clear}. Operators only by default.
     */
    public static final String CLEAR = ROOT + ".command.clear";

    /** Renaming a rune type. Operators only by default. */
    public static final String RENAME = ROOT + ".command.rename";

    /** Deleting a rune type. Operators only by default. */
    public static final String DELETE = ROOT + ".command.delete";

    /** Equipping a rune for another player. Operators only by default. */
    public static final String SET_OTHERS = ROOT + ".command.set.others";

    /** Clearing a slot of another player. Operators only by default. */
    public static final String CLEAR_OTHERS = ROOT + ".command.clear.others";

    /**
     * Check for a newer version.
     */
    public static final String VERSION = ROOT + ".command.version";

    private Permissions() {
    }
}
