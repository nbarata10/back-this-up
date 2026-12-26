package com.nb_central.backthisup.engine.core;

/**
 * Raised when decompressing a chunk would produce more bytes than the manifest allows. This protects against
 * decompression bombs. The output is discarded.
 */
public class DecompressionLimitExceededException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public DecompressionLimitExceededException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public DecompressionLimitExceededException(String message, Throwable cause) {
        super(message, cause);
    }
}
