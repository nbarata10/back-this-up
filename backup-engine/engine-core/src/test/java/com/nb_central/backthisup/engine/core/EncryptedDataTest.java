package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class EncryptedDataTest {

    private static final EncryptionAlgorithm AES = EncryptionAlgorithm.AES_256_GCM;

    @Test
    void acceptsNonceOfTheAlgorithmLengthAndCiphertextWithTag() {
        EncryptedData data = new EncryptedData(AES, Fixtures.bytes(12, 1), Fixtures.bytes(20, 2));
        assertEquals(AES, data.algorithm());
    }

    @Test
    void acceptsCiphertextThatIsOnlyAnAuthenticationTag() {
        assertEquals(16, new EncryptedData(AES, Fixtures.bytes(12, 1), Fixtures.bytes(16, 2)).ciphertext().length);
    }

    @Test
    void rejectsNonceOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class, () -> new EncryptedData(AES, Fixtures.bytes(11, 1), Fixtures.bytes(16, 2)));
        assertThrows(IllegalArgumentException.class, () -> new EncryptedData(AES, Fixtures.bytes(13, 1), Fixtures.bytes(16, 2)));
    }

    @Test
    void rejectsCiphertextShorterThanTheAuthenticationTag() {
        assertThrows(IllegalArgumentException.class, () -> new EncryptedData(AES, Fixtures.bytes(12, 1), Fixtures.bytes(15, 2)));
    }

    @Test
    void requiresAllParts() {
        assertThrows(NullPointerException.class, () -> new EncryptedData(null, Fixtures.bytes(12, 1), Fixtures.bytes(16, 2)));
        assertThrows(NullPointerException.class, () -> new EncryptedData(AES, null, Fixtures.bytes(16, 2)));
        assertThrows(NullPointerException.class, () -> new EncryptedData(AES, Fixtures.bytes(12, 1), null));
    }

    @Test
    void copiesArraysOnTheWayInAndOut() {
        byte[] nonce = Fixtures.bytes(12, 1);
        byte[] ciphertext = Fixtures.bytes(16, 2);
        EncryptedData data = new EncryptedData(AES, nonce, ciphertext);

        nonce[0] = 9;
        ciphertext[0] = 9;
        data.nonce()[1] = 9;
        data.ciphertext()[1] = 9;

        assertArrayEquals(Fixtures.bytes(12, 1), data.nonce());
        assertArrayEquals(Fixtures.bytes(16, 2), data.ciphertext());
    }

    @Test
    void comparesByContentNotByIdentity() {
        EncryptedData first = new EncryptedData(AES, Fixtures.bytes(12, 1), Fixtures.bytes(16, 2));
        EncryptedData second = new EncryptedData(AES, Fixtures.bytes(12, 1), Fixtures.bytes(16, 2));
        EncryptedData otherNonce = new EncryptedData(AES, Fixtures.bytes(12, 7), Fixtures.bytes(16, 2));

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertFalse(first.equals(otherNonce));
    }

    @Test
    void toStringShowsSizesAndNoBytes() {
        String text = new EncryptedData(AES, Fixtures.bytes(12, 0x5A), Fixtures.bytes(16, 0x5A)).toString();
        assertTrue(text.contains("nonce=12 bytes"));
        assertTrue(text.contains("ciphertext=16 bytes"));
        assertFalse(text.contains("[B"));
    }
}
