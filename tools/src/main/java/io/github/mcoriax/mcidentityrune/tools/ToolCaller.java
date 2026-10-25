package io.github.mcoriax.mcidentityrune.tools;

import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

/**
 * Who is calling a tool, as MCAgents describes the account behind the request.
 *
 * <p>A plain copy of the two fields this plugin reads off the MCAgents
 * {@code AIAccount} record, so the tools never depend on an MCAgents type.</p>
 *
 * @param accountType The account type, for example {@code player} or {@code server}; may be null.
 * @param accountUuid The account's identifier within that type; may be null.
 */
public record ToolCaller(String accountType, String accountUuid) {

    /**
     * The account type MCAgents uses for an in-game player.
     */
    public static final String PLAYER_TYPE = "player";

    /**
     * Whether the caller is a player account.
     *
     * <p>This says nothing about whether that player is online; the tools check
     * that separately and fail closed when they cannot.</p>
     *
     * @return True when the account type is {@value #PLAYER_TYPE}.
     */
    public boolean isPlayer() {
        return accountType != null && PLAYER_TYPE.equals(accountType.trim().toLowerCase(Locale.ROOT));
    }

    /**
     * Parses the account UUID of a player caller.
     *
     * @return The player UUID, or empty when the caller is not a player or the
     *         identifier is not a UUID.
     */
    public Optional<UUID> playerUuid() {
        if (!isPlayer() || accountUuid == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(UUID.fromString(accountUuid.trim()));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
