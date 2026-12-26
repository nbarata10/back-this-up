package com.nb_central.backthisup.engine.core;

/**
 * Raised when a repository object declares a format version that this engine does not read. The engine never guesses
 * how to read an unknown version.
 */
public class UnsupportedFormatVersionException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure, including the version found and the versions supported
     */
    public UnsupportedFormatVersionException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure, including the version found and the versions supported
     * @param cause the underlying failure
     */
    public UnsupportedFormatVersionException(String message, Throwable cause) {
        super(message, cause);
    }
}
