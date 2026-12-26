package com.nb_central.backthisup.engine.core;

import java.nio.file.FileSystems;
import java.util.List;
import java.util.Objects;

/**
 * Options that decide what a backup run includes.
 *
 * <p>Each exclusion pattern uses the NIO {@code glob:} syntax. It is matched against the path of an entry inside its
 * source directory, with {@code /} as the separator. A pattern that matches a directory excludes that directory and
 * everything below it. Patterns are checked when the options are created, so an invalid pattern never reaches the
 * scanner.
 *
 * @param symbolicLinkPolicy how symbolic links are treated
 * @param excludePatterns the exclusion patterns, each one non-blank and a valid glob
 */
public record BackupOptions(SymbolicLinkPolicy symbolicLinkPolicy, List<String> excludePatterns) {

    /**
     * Copies the pattern list and checks each pattern.
     *
     * @throws IllegalArgumentException if a pattern is blank or is not a valid glob
     */
    public BackupOptions {
        Objects.requireNonNull(symbolicLinkPolicy, "symbolicLinkPolicy");
        excludePatterns = List.copyOf(Objects.requireNonNull(excludePatterns, "excludePatterns"));
        for (String pattern : excludePatterns) {
            requireValidPattern(pattern);
        }
    }

    private static void requireValidPattern(String pattern) {
        if (pattern.isBlank()) {
            throw new IllegalArgumentException("Exclusion pattern must not be blank");
        }
        try {
            FileSystems.getDefault().getPathMatcher("glob:" + pattern);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Exclusion pattern is not a valid glob: " + pattern, e);
        }
    }
}
