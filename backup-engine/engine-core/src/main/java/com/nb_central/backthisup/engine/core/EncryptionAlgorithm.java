package com.nb_central.backthisup.engine.core;

/**
 * Authenticated encryption algorithms. The parameters of each algorithm are part of the repository format.
 */
public enum EncryptionAlgorithm {

    /** AES-256 in Galois/Counter Mode, with 96-bit nonces and 128-bit authentication tags. */
    AES_256_GCM("aes-256-gcm", RepositoryFormat.GCM_NONCE_LENGTH, RepositoryFormat.GCM_TAG_LENGTH);

    private final String code;
    private final int nonceLength;
    private final int tagLength;

    EncryptionAlgorithm(String code, int nonceLength, int tagLength) {
        this.code = code;
        this.nonceLength = nonceLength;
        this.tagLength = tagLength;
    }

    /**
     * Code used in repository objects. It is part of the format and does not depend on the Java constant name.
     *
     * @return the format code
     */
    public String code() {
        return code;
    }

    /**
     * Nonce length in bytes.
     *
     * @return the nonce length
     */
    public int nonceLength() {
        return nonceLength;
    }

    /**
     * Authentication tag length in bytes.
     *
     * @return the tag length
     */
    public int tagLength() {
        return tagLength;
    }
}
