package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;

class RecoveryKeyTest {

    @Test
    void generatesASecretOfTheKeyLength() {
        RecoveryKey key = RecoveryKey.generate(new SecureRandom());
        assertEquals(RepositoryFormat.KEY_LENGTH, key.secret().length);
    }

    @Test
    void generatesTheSecretFromTheSuppliedRandomSource() {
        RecoveryKey key = RecoveryKey.generate(new Fixtures.FixedRandom((byte) 42));
        assertArrayEquals(Fixtures.bytes(RepositoryFormat.KEY_LENGTH, 42), key.secret());
    }

    @Test
    void rejectsSecretsOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> new RecoveryKey(new byte[31]));
        assertThrows(IllegalArgumentException.class, () -> new RecoveryKey(new byte[33]));
    }

    @Test
    void copiesTheSecretWhenCreated() {
        byte[] input = Fixtures.bytes(32, 1);
        RecoveryKey key = new RecoveryKey(input);
        input[0] = 9;
        assertArrayEquals(Fixtures.bytes(32, 1), key.secret());
    }

    @Test
    void closeClearsTheSecretAndAccessFailsAfterwards() {
        RecoveryKey key = new RecoveryKey(Fixtures.bytes(32, 1));
        byte[] live = key.secret();

        key.close();

        assertArrayEquals(new byte[32], live);
        assertThrows(IllegalStateException.class, key::secret);
    }

    @Test
    void toStringDoesNotShowTheSecret() {
        assertEquals("RecoveryKey[redacted]", new RecoveryKey(Fixtures.bytes(32, 1)).toString());
    }
}
