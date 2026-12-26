package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class SnapshotMetadataTest {

    private static SnapshotMetadata metadata(String sourceDevice, List<BackupSource> sources) {
        return new SnapshotMetadata(Fixtures.SNAPSHOT_ID, Fixtures.REPOSITORY_ID, Fixtures.NOW, sourceDevice, sources);
    }

    @Test
    void recordsTheSourcesInTheSnapshotHeader() {
        SnapshotMetadata metadata = metadata("work-laptop", List.of(Fixtures.source("docs"), Fixtures.source("photos")));
        assertEquals(2, metadata.sources().size());
    }

    @Test
    void rejectsSnapshotWithoutSources() {
        assertThrows(IllegalArgumentException.class, () -> metadata("work-laptop", List.of()));
    }

    @Test
    void rejectsSourcesWithTheSameName() {
        List<BackupSource> sources = List.of(
                new BackupSource("docs", Path.of("/a/docs")),
                new BackupSource("docs", Path.of("/b/docs")));
        assertThrows(IllegalArgumentException.class, () -> metadata("work-laptop", sources));
    }

    @Test
    void acceptsSourceDeviceOfMaximumLength() {
        assertDoesNotThrow(() -> metadata("d".repeat(RepositoryFormat.MAX_SOURCE_DEVICE_LENGTH),
                List.of(Fixtures.source("docs"))));
    }

    @Test
    void rejectsBlankOrOverlongSourceDevice() {
        List<BackupSource> sources = List.of(Fixtures.source("docs"));
        assertThrows(IllegalArgumentException.class, () -> metadata("", sources));
        assertThrows(IllegalArgumentException.class, () -> metadata("   ", sources));
        assertThrows(IllegalArgumentException.class,
                () -> metadata("d".repeat(RepositoryFormat.MAX_SOURCE_DEVICE_LENGTH + 1), sources));
    }

    @Test
    void rejectsSourceDeviceWithControlCharacters() {
        assertThrows(IllegalArgumentException.class, () -> metadata("work\nlaptop", List.of(Fixtures.source("docs"))));
    }

    @Test
    void requiresIdentityAndTimestamp() {
        List<BackupSource> sources = List.of(Fixtures.source("docs"));
        assertThrows(NullPointerException.class, () -> new SnapshotMetadata(null, Fixtures.REPOSITORY_ID,
                Fixtures.NOW, "work-laptop", sources));
        assertThrows(NullPointerException.class, () -> new SnapshotMetadata(Fixtures.SNAPSHOT_ID, null,
                Fixtures.NOW, "work-laptop", sources));
        assertThrows(NullPointerException.class, () -> new SnapshotMetadata(Fixtures.SNAPSHOT_ID,
                Fixtures.REPOSITORY_ID, null, "work-laptop", sources));
    }
}
