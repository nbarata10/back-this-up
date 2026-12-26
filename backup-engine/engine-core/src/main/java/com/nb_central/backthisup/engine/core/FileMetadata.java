package com.nb_central.backthisup.engine.core;

import java.time.Instant;
import java.util.Objects;

/**
 * Metadata of a filesystem entry, as recorded in a snapshot or as observed by the scanner.
 *
 * @param size size in bytes. Directories and symbolic links have size 0 (see {@link FileEntry}).
 * @param modifiedAt the last modification time
 * @param posixPermissions the permission bits, including the set-user-ID, set-group-ID and sticky bits, from 0 to 07777 octal
 */
public record FileMetadata(long size, Instant modifiedAt, int posixPermissions) {

    private static final int MAX_POSIX_PERMISSIONS = 07777;

    /**
     * Checks the size, the modification time and the permissions.
     *
     * @throws NullPointerException if the modification time is null
     * @throws IllegalArgumentException if the size is negative or the permissions are out of range
     */
    public FileMetadata {
        if (size < 0) {
            throw new IllegalArgumentException("File size must not be negative");
        }
        Objects.requireNonNull(modifiedAt, "modifiedAt");
        if (posixPermissions < 0 || posixPermissions > MAX_POSIX_PERMISSIONS) {
            throw new IllegalArgumentException("POSIX permissions must be between 0 and 07777 octal");
        }
    }
}
