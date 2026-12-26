package com.nb_central.backthisup.engine.core;

/**
 * Raised when a chunk does not match what the manifest says about it: its identifier, its uncompressed size, or its
 * stored form is malformed. The restore must stop, and no partial file may be presented as complete.
 */
public class ChunkIntegrityException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public ChunkIntegrityException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public ChunkIntegrityException(String message, Throwable cause) {
        super(message, cause);
    }
}
