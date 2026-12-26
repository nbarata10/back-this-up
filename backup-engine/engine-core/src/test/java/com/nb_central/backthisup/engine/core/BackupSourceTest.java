package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

class BackupSourceTest {

    @Test
    void acceptsAbsoluteNormalizedPath() {
        BackupSource source = new BackupSource("docs", Path.of("/Users/a/docs"));
        assertEquals("docs", source.name());
        assertEquals(Path.of("/Users/a/docs"), source.path());
    }

    @Test
    void rejectsRelativePath() {
        assertThrows(IllegalArgumentException.class, () -> new BackupSource("docs", Path.of("docs")));
    }

    @Test
    void rejectsPathThatIsNotNormalized() {
        assertThrows(IllegalArgumentException.class, () -> new BackupSource("docs", Path.of("/Users/a/../b")));
    }

    @Test
    void rejectsNamesThatAreNotSinglePathSegments() {
        assertThrows(IllegalArgumentException.class, () -> new BackupSource("a/b", Path.of("/data")));
        assertThrows(IllegalArgumentException.class, () -> new BackupSource("..", Path.of("/data")));
        assertThrows(IllegalArgumentException.class, () -> new BackupSource("", Path.of("/data")));
    }

    @Test
    void requiresBothNameAndPath() {
        assertThrows(NullPointerException.class, () -> new BackupSource(null, Path.of("/data")));
        assertThrows(NullPointerException.class, () -> new BackupSource("data", null));
    }

    @Test
    void sourcesInOneRequestMustHaveDistinctNames() {
        List<BackupSource> duplicated = List.of(
                new BackupSource("docs", Path.of("/a/docs")),
                new BackupSource("docs", Path.of("/b/docs")));
        assertThrows(IllegalArgumentException.class, () -> BackupSource.requireUniqueNames(duplicated));
        assertDoesNotThrow(() -> BackupSource.requireUniqueNames(List.of(
                new BackupSource("docs", Path.of("/a/docs")),
                new BackupSource("photos", Path.of("/b/docs")))));
    }
}
