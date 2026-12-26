package com.nb_central.backthisup.engine.core;

/**
 * Creates a snapshot of one or more sources in one repository.
 *
 * <p>An implementation is bound to one unlocked repository. Its configuration, keys and storage are supplied when it is
 * created, not per run. A run publishes a complete snapshot or nothing. The snapshot becomes visible only when its
 * descriptor is written, and the descriptor is the last step of the run (AGENTS.md, section 10).
 */
public interface BackupEngine {

    /**
     * Runs one backup.
     *
     * <p>Failures during the run, including storage errors and unreadable sources, are returned as a
     * {@link BackupStatus#FAILED} result and are not thrown. A cancelled run returns {@link BackupStatus#CANCELLED}.
     * Either way, no snapshot is published unless the result is {@link BackupStatus#SUCCEEDED}.
     *
     * @param request the sources, options and base snapshot of this run
     * @param observer receives progress and is polled for cancellation. It must not be {@code null}.
     * @return the outcome of the run
     */
    BackupResult backup(BackupRequest request, BackupObserver observer);
}
