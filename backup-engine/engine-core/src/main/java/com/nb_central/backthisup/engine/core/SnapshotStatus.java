package com.nb_central.backthisup.engine.core;

/**
 * Lifecycle state of a snapshot in the catalog. Only a {@link #PUBLISHED} snapshot may be restored.
 */
public enum SnapshotStatus {

    /** Chunks or the manifest are still being written. The snapshot is not visible. */
    IN_PROGRESS,

    /** The descriptor has been written. The snapshot is complete and visible. */
    PUBLISHED,

    /** The attempt failed before publication. The snapshot will never be published. */
    FAILED
}
