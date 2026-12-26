package com.nb_central.backthisup.engine.core;

import java.util.Arrays;
import java.util.Objects;

/**
 * The unlocked keys of one repository: one key for each {@link KeyPurpose}.
 *
 * <p>This is not a record. It holds secret material that must be cleared, and it must not generate {@code equals} or
 * {@code toString} over that material. Each key is copied when this object is created, so the caller clears its own
 * copies. The accessors return the live arrays. Callers must not modify them, and must not keep them after {@link #close()}.
 * The JVM does not guarantee that every copy is erased (security model, section 4).
 */
public final class RepositoryKeys implements AutoCloseable {

    private final byte[] dataEncryptionKey;
    private final byte[] manifestEncryptionKey;
    private final byte[] deduplicationKey;
    private volatile boolean closed;

    /**
     * Creates the unlocked keys from three existing keys. Each key is copied, so the caller clears its own copies.
     *
     * @param dataEncryptionKey the chunk encryption key, {@link RepositoryFormat#KEY_LENGTH} bytes
     * @param manifestEncryptionKey the manifest encryption key, {@link RepositoryFormat#KEY_LENGTH} bytes
     * @param deduplicationKey the chunk identification key, {@link RepositoryFormat#KEY_LENGTH} bytes
     * @throws NullPointerException if a key is null
     * @throws IllegalArgumentException if a key has the wrong length
     */
    public RepositoryKeys(byte[] dataEncryptionKey, byte[] manifestEncryptionKey, byte[] deduplicationKey) {
        this.dataEncryptionKey = copyKey(dataEncryptionKey, "Data encryption key");
        this.manifestEncryptionKey = copyKey(manifestEncryptionKey, "Manifest encryption key");
        this.deduplicationKey = copyKey(deduplicationKey, "Deduplication key");
    }

    /**
     * Returns the chunk encryption key. It is valid until this object is closed.
     *
     * @return the live chunk encryption key
     * @throws IllegalStateException if this object is closed
     */
    public byte[] dataEncryptionKey() {
        return open(dataEncryptionKey);
    }

    /**
     * Returns the manifest encryption key. It is valid until this object is closed.
     *
     * @return the live manifest encryption key
     * @throws IllegalStateException if this object is closed
     */
    public byte[] manifestEncryptionKey() {
        return open(manifestEncryptionKey);
    }

    /**
     * Returns the chunk identification key. It is valid until this object is closed.
     *
     * @return the live chunk identification key
     * @throws IllegalStateException if this object is closed
     */
    public byte[] deduplicationKey() {
        return open(deduplicationKey);
    }

    /**
     * Clears all keys. Calling it again has no effect.
     */
    @Override
    public void close() {
        Arrays.fill(dataEncryptionKey, (byte) 0);
        Arrays.fill(manifestEncryptionKey, (byte) 0);
        Arrays.fill(deduplicationKey, (byte) 0);
        closed = true;
    }

    @Override
    public String toString() {
        return "RepositoryKeys[redacted]";
    }

    private byte[] open(byte[] key) {
        if (closed) {
            throw new IllegalStateException("Repository keys are closed");
        }
        return key;
    }

    private static byte[] copyKey(byte[] key, String name) {
        Objects.requireNonNull(key, name);
        if (key.length != RepositoryFormat.KEY_LENGTH) {
            throw new IllegalArgumentException(name + " must be " + RepositoryFormat.KEY_LENGTH + " bytes");
        }
        return key.clone();
    }
}
