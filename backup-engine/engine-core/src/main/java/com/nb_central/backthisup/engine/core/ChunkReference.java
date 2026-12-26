package com.nb_central.backthisup.engine.core;

import java.util.Objects;

/**
 * Reference from a file to one of its chunks. The manifest holds these references.
 *
 * @param chunkId the identifier of the chunk
 * @param sequenceNumber the position of the chunk in the file, starting at 0
 * @param uncompressedSize the size of the chunk's content, from 1 to {@link RepositoryFormat#CHUNK_SIZE}
 */
public record ChunkReference(ChunkId chunkId, int sequenceNumber, int uncompressedSize) {

    /**
     * Checks the sequence number and the uncompressed size.
     *
     * @throws IllegalArgumentException if the sequence number or the size is out of range
     */
    public ChunkReference {
        Objects.requireNonNull(chunkId, "chunkId");
        if (sequenceNumber < 0) {
            throw new IllegalArgumentException("Chunk sequence number must not be negative");
        }
        if (uncompressedSize < 1 || uncompressedSize > RepositoryFormat.CHUNK_SIZE) {
            throw new IllegalArgumentException("Chunk size must be between 1 and " + RepositoryFormat.CHUNK_SIZE + " bytes");
        }
    }
}
