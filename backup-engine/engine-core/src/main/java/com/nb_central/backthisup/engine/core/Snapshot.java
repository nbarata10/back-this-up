package com.nb_central.backthisup.engine.core;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A complete snapshot: its header and every entry in it. This is the content of a manifest.
 *
 * <p>A snapshot is immutable, and every entry path is unique. Its entries are kept in the order they were given.
 *
 * @param metadata the snapshot header
 * @param entries the entries, with unique paths
 */
public record Snapshot(SnapshotMetadata metadata, List<FileEntry> entries) {

    /**
     * Copies the entry list and checks that the paths are unique.
     *
     * @throws IllegalArgumentException if two entries have the same path
     */
    public Snapshot {
        Objects.requireNonNull(metadata, "metadata");
        entries = List.copyOf(Objects.requireNonNull(entries, "entries"));
        Set<RelativePath> paths = new HashSet<>();
        for (FileEntry entry : entries) {
            if (!paths.add(entry.path())) {
                throw new IllegalArgumentException("Entry paths must be unique within a snapshot");
            }
        }
    }
}
