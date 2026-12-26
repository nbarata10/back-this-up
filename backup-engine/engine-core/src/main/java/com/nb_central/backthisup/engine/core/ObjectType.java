package com.nb_central.backthisup.engine.core;

/**
 * Kinds of encrypted repository object. Each kind has its own associated data, so an object of one kind cannot be
 * replayed as an object of another kind.
 */
public enum ObjectType {

    /** An encrypted chunk. */
    CHUNK("chunk"),

    /** An encrypted manifest. */
    MANIFEST("manifest"),

    /** The master key, wrapped under the key derived from the passphrase. */
    PASSPHRASE_KEY_WRAP("passphrase-key-wrap"),

    /** The master key, wrapped under the recovery key. */
    RECOVERY_KEY_WRAP("recovery-key-wrap");

    private final String code;

    ObjectType(String code) {
        this.code = code;
    }

    /**
     * Code used in associated data. It is part of the format and does not depend on the Java constant name.
     *
     * @return the format code
     */
    public String code() {
        return code;
    }
}
