package com.nb_central.backthisup.engine.core;

import java.nio.ByteBuffer;

/**
 * Compresses and decompresses chunks.
 *
 * <p>Compression runs before encryption. Decompression is bounded by the uncompressed size that the manifest records, so
 * a tampered or hostile chunk cannot expand beyond that size.
 */
public interface CompressionService {

    /**
     * Compresses a chunk. If compression does not make the chunk smaller, the chunk is returned unchanged with
     * {@link CompressionAlgorithm#NONE}.
     *
     * @param chunk the uncompressed content, which must not be empty. The implementation does not change its position or limit.
     * @return the stored form of the chunk
     * @throws IllegalArgumentException if the chunk is empty
     */
    CompressedData compress(ByteBuffer chunk);

    /**
     * Decompresses a stored chunk.
     *
     * @param data the stored form, as returned by {@link #compress(ByteBuffer)}
     * @param expectedSize the uncompressed size recorded in the manifest
     * @return exactly {@code expectedSize} bytes
     * @throws DecompressionLimitExceededException if the output would be larger than {@code expectedSize}
     * @throws ChunkIntegrityException if the data is malformed or the output is not {@code expectedSize} bytes
     */
    byte[] decompress(CompressedData data, int expectedSize);
}
