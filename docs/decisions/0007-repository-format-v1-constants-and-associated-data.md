# ADR-0007: Repository format v1 constants, key labels and associated data

- Status: Proposed
- Date: 2026-12-25

## Context

Format-critical values are fixed before any data is written. Changing one later needs a migration or a new repository
(AGENTS section 6.1). The conventions (section 4) require each value to be defined once, in `engine-core`, and a change to
one needs an ADR. Open question 13 in [overview.md](../architecture/overview.md) asks for a format specification. The draft
is [repository-format.md](../architecture/repository-format.md). This ADR records the decisions that the draft depends on.

## Decision

1. **The version 1 values are the constants of `RepositoryFormat`:**

   | Constant | Value | Reason |
   |---|---|---|
   | `CHUNK_SIZE` | 4 MiB (4 194 304 bytes) | AGENTS section 6.3. It is also the largest uncompressed chunk. |
   | `CHUNK_ID_LENGTH` | 32 bytes | HMAC-SHA-256 output, written as 64 lowercase hex characters. |
   | `KEY_LENGTH` | 32 bytes | AES-256 and HMAC-SHA-256 keys. |
   | `SALT_LENGTH` | 16 bytes | 128-bit Argon2 salt, as RFC 9106 recommends. |
   | `GCM_NONCE_LENGTH`, `GCM_TAG_LENGTH` | 12 and 16 bytes | AGENTS section 6.6. |
   | `MIN_COMPRESSION_LEVEL`, `MAX_COMPRESSION_LEVEL` | 1 to 19 | Levels 20 to 22 need much more memory. |
   | `MIN_KDF_MEMORY_KIB` to `MAX_KDF_PARALLELISM` | Memory 19 MiB to 1 GiB, 2 to 64 passes, 1 to 16 lanes | The lower bounds are the OWASP minimum and are floors. The upper bounds are provisional until calibration (security model, decision 2). |
   | `MAX_PATH_BYTES`, `MAX_PATH_SEGMENT_BYTES`, `MAX_SOURCE_DEVICE_LENGTH` | 4096 bytes, 255 bytes, 255 characters | Limits that readers enforce on values from storage and from untrusted sources. |

2. **HKDF labels.** The `info` labels are `backthisup/v1/data-encryption`, `backthisup/v1/manifest-encryption` and
   `backthisup/v1/deduplication`, one for each `KeyPurpose`. HKDF extracts with an empty salt, because the master key is
   already random.

3. **Associated data.** Each encrypted object is authenticated with the ASCII string
   `backthisup:v1:<repository-id>:<object-type>:<object-id>`:
   - `<repository-id>` is the canonical lowercase UUID;
   - `<object-type>` is `chunk`, `manifest`, `passphrase-key-wrap` or `recovery-key-wrap`;
   - `<object-id>` is the lowercase hex chunk identifier, the canonical snapshot UUID, or `master-key` for the two wraps.
     It matches `[a-z0-9-]{1,128}`.

   No field can contain `:`, so the encoding is unambiguous. `AssociatedDataTest` pins it with known-answer vectors.

4. **Master key wraps.** The master key is wrapped with AES-256-GCM twice: under the key that Argon2id derives from the
   passphrase, and under the recovery key. Each wrap has its own object type in the associated data. The recovery key is
   used directly as the wrapping key, because it is already random.

5. **A change to any value above is a format change.** It needs a new ADR, a migration plan or a new repository, and it
   updates the pinned values in `RepositoryFormatTest` and `AssociatedDataTest` in the same change. A silent change fails
   those tests.

6. **Raising an upper bound is compatible; lowering one is not.** A configuration that is valid under an old bound stays
   valid under a higher bound. A lower bound could reject configurations that already exist.

7. **Nonce budget: not decided here.** Each encryption uses a fresh 96-bit random nonce from `SecureRandom`. Random nonces
   allow at most 2^32 encryptions under one key (NIST SP 800-38D). A single repository-wide data key has no per-chunk
   bound, and the security model requires one (section 2). This is open question 14 in
   [overview.md](../architecture/overview.md). It must be decided before the first chunk is written.

## Consequences

- Each value has one definition, pinned by tests with literal values. A change to a value appears as a change in two test
  files.
- The associated data encoding and the key labels cannot change after the first write without making existing objects
  unreadable. They must be accepted before Milestone 1 writes data.
- Accepting this ADR does not complete the format. The chunk pipeline needs decision 7 first. That decision may change how
  the data key is derived, and with it `KeyPurpose.DATA_ENCRYPTION` and the chunk envelope.

## Alternatives considered

- **SHA-256 chunk identifiers.** Rejected by AGENTS section 6.4: anyone who can read the bucket could test guesses of
  content.
- **JSON associated data.** Rejected: canonical JSON is harder to specify and to test than a fixed layout.
- **Length-prefixed binary associated data.** Unambiguous for any input. The object-identifier rule already makes the
  colon-separated form unambiguous, and the ASCII form can be checked by eye in test vectors.
- **No upper bound on the Argon2id cost.** Rejected: a tampered configuration could make an agent allocate gigabytes
  before authentication fails.
- **Per-snapshot or per-chunk data keys now.** Deferred to decision 7. The choice changes the key derivation and the chunk
  envelope, so it is decided together with the chunk format.
