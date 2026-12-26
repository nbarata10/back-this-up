package com.nb_central.backthisup.engine.core;

/**
 * Counters for one backup run. They are reported as progress and they are returned with the result.
 *
 * @param entriesRecorded entries (files, directories and links) written to the snapshot
 * @param entriesSkipped entries that were skipped, each with a {@link SkipReason}
 * @param bytesRead uncompressed content read from the sources
 * @param chunksReused chunk references whose chunk already existed in the repository
 * @param chunksUploaded new chunks uploaded
 * @param bytesUploaded size of the uploaded objects, after compression and encryption
 */
public record BackupStatistics(long entriesRecorded, long entriesSkipped, long bytesRead,
                               long chunksReused, long chunksUploaded, long bytesUploaded) {

    /**
     * Checks that no counter is negative.
     *
     * @throws IllegalArgumentException if a counter is negative
     */
    public BackupStatistics {
        requireNonNegative(entriesRecorded, "entriesRecorded");
        requireNonNegative(entriesSkipped, "entriesSkipped");
        requireNonNegative(bytesRead, "bytesRead");
        requireNonNegative(chunksReused, "chunksReused");
        requireNonNegative(chunksUploaded, "chunksUploaded");
        requireNonNegative(bytesUploaded, "bytesUploaded");
    }

    private static void requireNonNegative(long value, String name) {
        if (value < 0) {
            throw new IllegalArgumentException(name + " must not be negative");
        }
    }
}
