package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class BackupRequestTest {

    @Test
    void firstBackupHasNoBaseSnapshot() {
        BackupRequest request = new BackupRequest(List.of(Fixtures.source("docs")), Fixtures.options(), null);
        assertNull(request.baseSnapshot());
    }

    @Test
    void incrementalBackupNamesItsBaseSnapshot() {
        BackupRequest request = new BackupRequest(List.of(Fixtures.source("docs")), Fixtures.options(),
                Fixtures.SNAPSHOT_ID);
        assertEquals(Fixtures.SNAPSHOT_ID, request.baseSnapshot());
    }

    @Test
    void rejectsRequestWithoutSources() {
        assertThrows(IllegalArgumentException.class,
                () -> new BackupRequest(List.of(), Fixtures.options(), null));
    }

    @Test
    void rejectsSourcesWithTheSameName() {
        List<BackupSource> sources = List.of(
                new BackupSource("docs", Path.of("/a/docs")),
                new BackupSource("docs", Path.of("/b/docs")));
        assertThrows(IllegalArgumentException.class, () -> new BackupRequest(sources, Fixtures.options(), null));
    }

    @Test
    void acceptsSourcesWithDistinctNames() {
        assertDoesNotThrow(() -> new BackupRequest(
                List.of(Fixtures.source("docs"), Fixtures.source("photos")), Fixtures.options(), null));
    }

    @Test
    void copiesTheSourceListSoLaterChangesDoNotAffectTheRequest() {
        List<BackupSource> sources = new ArrayList<>(List.of(Fixtures.source("docs")));
        BackupRequest request = new BackupRequest(sources, Fixtures.options(), null);
        sources.add(Fixtures.source("photos"));
        assertEquals(1, request.sources().size());
    }

    @Test
    void requiresSourcesAndOptions() {
        assertThrows(NullPointerException.class, () -> new BackupRequest(null, Fixtures.options(), null));
        assertThrows(NullPointerException.class,
                () -> new BackupRequest(List.of(Fixtures.source("docs")), null, null));
    }
}
