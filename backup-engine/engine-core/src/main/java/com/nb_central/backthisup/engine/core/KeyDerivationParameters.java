package com.nb_central.backthisup.engine.core;

import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Objects;

/**
 * Argon2id cost parameters and the salt that derive the key-encryption key from the passphrase.
 *
 * <p>The values are stored in the repository configuration, so every agent derives the same key. The bounds are checked
 * when the record is created, which is before any memory is allocated for the derivation. The cost values are provisional
 * until they are calibrated on the target hardware (security model, decision 2). Arrays are copied on the way in and out,
 * and {@code toString} omits the salt.
 *
 * @param memoryKiB memory cost in KiB, from {@link RepositoryFormat#MIN_KDF_MEMORY_KIB} to {@link RepositoryFormat#MAX_KDF_MEMORY_KIB}
 * @param iterations time cost, from {@link RepositoryFormat#MIN_KDF_ITERATIONS} to {@link RepositoryFormat#MAX_KDF_ITERATIONS}
 * @param parallelism number of lanes, from {@link RepositoryFormat#MIN_KDF_PARALLELISM} to {@link RepositoryFormat#MAX_KDF_PARALLELISM}
 * @param salt random salt of {@link RepositoryFormat#SALT_LENGTH} bytes
 */
public record KeyDerivationParameters(int memoryKiB, int iterations, int parallelism, byte[] salt) {

    /**
     * Checks the cost bounds and the salt length. The bounds are checked before any memory is allocated.
     *
     * @throws NullPointerException if the salt is null
     * @throws IllegalArgumentException if a cost is out of range, or the salt has the wrong length
     */
    public KeyDerivationParameters {
        requireInRange(memoryKiB, RepositoryFormat.MIN_KDF_MEMORY_KIB, RepositoryFormat.MAX_KDF_MEMORY_KIB, "memoryKiB");
        requireInRange(iterations, RepositoryFormat.MIN_KDF_ITERATIONS, RepositoryFormat.MAX_KDF_ITERATIONS, "iterations");
        requireInRange(parallelism, RepositoryFormat.MIN_KDF_PARALLELISM, RepositoryFormat.MAX_KDF_PARALLELISM, "parallelism");
        salt = Objects.requireNonNull(salt, "salt").clone();
        if (salt.length != RepositoryFormat.SALT_LENGTH) {
            throw new IllegalArgumentException("Salt must be " + RepositoryFormat.SALT_LENGTH + " bytes");
        }
    }

    /**
     * Creates parameters with a new random salt.
     *
     * @param random the source of the salt, which must be cryptographically secure
     * @param memoryKiB memory cost in KiB
     * @param iterations time cost
     * @param parallelism number of lanes
     * @return the parameters
     * @throws IllegalArgumentException if a cost is out of range
     */
    public static KeyDerivationParameters generate(SecureRandom random, int memoryKiB, int iterations, int parallelism) {
        Objects.requireNonNull(random, "random");
        byte[] salt = new byte[RepositoryFormat.SALT_LENGTH];
        random.nextBytes(salt);
        return new KeyDerivationParameters(memoryKiB, iterations, parallelism, salt);
    }

    /**
     * Returns a copy of the salt.
     *
     * @return the salt
     */
    @Override
    public byte[] salt() {
        return salt.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof KeyDerivationParameters that
                && memoryKiB == that.memoryKiB
                && iterations == that.iterations
                && parallelism == that.parallelism
                && Arrays.equals(salt, that.salt);
    }

    @Override
    public int hashCode() {
        return Objects.hash(memoryKiB, iterations, parallelism, Arrays.hashCode(salt));
    }

    @Override
    public String toString() {
        return "KeyDerivationParameters[memoryKiB=" + memoryKiB + ", iterations=" + iterations
                + ", parallelism=" + parallelism + "]";
    }

    private static void requireInRange(int value, int min, int max, String name) {
        if (value < min || value > max) {
            throw new IllegalArgumentException(name + " must be between " + min + " and " + max);
        }
    }
}
