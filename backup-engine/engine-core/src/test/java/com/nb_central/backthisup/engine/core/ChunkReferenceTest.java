package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class ChunkReferenceTest {

    @Test
    void acceptsChunkOfExactlyTheFixedChunkSize() {
        assertDoesNotThrow(() -> Fixtures.chunk(1, 0, RepositoryFormat.CHUNK_SIZE));
    }

    @Test
    void acceptsIncompleteFinalChunk() {
        assertDoesNotThrow(() -> Fixtures.chunk(1, 3, 1));
    }

    @Test
    void rejectsEmptyChunks() {
        assertThrows(IllegalArgumentException.class, () -> Fixtures.chunk(1, 0, 0));
    }

    @Test
    void rejectsChunksLargerThanTheFixedChunkSize() {
        assertThrows(IllegalArgumentException.class, () -> Fixtures.chunk(1, 0, RepositoryFormat.CHUNK_SIZE + 1));
    }

    @Test
    void rejectsNegativeSequenceNumbers() {
        assertThrows(IllegalArgumentException.class, () -> Fixtures.chunk(1, -1, 10));
    }

    @Test
    void requiresChunkId() {
        assertThrows(NullPointerException.class, () -> new ChunkReference(null, 0, 10));
    }
}
