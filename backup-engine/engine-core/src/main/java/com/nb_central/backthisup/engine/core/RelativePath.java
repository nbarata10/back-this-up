package com.nb_central.backthisup.engine.core;

import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Path of an entry inside a snapshot, relative to the snapshot root. Segments are separated by {@code /}.
 *
 * <p>Manifests and storage are not trusted, so the value is checked when it is created. A value that passes the check
 * cannot escape a restore destination through {@code ..}, an absolute prefix or a platform separator. The rules are:
 * the path is not empty, it is valid Unicode, it has at most {@link RepositoryFormat#MAX_PATH_BYTES} UTF-8 bytes, it
 * has no NUL character and no backslash, it does not start with {@code /}, no segment is empty, no segment is
 * {@code .} or {@code ..}, and each segment has at most {@link RepositoryFormat#MAX_PATH_SEGMENT_BYTES} UTF-8 bytes.
 *
 * <p>Error messages do not repeat the path, because paths are sensitive metadata.
 *
 * @param value the normalized relative path
 */
public record RelativePath(String value) {

    /**
     * Checks the value against the rules above.
     *
     * @throws NullPointerException if the value is null
     * @throws IllegalArgumentException if the value breaks one of the rules above
     */
    public RelativePath {
        Objects.requireNonNull(value, "value");
        validate(value);
    }

    /**
     * Checks that a name is one valid path segment, with no separator in it.
     *
     * @param name the name to check
     * @throws IllegalArgumentException if the name is not one valid path segment
     */
    static void requireSingleSegment(String name) {
        Objects.requireNonNull(name, "name");
        if (name.indexOf('/') >= 0) {
            throw new IllegalArgumentException("Name must be a single path segment");
        }
        validate(name);
    }

    private static void validate(String value) {
        if (value.isEmpty()) {
            throw invalid("must not be empty");
        }
        byte[] bytes = value.getBytes(StandardCharsets.UTF_8);
        if (!new String(bytes, StandardCharsets.UTF_8).equals(value)) {
            throw invalid("must be valid Unicode text");
        }
        if (bytes.length > RepositoryFormat.MAX_PATH_BYTES) {
            throw invalid("must not be longer than " + RepositoryFormat.MAX_PATH_BYTES + " UTF-8 bytes");
        }
        if (value.indexOf('\0') >= 0) {
            throw invalid("must not contain NUL characters");
        }
        if (value.indexOf('\\') >= 0) {
            throw invalid("must not contain backslashes");
        }
        if (value.charAt(0) == '/') {
            throw invalid("must not be absolute");
        }
        for (String segment : value.split("/", -1)) {
            validateSegment(segment);
        }
    }

    private static void validateSegment(String segment) {
        if (segment.isEmpty()) {
            throw invalid("must not contain empty segments");
        }
        if (segment.equals(".") || segment.equals("..")) {
            throw invalid("must not contain '.' or '..' segments");
        }
        if (segment.getBytes(StandardCharsets.UTF_8).length > RepositoryFormat.MAX_PATH_SEGMENT_BYTES) {
            throw invalid("must not have segments longer than " + RepositoryFormat.MAX_PATH_SEGMENT_BYTES + " UTF-8 bytes");
        }
    }

    private static IllegalArgumentException invalid(String rule) {
        return new IllegalArgumentException("Relative path " + rule);
    }
}
