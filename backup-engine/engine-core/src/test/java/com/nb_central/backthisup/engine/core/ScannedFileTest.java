package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class ScannedFileTest {

    @Test
    void acceptsRegularFileWithAbsoluteNormalizedLocalPath() {
        assertDoesNotThrow(() -> new ScannedFile(Fixtures.path("docs/a.txt"), Path.of("/data/docs/a.txt"),
                FileType.REGULAR_FILE, Fixtures.metadata(12)));
    }

    @Test
    void rejectsRelativeOrNonNormalizedLocalPaths() {
        assertThrows(IllegalArgumentException.class, () -> new ScannedFile(Fixtures.path("a.txt"),
                Path.of("data/a.txt"), FileType.REGULAR_FILE, Fixtures.metadata(1)));
        assertThrows(IllegalArgumentException.class, () -> new ScannedFile(Fixtures.path("a.txt"),
                Path.of("/data/../a.txt"), FileType.REGULAR_FILE, Fixtures.metadata(1)));
    }

    @Test
    void acceptsDirectoryWithZeroSizeAndRejectsNonZeroSize() {
        assertDoesNotThrow(() -> new ScannedFile(Fixtures.path("docs"), Path.of("/data/docs"),
                FileType.DIRECTORY, Fixtures.metadata(0)));
        assertThrows(IllegalArgumentException.class, () -> new ScannedFile(Fixtures.path("docs"),
                Path.of("/data/docs"), FileType.DIRECTORY, Fixtures.metadata(4096)));
    }

    @Test
    void requiresEveryField() {
        assertThrows(NullPointerException.class, () -> new ScannedFile(null, Path.of("/data/a"),
                FileType.REGULAR_FILE, Fixtures.metadata(1)));
        assertThrows(NullPointerException.class, () -> new ScannedFile(Fixtures.path("a"), null,
                FileType.REGULAR_FILE, Fixtures.metadata(1)));
        assertThrows(NullPointerException.class, () -> new ScannedFile(Fixtures.path("a"), Path.of("/data/a"),
                null, Fixtures.metadata(1)));
        assertThrows(NullPointerException.class, () -> new ScannedFile(Fixtures.path("a"), Path.of("/data/a"),
                FileType.REGULAR_FILE, null));
    }
}
