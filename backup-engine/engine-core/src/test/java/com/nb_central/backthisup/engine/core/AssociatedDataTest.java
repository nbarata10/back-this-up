package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

/**
 * Known-answer tests for the associated data encoding. The expected values are written out here, not produced by the
 * code under test, so that any change to the format fails the build.
 */
class AssociatedDataTest {

    private static final String REPOSITORY = "0f8fad5b-d9cb-469f-a165-8c2a3b4d5e6f";
    private static final String SNAPSHOT = "1b4e28ba-2fa1-41d2-883f-0016d3cca427";
    private static final String CHUNK = "0".repeat(64);

    private static byte[] ascii(String text) {
        return text.getBytes(StandardCharsets.US_ASCII);
    }

    @Test
    void chunkEncodingIsPinned() {
        AssociatedData data = AssociatedData.forChunk(new RepositoryId(UUID.fromString(REPOSITORY)),
                new ChunkId(CHUNK));
        assertArrayEquals(ascii("backthisup:v1:" + REPOSITORY + ":chunk:" + CHUNK), data.toBytes());
    }

    @Test
    void manifestEncodingIsPinned() {
        AssociatedData data = AssociatedData.forManifest(new RepositoryId(UUID.fromString(REPOSITORY)),
                new SnapshotId(UUID.fromString(SNAPSHOT)));
        assertArrayEquals(ascii("backthisup:v1:" + REPOSITORY + ":manifest:" + SNAPSHOT), data.toBytes());
    }

    @Test
    void passphraseKeyWrapEncodingIsPinned() {
        AssociatedData data = AssociatedData.forPassphraseKeyWrap(new RepositoryId(UUID.fromString(REPOSITORY)));
        assertArrayEquals(ascii("backthisup:v1:" + REPOSITORY + ":passphrase-key-wrap:master-key"), data.toBytes());
    }

    @Test
    void recoveryKeyWrapEncodingIsPinned() {
        AssociatedData data = AssociatedData.forRecoveryKeyWrap(new RepositoryId(UUID.fromString(REPOSITORY)));
        assertArrayEquals(ascii("backthisup:v1:" + REPOSITORY + ":recovery-key-wrap:master-key"), data.toBytes());
    }

    @Test
    void objectsOfDifferentKindsNeverShareAssociatedData() {
        RepositoryId repository = new RepositoryId(UUID.fromString(REPOSITORY));
        Set<String> encodings = new HashSet<>();
        encodings.add(new String(AssociatedData.forChunk(repository, new ChunkId(CHUNK)).toBytes(),
                StandardCharsets.US_ASCII));
        encodings.add(new String(AssociatedData.forManifest(repository,
                new SnapshotId(UUID.fromString(SNAPSHOT))).toBytes(), StandardCharsets.US_ASCII));
        encodings.add(new String(AssociatedData.forPassphraseKeyWrap(repository).toBytes(), StandardCharsets.US_ASCII));
        encodings.add(new String(AssociatedData.forRecoveryKeyWrap(repository).toBytes(), StandardCharsets.US_ASCII));
        assertEquals(4, encodings.size());
    }

    @Test
    void objectsOfDifferentRepositoriesNeverShareAssociatedData() {
        AssociatedData first = AssociatedData.forChunk(new RepositoryId(UUID.fromString(REPOSITORY)),
                new ChunkId(CHUNK));
        AssociatedData second = AssociatedData.forChunk(new RepositoryId(UUID.fromString(SNAPSHOT)),
                new ChunkId(CHUNK));
        assertNotEquals(new String(first.toBytes(), StandardCharsets.US_ASCII),
                new String(second.toBytes(), StandardCharsets.US_ASCII));
    }

    @Test
    void rejectsObjectIdsThatCouldBlurTheEncoding() {
        RepositoryId repository = new RepositoryId(UUID.fromString(REPOSITORY));
        assertThrows(IllegalArgumentException.class,
                () -> new AssociatedData(repository, ObjectType.CHUNK, "a:b"));
        assertThrows(IllegalArgumentException.class,
                () -> new AssociatedData(repository, ObjectType.CHUNK, "UPPER"));
        assertThrows(IllegalArgumentException.class,
                () -> new AssociatedData(repository, ObjectType.CHUNK, ""));
        assertThrows(IllegalArgumentException.class,
                () -> new AssociatedData(repository, ObjectType.CHUNK, "a".repeat(129)));
    }

    @Test
    void requiresRepositoryAndObjectTypeAndObjectId() {
        RepositoryId repository = new RepositoryId(UUID.fromString(REPOSITORY));
        assertThrows(NullPointerException.class, () -> new AssociatedData(null, ObjectType.CHUNK, "a"));
        assertThrows(NullPointerException.class, () -> new AssociatedData(repository, null, "a"));
        assertThrows(NullPointerException.class, () -> new AssociatedData(repository, ObjectType.CHUNK, null));
        assertThrows(NullPointerException.class, () -> AssociatedData.forChunk(repository, null));
    }
}
