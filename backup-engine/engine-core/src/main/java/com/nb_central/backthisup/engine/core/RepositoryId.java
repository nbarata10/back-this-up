package com.nb_central.backthisup.engine.core;

import java.util.Objects;
import java.util.UUID;

/**
 * Identifier of a repository. It is a random UUID chosen when the repository is created. It is part of the associated
 * data of every object in the repository.
 *
 * @param value the UUID
 */
public record RepositoryId(UUID value) {

    /**
     * Checks that the UUID is present.
     *
     * @throws NullPointerException if the UUID is null
     */
    public RepositoryId {
        Objects.requireNonNull(value, "value");
    }
}
