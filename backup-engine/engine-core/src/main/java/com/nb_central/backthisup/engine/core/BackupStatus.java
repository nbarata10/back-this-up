package com.nb_central.backthisup.engine.core;

/**
 * Terminal outcome of a backup run. A run that has not ended has no status yet.
 */
public enum BackupStatus {

    /** The snapshot was published. */
    SUCCEEDED,

    /** The run stopped with an error. Its snapshot was not published. */
    FAILED,

    /** The run was cancelled. Its snapshot was not published. */
    CANCELLED
}
