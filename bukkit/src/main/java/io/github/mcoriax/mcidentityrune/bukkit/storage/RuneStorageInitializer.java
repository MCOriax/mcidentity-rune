package io.github.mcoriax.mcidentityrune.bukkit.storage;

import io.github.mcoriax.mcidentity.bukkit.scheduler.PlatformTask;
import io.github.mcoriax.mcidentityrune.api.db.IMCIdentityRuneDB;
import io.github.mcoriax.mcidentityrune.bukkit.scheduler.Schedulers;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;

/**
 * Creates the rune schema, retrying until one attempt succeeds.
 *
 * <p>The ticker keeps retrying until one attempt succeeds, so a briefly
 * unreachable database only delays startup instead of leaving the plugin
 * half-initialized. The first attempt runs immediately.</p>
 */
public final class RuneStorageInitializer {

    /**
     * Milliseconds between storage initialization retries.
     */
    private static final long STORAGE_RETRY_PERIOD_MILLIS = 10_000L;

    private final Logger logger;

    /**
     * Whether the schema has been created successfully since start.
     */
    private volatile boolean initialized;

    /**
     * Guards against overlapping initialization attempts when one is still
     * waiting on the database while the retry ticker fires again.
     */
    private final AtomicBoolean attemptInFlight = new AtomicBoolean();

    /**
     * The retry ticker driving initialization attempts until one succeeds.
     */
    private volatile PlatformTask retryTask;

    /**
     * @param logger The plugin logger, for progress and failures.
     */
    public RuneStorageInitializer(Logger logger) {
        this.logger = Objects.requireNonNull(logger, "logger");
    }

    /**
     * Arms the retry ticker and runs the first attempt immediately.
     * @param database The storage backend to initialize.
     * @param type     The configured database type, used in log messages.
     */
    public void start(IMCIdentityRuneDB database, String type) {
        retryTask = Schedulers.runAsyncAtFixedRate(
                () -> attempt(database, type),
                STORAGE_RETRY_PERIOD_MILLIS, STORAGE_RETRY_PERIOD_MILLIS);
        attempt(database, type);
    }

    /**
     * Whether the schema has been created successfully.
     * @return True once storage initialization has completed.
     */
    public boolean isInitialized() {
        return initialized;
    }

    /**
     * Cancels the retry ticker if it is still armed.
     */
    public void stop() {
        PlatformTask task = retryTask;
        if (task != null) {
            task.cancel();
            retryTask = null;
        }
    }

    /**
     * Runs one schema initialization attempt, skipping while storage is already
     * initialized or a previous attempt is still in flight.
     * @param database The storage backend to initialize.
     * @param type The configured database type, used in log messages.
     */
    private void attempt(IMCIdentityRuneDB database, String type) {
        if (initialized || !attemptInFlight.compareAndSet(false, true)) {
            return;
        }
        database.initializeSchema().whenComplete((ignored, error) -> {
            attemptInFlight.set(false);
            if (error == null) {
                initialized = true;
                stop();
                logger.info("Connected to " + type + " storage and created the rune schema");
            } else {
                logger.warning("Failed to initialize the " + type + " storage: "
                        + error.getMessage() + ". Retrying in 10 seconds...");
            }
        });
    }
}
