# Repository Format, Version 1

- Status: Draft. Not final. Open items are in section 9. The constants (section 3), the key labels (section 4.2) and the
  associated data (section 5) are implemented in `engine-core` and pinned by tests (ADR-0007). The key derivation steps
  (section 4.1) and the objects in sections 6 to 7 are not implemented. Undecided items must not be implemented as if
  they were decided.
- Requirements: [AGENTS.md](../../AGENTS.md) sections 6 and 8. Controls: [security-model.md](security-model.md).
- Decisions: [ADR-0006](../decisions/0006-engine-core-contracts-and-domain-model.md),
  [ADR-0007](../decisions/0007-repository-format-v1-constants-and-associated-data.md).

## 1. Scope

This document defines what a reader needs to open a repository, check it and decrypt its objects. A recovery needs the
bucket, the passphrase or the recovery key, and an engine that reads this format ([overview.md](overview.md), section 6).

Where a field name, a byte encoding or an envelope is marked as proposed, it is not fixed until the serializer for that
object is written and has test vectors.

## 2. Objects in the bucket

| Object | Location | Status |
|---|---|---|
| Repository configuration | `repositories/{repository-id}/config/repository-config.json` | Model implemented. Serialization is open item 5. |
| Chunk | `repositories/{repository-id}/chunks/{ab}/{chunk-id}.bin` | Identifier and associated data implemented. Envelope is open item 2. |
| Manifest | `repositories/{repository-id}/snapshots/{snapshot-id}.manifest` | Model implemented. Envelope is open item 3. |
| Descriptor | `repositories/{repository-id}/snapshots/{snapshot-id}.descriptor` | Not defined. Open item 3. |

`{ab}` is the first two characters of the chunk identifier.

## 3. Constants and limits

The values are the constants of `RepositoryFormat` (ADR-0007). A reader checks a value against these limits before it
allocates memory for it.

| Constant | Value | Use |
|---|---|---|
| `VERSION` | 1 | Written in the configuration. Readers reject other versions. |
| `CHUNK_SIZE` | 4 194 304 bytes | Fixed chunk size and the largest uncompressed chunk. |
| `CHUNK_ID_LENGTH` | 32 bytes | HMAC-SHA-256 output. 64 lowercase hex characters in text. |
| `KEY_LENGTH` | 32 bytes | AES-256 keys and the HMAC key. |
| `SALT_LENGTH` | 16 bytes | Argon2id salt. |
| `GCM_NONCE_LENGTH` | 12 bytes | AES-256-GCM nonce. |
| `GCM_TAG_LENGTH` | 16 bytes | AES-256-GCM tag, stored at the end of the ciphertext. |
| Compression level | 1 to 19 | Zstandard level of the repository. |
| Argon2id memory | 19 456 to 1 048 576 KiB | 19 MiB is the OWASP minimum. The upper bound is provisional. |
| Argon2id iterations | 2 to 64 | The upper bound is provisional. |
| Argon2id parallelism | 1 to 16 | The upper bound is provisional. |
| Relative path | at most 4096 UTF-8 bytes | Entry paths and symbolic link targets. |
| Path segment | at most 255 UTF-8 bytes | One name in a path. |
| Source device name | 1 to 255 characters, not blank, no control characters | Machine name in the snapshot header. |

A relative path is valid when all of these hold: it is not empty; it is valid Unicode; it has no NUL character and no
backslash; it does not start with `/`; no segment is empty, `.` or `..`; and each segment is within the limit above.

## 4. Keys

### 4.1 Derivation

```text
passphrase ──Argon2id(salt, memoryKiB, iterations, parallelism)──▶ KEK, 32 bytes
KEK ──AES-256-GCM wrap, AAD "…:passphrase-key-wrap:master-key"──▶ passphraseWrappedMasterKey

master key, 32 random bytes from SecureRandom
recovery key, 32 random bytes, shown once
recovery key ──AES-256-GCM wrap, AAD "…:recovery-key-wrap:master-key"──▶ recoveryWrappedMasterKey

master key ──HKDF-SHA-256, info = label──▶ data encryption key
                                       ──▶ manifest encryption key
                                       ──▶ deduplication key
```

In the AAD strings, `…` stands for `backthisup:v1:<repository-id>`.

### 4.2 Labels

| Key | HKDF `info` | Used for |
|---|---|---|
| Data encryption | `backthisup/v1/data-encryption` | AES-256-GCM over chunk payloads |
| Manifest encryption | `backthisup/v1/manifest-encryption` | AES-256-GCM over manifests |
| Deduplication | `backthisup/v1/deduplication` | HMAC-SHA-256 over uncompressed chunk content |

### 4.3 Assumptions

- HKDF uses an empty salt. The master key is random, so the labels provide the separation.
- The Argon2id output wraps the master key directly, and so does the recovery key.
- The salt and the cost parameters are stored in the configuration. They are not secret.

