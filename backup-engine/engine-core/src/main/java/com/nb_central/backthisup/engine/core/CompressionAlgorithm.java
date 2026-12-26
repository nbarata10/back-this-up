package com.nb_central.backthisup.engine.core;

/**
 * Compression applied to a chunk before it is encrypted.
 *
 * <p>{@link #NONE} records a chunk that is stored as it is, because compression did not make it smaller. A repository
 * always compresses with {@link #ZSTD} in format version 1, so {@link #NONE} is never the repository setting.
 */
public enum CompressionAlgorithm {

    /** The chunk is stored uncompressed. */
    NONE("none"),

    /** Zstandard. */
    ZSTD("zstd");

    private final String code;

    CompressionAlgorithm(String code) {
        this.code = code;
    }

    /**
     * Code used in repository objects. It is part of the format and does not depend on the Java constant name.
     *
     * @return the format code
     */
    public String code() {
        return code;
    }
}
