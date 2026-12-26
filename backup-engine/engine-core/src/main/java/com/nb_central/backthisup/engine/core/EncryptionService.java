package com.nb_central.backthisup.engine.core;

/**
 * Authenticated encryption with one key.
 *
 * <p>An instance is bound to one key. Use one instance for each {@link KeyPurpose}. The implementation draws a fresh
 * random nonce for every call to {@link #encrypt}, so callers never supply a nonce. Each ciphertext is bound to its
 * {@link AssociatedData}, so decrypting it with different associated data fails.
 */
public interface EncryptionService {

    /**
     * Encrypts and authenticates data.
     *
     * @param plaintext the data to encrypt. It is not modified.
     * @param associatedData the context that the ciphertext is bound to
     * @return the nonce and the ciphertext, including the authentication tag
     */
    EncryptedData encrypt(byte[] plaintext, AssociatedData associatedData);

    /**
     * Authenticates and decrypts data. The plaintext is returned only when authentication succeeds.
     *
     * @param encrypted the nonce and ciphertext to decrypt
     * @param associatedData the context that the data must be bound to
     * @return the plaintext
     * @throws DecryptionFailedException if authentication fails, because the key is wrong, the data was modified, or the
     *                                   associated data does not match
     */
    byte[] decrypt(EncryptedData encrypted, AssociatedData associatedData);
}
