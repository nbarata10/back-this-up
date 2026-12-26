package com.nb_central.backthisup.engine.core;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Objects;

/**
 * One entry of a snapshot: a regular file, a directory or a symbolic link.
 *
 * <p>The constructor enforces the shape that each type requires:
 * <ul>
 *   <li>A regular file has chunks numbered 0, 1, 2, ... in order. Their sizes add up to {@code metadata.size()}. An
 *       empty file has no chunks.</li>
 *   <li>A directory has no chunks, size 0 and no link target.</li>
 *   <li>A symbolic link has no chunks, size 0 and a link target. The target is stored as text and the engine never
 *       follows it.</li>
 * </ul>
 *
 * @param path the path of the entry inside the snapshot
 * @param type the kind of entry
 * @param metadata the timestamps and permissions
 * @param chunks the chunks that hold the content, in order. Empty unless {@code type} is {@link FileType#REGULAR_FILE}.
 * @param symbolicLinkTarget the link target, required for {@link FileType#SYMBOLIC_LINK} and {@code null} otherwise
 */
public record FileEntry(RelativePath path, FileType type, FileMetadata metadata, List<ChunkReference> chunks,
                        String symbolicLinkTarget) {

    /**
     * Checks the shape that the entry's type requires.
     *
     * @throws IllegalArgumentException if the entry does not have the shape its type requires
     */
    public FileEntry {
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(metadata, "metadata");
        chunks = List.copyOf(Objects.requireNonNull(chunks, "chunks"));
        switch (type) {
            case REGULAR_FILE -> {
                requireNoLinkTarget(symbolicLinkTarget);
                requireContiguousChunks(chunks);
                requireChunksMatchSize(chunks, metadata.size());
            }
            case DIRECTORY -> {
                requireNoChunks(chunks);
                requireZeroSize(metadata.size());
                requireNoLinkTarget(symbolicLinkTarget);
            }
            case SYMBOLIC_LINK -> {
                requireNoChunks(chunks);
                requireZeroSize(metadata.size());
                requireLinkTarget(symbolicLinkTarget);
            }
        }
    }

    private static void requireNoLinkTarget(String target) {
        if (target != null) {
            throw new IllegalArgumentException("Only a symbolic link can have a link target");
        }
    }

    private static void requireLinkTarget(String target) {
        if (target == null) {
            throw new IllegalArgumentException("A symbolic link must have a link target");
        }
        if (target.isEmpty()) {
            throw new IllegalArgumentException("Symbolic link target must not be empty");
        }
        if (target.indexOf('\0') >= 0) {
            throw new IllegalArgumentException("Symbolic link target must not contain NUL characters");
        }
        if (target.getBytes(StandardCharsets.UTF_8).length > RepositoryFormat.MAX_PATH_BYTES) {
            throw new IllegalArgumentException("Symbolic link target must not be longer than "
                    + RepositoryFormat.MAX_PATH_BYTES + " UTF-8 bytes");
        }
        if (!new String(target.getBytes(StandardCharsets.UTF_8), StandardCharsets.UTF_8).equals(target)) {
            throw new IllegalArgumentException("Symbolic link target must be valid Unicode text");
        }
    }

    private static void requireNoChunks(List<ChunkReference> chunks) {
        if (!chunks.isEmpty()) {
            throw new IllegalArgumentException("Only a regular file can have chunks");
        }
    }

    private static void requireZeroSize(long size) {
        if (size != 0) {
            throw new IllegalArgumentException("Directories and symbolic links must have size 0");
        }
    }

    private static void requireContiguousChunks(List<ChunkReference> chunks) {
        for (int i = 0; i < chunks.size(); i++) {
            if (chunks.get(i).sequenceNumber() != i) {
                throw new IllegalArgumentException("Chunk sequence numbers must be 0, 1, 2, ... in order");
            }
        }
    }

    private static void requireChunksMatchSize(List<ChunkReference> chunks, long size) {
        long total = 0;
        for (ChunkReference chunk : chunks) {
            total += chunk.uncompressedSize();
        }
        if (total != size) {
            throw new IllegalArgumentException("Chunk sizes must add up to the file size");
        }
    }
}
