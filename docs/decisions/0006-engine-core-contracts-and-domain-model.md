# ADR-0006: Engine-core contracts and domain model

- Status: Proposed
- Date: 2026-12-25

## Context

Milestone 1 starts with `engine-core`. Every other engine module is written against its types: identifiers, the snapshot
model, the format constants, the exception hierarchy and the service contracts. Three placement and naming questions must
be settled before those modules are written.

1. [modules.md](../architecture/modules.md) places the `Chunker` contract in `engine-chunking` and the manifest model in
   `engine-manifest`. The `engine-core` task brief and the module's POM description put the contracts and the domain
   model in `engine-core`.
2. [AGENTS.md](../../AGENTS.md) section 7 lists `ObjectStorage` among the engine's contracts.
   [ADR-0003](0003-module-structure-and-dependency-rules.md) places the storage port in `backup-storage-api` and rejects
   `engine-core` as its home.
3. [ADR-0004](0004-package-naming-conventions.md) uses `ManifestSerializer` as its example of a capability interface. The
   task brief names the interface `ManifestService`.

## Decision

1. **The contracts and the domain model live in `engine-core`.** They are the identifiers and value types, the snapshot
   model, the repository configuration model, the key holders, the run and scanner types, the service contracts and the
   exception hierarchy. Each contract is implemented by the module that owns its capability:

   | Contract | Implemented in |
   |---|---|
   | `FileScanner` | `engine-scanner` |
   | `Chunker` | `engine-chunking` |
   | `CompressionService` | `engine-compression` |
   | `EncryptionService`, `KeyManagementService`, `ChunkIdentifier` | `engine-crypto` |
   | `ManifestService` | `engine-manifest` (serialization only) |
   | `BackupEngine` | `engine-application` |

   A module that uses a contract depends on `engine-core`, not on the module that implements it. The manifest model stays
   in `engine-core`, so that the serialization can change, for example from JSON to a binary format, without changing the
   model or the code that uses it (AGENTS section 6.8).

2. **The storage port is not in `engine-core`.** [ADR-0003](0003-module-structure-and-dependency-rules.md) stands.
   `ObjectStorage` is designed and placed in `backup-storage-api` in its own ADR, before the first storage call is
   written. It is not implemented in this change.

3. **Service names follow the task brief:** `CompressionService`, `EncryptionService`, `KeyManagementService` and
   `ManifestService`. ADR-0004 is not changed. The owner decides whether to keep `ManifestService` or rename it to
   `ManifestSerializer` (see Consequences).

4. **All public types are in `com.nb_central.backthisup.engine.core`.** The module has no internal packages yet. Public types stay in
   the base package, as ADR-0004 rule 3 requires.

5. **Values are immutable and validate themselves.** Records check their invariants in the compact constructor. Lists are
   copied into unmodifiable lists. Byte arrays are copied when they enter and leave `EncryptedData`, `CompressedData` and
   `KeyDerivationParameters`. Their `toString` shows sizes and never bytes.

6. **Key holders are final classes, not records.** `RepositoryKeys` and `RecoveryKey` keep their secrets as `byte[]`,
   zero them in `close()`, and throw `IllegalStateException` when used after `close()`. The reasons:
   - On JDK 25, `SecretKeySpec.destroy()` throws `DestroyFailedException`, so a `javax.crypto` key cannot be erased. A
     byte array can be.
   - A record generates `equals`, `hashCode` and `toString` over its fields, which would expose key bytes.
   - The accessors return the live array. A copy per access would leave copies that `close()` cannot clear.

   `NewRepositoryKeys` is a record that holds these holders and implements `AutoCloseable`. Its `close()` clears both.

7. **Exception policy.**
   - Constructors and factories throw `NullPointerException` for a missing argument and `IllegalArgumentException` for an
     invalid value.
   - Runtime failures use the `EngineException` hierarchy, which is unchecked. Each failure that a caller can act on has
     its own subclass.
   - `RepositoryConfig` throws `UnsupportedFormatVersionException` for a format version it does not read. The version
     comes from stored data, so this is a runtime failure, not a programming error. It is the only validation failure
     that is an `EngineException`.
   - `Chunker` and `ChunkConsumer` declare `IOException`, the standard type for stream failures.
   - Messages never contain file paths, keys or file contents. `RelativePath` does not repeat the rejected value.

8. **`BackupEngine` reports run failures as results.** `backup` returns a `BackupResult` with status `FAILED` or
   `CANCELLED`, and does not throw for failures during the run. The caller always gets one result to report, with its
   counters. A snapshot is published only when the status is `SUCCEEDED`. Invalid arguments are still thrown.

9. **A request names sources, not a repository.** An engine instance is bound to one unlocked repository. Its
   configuration and keys are supplied when it is created, so one run cannot switch repositories.

10. **Skipped entries are counted and reported.** The scanner passes each entry it could not return to a consumer, with a
    `SkipReason`. Entries excluded by `BackupOptions` are not failures and are not reported.

11. **`SnapshotStatus` is defined now** for the publication state that Milestone 2 uses. No record uses it yet.

## Consequences

- Every engine module compiles against one shared vocabulary. A change to a contract affects every module that implements
  it, so a contract change needs an ADR.
- `modules.md`, and the POM description and `package-info.java` of `engine-core`, `engine-chunking` and
  `engine-manifest`, now match this decision.
- The validation rules of the value classes are tested in `engine-core`. Implementation modules test their behaviour, not
  the validation again.
- For the owner to decide:
  - Keep `ManifestService`, or rename it to `ManifestSerializer` as ADR-0004 suggests. The rename is cheap now and
    expensive once a module implements the interface.
  - The design of `ObjectStorage`, in its own ADR before Milestone 1 storage work. Proposed in
    [ADR-0008](0008-object-storage-port.md).
  - Whether `SnapshotStatus` is kept as it is, or redesigned together with the Milestone 2 catalogue.

## Alternatives considered

- **Contracts in the implementing modules**, as the original catalogue suggests. Rejected: the application and restore
  modules would depend on implementation modules to reach a contract, and a codec change would reach every user of the
  model.
- **Storage port in `engine-core`.** Rejected by [ADR-0003](0003-module-structure-and-dependency-rules.md): the agent and
  the Control Plane would depend on the engine's domain model.
- **Records for the key holders, or `javax.crypto.SecretKey`.** Rejected for the reasons in decision 6.
- **Unchecked exceptions for `Chunker` I/O.** Rejected: stream code already handles `IOException`, and wrapping it would
  hide the cause from callers that work with streams.
- **`BackupEngine` throws on failure.** Rejected: callers would need two paths for one status report, and a failed run
  still has counters to report, which an exception cannot carry.
- **A repository in `BackupRequest`.** Rejected: keys and configuration would be loaded for every run, and one engine
  instance would have to switch repositories.
