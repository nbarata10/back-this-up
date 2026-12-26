package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class FileEntryTest {

    private static final int FOUR_MIB = RepositoryFormat.CHUNK_SIZE;

    @Test
    void acceptsRegularFileWithContiguousChunks() {
        FileEntry entry = new FileEntry(Fixtures.path("docs/a.bin"), FileType.REGULAR_FILE,
                Fixtures.metadata(FOUR_MIB + 1L),
                List.of(Fixtures.chunk(1, 0, FOUR_MIB), Fixtures.chunk(2, 1, 1)), null);
        assertEquals(2, entry.chunks().size());
    }

    @Test
    void acceptsFileOfExactlyFourMiBAsOneFullChunk() {
        assertDoesNotThrow(() -> new FileEntry(Fixtures.path("a.bin"), FileType.REGULAR_FILE,
                Fixtures.metadata(FOUR_MIB), List.of(Fixtures.chunk(1, 0, FOUR_MIB)), null));
    }

    @Test
    void acceptsEmptyRegularFileWithoutChunks() {
        assertDoesNotThrow(() -> new FileEntry(Fixtures.path("empty.txt"), FileType.REGULAR_FILE,
                Fixtures.metadata(0), List.of(), null));
    }

    @Test
    void rejectsChunkSizesThatDoNotAddUpToTheFileSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.bin"),
                FileType.REGULAR_FILE, Fixtures.metadata(FOUR_MIB + 1L), List.of(Fixtures.chunk(1, 0, FOUR_MIB)), null));
    }

    @Test
    void rejectsRegularFileWithChunksButZeroSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.bin"),
                FileType.REGULAR_FILE, Fixtures.metadata(0), List.of(Fixtures.chunk(1, 0, 10)), null));
    }

    @Test
    void rejectsGapsInChunkSequenceNumbers() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.bin"),
                FileType.REGULAR_FILE, Fixtures.metadata(20),
                List.of(Fixtures.chunk(1, 0, 10), Fixtures.chunk(2, 2, 10)), null));
    }

    @Test
    void rejectsChunkSequenceThatDoesNotStartAtZero() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.bin"),
                FileType.REGULAR_FILE, Fixtures.metadata(10), List.of(Fixtures.chunk(1, 1, 10)), null));
    }

    @Test
    void rejectsChunksOutOfOrder() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.bin"),
                FileType.REGULAR_FILE, Fixtures.metadata(20),
                List.of(Fixtures.chunk(2, 1, 10), Fixtures.chunk(1, 0, 10)), null));
    }

    @Test
    void rejectsLinkTargetOnRegularFile() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("a.txt"),
                FileType.REGULAR_FILE, Fixtures.metadata(0), List.of(), "target"));
    }

    @Test
    void acceptsDirectoryWithoutContent() {
        assertDoesNotThrow(() -> new FileEntry(Fixtures.path("docs"), FileType.DIRECTORY,
                Fixtures.metadata(0), List.of(), null));
    }

    @Test
    void rejectsDirectoryWithChunks() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("docs"),
                FileType.DIRECTORY, Fixtures.metadata(0), List.of(Fixtures.chunk(1, 0, 10)), null));
    }

    @Test
    void rejectsDirectoryWithNonZeroSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("docs"),
                FileType.DIRECTORY, Fixtures.metadata(4096), List.of(), null));
    }

    @Test
    void rejectsDirectoryWithLinkTarget() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("docs"),
                FileType.DIRECTORY, Fixtures.metadata(0), List.of(), "elsewhere"));
    }

    @Test
    void acceptsSymbolicLinkWithRelativeOrAbsoluteTarget() {
        assertDoesNotThrow(() -> new FileEntry(Fixtures.path("latest"), FileType.SYMBOLIC_LINK,
                Fixtures.metadata(0), List.of(), "2026/12/25"));
        assertDoesNotThrow(() -> new FileEntry(Fixtures.path("root"), FileType.SYMBOLIC_LINK,
                Fixtures.metadata(0), List.of(), "/etc"));
    }

    @Test
    void rejectsSymbolicLinkWithoutTarget() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(0), List.of(), null));
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(0), List.of(), ""));
    }

    @Test
    void rejectsSymbolicLinkTargetWithNulCharacter() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(0), List.of(), "a\0b"));
    }

    @Test
    void rejectsSymbolicLinkTargetLongerThanTheMaximum() {
        String target = "x".repeat(RepositoryFormat.MAX_PATH_BYTES + 1);
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(0), List.of(), target));
    }

    @Test
    void rejectsSymbolicLinkWithChunksOrSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(0), List.of(Fixtures.chunk(1, 0, 10)), "target"));
        assertThrows(IllegalArgumentException.class, () -> new FileEntry(Fixtures.path("latest"),
                FileType.SYMBOLIC_LINK, Fixtures.metadata(5), List.of(), "target"));
    }

    @Test
    void chunkListCannotBeChangedAfterCreation() {
        List<ChunkReference> chunks = new ArrayList<>(List.of(Fixtures.chunk(1, 0, 10)));
        FileEntry entry = new FileEntry(Fixtures.path("a.bin"), FileType.REGULAR_FILE, Fixtures.metadata(10),
                chunks, null);
        chunks.add(Fixtures.chunk(2, 1, 10));
        assertEquals(1, entry.chunks().size());
        assertThrows(UnsupportedOperationException.class, () -> entry.chunks().clear());
    }

    @Test
    void requiresPathTypeAndMetadata() {
        assertThrows(NullPointerException.class, () -> new FileEntry(null, FileType.DIRECTORY,
                Fixtures.metadata(0), List.of(), null));
        assertThrows(NullPointerException.class, () -> new FileEntry(Fixtures.path("docs"), null,
                Fixtures.metadata(0), List.of(), null));
        assertThrows(NullPointerException.class, () -> new FileEntry(Fixtures.path("docs"), FileType.DIRECTORY,
                null, List.of(), null));
    }
}
