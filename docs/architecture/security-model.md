# Security Model

- Status: Foundation (Milestone 0). This document describes the intended controls. Most of them are not implemented yet.
  The "Milestone" column shows when each control is due.
- Requirements: `AGENTS.md` sections 6.6, 6.7, 12 and 14.
- Trust boundaries are described in [overview.md](overview.md#4-trust-boundaries).

## 1. Assets

| Asset | Where it may exist | Protection | Notes |
|---|---|---|---|
| Plaintext source data | Agent memory and streams during backup and restore | Never sent unencrypted. Restore writes only to validated destinations. | |
| Passphrase | User input to the agent | Never stored, never transmitted, never logged. Handled as `char[]` and cleared after use. | |
| Repository master key | Agent memory while the repository is unlocked | Stored only in wrapped form in the repository configuration. Cleared from memory where practical. | The Control Plane never receives it. |
| Derived keys (chunk, manifest, deduplication) | Agent memory | HKDF-SHA-256 with a distinct label for each purpose | |
| Recovery key | Exported once, then stored offline by the owner | Independent wrapping of the master key | If the passphrase and the recovery key are both lost, the data cannot be recovered. |
| Agent credential | Agent's protected local storage. Hash only on the Control Plane. | Per device, revocable | It is not a repository key. Keep the two strictly separate. |
| Storage credentials | Control Plane (encrypted at rest), agent (per job) | Least privilege, one set per repository | |
| Repository configuration | Bucket `config/repository-config.json` | Contains KDF parameters, salts and the wrapped master key. No plaintext secret. | |
| Manifests | Bucket `snapshots/*.manifest` | Authenticated encryption with associated data that binds repository and snapshot | |
| Snapshot descriptors | Bucket `snapshots/*.descriptor` | Publication marker. Minimal fields. See open decision 1. | |
| Catalog | PostgreSQL | Access control. Rebuildable from the bucket. | |

## 2. Key hierarchy

Based on section 6.7 of the specification. The mapping to implementations is shown on the right.

```text
Passphrase                                            typed by the user, never stored
  │  Argon2id (salt and cost parameters stored in repository-config.json)      Bouncy Castle
  ▼
Key Encryption Key (KEK)
  │  AES-256-GCM unwrap                                                        JDK
  ▼
Repository Master Key (random 256-bit, SecureRandom)
  │  HKDF-SHA-256 with a distinct label per purpose                            JDK javax.crypto.KDF
  ├── Chunk encryption key        AES-256-GCM over compressed chunk content
  ├── Manifest encryption key     AES-256-GCM over the serialized manifest
  └── Deduplication key           HMAC-SHA-256 over uncompressed chunk content
```

Design rules that follow from this hierarchy:

- **Unique nonces.** Nonces are 96-bit values from `SecureRandom`. NIST SP 800-38D limits the number of invocations per
  key when nonces are random (2^32 for 96-bit nonces). A single master-derived key could be used for too many chunks
  across a repository's lifetime. The format specification (Milestone 1) must therefore bound usage per key, for example
  with per-snapshot subkeys derived through HKDF with a random salt. This is open question 14 in
  [overview.md](overview.md). The options are in [repository-format.md](repository-format.md#9-open-items).
- **Associated data.** Every encrypted object binds its repository ID, object type, format version and identifier into
  the associated data, so an object cannot be moved to another position or repository without detection. The encoding is
  in [repository-format.md](repository-format.md#5-associated-data).
- **Separate keys.** The chunk key, the manifest key and the deduplication key are always derived separately.
- **Recovery.** The recovery key is an independently generated secret that wraps the master key. It is shown to the owner
  once and is never stored by the Control Plane.

## 3. Threat model

| ID | Threat | Controls | Milestone | Residual risk |
|---|---|---|---|---|
| T1 | A storage operator or attacker reads backup content | Client-side AES-256-GCM before upload. Keys never leave the agent. | 1 | Object sizes, object counts and change rates remain visible (see section 4). |
| T2 | Chunks or manifests are modified in storage | Authentication tags with associated data. Chunk identifiers are re-checked on restore. Manifests are authenticated before parsing. | 1 | Detection only. The restore fails safely. |
| T3 | Snapshots or objects are deleted, rolled back or replaced by an attacker, or by ransomware on the source | Separate least-privilege credentials. Provider immutability features, where verified. Garbage collection uses reference analysis and a grace period. | 2 | Not enforced by default. Immutability is claimed only where the provider enforces it. |
| T4 | A compromised Control Plane issues malicious jobs or changes repository configuration | The agent pins repository IDs and configuration hashes locally. The agent enforces a local allowlist of source paths. Job definitions are authenticated (open decision 5). | 3 | Open until job authenticity is designed. |
| T5 | A compromised source machine | Blast radius limited to repositories that machine can unlock and write. Revocable device credential. Storage credentials scoped per repository. | 3 | Plaintext on that machine is exposed by definition. |
| T6 | Network interception | TLS with certificate validation for the Control Plane and for S3 endpoints | 3 and 4 | Certificate pinning is not planned. |
| T7 | Path traversal during restore | Destinations are normalized and confined. Absolute paths, `..` components and NUL characters are rejected. Symbolic links are never followed out of the destination. | 1 | None known. Covered by restore tests. |
| T8 | Decompression bomb | Declared uncompressed size is checked. Decompression is streamed with a hard limit. A maximum chunk size is a format constant. | 1 | None known. |
| T9 | Malformed, oversized or hostile manifest | Size limits. Authentication before parsing. Strict parsing. Unknown format versions are rejected. | 1 | None known. |
| T10 | GCM nonce reuse under one key | Random 96-bit nonces. Bounded usage per key (section 2). | 1 | Depends on the format design. Must be reviewed by an ADR. |
| T11 | Offline passphrase guessing against a stolen repository configuration | Argon2id with the cost parameters stored in the configuration. Calibrated on target hardware. | 1 | Weak passphrases remain weak. Enforce a minimum passphrase strength. |
| T12 | Secrets reach logs, error messages or stack traces | Logging policy (section 5). Tests that check redaction. | 1 onward | Ongoing review. |
| T13 | Loss of the passphrase and the recovery key | Recovery key export and a documented procedure. Restore drill in Milestone 6. | 1 and 6 | Loss is unrecoverable by design. |
| T14 | Loss of the Control Plane database | The catalog is rebuildable from the bucket, within the limits of open decision 1. | 4 | Operational history may be lost. |
| T15 | Two writers corrupt repository state | Repository-level leases, immutable snapshot identifiers, descriptors written last, garbage collection with a grace period | 2 | Lease design is open (open question 3 in overview.md). |
| T16 | Agent credential theft | Revocable device credentials. Only hashes stored on the Control Plane. Rotation. | 3 | Stolen credential allows job requests until revoked. |

## 4. Accepted residual risks and non-goals

- **Metadata leakage.** A storage observer can learn approximate data volumes, change rates, object counts and backup
  timing. File names, directory structure and file contents are inside encrypted manifests and chunks.
- **A storage provider with full control can delete everything.** No cryptographic control prevents this. The
  mitigations are operational: separate accounts, provider immutability features that are verified, and an off-site copy.
- **A compromised source machine exposes everything its unlocked repository can read.** The design limits what the
  machine can reach. It does not protect against a fully compromised machine.
- **Lost keys mean lost data.** This is intentional. The system must not store a recovery path that bypasses the owner's
  passphrase or recovery key.
- **Memory is cleared where practical.** The JVM does not guarantee that key material is erased from memory, and a memory
  dump or swap file may contain it. This is documented, not hidden.
- **Immutability is not claimed.** It is claimed only for a provider and configuration where it has been verified.

## 5. Logging policy

- Never log: passphrases, master keys, derived keys, wrapped keys, recovery keys, storage credentials, agent credentials,
  tokens, or file contents.
- File paths are sensitive metadata. Log them only at `DEBUG` and never together with secrets.
- Errors that include an identifier (chunk ID, snapshot ID) are acceptable, because these identifiers are not secrets.
- Redaction is tested for every component that handles keys or credentials.

## 6. Coverage of the specification (section 12)

| Requirement | Where it is addressed | Milestone |
|---|---|---|
| TLS for network communication | Section 3, T6 | 3, 4 |
| Individual, revocable agent credentials | T16, open question 2 | 3 |
| Least-privilege storage credentials | T3, section 1 | 2 |
| Client-side encryption | T1, section 2 | 1 |
| Protected local key storage | Section 1 (agent) | 3 |
| No plaintext secrets in logs | Section 5 | 1 onward |
| Path validation during restore | T7 | 1 |
| Protection against path traversal | T7 | 1 |
| Protection against decompression bombs | T8 | 1 |
| Authentication of encrypted objects | T2, section 2 | 1 |
| Safe handling of corrupted manifests | T9 | 1 |
| Concurrency control for repository operations | T15 | 2 |
| Ransomware resilience | T3, section 4 | 2 |

## 7. Decisions needed from the owner

These are security decisions that change the design. They are not blocking the foundation step, but they must be
decided before the milestone shown.

1. **Descriptor confidentiality** (open question 1 in overview.md). Needed by Milestone 2.
2. **Argon2id cost parameters.** Calibrate on the NAS and on the slowest agent machine. The OWASP Password Storage Cheat
   Sheet gives minimum values, which should be treated as a floor. Needed by Milestone 1.
3. **Recovery procedure.** How the recovery key is generated, shown, stored and tested. Needed by Milestone 1.
4. **Storage credentials at rest on the Control Plane.** Which secret store or Docker secret protects them. Needed by
   Milestone 4.
5. **Job authenticity model** (open question 5 in overview.md). Needed by Milestone 3.
6. **Immutability requirement per provider** (open question 4 in overview.md). Needed by Milestone 2.
7. **Bound on encryptions per data key** (open question 14 in overview.md). Needed before the first chunk is written in
   Milestone 1.
