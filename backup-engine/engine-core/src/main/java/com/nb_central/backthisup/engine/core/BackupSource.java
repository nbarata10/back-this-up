package com.nb_central.backthisup.engine.core;

import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * A directory to back up.
 *
 * <p>The {@code name} is the top-level directory of the source inside the snapshot. Two sources can therefore have the
 * same directory name, as long as their names differ. The path must be absolute and normalized. Whether it exists and
 * can be read is checked by the scanner, because that needs I/O.
 *
 * @param name the name of the source inside the snapshot, which is one valid path segment
 * @param path the absolute, normalized directory on the source machine
 */
public record BackupSource(String name, Path path) {

    /**
     * Checks the name and the path.
     *
     * @throws NullPointerException if the name or the path is null
     * @throws IllegalArgumentException if the name is not one path segment, or the path is not absolute and normalized
     */
    public BackupSource {
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(path, "path");
        RelativePath.requireSingleSegment(name);
        if (!path.isAbsolute() || !path.normalize().equals(path)) {
            throw new IllegalArgumentException("Source path must be absolute and normalized");
        }
    }

    /**
     * Checks that no two sources share a name.
     *
     * @param sources the sources to check
     * @throws IllegalArgumentException if two sources have the same name
     */
    static void requireUniqueNames(List<BackupSource> sources) {
        Set<String> names = new HashSet<>();
        for (BackupSource source : sources) {
            if (!names.add(source.name())) {
                throw new IllegalArgumentException("Source names must be unique");
            }
        }
    }
}
