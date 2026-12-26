package com.nb_central.backthisup.engine.core;

import java.io.IOException;
import java.io.InputStream;

/**
 * Splits a byte stream into chunks.
 *
 * <p>Every implementation must meet these rules. Chunks are delivered in order, numbered from 0. Their concatenation is
 * the input. No chunk is empty, and an empty input produces no chunks. The input is read as a stream, so the whole input
 * is never held in memory. Partial reads from the input are normal and must be handled. Content-defined chunking can be
 * added later as another implementation of this interface, without changes to its callers.
 */
public interface Chunker {

    /**
     * Splits the input and passes each chunk to the consumer.
     *
     * @param input the data to split. It is read until the end of the stream and is not closed.
     * @param consumer receives the chunks in order
     * @throws IOException if reading the input fails. Chunks delivered before the failure are not retracted.
     */
    void chunk(InputStream input, ChunkConsumer consumer) throws IOException;
}
