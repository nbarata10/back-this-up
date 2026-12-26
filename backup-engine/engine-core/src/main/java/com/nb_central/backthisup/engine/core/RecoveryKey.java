package com.nb_central.backthisup.engine.core;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Objects;

/**
 * Random secret that wraps the master key independently of the passphrase. The owner receives it once, when the
 * repository is created, and stores it offline. The Control Plane never stores it.
 *
 * <p>This is not a record, for the same reason as {@link RepositoryKeys}: the secret must be cleared by {@link #close()}.
 * The text encoding for display is not part of this class. It is decision 3 in the security model.
 */
public final class RecoveryKey implements AutoCloseable {

    private final byte[] secret;
    private volatile boolean closed;

    /**
     * Creates a recovery key from an existing secret. The secret is copied, so the caller clears its own copy.
     *
     * @param secret the secret, {@link RepositoryFormat#KEY_LENGTH} bytes
     * @throws NullPointerException if the secret is null
     * @throws IllegalArgumentException if the secret has the wrong length
     */
    public RecoveryKey(byte[] secret) {
        Objects.requireNonNull(secret, "secret");
        if (secret.length != RepositoryFormat.KEY_LENGTH) {
            throw new IllegalArgumentException("Recovery key must be " + RepositoryFormat.KEY_LENGTH + " bytes");
        }
        this.secret = secret.clone();
    }

    /**
     * Generates a new recovery key.
     *
     * @param random the source of the secret, which must be cryptographically secure
     * @return the new recovery key
     */
    public static RecoveryKey generate(SecureRandom random) {
        Objects.requireNonNull(random, "random");
        byte[] bytes = new byte[RepositoryFormat.KEY_LENGTH];
        try {
            random.nextBytes(bytes);
            return new RecoveryKey(bytes);
        } finally {
            Arrays.fill(bytes, (byte) 0);
        }
    }

    /**
     * Returns the live secret. The caller must not keep it after {@link #close()}.
     *
     * @return the live secret
     * @throws IllegalStateException if this object is closed
     */
    public byte[] secret() {
        if (closed) {
            throw new IllegalStateException("Recovery key is closed");
        }
        return secret;
    }

    /**
     * Clears the secret. Calling it again has no effect.
     */
    @Override
    public void close() {
        Arrays.fill(secret, (byte) 0);
        closed = true;
    }

    @Override
    public String toString() {
        return "RecoveryKey[redacted]";
    }
}
