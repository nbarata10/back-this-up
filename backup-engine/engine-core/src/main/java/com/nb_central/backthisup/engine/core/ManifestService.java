package com.nb_central.backthisup.engine.core;

/**
 * Converts snapshots to and from the versioned manifest format.
 *
 * <p>Serialization is independent of encryption, so the format can change without touching the cryptography. The bytes
 * from {@link #serialize(Snapshot)} are plaintext, and they must be encrypted before they are stored. The bytes given to
 * {@link #deserialize(byte[])} must be authenticated and size-bounded first (conventions, section 3).
 */
public interface ManifestService {

    /**
     * Serializes a snapshot in the current format version.
     *
     * @param snapshot the snapshot to serialize
     * @return the plaintext manifest
     */
    byte[] serialize(Snapshot snapshot);

    /**
     * Parses a manifest. The parser is strict: unknown structures and broken snapshot invariants are rejected.
     *
     * @param manifest the plaintext manifest, already authenticated and size-bounded
     * @return the snapshot
     * @throws InvalidManifestException if the bytes are not a well-formed manifest
     * @throws UnsupportedFormatVersionException if the manifest declares a version that this engine does not read
     */
    Snapshot deserialize(byte[] manifest);
}
