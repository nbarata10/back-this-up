package com.nb_central.backthisup.engine.core;

import java.nio.ByteBuffer;

/**
 * Computes the identifier of a chunk from its uncompressed content.
 *
 * <p>The identifier is deterministic within one repository, and it is keyed. Implementations use HMAC-SHA-256 with the
 * repository's deduplication key (AGENTS.md, section 6.4). A plain hash of the content must never be used, because it
 * would reveal the content of the repository to anyone who can read the bucket.
 */
public interface ChunkIdentifier {

    /**
     * Computes the identifier of a chunk.
     *
     * @param chunk the uncompressed content. The implementation does not change its position or its limit.
     * @return the identifier of the chunk
     */
    ChunkId identify(ByteBuffer chunk);
}
