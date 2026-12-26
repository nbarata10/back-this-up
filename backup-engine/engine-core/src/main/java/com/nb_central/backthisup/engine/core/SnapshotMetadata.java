package com.nb_central.backthisup.engine.core;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Header of a snapshot: its identity, when and where it was created, and which sources it covers.
 *
 * @param snapshotId the snapshot identifier
 * @param repositoryId the repository that holds the snapshot
 * @param createdAt when the snapshot was created
 * @param sourceDevice the name of the machine that was backed up, from 1 to 255 characters with no control characters
 * @param sources the sources in the snapshot, which must not be empty and must have unique names
 */
public record SnapshotMetadata(SnapshotId snapshotId, RepositoryId repositoryId, Instant createdAt,
                               String sourceDevice, List<BackupSource> sources) {

    /**
     * Checks the source device name and the sources.
     *
     * @throws NullPointerException if a component is null
     * @throws IllegalArgumentException if a value breaks one of the rules above
     */
    public SnapshotMetadata {
        Objects.requireNonNull(snapshotId, "snapshotId");
        Objects.requireNonNull(repositoryId, "repositoryId");
        Objects.requireNonNull(createdAt, "createdAt");
        requireValidSourceDevice(sourceDevice);
        sources = List.copyOf(Objects.requireNonNull(sources, "sources"));
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("A snapshot needs at least one source");
        }
        BackupSource.requireUniqueNames(sources);
    }

    private static void requireValidSourceDevice(String sourceDevice) {
        Objects.requireNonNull(sourceDevice, "sourceDevice");
        if (sourceDevice.isBlank() || sourceDevice.length() > RepositoryFormat.MAX_SOURCE_DEVICE_LENGTH) {
            throw new IllegalArgumentException("Source device must have 1 to "
                    + RepositoryFormat.MAX_SOURCE_DEVICE_LENGTH + " characters");
        }
        if (sourceDevice.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Source device must not contain control characters");
        }
    }
}
