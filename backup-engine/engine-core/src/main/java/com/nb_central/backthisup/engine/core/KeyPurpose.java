package com.nb_central.backthisup.engine.core;

/**
 * Purposes of the keys that HKDF-SHA-256 derives from the repository master key. Each purpose has its own label, so no
 * key is ever used for two purposes.
 */
public enum KeyPurpose {

    /** AES-256 key that encrypts chunks. */
    DATA_ENCRYPTION("backthisup/v" + RepositoryFormat.VERSION + "/data-encryption"),

    /** AES-256 key that encrypts manifests. */
    MANIFEST_ENCRYPTION("backthisup/v" + RepositoryFormat.VERSION + "/manifest-encryption"),

    /** HMAC-SHA-256 key that computes chunk identifiers. */
    DEDUPLICATION("backthisup/v" + RepositoryFormat.VERSION + "/deduplication");

    private final String label;

    KeyPurpose(String label) {
        this.label = label;
    }

    /**
     * HKDF info label. It is part of the format, so it must not change for an existing repository.
     *
     * @return the label
     */
    public String label() {
        return label;
    }
}
