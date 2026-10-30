package io.github.mcoriax.mcidentityrune.common.db;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * The daemon worker pool a storage backend runs every operation on, and the
 * failure semantics those operations share.
 *
 * <p>Reads resolve to their neutral fallback and writes complete normally after
 * logging a failure of the backend's own exception type, so a briefly
 * unreachable database shows an empty result rather than breaking the caller.
 * Any other exception fails the returned future, exactly as it would have
 * without this class.</p>
 */
final class AsyncDbWorker {

    private final ExecutorService executor;
    private final Logger logger;
    private final Class<? extends Exception> handled;

    /**
     * @param poolSize The number of worker threads. SQLite must use 1 so file
     *                 writes never contend; client-server databases may use more.
     * @param poolName The base name given to the worker threads.
     * @param logger   The backend's logger, used for failures.
     * @param handled  The failure type this backend logs instead of propagating.
     */
    AsyncDbWorker(int poolSize, String poolName, Logger logger, Class<? extends Exception> handled) {
        AtomicInteger counter = new AtomicInteger(1);
        this.executor = Executors.newFixedThreadPool(poolSize, runnable -> {
            Thread thread = new Thread(runnable, poolName + "-" + counter.getAndIncrement());
            thread.setDaemon(true);
            return thread;
        });
        this.logger = logger;
        this.handled = handled;
    }

    /**
     * Runs an action with no failure handling: anything it throws fails the future.
     * @param action The action.
     * @return A future that completes once the action finishes.
     */
    CompletableFuture<Void> runUnguarded(Runnable action) {
        return CompletableFuture.runAsync(action, executor);
    }

    /**
     * Runs a write, logging a handled failure without failing the returned future.
     * @param action The write.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> write(Task action) {
        return CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                logHandled(e, "Rune database write failed");
            }
        }, executor);
    }

    /**
     * Runs a write, wrapping a handled failure in an unchecked exception so the
     * returned future completes exceptionally.
     * @param action         The write.
     * @param failureMessage The message for the wrapping exception.
     * @return A future that completes once the write finishes.
     */
    CompletableFuture<Void> writeOrThrow(Task action, String failureMessage) {
        return CompletableFuture.runAsync(() -> {
            try {
                action.run();
            } catch (Exception e) {
                if (!handled.isInstance(e)) {
                    throw unchecked(e);
                }
                throw new RuntimeException(failureMessage, e);
            }
        }, executor);
    }

    /**
     * Supplies a read, returning a fallback on a handled failure.
     * @param fallback The value to return if the read fails.
     * @param action   The read.
     * @param <T>      The result type.
     * @return A future completing with the result, or the fallback on failure.
     */
    <T> CompletableFuture<T> read(T fallback, Work<T> action) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                return action.get();
            } catch (Exception e) {
                logHandled(e, "Rune database read failed");
                return fallback;
            }
        }, executor);
    }

    /**
     * Stops accepting work; queued operations still finish.
     */
    void shutdown() {
        executor.shutdown();
    }

    /**
     * Logs a handled failure, or rethrows one this backend does not handle.
     * @param e       The failure.
     * @param message The log message.
     */
    private void logHandled(Exception e, String message) {
        if (!handled.isInstance(e)) {
            throw unchecked(e);
        }
        logger.log(Level.WARNING, message, e);
    }

    /**
     * Rethrows a failure without wrapping a runtime exception twice.
     * @param e The failure.
     * @return The exception to throw.
     */
    private static RuntimeException unchecked(Exception e) {
        return e instanceof RuntimeException runtime ? runtime : new CompletionException(e);
    }

    /**
     * A database action that may fail.
     */
    @FunctionalInterface
    interface Task {
        /**
         * Runs the action.
         * @throws Exception If the action fails.
         */
        void run() throws Exception;
    }

    /**
     * A database action producing a result, which may fail.
     * @param <T> The result type.
     */
    @FunctionalInterface
    interface Work<T> {
        /**
         * Produces the result.
         * @return The result.
         * @throws Exception If the action fails.
         */
        T get() throws Exception;
    }
}
