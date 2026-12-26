package com.nb_central.backthisup.engine.core;

import java.util.List;
import java.util.Objects;

/**
 * One backup run: the sources to back up, the options, and the snapshot to compare with.
 *
 * <p>The request does not name a repository. A {@link BackupEngine} is bound to one unlocked repository, and it is
 * given the repository when it is created.
 *
 * @param sources the sources to back up, which must not be empty and must have unique names
 * @param options the exclusion rules and the symbolic link policy
 * @param baseSnapshot the snapshot to compare with, or {@code null} when there is none, for example on a first backup
 */
public record BackupRequest(List<BackupSource> sources, BackupOptions options, SnapshotId baseSnapshot) {

    /**
     * Copies the source list and checks it.
     *
     * @throws IllegalArgumentException if there are no sources, or two sources have the same name
     */
    public BackupRequest {
        sources = List.copyOf(Objects.requireNonNull(sources, "sources"));
        if (sources.isEmpty()) {
            throw new IllegalArgumentException("A backup needs at least one source");
        }
        BackupSource.requireUniqueNames(sources);
        Objects.requireNonNull(options, "options");
    }
}
