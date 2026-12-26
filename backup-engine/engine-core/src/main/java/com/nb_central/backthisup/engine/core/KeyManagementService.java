package com.nb_central.backthisup.engine.core;

/**
 * Creates the key material of a repository and unlocks it.
 *
 * <p>The master key is random and is never stored in plain form. It is wrapped twice: under a key derived from the
 * passphrase with Argon2id, and under the recovery key. The keys for each {@link KeyPurpose} are derived from the master
 * key with HKDF-SHA-256. Random values come from a cryptographically secure source.
 *
 * <p>The caller owns the passphrase array and clears it after use. An implementation must not keep a reference to it.
 */
public interface KeyManagementService {

    /**
     * Creates the key material of a new repository.
     *
     * @param repositoryId the repository being created. The wrapped keys are bound to it.
     * @param passphrase the passphrase chosen by the owner
     * @param keyDerivation the Argon2id parameters, including a new random salt
     * @return the wrapped master keys, the recovery key, and the unlocked keys
     * @throws IllegalArgumentException if the passphrase does not meet the minimum strength
     */
    NewRepositoryKeys createKeys(RepositoryId repositoryId, char[] passphrase, KeyDerivationParameters keyDerivation);

    /**
     * Unlocks a repository with its passphrase.
     *
     * @param config the repository configuration, which holds the wrapped master keys
     * @param passphrase the passphrase
     * @return the unlocked keys. The caller closes them.
     * @throws UnlockFailedException if the passphrase is wrong or the configuration does not authenticate
     */
    RepositoryKeys unlock(RepositoryConfig config, char[] passphrase);

    /**
     * Unlocks a repository with its recovery key.
     *
     * @param config the repository configuration, which holds the wrapped master keys
     * @param recoveryKey the recovery key
     * @return the unlocked keys. The caller closes them.
     * @throws UnlockFailedException if the recovery key is wrong or the configuration does not authenticate
     */
    RepositoryKeys unlockWithRecoveryKey(RepositoryConfig config, RecoveryKey recoveryKey);
}
