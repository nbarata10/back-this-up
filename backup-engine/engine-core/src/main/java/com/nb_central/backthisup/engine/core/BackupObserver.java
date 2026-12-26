package com.nb_central.backthisup.engine.core;

/**
 * Receives progress from a running backup and answers cancellation requests.
 *
 * <p>Both methods are called on the thread that runs the backup, so they must return quickly.
 */
@FunctionalInterface
public interface BackupObserver {

    /**
     * Called with the counters accumulated so far. It is called at least when a file or a chunk has been completed.
     *
     * @param statistics the counters at this point in the run
     */
    void onProgress(BackupStatistics statistics);

    /**
     * Polled between units of work, such as files and chunks. When it returns {@code true}, the run stops and reports
     * {@link BackupStatus#CANCELLED}.
     *
     * @return {@code true} to cancel the run
     */
    default boolean isCancellationRequested() {
        return false;
    }
}
