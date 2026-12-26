package com.nb_central.backthisup.engine.core;

/**
 * Raised when ciphertext does not authenticate. The cause can be a wrong key, modified data, or associated data that does
 * not match the object's position. Callers must not use any part of the plaintext.
 */
public class DecryptionFailedException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public DecryptionFailedException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public DecryptionFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
