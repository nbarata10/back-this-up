package com.nb_central.backthisup.engine.core;

/**
 * Format-critical constants and validation limits of repository format version 1.
 *
 * <p>Changing a value here changes the repository format. That needs an ADR and a migration plan, or a new repository.
 * The limits bound what a reader accepts from storage, so they are part of the format too. The chosen values are listed
 * in {@code docs/architecture/repository-format.md}.
 */
public final class RepositoryFormat {

    /** Repository format version implemented by this engine. */
    public static final int VERSION = 1;

    /** Fixed chunk size in bytes (4 MiB). It is also the largest uncompressed size of one chunk. */
    public static final int CHUNK_SIZE = 4 * 1024 * 1024;

    /** Length in bytes of a chunk identifier, which is an HMAC-SHA-256 output. */
    public static final int CHUNK_ID_LENGTH = 32;

    /** Length in bytes of every symmetric key: the AES-256 keys and the HMAC-SHA-256 key. */
    public static final int KEY_LENGTH = 32;

    /** Length in bytes of the Argon2id salt (128 bits). */
    public static final int SALT_LENGTH = 16;

    /** Length in bytes of an AES-GCM nonce (96 bits). */
    public static final int GCM_NONCE_LENGTH = 12;

    /** Length in bytes of an AES-GCM authentication tag (128 bits). */
    public static final int GCM_TAG_LENGTH = 16;

    /** Lowest Zstandard compression level accepted for a repository. */
    public static final int MIN_COMPRESSION_LEVEL = 1;

    /**
     * Highest Zstandard compression level accepted for a repository. Levels 20 to 22 need much more memory for
     * compression and decompression, so format version 1 does not allow them.
     */
    public static final int MAX_COMPRESSION_LEVEL = 19;

    /** Lowest Argon2id memory cost in KiB: 19 MiB, the OWASP minimum. Treated as a floor, not a target. */
    public static final int MIN_KDF_MEMORY_KIB = 19 * 1024;

    /** Highest Argon2id memory cost in KiB: 1 GiB. Provisional until the cost parameters are calibrated. */
    public static final int MAX_KDF_MEMORY_KIB = 1024 * 1024;

    /** Lowest Argon2id time cost (number of passes). */
    public static final int MIN_KDF_ITERATIONS = 2;

    /** Highest Argon2id time cost (number of passes). Provisional until the cost parameters are calibrated. */
    public static final int MAX_KDF_ITERATIONS = 64;

    /** Lowest Argon2id parallelism (number of lanes). */
    public static final int MIN_KDF_PARALLELISM = 1;

    /** Highest Argon2id parallelism (number of lanes). Provisional until the cost parameters are calibrated. */
    public static final int MAX_KDF_PARALLELISM = 16;

    /** Largest relative path or symbolic link target, in UTF-8 bytes. */
    public static final int MAX_PATH_BYTES = 4096;

    /** Largest path segment, in UTF-8 bytes. */
    public static final int MAX_PATH_SEGMENT_BYTES = 255;

    /** Largest source device name, in characters. */
    public static final int MAX_SOURCE_DEVICE_LENGTH = 255;

    private RepositoryFormat() {
    }
}
