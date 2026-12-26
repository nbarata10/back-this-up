package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class SnapshotTest {

    private static final SnapshotMetadata METADATA = new SnapshotMetadata(Fixtures.SNAPSHOT_ID,
            Fixtures.REPOSITORY_ID, Fixtures.NOW, "work-laptop", List.of(Fixtures.source("docs")));

    private static FileEntry directory(String path) {
        return new FileEntry(Fixtures.path(path), FileType.DIRECTORY, Fixtures.metadata(0), List.of(), null);
    }

    @Test
    void acceptsEntriesWithUniquePaths() {
        Snapshot snapshot = new Snapshot(METADATA, List.of(directory("docs"), directory("docs/nested")));
        assertEquals(2, snapshot.entries().size());
    }

    @Test
    void acceptsSnapshotWithoutEntries() {
        assertDoesNotThrow(() -> new Snapshot(METADATA, List.of()));
    }

    @Test
    void rejectsEntriesWithTheSamePath() {
        FileEntry file = new FileEntry(Fixtures.path("docs"), FileType.REGULAR_FILE, Fixtures.metadata(0),
                List.of(), null);
        assertThrows(IllegalArgumentException.class, () -> new Snapshot(METADATA, List.of(directory("docs"), file)));
    }

    @Test
    void copiesTheEntryListSoLaterChangesDoNotAffectTheSnapshot() {
        List<FileEntry> entries = new ArrayList<>(List.of(directory("docs")));
        Snapshot snapshot = new Snapshot(METADATA, entries);
        entries.add(directory("photos"));
        assertEquals(1, snapshot.entries().size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.entries().clear());
    }

    @Test
    void requiresMetadataAndEntries() {
        assertThrows(NullPointerException.class, () -> new Snapshot(null, List.of()));
        assertThrows(NullPointerException.class, () -> new Snapshot(METADATA, null));
    }
}
