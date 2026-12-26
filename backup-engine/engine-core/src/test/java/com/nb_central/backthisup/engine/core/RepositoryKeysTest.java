package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class RepositoryKeysTest {

    @Test
    void holdsOneKeyForEachPurpose() {
        RepositoryKeys keys = new RepositoryKeys(Fixtures.bytes(32, 4), Fixtures.bytes(32, 5), Fixtures.bytes(32, 6));
        assertArrayEquals(Fixtures.bytes(32, 4), keys.dataEncryptionKey());
        assertArrayEquals(Fixtures.bytes(32, 5), keys.manifestEncryptionKey());
        assertArrayEquals(Fixtures.bytes(32, 6), keys.deduplicationKey());
    }

    @Test
    void rejectsKeysOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryKeys(Fixtures.bytes(31, 4), Fixtures.bytes(32, 5), Fixtures.bytes(32, 6)));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryKeys(Fixtures.bytes(32, 4), Fixtures.bytes(33, 5), Fixtures.bytes(32, 6)));
        assertThrows(IllegalArgumentException.class,
                () -> new RepositoryKeys(Fixtures.bytes(32, 4), Fixtures.bytes(32, 5), new byte[0]));
    }

    @Test
    void requiresEveryKey() {
        assertThrows(NullPointerException.class,
                () -> new RepositoryKeys(null, Fixtures.bytes(32, 5), Fixtures.bytes(32, 6)));
        assertThrows(NullPointerException.class,
                () -> new RepositoryKeys(Fixtures.bytes(32, 4), null, Fixtures.bytes(32, 6)));
        assertThrows(NullPointerException.class,
                () -> new RepositoryKeys(Fixtures.bytes(32, 4), Fixtures.bytes(32, 5), null));
    }

    @Test
    void copiesKeyMaterialWhenCreated() {
        byte[] dataKey = Fixtures.bytes(32, 4);
        RepositoryKeys keys = new RepositoryKeys(dataKey, Fixtures.bytes(32, 5), Fixtures.bytes(32, 6));
        dataKey[0] = 9;
        assertArrayEquals(Fixtures.bytes(32, 4), keys.dataEncryptionKey());
    }

    @Test
    void closeClearsEveryKey() {
        RepositoryKeys keys = Fixtures.keys();
        byte[] dataKey = keys.dataEncryptionKey();
        byte[] manifestKey = keys.manifestEncryptionKey();
        byte[] deduplicationKey = keys.deduplicationKey();

        keys.close();

        assertArrayEquals(new byte[32], dataKey);
        assertArrayEquals(new byte[32], manifestKey);
        assertArrayEquals(new byte[32], deduplicationKey);
    }

    @Test
    void accessorsFailAfterClose() {
        RepositoryKeys keys = Fixtures.keys();
        keys.close();
        assertThrows(IllegalStateException.class, keys::dataEncryptionKey);
        assertThrows(IllegalStateException.class, keys::manifestEncryptionKey);
        assertThrows(IllegalStateException.class, keys::deduplicationKey);
    }

    @Test
    void closeCanBeCalledTwice() {
        RepositoryKeys keys = Fixtures.keys();
        keys.close();
        keys.close();
        assertThrows(IllegalStateException.class, keys::deduplicationKey);
    }

    @Test
    void toStringDoesNotShowKeyMaterial() {
        assertEquals("RepositoryKeys[redacted]", Fixtures.keys().toString());
    }

    @Test
    void closingNewRepositoryKeysClearsTheRecoveryKeyAndTheUnlockedKeys() {
        RecoveryKey recoveryKey = new RecoveryKey(Fixtures.bytes(32, 9));
        byte[] recoverySecret = recoveryKey.secret();
        RepositoryKeys keys = Fixtures.keys();
        NewRepositoryKeys created = new NewRepositoryKeys(Fixtures.encryptedData(), Fixtures.encryptedData(),
                recoveryKey, keys);

        created.close();

        assertArrayEquals(new byte[32], recoverySecret);
        assertThrows(IllegalStateException.class, keys::dataEncryptionKey);
    }
}
