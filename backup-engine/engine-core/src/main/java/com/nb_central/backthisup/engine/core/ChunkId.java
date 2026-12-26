package com.nb_central.backthisup.engine.core;

import java.util.HexFormat;
import java.util.Objects;

/**
 * Identifier of a chunk: the HMAC-SHA-256 of its uncompressed content, written as lowercase hexadecimal.
 *
 * <p>The identifier is deterministic within a repository, and it is keyed. A plain hash of the content is not used,
 * because it would reveal which content a repository contains.
 *
 * @param hex the identifier in lowercase hexadecimal, exactly {@code 2 * CHUNK_ID_LENGTH} characters long
 */
public record ChunkId(String hex) {

    private static final int HEX_LENGTH = 2 * RepositoryFormat.CHUNK_ID_LENGTH;

    /**
     * Checks that the identifier is lowercase hexadecimal of the right length.
     *
     * @throws NullPointerException if the identifier is null
     * @throws IllegalArgumentException if the identifier is not {@code 2 * CHUNK_ID_LENGTH} lowercase hexadecimal characters
     */
    public ChunkId {
        Objects.requireNonNull(hex, "hex");
        if (hex.length() != HEX_LENGTH || !isLowerHex(hex)) {
            throw new IllegalArgumentException("Chunk identifier must be " + HEX_LENGTH + " lowercase hexadecimal characters");
        }
    }

    /**
     * Creates the identifier from a raw HMAC-SHA-256 output.
     *
     * @param digest the raw digest
     * @return the identifier
     * @throws IllegalArgumentException if the digest is not {@link RepositoryFormat#CHUNK_ID_LENGTH} bytes long
     */
    public static ChunkId fromDigest(byte[] digest) {
        Objects.requireNonNull(digest, "digest");
        if (digest.length != RepositoryFormat.CHUNK_ID_LENGTH) {
            throw new IllegalArgumentException("Chunk identifier digest must be " + RepositoryFormat.CHUNK_ID_LENGTH + " bytes");
        }
        return new ChunkId(HexFormat.of().formatHex(digest));
    }

    private static boolean isLowerHex(String value) {
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            if (!((c >= '0' && c <= '9') || (c >= 'a' && c <= 'f'))) {
                return false;
            }
        }
        return true;
    }
}
