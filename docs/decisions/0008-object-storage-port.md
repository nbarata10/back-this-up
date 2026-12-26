# ADR-0008: Object storage port

- Status: Proposed. The owner reviews this ADR before any storage code is written.
- Date: 2026-12-26

## Context

Milestone 1 writes repository objects through a storage port. [ADR-0006](0006-engine-core-contracts-and-domain-model.md)
requires this ADR before the first storage call. [overview.md](../architecture/overview.md) question 15 asks for the
operations. [AGENTS.md](../../AGENTS.md) section 7 lists them: existence checks, upload, download, prefix listing,
metadata, deletion and multipart upload. Section 8 requires that a snapshot becomes valid only after its chunks and
encrypted manifest are uploaded, with a descriptor as the final publication marker.

The port lives in `backup-storage-api`, which depends on no project module, framework or cloud SDK
([ADR-0003](0003-module-structure-and-dependency-rules.md), rule R3). Open question 3 in overview.md says that conditional
writes must not be assumed.

## Decision

1. **Interface.** `ObjectStorage` is in `com.nb_central.backthisup.storage.api`. Each operation may throw `IOException`.
   Implementations are safe to call from several threads.

2. **Operations.**

   | Operation | Behaviour |
   |---|---|
   | `write(key, content, length)` | Creates an object of exactly `length` bytes read from `content`. Fails with `ObjectAlreadyExistsException` if the key exists. The object becomes visible only when all bytes are stored. |
   | `read(key)` | Returns the object's bytes as a stream, which the caller closes. Fails with `ObjectNotFoundException` if the key is missing. |
   | `metadata(key)` | Returns the size and the last-modified time. Fails with `ObjectNotFoundException` if the key is missing. No content hash is returned. |
   | `exists(key)` | Returns whether the key exists. |
   | `list(prefix)` | Returns the keys that start with `prefix`, in ascending order, as a stream that the caller closes. |
   | `delete(key)` | Removes the object. Deleting a missing object succeeds. |

3. **Failure semantics.**
   - When `write` fails, the object may or may not exist. If it exists, it holds the complete content, never a partial one.
   - Among concurrent writes to one key, exactly one succeeds.
   - The port does not decide how the engine retries. After a failed write, the engine checks the key with `metadata` and
     verifies the content before it treats the object as written.

4. **Keys.** `ObjectKey` is an immutable value that is validated when it is created. Invalid input is rejected with
   `IllegalArgumentException` ([ADR-0006](0006-engine-core-contracts-and-domain-model.md), rule 7).
   - Segments are separated by `/`. There is no leading, trailing or repeated `/`.
   - Each segment is 1 to 255 bytes. No segment is `.` or `..`.
   - Characters are lowercase ASCII letters, digits, `.`, `_` and `-`. Lowercase only, so that two keys cannot collide on a
     case-insensitive filesystem. ASCII only, so that Unicode normalization cannot change a name.
   - The whole key is at most 1024 bytes, the S3 limit.

   The repository layout uses only hex identifiers, canonical lowercase UUIDs and fixed names, so these rules do not limit
   it. `RelativePath` in `engine-core` applies similar rules, but the storage API cannot depend on it (rule R3). Each module
   tests the same accepted and rejected examples.

5. **Metadata.** `ObjectMetadata` holds the size in bytes and the last-modified time. No content hash is assumed. ETags are
   not content hashes for multipart uploads.

6. **Exceptions.** `ObjectNotFoundException` and `ObjectAlreadyExistsException` extend `IOException`. Callers handle them with
   the other I/O failures, and they can tell the two apart. Messages never contain keys
   ([ADR-0006](0006-engine-core-contracts-and-domain-model.md), rule 7).

7. **Multipart uploads stay inside the S3 adapter.** The port never exposes upload IDs or part numbers. Milestone 2 defines
   the S3 adapter as follows:
   - A single request below a size threshold, and multipart above it. The threshold stays well below the 5 GiB limit of a
     single request. Milestone 2 chooses it and tests it.
   - A failed multipart upload is aborted. A crash can leave an upload open, so the bucket also needs a lifecycle rule that
     removes incomplete uploads. The setup guide must require that rule.
   - The stored bytes are identical whichever upload method is used, so the contract does not depend on the method.

   The owner chose this approach on 2026-12-26. [AGENTS.md](../../AGENTS.md) section 7 still lists multipart as a port
   operation. Changing that wording is the owner's decision.

8. **Local adapter (Milestone 1).** `backup-storage-local` writes to a temporary file, flushes it to disk and publishes it
   under the final name. The publish step must never replace an existing file. A POSIX rename does replace its target, so
   the adapter publishes with a hard link, which fails if the name exists, and then deletes the temporary file. Tests
   confirm the method on the target filesystems.

9. **Create-once on S3-compatible providers.** The S3 adapter must not overwrite an object. Where a provider supports
   conditional writes (`If-None-Match: *` on `PutObject`), the adapter uses them. Where a provider does not, the adapter
   cannot give this guarantee, so repository initialization fails for that provider. The owner may accept a weaker
   guarantee, but only in a new ADR. **This decision needs the owner's confirmation.**

## Consequences

- The engine, and later the agent, depend only on this interface.
- The local adapter (Milestone 1) and the S3 adapter (Milestone 2) must pass the same contract tests, so their behaviour
  cannot drift apart.
- Milestone 1 tests cover: a round trip; a create-once conflict; concurrent creation with one winner; a missing object;
  rejection of traversal, absolute and symlink-escape keys; a simulated crash that leaves no visible partial object; an
  empty object; 64 MiB streamed with a bounded heap; and listing order and prefixes.

## Alternatives considered

- **Explicit multipart operations in the port.** Rejected for now. Nothing calls them yet, the local adapter would have to
  simulate them, and the stored result is the same. Revisit if large uploads must resume after a crash.
- **Overwrites allowed.** Rejected. It hides bugs, and it makes "exactly one winner" impossible.
- **Byte-array writes only.** Rejected. It loads whole objects into memory. AGENTS section 6.3 forbids that for files, and
  manifests need the same streaming.
- **Port in `engine-core`.** Rejected by [ADR-0003](0003-module-structure-and-dependency-rules.md). The agent and the
  Control Plane would depend on the engine's domain model.
- **Reusing `RelativePath` for keys.** Rejected. It would make `backup-storage-api` depend on `engine-core`, which rule R3
  forbids.

## Open items for the owner

1. Providers without conditional writes (decision 9): fail repository initialization, which is the recommendation, or accept
   a weaker guarantee in a new ADR.
2. The wording of [AGENTS.md](../../AGENTS.md) section 7 for multipart uploads.
