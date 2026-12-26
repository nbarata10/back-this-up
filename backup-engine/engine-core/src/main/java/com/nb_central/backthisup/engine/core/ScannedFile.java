package com.nb_central.backthisup.engine.core;

import java.nio.file.Path;
import java.util.Objects;

/**
 * An entry that the {@link FileScanner} found, before its content is read.
 *
 * <p>For a regular file, {@code metadata.size()} is the size seen at scan time. Chunking compares the bytes it reads with
 * that size and with the modification time, to detect files that change during the backup. Directories and symbolic
 * links have size 0.
 *
 * @param path the path of the entry inside the snapshot
 * @param localPath the absolute, normalized path on the source machine
 * @param type the kind of entry
 * @param metadata the metadata observed at scan time
 */
public record ScannedFile(RelativePath path, Path localPath, FileType type, FileMetadata metadata) {

    /**
     * Checks the local path and the size of entries that are not regular files.
     *
     * @throws NullPointerException if a component is null
     * @throws IllegalArgumentException if the local path is not absolute and normalized, or a non-file has a size
     */
    public ScannedFile {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(localPath, "localPath");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(metadata, "metadata");
        if (!localPath.isAbsolute() || !localPath.normalize().equals(localPath)) {
            throw new IllegalArgumentException("Local path must be absolute and normalized");
        }
        if (type != FileType.REGULAR_FILE && metadata.size() != 0) {
            throw new IllegalArgumentException("Directories and symbolic links must have size 0");
        }
    }
}
