package com.nb_central.backthisup.engine.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Outcome of a backup run. Use the factory methods, which build only valid combinations.
 *
 * <p>A {@link BackupStatus#SUCCEEDED} result names the snapshot that was published. A {@link BackupStatus#FAILED} result
 * carries a short reason. The reason must name the step that failed and must never contain key material, credentials,
 * file contents or file paths.
 *
 * @param status the terminal outcome
 * @param snapshotId the published snapshot, required for {@code SUCCEEDED} and {@code null} otherwise
 * @param failureReason the reason, required for {@code FAILED} and {@code null} otherwise
 * @param statistics the counters of the run
 * @param startedAt when the run started
 * @param finishedAt when the run ended, not before {@code startedAt}
 */
public record BackupResult(BackupStatus status, SnapshotId snapshotId, String failureReason,
                           BackupStatistics statistics, Instant startedAt, Instant finishedAt) {

    /**
     * Checks that the fields form a valid combination for the status.
     *
     * @throws IllegalArgumentException if the fields do not form a valid combination
     */
    public BackupResult {
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(statistics, "statistics");
        Objects.requireNonNull(startedAt, "startedAt");
        Objects.requireNonNull(finishedAt, "finishedAt");
        if (finishedAt.isBefore(startedAt)) {
            throw new IllegalArgumentException("finishedAt must not be before startedAt");
        }
        switch (status) {
            case SUCCEEDED -> requireSucceeded(snapshotId, failureReason);
            case FAILED -> requireFailed(snapshotId, failureReason);
            case CANCELLED -> requireCancelled(snapshotId, failureReason);
        }
    }

    /**
     * Result of a run that published its snapshot.
     *
     * @param snapshotId the published snapshot
     * @param statistics the counters of the run
     * @param startedAt when the run started
     * @param finishedAt when the run ended
     * @return the result
     */
    public static BackupResult succeeded(SnapshotId snapshotId, BackupStatistics statistics, Instant startedAt,
                                         Instant finishedAt) {
        return new BackupResult(BackupStatus.SUCCEEDED, Objects.requireNonNull(snapshotId, "snapshotId"), null,
                statistics, startedAt, finishedAt);
    }

    /**
     * Result of a run that stopped with an error.
     *
     * @param failureReason a short reason that is safe to show and to log
     * @param statistics the counters of the run
     * @param startedAt when the run started
     * @param finishedAt when the run ended
     * @return the result
     */
    public static BackupResult failed(String failureReason, BackupStatistics statistics, Instant startedAt,
                                      Instant finishedAt) {
        return new BackupResult(BackupStatus.FAILED, null, Objects.requireNonNull(failureReason, "failureReason"),
                statistics, startedAt, finishedAt);
    }

    /**
     * Result of a run that was cancelled.
     *
     * @param statistics the counters of the run
     * @param startedAt when the run started
     * @param finishedAt when the run ended
     * @return the result
     */
    public static BackupResult cancelled(BackupStatistics statistics, Instant startedAt, Instant finishedAt) {
        return new BackupResult(BackupStatus.CANCELLED, null, null, statistics, startedAt, finishedAt);
    }

    private static void requireSucceeded(SnapshotId snapshotId, String failureReason) {
        if (snapshotId == null) {
            throw new IllegalArgumentException("A succeeded backup must name the snapshot it published");
        }
        if (failureReason != null) {
            throw new IllegalArgumentException("A succeeded backup must not have a failure reason");
        }
    }

    private static void requireFailed(SnapshotId snapshotId, String failureReason) {
        if (failureReason == null || failureReason.isBlank()) {
            throw new IllegalArgumentException("A failed backup must give a failure reason");
        }
        if (snapshotId != null) {
            throw new IllegalArgumentException("A failed backup must not name a snapshot");
        }
    }

    private static void requireCancelled(SnapshotId snapshotId, String failureReason) {
        if (snapshotId != null || failureReason != null) {
            throw new IllegalArgumentException("A cancelled backup must not name a snapshot or give a failure reason");
        }
    }
}