## 5. Associated data

Every encrypted object is encrypted with associated data (AAD). A reader builds the AAD from the location where it found
the object. It never takes the AAD from the object itself.

The encoding is ASCII:

```text
backthisup:v<format version>:<repository-id>:<object-type>:<object-id>
```

| Object | `object-type` | `object-id` |
|---|---|---|
| Chunk | `chunk` | Chunk identifier, 64 lowercase hex characters |
| Manifest | `manifest` | Snapshot UUID in canonical form |
| Master key wrapped under the passphrase | `passphrase-key-wrap` | `master-key` |
| Master key wrapped under the recovery key | `recovery-key-wrap` | `master-key` |

Known-answer vector, from `AssociatedDataTest`. Repository `0f8fad5b-d9cb-469f-a165-8c2a3b4d5e6f`, chunk identifier of 64
zeros:

```text
backthisup:v1:0f8fad5b-d9cb-469f-a165-8c2a3b4d5e6f:chunk:0000000000000000000000000000000000000000000000000000000000000000
```

An object that is moved to another repository, position or object type fails authentication. An object ID that does not
match `[a-z0-9-]{1,128}` is rejected before it is encoded.

## 6. Repository configuration

The field names below are proposed. The file is `config/repository-config.json`.

| Field | Value | Checked when the configuration is read |
|---|---|---|
| `formatVersion` | integer | Must be 1. Otherwise the reader stops with `UnsupportedFormatVersionException`. |
| `repositoryId` | UUID | Valid UUID. |
| `createdAt` | instant | Valid instant. |
| `chunkSize` | integer | Must be 4 194 304. |
| `compression` | `zstd` | Must be `zstd`. `none` is only the state of one chunk. |
| `compressionLevel` | integer | 1 to 19. |
| `encryption` | `aes-256-gcm` | Must be `aes-256-gcm`. |
| `keyDerivation` | object: `memoryKiB`, `iterations`, `parallelism`, `salt` | Within the bounds in section 3. The salt is 16 bytes. |
| `passphraseWrappedMasterKey` | object: `nonce`, `ciphertext` | Nonce 12 bytes. Ciphertext at least 16 bytes, including the tag. The algorithm is `encryption`. |
| `recoveryWrappedMasterKey` | object: `nonce`, `ciphertext` | As above. |

The byte encoding of the salt, the nonces and the ciphertexts is open (item 5). The configuration does not name the key
derivation function. It is implicitly Argon2id.

## 7. Objects not yet specified

- **Chunk.** Must carry the compression code, the uncompressed size, the nonce and the ciphertext with its tag. A reader
  decompresses with the size from the manifest and stops at that size (`CompressionService`).
- **Manifest.** Encrypted with the manifest encryption key, and authenticated before it is parsed. A reader rejects unknown
  format versions.
- **Descriptor.** Written last. Its existence publishes the snapshot. Whether its fields are encrypted is open question 1 in
  [overview.md](overview.md).

## 8. Limits not yet defined

Readers enforce the limits in section 3, and the uncompressed chunk size, which is at most `CHUNK_SIZE`. These limits are
not defined yet. Conventions section 3 requires each one before its reader is written:

- the maximum size of a manifest;
- the maximum size of a descriptor;
- the maximum stored size of a chunk object.

## 9. Open items

| # | Item | Needed before | Notes |
|---|---|---|---|
| 1 | Bound on encryptions per data key | First chunk write | Random 96-bit nonces allow 2^32 encryptions per key. One repository-wide data key has no per-chunk bound. Options: (a) per-snapshot data keys, with a random salt recorded with each chunk; (b) one key per chunk, derived by HKDF from the master key and the chunk identifier. Option (b) keeps deduplication simple, because the key follows the chunk, and it limits each key to one chunk and its retries. Either option changes how the data key is derived. Open question 14 in [overview.md](overview.md). |
| 2 | Chunk object envelope and its stored size limit | First chunk write | Fields: compression code, uncompressed size, nonce, ciphertext. |
| 3 | Manifest and descriptor envelopes, and descriptor confidentiality | First manifest write | Overview open question 1. |
| 4 | Size limits for manifests, descriptors and stored chunks | First reader | Conventions section 3. |
| 5 | Configuration field names, byte encoding, key derivation identifier, and the module that serializes the configuration | Repository creation | |
| 6 | Argon2id calibration on target hardware, and the Argon2 version | Repository creation | Security model, decision 2. |
| 7 | Recovery key encoding, display and recovery procedure | Recovery key export | Security model, decision 3. |
| 8 | Minimum passphrase strength | Repository creation | Threat T11. |
| 9 | Names that are not valid Unicode, and Windows path rules | Scanner and restore | `RelativePath` accepts valid Unicode with `/` as the only separator. How such names are reported is not decided. |
