package com.nb_central.backthisup.engine.core;

import java.nio.charset.StandardCharsets;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * Associated data (AAD) that binds an encrypted object to its place in one repository (security model, section 2).
 *
 * <p>The encoded form is {@code backthisup:v<format version>:<repository ID>:<object type code>:<object ID>}, in ASCII.
 * No field can contain {@code :}, so the encoding is unambiguous. Any change to it is a format change. The known-answer
 * tests pin the encoding.
 *
 * @param repositoryId the repository that the object belongs to
 * @param objectType the kind of object
 * @param objectId the identifier of the object, made of lowercase letters, digits and hyphens, at most 128 characters
 */
public record AssociatedData(RepositoryId repositoryId, ObjectType objectType, String objectId) {

    private static final Pattern OBJECT_ID = Pattern.compile("[a-z0-9-]{1,128}");
    private static final String MASTER_KEY_OBJECT_ID = "master-key";

    /**
     * Checks the components and the object identifier.
     *
     * @throws NullPointerException if a component is null
     * @throws IllegalArgumentException if the object ID is not 1 to 128 lowercase letters, digits or hyphens
     */
    public AssociatedData {
        Objects.requireNonNull(repositoryId, "repositoryId");
        Objects.requireNonNull(objectType, "objectType");
        Objects.requireNonNull(objectId, "objectId");
        if (!OBJECT_ID.matcher(objectId).matches()) {
            throw new IllegalArgumentException("Object ID must be 1 to 128 lowercase letters, digits or hyphens");
        }
    }

    /**
     * Associated data for a chunk.
     *
     * @param repositoryId the repository
     * @param chunkId the chunk
     * @return the associated data
     */
    public static AssociatedData forChunk(RepositoryId repositoryId, ChunkId chunkId) {
        Objects.requireNonNull(chunkId, "chunkId");
        return new AssociatedData(repositoryId, ObjectType.CHUNK, chunkId.hex());
    }

    /**
     * Associated data for a manifest.
     *
     * @param repositoryId the repository
     * @param snapshotId the snapshot that the manifest describes
     * @return the associated data
     */
    public static AssociatedData forManifest(RepositoryId repositoryId, SnapshotId snapshotId) {
        Objects.requireNonNull(snapshotId, "snapshotId");
        return new AssociatedData(repositoryId, ObjectType.MANIFEST, snapshotId.value().toString());
    }

    /**
     * Associated data for the master key wrapped under the passphrase.
     *
     * @param repositoryId the repository
     * @return the associated data
     */
    public static AssociatedData forPassphraseKeyWrap(RepositoryId repositoryId) {
        return new AssociatedData(repositoryId, ObjectType.PASSPHRASE_KEY_WRAP, MASTER_KEY_OBJECT_ID);
    }

    /**
     * Associated data for the master key wrapped under the recovery key.
     *
     * @param repositoryId the repository
     * @return the associated data
     */
    public static AssociatedData forRecoveryKeyWrap(RepositoryId repositoryId) {
        return new AssociatedData(repositoryId, ObjectType.RECOVERY_KEY_WRAP, MASTER_KEY_OBJECT_ID);
    }

    /**
     * Returns the encoded associated data. It is the value that the cipher authenticates.
     *
     * @return the ASCII bytes of the encoding
     */
    public byte[] toBytes() {
        String encoded = "backthisup:v" + RepositoryFormat.VERSION + ":" + repositoryId.value() + ":"
                + objectType.code() + ":" + objectId;
        return encoded.getBytes(StandardCharsets.US_ASCII);
    }
}
