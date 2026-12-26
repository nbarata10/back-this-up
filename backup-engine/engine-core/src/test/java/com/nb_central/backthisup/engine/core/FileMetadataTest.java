package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class FileMetadataTest {

    @Test
    void acceptsPermissionsIncludingSetuidSetgidAndStickyBits() {
        assertDoesNotThrow(() -> new FileMetadata(0, Fixtures.NOW, 0));
        assertDoesNotThrow(() -> new FileMetadata(0, Fixtures.NOW, 07777));
    }

    @Test
    void rejectsPermissionsOutsideTwelveBits() {
        assertThrows(IllegalArgumentException.class, () -> new FileMetadata(0, Fixtures.NOW, -1));
        assertThrows(IllegalArgumentException.class, () -> new FileMetadata(0, Fixtures.NOW, 010000));
    }

    @Test
    void rejectsNegativeSize() {
        assertThrows(IllegalArgumentException.class, () -> new FileMetadata(-1, Fixtures.NOW, 0644));
    }

    @Test
    void requiresModificationTime() {
        assertThrows(NullPointerException.class, () -> new FileMetadata(0, null, 0644));
    }
}
