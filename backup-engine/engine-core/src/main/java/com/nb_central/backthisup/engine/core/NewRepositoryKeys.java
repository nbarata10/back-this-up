package com.nb_central.backthisup.engine.core;

import java.util.Objects;

/**
 * Key material created for a new repository. The caller stores the two wrapped master keys in the repository
 * configuration, shows the recovery key to the owner once, and uses the unlocked keys for the first run.
 *
 * <p>Closing this object clears the recovery key and the unlocked keys.
 *
 * @param passphraseWrappedMasterKey the master key wrapped under the passphrase, to be stored in the repository configuration
 * @param recoveryWrappedMasterKey the master key wrapped under the recovery key, to be stored in the repository configuration
 * @param recoveryKey the recovery key, to be shown to the owner once
 * @param keys the unlocked keys of the new repository
 */
public record NewRepositoryKeys(EncryptedData passphraseWrappedMasterKey, EncryptedData recoveryWrappedMasterKey,
                                RecoveryKey recoveryKey, RepositoryKeys keys) implements AutoCloseable {

    /**
     * Checks that every component is present.
     *
     * @throws NullPointerException if a component is null
     */
    public NewRepositoryKeys {
        Objects.requireNonNull(passphraseWrappedMasterKey, "passphraseWrappedMasterKey");
        Objects.requireNonNull(recoveryWrappedMasterKey, "recoveryWrappedMasterKey");
        Objects.requireNonNull(recoveryKey, "recoveryKey");
        Objects.requireNonNull(keys, "keys");
    }

    /**
     * Clears the recovery key and the unlocked keys.
     */
    @Override
    public void close() {
        recoveryKey.close();
        keys.close();
    }
}
