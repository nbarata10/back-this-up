package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class CompressedDataTest {

    @Test
    void recordsWhetherTheChunkWasCompressed() {
        assertEquals(CompressionAlgorithm.NONE,
                new CompressedData(CompressionAlgorithm.NONE, Fixtures.bytes(5, 1)).algorithm());
        assertEquals(CompressionAlgorithm.ZSTD,
                new CompressedData(CompressionAlgorithm.ZSTD, Fixtures.bytes(5, 1)).algorithm());
    }

    @Test
    void rejectsEmptyPayload() {
        assertThrows(IllegalArgumentException.class, () -> new CompressedData(CompressionAlgorithm.ZSTD, new byte[0]));
    }

    @Test
    void requiresAlgorithmAndPayload() {
        assertThrows(NullPointerException.class, () -> new CompressedData(null, Fixtures.bytes(5, 1)));
        assertThrows(NullPointerException.class, () -> new CompressedData(CompressionAlgorithm.NONE, null));
    }

    @Test
    void copiesThePayloadInAndOut() {
        byte[] payload = Fixtures.bytes(5, 1);
        CompressedData data = new CompressedData(CompressionAlgorithm.NONE, payload);
        payload[0] = 9;
        data.payload()[1] = 9;
        assertArrayEquals(Fixtures.bytes(5, 1), data.payload());
    }

    @Test
    void comparesByContent() {
        CompressedData first = new CompressedData(CompressionAlgorithm.ZSTD, Fixtures.bytes(5, 1));
        CompressedData second = new CompressedData(CompressionAlgorithm.ZSTD, Fixtures.bytes(5, 1));
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(new CompressedData(CompressionAlgorithm.NONE, Fixtures.bytes(5, 1))));
    }
}
