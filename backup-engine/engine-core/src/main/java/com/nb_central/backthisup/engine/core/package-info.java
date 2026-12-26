/**
 * Contracts and domain model shared by all backup engine modules.
 *
 * <p>The module contains the repository format constants of version 1 ({@link com.nb_central.backthisup.engine.core.RepositoryFormat}),
 * identifiers and value objects, the snapshot model, the service contracts that the other engine modules implement, and
 * the exception hierarchy rooted at {@link com.nb_central.backthisup.engine.core.EngineException}.
 *
 * <p>This module is the root of the engine dependency graph. It must not depend on other project modules, frameworks,
 * cloud SDKs or persistence technology, and it uses only the JDK. The object storage port is not part of this module; it
 * belongs in {@code backup-storage-api} (ADR-0003).
 */
package com.nb_central.backthisup.engine.core;
