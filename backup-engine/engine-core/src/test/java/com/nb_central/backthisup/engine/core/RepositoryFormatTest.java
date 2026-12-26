package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Pins the values of repository format version 1 against literal values. A change to any of them is a format change,
 * so it must fail this test and must come with an ADR (conventions, section 4).
 */
class RepositoryFormatTest {

    @Test
    void pinsTheFormatVersionOneSizesAndLengths() {
        assertEquals(1, RepositoryFormat.VERSION);
        assertEquals(4_194_304, RepositoryFormat.CHUNK_SIZE);
        assertEquals(32, RepositoryFormat.CHUNK_ID_LENGTH);
        assertEquals(32, RepositoryFormat.KEY_LENGTH);
        assertEquals(16, RepositoryFormat.SALT_LENGTH);
        assertEquals(12, RepositoryFormat.GCM_NONCE_LENGTH);
        assertEquals(16, RepositoryFormat.GCM_TAG_LENGTH);
    }

    @Test
    void pinsTheValidationLimits() {
        assertEquals(1, RepositoryFormat.MIN_COMPRESSION_LEVEL);
        assertEquals(19, RepositoryFormat.MAX_COMPRESSION_LEVEL);
        assertEquals(19_456, RepositoryFormat.MIN_KDF_MEMORY_KIB);
        assertEquals(1_048_576, RepositoryFormat.MAX_KDF_MEMORY_KIB);
        assertEquals(2, RepositoryFormat.MIN_KDF_ITERATIONS);
        assertEquals(64, RepositoryFormat.MAX_KDF_ITERATIONS);
        assertEquals(1, RepositoryFormat.MIN_KDF_PARALLELISM);
        assertEquals(16, RepositoryFormat.MAX_KDF_PARALLELISM);
        assertEquals(4096, RepositoryFormat.MAX_PATH_BYTES);
        assertEquals(255, RepositoryFormat.MAX_PATH_SEGMENT_BYTES);
        assertEquals(255, RepositoryFormat.MAX_SOURCE_DEVICE_LENGTH);
    }

    @Test
    void pinsTheHkdfLabels() {
        assertEquals("backthisup/v1/data-encryption", KeyPurpose.DATA_ENCRYPTION.label());
        assertEquals("backthisup/v1/manifest-encryption", KeyPurpose.MANIFEST_ENCRYPTION.label());
        assertEquals("backthisup/v1/deduplication", KeyPurpose.DEDUPLICATION.label());
    }

    @Test
    void pinsTheWireCodesOfFormatEnums() {
        assertEquals("file", FileType.REGULAR_FILE.code());
        assertEquals("directory", FileType.DIRECTORY.code());
        assertEquals("symlink", FileType.SYMBOLIC_LINK.code());
        assertEquals("none", CompressionAlgorithm.NONE.code());
        assertEquals("zstd", CompressionAlgorithm.ZSTD.code());
        assertEquals("aes-256-gcm", EncryptionAlgorithm.AES_256_GCM.code());
        assertEquals("chunk", ObjectType.CHUNK.code());
        assertEquals("manifest", ObjectType.MANIFEST.code());
        assertEquals("passphrase-key-wrap", ObjectType.PASSPHRASE_KEY_WRAP.code());
        assertEquals("recovery-key-wrap", ObjectType.RECOVERY_KEY_WRAP.code());
    }

    @Test
    void encryptionAlgorithmParametersMatchTheConstants() {
        assertEquals(RepositoryFormat.GCM_NONCE_LENGTH, EncryptionAlgorithm.AES_256_GCM.nonceLength());
        assertEquals(RepositoryFormat.GCM_TAG_LENGTH, EncryptionAlgorithm.AES_256_GCM.tagLength());
    }
}
