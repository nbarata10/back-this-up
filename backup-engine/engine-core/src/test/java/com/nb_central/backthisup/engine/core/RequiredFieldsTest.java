package com.nb_central.backthisup.engine.core;

import static org.junit.jupiter.api.Assertions.assertThrows;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/**
 * Checks that records reject a missing required value with a {@link NullPointerException}. The range and shape rules of
 * each record are tested in its own test class.
 */
class RequiredFieldsTest {

    @Test
    void backupRecordsRequireTheirParts() {
        assertThrows(NullPointerException.class, () -> new SkippedEntry(null, SkipReason.UNREADABLE));
        assertThrows(NullPointerException.class, () -> new SkippedEntry(Fixtures.path("a"), null));
        assertThrows(NullPointerException.class, () -> new BackupSource(null, Path.of("/data")));
        assertThrows(NullPointerException.class, () -> new BackupRequest(null, Fixtures.options(), null));
        assertThrows(NullPointerException.class, () -> new BackupOptions(null, List.of()));
        assertThrows(NullPointerException.class, () -> new BackupResult(null, null, null, Fixtures.statistics(),
                Fixtures.NOW, Fixtures.NOW));
        assertThrows(NullPointerException.class, () -> BackupResult.succeeded(null, Fixtures.statistics(),
                Fixtures.NOW, Fixtures.NOW));
        assertThrows(NullPointerException.class, () -> BackupResult.succeeded(Fixtures.SNAPSHOT_ID, null,
                Fixtures.NOW, Fixtures.NOW));
    }

    @Test
    void snapshotRecordsRequireTheirParts() {
        assertThrows(NullPointerException.class, () -> new RelativePath(null));
        assertThrows(NullPointerException.class, () -> new ScannedFile(null, Path.of("/data/a"),
                FileType.REGULAR_FILE, Fixtures.metadata(1)));
        assertThrows(NullPointerException.class, () -> new Snapshot(null, List.of()));
        assertThrows(NullPointerException.class, () -> new ChunkReference(null, 0, 1));
    }

    @Test
    void secretAndConfigurationRecordsRequireTheirParts() {
        assertThrows(NullPointerException.class, () -> new EncryptedData(null, Fixtures.bytes(12, 1),
                Fixtures.bytes(16, 2)));
        assertThrows(NullPointerException.class, () -> new CompressedData(null, Fixtures.bytes(1, 1)));
        assertThrows(NullPointerException.class, () -> new KeyDerivationParameters(19 * 1024, 2, 1, null));
        assertThrows(NullPointerException.class, () -> new NewRepositoryKeys(null, Fixtures.encryptedData(),
                new RecoveryKey(Fixtures.bytes(32, 1)), Fixtures.keys()));
        assertThrows(NullPointerException.class, () -> new NewRepositoryKeys(Fixtures.encryptedData(),
                Fixtures.encryptedData(), null, Fixtures.keys()));
        assertThrows(NullPointerException.class, () -> new NewRepositoryKeys(Fixtures.encryptedData(),
                Fixtures.encryptedData(), new RecoveryKey(Fixtures.bytes(32, 1)), null));
    }
}
