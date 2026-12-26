package com.nb_central.backthisup.engine.core;

/**
 * Raised when manifest bytes are not a well-formed manifest: they are truncated, have an unexpected structure, or break
 * a snapshot invariant. The manifest must not be used.
 */
public class InvalidManifestException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public InvalidManifestException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public InvalidManifestException(String message, Throwable cause) {
        super(message, cause);
    }
}
