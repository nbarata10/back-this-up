package com.nb_central.backthisup.engine.core;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of a snapshot. It is a random UUID, and it is never reused.
 *
 * @param value the UUID
 */
public record SnapshotId(UUID value) {

    /**
     * Checks that the UUID is present.
     *
     * @throws NullPointerException if the UUID is null
     */
    public SnapshotId {
        Objects.requireNonNull(value, "value");
    }
}
