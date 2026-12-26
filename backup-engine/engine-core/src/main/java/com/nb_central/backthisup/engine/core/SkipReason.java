package com.nb_central.backthisup.engine.core;

/**
 * Why the scanner did not return an entry. Entries excluded by a rule in {@link BackupOptions} are not skipped
 * entries, so they have no reason here.
 */
public enum SkipReason {

    /** The entry exists, but it or its metadata cannot be read. */
    UNREADABLE,

    /** The entry is a device, socket, pipe or another kind that is not backed up. */
    UNSUPPORTED_FILE_TYPE,

    /** A symbolic link leads back to a directory that is already on the traversal path. */
    SYMBOLIC_LINK_CYCLE
}
