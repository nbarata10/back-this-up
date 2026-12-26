package com.nb_central.backthisup.engine.core;

/**
 * Raised when a backup source cannot be scanned at all, for example because its directory does not exist or cannot be
 * read. Inaccessible entries below a readable source are not this failure: they are reported as skipped entries.
 */
public class ScanFailedException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public ScanFailedException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public ScanFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
