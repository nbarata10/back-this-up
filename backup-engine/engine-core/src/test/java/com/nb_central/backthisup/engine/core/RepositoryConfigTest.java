package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RepositoryConfigTest {

    private static RepositoryConfig withChunkSize(int chunkSize) {
        return new RepositoryConfig(1, Fixtures.REPOSITORY_ID, Fixtures.NOW, chunkSize, CompressionAlgorithm.ZSTD, 3,
                EncryptionAlgorithm.AES_256_GCM, Fixtures.keyDerivation(), Fixtures.encryptedData(),
                Fixtures.encryptedData());
    }

    private static RepositoryConfig withCompression(CompressionAlgorithm compression, int level) {
        return new RepositoryConfig(1, Fixtures.REPOSITORY_ID, Fixtures.NOW, RepositoryFormat.CHUNK_SIZE, compression,
                level, EncryptionAlgorithm.AES_256_GCM, Fixtures.keyDerivation(), Fixtures.encryptedData(),
                Fixtures.encryptedData());
    }

    @Test
    void acceptsTheFormatVersionOneParameters() {
        RepositoryConfig config = Fixtures.config();
        assertEquals(RepositoryFormat.CHUNK_SIZE, config.chunkSize());
        assertEquals(CompressionAlgorithm.ZSTD, config.compression());
    }

    @Test
    void rejectsAnUnsupportedFormatVersion() {
        assertThrows(UnsupportedFormatVersionException.class, () -> new RepositoryConfig(2, Fixtures.REPOSITORY_ID,
                Fixtures.NOW, RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3,
                EncryptionAlgorithm.AES_256_GCM, Fixtures.keyDerivation(), Fixtures.encryptedData(),
                Fixtures.encryptedData()));
        assertThrows(UnsupportedFormatVersionException.class, () -> new RepositoryConfig(0, Fixtures.REPOSITORY_ID,
                Fixtures.NOW, RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3,
                EncryptionAlgorithm.AES_256_GCM, Fixtures.keyDerivation(), Fixtures.encryptedData(),
                Fixtures.encryptedData()));
    }

    @Test
    void rejectsAChunkSizeOtherThanFourMiB() {
        assertThrows(IllegalArgumentException.class, () -> withChunkSize(1024 * 1024));
        assertThrows(IllegalArgumentException.class, () -> withChunkSize(RepositoryFormat.CHUNK_SIZE + 1));
    }

    @Test
    void rejectsNoCompressionAsTheRepositorySetting() {
        assertThrows(IllegalArgumentException.class, () -> withCompression(CompressionAlgorithm.NONE, 3));
    }

    @Test
    void acceptsTheFirstAndLastAllowedCompressionLevels() {
        assertDoesNotThrow(() -> withCompression(CompressionAlgorithm.ZSTD, RepositoryFormat.MIN_COMPRESSION_LEVEL));
        assertDoesNotThrow(() -> withCompression(CompressionAlgorithm.ZSTD, RepositoryFormat.MAX_COMPRESSION_LEVEL));
    }

    @Test
    void rejectsCompressionLevelsOutsideTheAllowedRange() {
        assertThrows(IllegalArgumentException.class, () -> withCompression(CompressionAlgorithm.ZSTD,
                RepositoryFormat.MIN_COMPRESSION_LEVEL - 1));
        assertThrows(IllegalArgumentException.class, () -> withCompression(CompressionAlgorithm.ZSTD,
                RepositoryFormat.MAX_COMPRESSION_LEVEL + 1));
    }

    @Test
    void requiresEveryComponent() {
        assertThrows(NullPointerException.class, () -> new RepositoryConfig(1, null, Fixtures.NOW,
                RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3, EncryptionAlgorithm.AES_256_GCM,
                Fixtures.keyDerivation(), Fixtures.encryptedData(), Fixtures.encryptedData()));
        assertThrows(NullPointerException.class, () -> new RepositoryConfig(1, Fixtures.REPOSITORY_ID, null,
                RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3, EncryptionAlgorithm.AES_256_GCM,
                Fixtures.keyDerivation(), Fixtures.encryptedData(), Fixtures.encryptedData()));
        assertThrows(NullPointerException.class, () -> new RepositoryConfig(1, Fixtures.REPOSITORY_ID, Fixtures.NOW,
                RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3, EncryptionAlgorithm.AES_256_GCM, null,
                Fixtures.encryptedData(), Fixtures.encryptedData()));
        assertThrows(NullPointerException.class, () -> new RepositoryConfig(1, Fixtures.REPOSITORY_ID, Fixtures.NOW,
                RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3, EncryptionAlgorithm.AES_256_GCM,
                Fixtures.keyDerivation(), null, Fixtures.encryptedData()));
        assertThrows(NullPointerException.class, () -> new RepositoryConfig(1, Fixtures.REPOSITORY_ID, Fixtures.NOW,
                RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3, EncryptionAlgorithm.AES_256_GCM,
                Fixtures.keyDerivation(), Fixtures.encryptedData(), null));
    }
}
