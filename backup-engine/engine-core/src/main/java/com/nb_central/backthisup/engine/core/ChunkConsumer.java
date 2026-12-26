package com.nb_central.backthisup.engine.core;

import java.io.IOException;
import java.nio.ByteBuffer;

/**
 * Receives the chunks that a {@link Chunker} produces.
 */
@FunctionalInterface
public interface ChunkConsumer {

    /**
     * Receives one chunk. It is called synchronously, so the chunker waits for the consumer to return.
     *
     * <p>The buffer is valid only during this call, because the chunker may reuse it. The consumer must copy any bytes
     * it keeps. The buffer is read-only, and its remaining bytes are the chunk.
     *
     * @param sequenceNumber the position of the chunk in the input, starting at 0
     * @param chunk the chunk bytes
     * @throws IOException if the consumer cannot process the chunk
     */
    void accept(int sequenceNumber, ByteBuffer chunk) throws IOException;
}
