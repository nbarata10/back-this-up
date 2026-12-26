package com.nb_central.backthisup.engine.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Configuration of a repository, stored as {@code config/repository-config.json} in the bucket. It holds the format
 * parameters, the key-derivation parameters and the wrapped master keys, and no plaintext secret.
 *
 * <p>Format version 1 fixes the chunk size, the compression algorithm and the encryption algorithm. The constructor
 * rejects any other value, so a configuration that was written with different parameters is never used silently
 * (AGENTS.md, section 6.1). The compression level is the only setting that a writer may choose.
 *
 * @param formatVersion the format version, which must be {@link RepositoryFormat#VERSION}
 * @param repositoryId the repository identifier
 * @param createdAt the time the repository was created
 * @param chunkSize the chunk size in bytes, which must be {@link RepositoryFormat#CHUNK_SIZE}
 * @param compression the repository compression, which must be {@link CompressionAlgorithm#ZSTD}
 * @param compressionLevel the Zstandard level, from {@link RepositoryFormat#MIN_COMPRESSION_LEVEL} to {@link RepositoryFormat#MAX_COMPRESSION_LEVEL}
 * @param encryption the encryption algorithm of every object in the repository
 * @param keyDerivation the Argon2id parameters and the salt for the passphrase
 * @param passphraseWrappedMasterKey the master key wrapped under the key derived from the passphrase
 * @param recoveryWrappedMasterKey the master key wrapped under the recovery key
 */
public record RepositoryConfig(
        int formatVersion,
        RepositoryId repositoryId,
        Instant createdAt,
        int chunkSize,
        CompressionAlgorithm compression,
        int compressionLevel,
        EncryptionAlgorithm encryption,
        KeyDerivationParameters keyDerivation,
        EncryptedData passphraseWrappedMasterKey,
        EncryptedData recoveryWrappedMasterKey) {

    /**
     * Checks the format version and the format-version-1 parameters.
     *
     * @throws UnsupportedFormatVersionException if {@code formatVersion} is not supported
     * @throws IllegalArgumentException if a parameter has a value that format version 1 does not allow
     */
    public RepositoryConfig {
        if (formatVersion != RepositoryFormat.VERSION) {
            throw new UnsupportedFormatVersionException("Repository format version " + formatVersion
                    + " is not supported; this engine reads version " + RepositoryFormat.VERSION);
        }
        Objects.requireNonNull(repositoryId, "repositoryId");
        Objects.requireNonNull(createdAt, "createdAt");
        Objects.requireNonNull(compression, "compression");
        Objects.requireNonNull(encryption, "encryption");
        Objects.requireNonNull(keyDerivation, "keyDerivation");
        Objects.requireNonNull(passphraseWrappedMasterKey, "passphraseWrappedMasterKey");
        Objects.requireNonNull(recoveryWrappedMasterKey, "recoveryWrappedMasterKey");
        if (chunkSize != RepositoryFormat.CHUNK_SIZE) {
            throw new IllegalArgumentException("Format version " + RepositoryFormat.VERSION + " uses "
                    + RepositoryFormat.CHUNK_SIZE + "-byte chunks");
        }
        if (compression != CompressionAlgorithm.ZSTD) {
            throw new IllegalArgumentException("Format version " + RepositoryFormat.VERSION
                    + " repositories compress with Zstandard");
        }
        if (compressionLevel < RepositoryFormat.MIN_COMPRESSION_LEVEL
                || compressionLevel > RepositoryFormat.MAX_COMPRESSION_LEVEL) {
            throw new IllegalArgumentException("Compression level must be between "
                    + RepositoryFormat.MIN_COMPRESSION_LEVEL + " and " + RepositoryFormat.MAX_COMPRESSION_LEVEL);
        }
        if (passphraseWrappedMasterKey.algorithm() != encryption
                || recoveryWrappedMasterKey.algorithm() != encryption) {
            throw new IllegalArgumentException("Wrapped master keys must use the repository encryption algorithm");
        }
    }
}
