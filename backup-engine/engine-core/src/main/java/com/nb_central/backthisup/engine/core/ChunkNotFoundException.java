package com.nb_central.backthisup.engine.core;

/**
 * Raised when a chunk that the manifest references is not in the storage. The restore must stop.
 */
public class ChunkNotFoundException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure, which may name the chunk identifier
     */
    public ChunkNotFoundException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure, which may name the chunk identifier
     * @param cause the underlying failure
     */
    public ChunkNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }
}
