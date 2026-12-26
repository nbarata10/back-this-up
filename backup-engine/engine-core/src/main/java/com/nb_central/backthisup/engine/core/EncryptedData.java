package com.nb_central.backthisup.engine.core;

import java.util.Arrays;
import java.util.Objects;

/**
 * Output of an {@link EncryptionService}: a nonce and a ciphertext. The ciphertext ends with the authentication tag.
 *
 * <p>The layout is the one that the JDK's AES-GCM produces: the encrypted bytes, followed by the tag. Arrays are copied
 * when the record is created and when they are read, so the record cannot change after it is created. {@code toString}
 * shows only the sizes.
 *
 * @param algorithm the algorithm that produced the data
 * @param nonce the nonce, whose length is {@link EncryptionAlgorithm#nonceLength()}
 * @param ciphertext the encrypted bytes followed by the authentication tag, at least {@link EncryptionAlgorithm#tagLength()} bytes
 */
public record EncryptedData(EncryptionAlgorithm algorithm, byte[] nonce, byte[] ciphertext) {

    /**
     * Copies the arrays and checks their lengths against the algorithm.
     *
     * @throws NullPointerException if a component is null
     * @throws IllegalArgumentException if the nonce has the wrong length, or the ciphertext is shorter than the tag
     */
    public EncryptedData {
        Objects.requireNonNull(algorithm, "algorithm");
        nonce = Objects.requireNonNull(nonce, "nonce").clone();
        ciphertext = Objects.requireNonNull(ciphertext, "ciphertext").clone();
        if (nonce.length != algorithm.nonceLength()) {
            throw new IllegalArgumentException("Nonce must be " + algorithm.nonceLength() + " bytes for " + algorithm.code());
        }
        if (ciphertext.length < algorithm.tagLength()) {
            throw new IllegalArgumentException("Ciphertext is shorter than the authentication tag");
        }
    }

    /**
     * Returns a copy of the nonce.
     *
     * @return the nonce
     */
    @Override
    public byte[] nonce() {
        return nonce.clone();
    }

    /**
     * Returns a copy of the ciphertext, which ends with the authentication tag.
     *
     * @return the encrypted bytes followed by the tag
     */
    @Override
    public byte[] ciphertext() {
        return ciphertext.clone();
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof EncryptedData that
                && algorithm == that.algorithm
                && Arrays.equals(nonce, that.nonce)
                && Arrays.equals(ciphertext, that.ciphertext);
    }

    @Override
    public int hashCode() {
        return Objects.hash(algorithm, Arrays.hashCode(nonce), Arrays.hashCode(ciphertext));
    }

    @Override
    public String toString() {
        return "EncryptedData[algorithm=" + algorithm + ", nonce=" + nonce.length
                + " bytes, ciphertext=" + ciphertext.length + " bytes]";
    }
}
