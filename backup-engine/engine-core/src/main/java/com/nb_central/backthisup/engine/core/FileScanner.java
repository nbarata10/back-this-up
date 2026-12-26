package com.nb_central.backthisup.engine.core;

import java.util.function.Consumer;
import java.util.stream.Stream;

/**
 * Walks one backup source and yields the entries to back up.
 *
 * <p>An entry that cannot be read, or that has an unsupported type, is not returned. It is reported to the
 * {@code skipped} consumer instead, so that the run can count it and show it. Entries excluded by {@link BackupOptions}
 * are not reported. A directory is returned before the entries it contains.
 */
public interface FileScanner {

    /**
     * Starts a scan of one source.
     *
     * @param source the directory to scan. Its own entry is the first element of the stream.
     * @param options the exclusion rules and the symbolic link policy
     * @param skipped receives each entry that was skipped. It is called on the thread that consumes the stream.
     * @return the entries in traversal order. The caller must close the stream.
     * @throws ScanFailedException if the source itself cannot be read. Failures below the source are reported to
     *                             {@code skipped} instead.
     */
    Stream<ScannedFile> scan(BackupSource source, BackupOptions options, Consumer<SkippedEntry> skipped);
}
