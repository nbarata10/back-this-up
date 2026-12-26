package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.security.SecureRandom;
import org.junit.jupiter.api.Test;

class KeyDerivationParametersTest {

    private static final int FLOOR_MEMORY = RepositoryFormat.MIN_KDF_MEMORY_KIB;

    @Test
    void acceptsTheOwaspFloorAsTheLowestAllowedCost() {
        assertDoesNotThrow(() -> new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, Fixtures.bytes(16, 3)));
    }

    @Test
    void acceptsTheCeilingOfEveryCost() {
        assertDoesNotThrow(() -> new KeyDerivationParameters(RepositoryFormat.MAX_KDF_MEMORY_KIB,
                RepositoryFormat.MAX_KDF_ITERATIONS, RepositoryFormat.MAX_KDF_PARALLELISM, Fixtures.bytes(16, 3)));
    }

    @Test
    void rejectsMemoryOutsideItsBounds() {
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY - 1, 2, 1, Fixtures.bytes(16, 3)));
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(RepositoryFormat.MAX_KDF_MEMORY_KIB + 1, 2, 1, Fixtures.bytes(16, 3)));
    }

    @Test
    void rejectsIterationsOutsideTheirBounds() {
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, 1, 1, Fixtures.bytes(16, 3)));
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, RepositoryFormat.MAX_KDF_ITERATIONS + 1, 1,
                        Fixtures.bytes(16, 3)));
    }

    @Test
    void rejectsParallelismOutsideItsBounds() {
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, 2, 0, Fixtures.bytes(16, 3)));
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, 2, RepositoryFormat.MAX_KDF_PARALLELISM + 1,
                        Fixtures.bytes(16, 3)));
    }

    @Test
    void rejectsSaltOfTheWrongLength() {
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, Fixtures.bytes(15, 3)));
        assertThrows(IllegalArgumentException.class,
                () -> new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, Fixtures.bytes(17, 3)));
    }

    @Test
    void generatesTheSaltFromTheSuppliedRandomSource() {
        KeyDerivationParameters parameters = KeyDerivationParameters.generate(
                new Fixtures.FixedRandom((byte) 7), FLOOR_MEMORY, 2, 1);
        assertArrayEquals(Fixtures.bytes(RepositoryFormat.SALT_LENGTH, 7), parameters.salt());
    }

    @Test
    void generatesDifferentSaltsForDifferentCalls() {
        SecureRandom random = new SecureRandom();
        KeyDerivationParameters first = KeyDerivationParameters.generate(random, FLOOR_MEMORY, 2, 1);
        KeyDerivationParameters second = KeyDerivationParameters.generate(random, FLOOR_MEMORY, 2, 1);
        assertFalse(first.equals(second));
    }

    @Test
    void copiesTheSaltInAndOut() {
        byte[] salt = Fixtures.bytes(16, 3);
        KeyDerivationParameters parameters = new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, salt);
        salt[0] = 9;
        parameters.salt()[1] = 9;
        assertArrayEquals(Fixtures.bytes(16, 3), parameters.salt());
    }

    @Test
    void toStringOmitsTheSalt() {
        String text = new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, Fixtures.bytes(16, 3)).toString();
        assertTrue(text.contains("memoryKiB=" + FLOOR_MEMORY));
        assertFalse(text.contains("[B"));
    }

    @Test
    void requiresSaltAndRandomSource() {
        assertThrows(NullPointerException.class, () -> new KeyDerivationParameters(FLOOR_MEMORY, 2, 1, null));
        assertThrows(NullPointerException.class, () -> KeyDerivationParameters.generate(null, FLOOR_MEMORY, 2, 1));
    }
}
