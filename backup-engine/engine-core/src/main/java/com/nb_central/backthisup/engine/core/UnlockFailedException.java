package com.nb_central.backthisup.engine.core;

/**
 * Raised when a repository cannot be unlocked: the passphrase or recovery key is wrong, or the key configuration does
 * not authenticate. The message does not say which of these happened.
 */
public class UnlockFailedException extends EngineException {

    private static final long serialVersionUID = 1L;

    /**
     * Creates the exception with a message.
     *
     * @param message the description of the failure
     */
    public UnlockFailedException(String message) {
        super(message);
    }

    /**
     * Creates the exception with a message and the failure that caused it.
     *
     * @param message the description of the failure
     * @param cause the underlying failure
     */
    public UnlockFailedException(String message, Throwable cause) {
        super(message, cause);
    }
}
