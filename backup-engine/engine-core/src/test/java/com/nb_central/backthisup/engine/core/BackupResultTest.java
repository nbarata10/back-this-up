package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class BackupResultTest {

    private static final Instant START = Fixtures.NOW;
    private static final Instant END = Fixtures.NOW.plus(Duration.ofMinutes(5));

    @Test
    void succeededResultNamesThePublishedSnapshot() {
        BackupResult result = BackupResult.succeeded(Fixtures.SNAPSHOT_ID, Fixtures.statistics(), START, END);
        assertEquals(BackupStatus.SUCCEEDED, result.status());
        assertEquals(Fixtures.SNAPSHOT_ID, result.snapshotId());
        assertNull(result.failureReason());
    }

    @Test
    void failedResultCarriesOnlyAReason() {
        BackupResult result = BackupResult.failed("Storage rejected the manifest upload", Fixtures.statistics(), START, END);
        assertEquals(BackupStatus.FAILED, result.status());
        assertNull(result.snapshotId());
        assertEquals("Storage rejected the manifest upload", result.failureReason());
    }

    @Test
    void cancelledResultCarriesNeitherSnapshotNorReason() {
        BackupResult result = BackupResult.cancelled(Fixtures.statistics(), START, END);
        assertEquals(BackupStatus.CANCELLED, result.status());
        assertNull(result.snapshotId());
        assertNull(result.failureReason());
    }

    @Test
    void succeededResultMustNameTheSnapshot() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupResult(BackupStatus.SUCCEEDED, null, null, Fixtures.statistics(), START, END));
    }

    @Test
    void succeededResultMustNotCarryAFailureReason() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupResult(BackupStatus.SUCCEEDED, Fixtures.SNAPSHOT_ID, "unexpected",
                        Fixtures.statistics(), START, END));
    }

    @Test
    void failedResultRequiresAReasonAndRejectsABlankOne() {
        assertThrows(NullPointerException.class,
                () -> BackupResult.failed(null, Fixtures.statistics(), START, END));
        assertThrows(IllegalArgumentException.class,
                () -> BackupResult.failed("  ", Fixtures.statistics(), START, END));
    }

    @Test
    void failedResultMustNotNameASnapshot() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupResult(BackupStatus.FAILED, Fixtures.SNAPSHOT_ID, "reason",
                        Fixtures.statistics(), START, END));
    }

    @Test
    void cancelledResultMustNotNameASnapshotOrGiveAReason() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupResult(BackupStatus.CANCELLED, Fixtures.SNAPSHOT_ID, null,
                        Fixtures.statistics(), START, END));
        assertThrows(IllegalArgumentException.class,
                () -> new BackupResult(BackupStatus.CANCELLED, null, "reason", Fixtures.statistics(), START, END));
    }

    @Test
    void runCannotFinishBeforeItStarts() {
        assertThrows(IllegalArgumentException.class,
                () -> BackupResult.cancelled(Fixtures.statistics(), END, START));
    }

    @Test
    void runMayFinishAtTheSameInstantItStarted() {
        BackupResult result = BackupResult.cancelled(Fixtures.statistics(), START, START);
        assertEquals(START, result.finishedAt());
    }

    @Test
    void requiresStatisticsAndTimes() {
        assertThrows(NullPointerException.class, () -> BackupResult.cancelled(null, START, END));
        assertThrows(NullPointerException.class, () -> BackupResult.cancelled(Fixtures.statistics(), null, END));
        assertThrows(NullPointerException.class, () -> BackupResult.cancelled(Fixtures.statistics(), START, null));
    }
}
