package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Collections;
import org.junit.jupiter.api.Test;

class RelativePathTest {

    @Test
    void acceptsNestedRelativePaths() {
        assertEquals("docs/2026/notes.txt", new RelativePath("docs/2026/notes.txt").value());
    }

    @Test
    void acceptsNamesThatContainDotsWithoutBeingDotSegments() {
        assertDoesNotThrow(() -> new RelativePath("..hidden"));
        assertDoesNotThrow(() -> new RelativePath("file.."));
        assertDoesNotThrow(() -> new RelativePath("..."));
        assertDoesNotThrow(() -> new RelativePath("a.b.c/.config"));
    }

    @Test
    void acceptsNonAsciiNames() {
        assertDoesNotThrow(() -> new RelativePath("Documentos/Não/ficheiro.txt"));
    }

    @Test
    void acceptsSegmentOfExactlyTheMaximumLength() {
        assertDoesNotThrow(() -> new RelativePath("a".repeat(255)));
    }

    @Test
    void rejectsSegmentLongerThanTheMaximumLength() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a".repeat(256)));
    }

    @Test
    void acceptsPathOfExactlyTheMaximumByteLength() {
        String path = String.join("/", Collections.nCopies(16, "a".repeat(255)));
        assertEquals(4095, path.length());
        assertDoesNotThrow(() -> new RelativePath(path));
    }

    @Test
    void rejectsPathLongerThanTheMaximumByteLength() {
        String path = String.join("/", Collections.nCopies(17, "a".repeat(255)));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath(path));
    }

    @Test
    void measuresLengthInUtf8BytesNotCharacters() {
        String fits = String.join("/", Collections.nCopies(17, "é".repeat(120)));
        String tooLong = String.join("/", Collections.nCopies(17, "é".repeat(121)));
        assertDoesNotThrow(() -> new RelativePath(fits));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath(tooLong));
    }

    @Test
    void rejectsEmptyPath() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath(""));
    }

    @Test
    void rejectsAbsolutePaths() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("/etc/passwd"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("/"));
    }

    @Test
    void rejectsParentDirectorySegmentsAnywhereInThePath() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath(".."));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("../etc"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a/../b"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a/.."));
    }

    @Test
    void rejectsCurrentDirectorySegments() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("."));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("./a"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a/."));
    }

    @Test
    void rejectsEmptySegments() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a//b"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a/"));
    }

    @Test
    void rejectsNulCharacters() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a\0b"));
    }

    @Test
    void rejectsBackslashesSoThatWindowsSeparatorsCannotEscape() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("..\\outside"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("C:\\Windows"));
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a\\b"));
    }

    @Test
    void rejectsUnpairedSurrogatesThatCannotBeStoredAsUtf8() {
        assertThrows(IllegalArgumentException.class, () -> new RelativePath("a\uD800b"));
    }

    @Test
    void errorMessagesDoNotRepeatThePath() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> new RelativePath("secret-folder/../x"));
        assertFalse(error.getMessage().contains("secret-folder"));
    }

    @Test
    void requireSingleSegmentRejectsSeparatorsAndAcceptsPlainNames() {
        assertDoesNotThrow(() -> RelativePath.requireSingleSegment("Documents"));
        assertThrows(IllegalArgumentException.class, () -> RelativePath.requireSingleSegment("a/b"));
        assertThrows(IllegalArgumentException.class, () -> RelativePath.requireSingleSegment(".."));
    }
}
