package com.nb_central.backthisup.engine.core;

/**
 * Base class of the failures that the backup engine reports.
 *
 * <p>It is unchecked, so that it can cross streams and callbacks. Messages never contain secrets, key material, file
 * contents or file paths.
 */
public class EngineException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public EngineException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public EngineException(String message, Throwable cause) {
        super(message, cause);
    }
}
