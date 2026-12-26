package com.nb_central.backthisup.engine.core;

import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * Valid instances of the engine-core types, for tests. Each factory returns a fresh object.
 */
final class Fixtures {

    static final Instant NOW = Instant.parse("2026-12-25T10:00:00Z");
    static final RepositoryId REPOSITORY_ID = new RepositoryId(UUID.fromString("0f8fad5b-d9cb-469f-a165-8c2a3b4d5e6f"));
    static final SnapshotId SNAPSHOT_ID = new SnapshotId(UUID.fromString("1b4e28ba-2fa1-41d2-883f-0016d3cca427"));

    private Fixtures() {
    }

    static ChunkId chunkId(int seed) {
        return new ChunkId(String.format("%064x", seed));
    }

    static byte[] bytes(int length, int value) {
        byte[] bytes = new byte[length];
        Arrays.fill(bytes, (byte) value);
        return bytes;
    }

    static RelativePath path(String value) {
        return new RelativePath(value);
    }

    static FileMetadata metadata(long size) {
        return new FileMetadata(size, NOW, 0644);
    }

    static ChunkReference chunk(int seed, int sequenceNumber, int uncompressedSize) {
        return new ChunkReference(chunkId(seed), sequenceNumber, uncompressedSize);
    }

    static BackupSource source(String name) {
        return new BackupSource(name, Path.of("/data", name));
    }

    static BackupOptions options() {
        return new BackupOptions(SymbolicLinkPolicy.STORE_AS_LINK, List.of());
    }

    static BackupStatistics statistics() {
        return new BackupStatistics(1, 0, 10, 0, 1, 10);
    }

    static EncryptedData encryptedData() {
        return new EncryptedData(EncryptionAlgorithm.AES_256_GCM, bytes(12, 1), bytes(16, 2));
    }

    static KeyDerivationParameters keyDerivation() {
        return new KeyDerivationParameters(19 * 1024, 2, 1, bytes(16, 3));
    }

    static RepositoryConfig config() {
        return new RepositoryConfig(1, REPOSITORY_ID, NOW, RepositoryFormat.CHUNK_SIZE, CompressionAlgorithm.ZSTD, 3,
                EncryptionAlgorithm.AES_256_GCM, keyDerivation(), encryptedData(), encryptedData());
    }

    static RepositoryKeys keys() {
        return new RepositoryKeys(bytes(32, 4), bytes(32, 5), bytes(32, 6));
    }

    /**
     * A random source that always fills the buffer with one value, so that tests can see the value was used.
     */
    static final class FixedRandom extends SecureRandom {

        private static final long serialVersionUID = 1L;

        private final byte value;

        FixedRandom(byte value) {
            this.value = value;
        }

        @Override
        public void nextBytes(byte[] bytes) {
            Arrays.fill(bytes, value);
        }
    }
}
