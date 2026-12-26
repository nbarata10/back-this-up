package com.nb_central.backthisup.engine.core;

import java.util.Objects;

/**
 * An entry that the {@link FileScanner} did not return, and the reason why.
 *
 * @param path the path that the entry would have had inside the snapshot
 * @param reason why the entry was skipped
 */
public record SkippedEntry(RelativePath path, SkipReason reason) {

    /**
     * Checks that both components are present.
     *
     * @throws NullPointerException if a component is null
     */
    public SkippedEntry {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(reason, "reason");
    }
}
