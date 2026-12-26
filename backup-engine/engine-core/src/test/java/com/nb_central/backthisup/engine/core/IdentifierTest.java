package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class IdentifierTest {

    private static final String VALID_HEX = "0123456789abcdef".repeat(4);

    @Test
    void chunkIdAcceptsSixtyFourLowercaseHexCharacters() {
        assertEquals(VALID_HEX, new ChunkId(VALID_HEX).hex());
    }

    @Test
    void chunkIdRejectsUppercaseHexCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkId(VALID_HEX.toUpperCase()));
    }

    @Test
    void chunkIdRejectsIdentifiersOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkId(VALID_HEX.substring(1)));
        assertThrows(IllegalArgumentException.class, () -> new ChunkId(VALID_HEX + "0"));
        assertThrows(IllegalArgumentException.class, () -> new ChunkId(""));
    }

    @Test
    void chunkIdRejectsNonHexCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new ChunkId("g" + VALID_HEX.substring(1)));
    }

    @Test
    void chunkIdFromDigestEncodesEveryByteAsTwoLowercaseDigits() {
        byte[] digest = new byte[RepositoryFormat.CHUNK_ID_LENGTH];
        for (int i = 0; i < digest.length; i++) {
            digest[i] = (byte) i;
        }
        assertEquals("000102030405060708090a0b0c0d0e0f101112131415161718191a1b1c1d1e1f",
                ChunkId.fromDigest(digest).hex());
    }

    @Test
    void chunkIdFromDigestRejectsDigestsOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> ChunkId.fromDigest(new byte[31]));
        assertThrows(IllegalArgumentException.class, () -> ChunkId.fromDigest(new byte[33]));
    }

    @Test
    void identifiersRejectNullValues() {
        assertThrows(NullPointerException.class, () -> new ChunkId(null));
        assertThrows(NullPointerException.class, () -> ChunkId.fromDigest(null));
        assertThrows(NullPointerException.class, () -> new RepositoryId(null));
        assertThrows(NullPointerException.class, () -> new SnapshotId(null));
    }
}
