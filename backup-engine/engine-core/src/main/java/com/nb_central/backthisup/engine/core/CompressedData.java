package com.nb_central.backthisup.engine.core;

import java.util.Arrays;
import java.util.Objects;

/**
 * Stored form of a chunk after compression, before encryption. The uncompressed size is not kept here. It is recorded in
 * the manifest's {@link ChunkReference}.
 *
 * <p>Arrays are copied when the record is created and when they are read. {@code toString} shows only the size.
 *
 * @param algorithm {@link CompressionAlgorithm#NONE} when the payload is the uncompressed chunk itself
 * @param payload the stored bytes, which are never empty
 */
public record CompressedData(CompressionAlgorithm algorithm, byte[] payload) {

    /**
     * Copies the payload and checks it.
     *
     * @throws NullPointerException if the algorithm or the payload is null
     * @throws IllegalArgumentException if the payload is empty
     */
    public CompressedData {
        Objects.requireNonNull(algorithm, "algorithm");
        payload = Objects.requireNonNull(payload, "payload").clone();
        if (payload.length == 0) {
            throw new IllegalArgumentException("Compressed payload must not be empty");
        }
    }

    /**
     * Returns a copy of the payload.
     *
     * @return the stored bytes
     */
    @Override
    public byte[] payload() {
        return payload.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof CompressedData that
                && algorithm == that.algorithm
                && Arrays.equals(payload, that.payload);
    }

    @Override
    public int hashCode() {
        return Objects.hash(algorithm, Arrays.hashCode(payload));
    }

    @Override
    public String toString() {
        return "CompressedData[algorithm=" + algorithm + ", payload=" + payload.length + " bytes]";
    }
}
