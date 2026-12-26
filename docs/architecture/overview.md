# Architecture Overview

- Status: Milestone 1 in progress. The `engine-core` contracts are implemented. No backup functionality exists yet.
- Requirements source: [AGENTS.md](../../AGENTS.md), the project specification. Section numbers below refer to it.
- Module layout and dependency rules: [modules.md](modules.md)
- Security model: [security-model.md](security-model.md)
- Decisions: [docs/decisions](../decisions/README.md)

## 1. Purpose

Back This Up backs up files from many machines to any S3-compatible object storage. It is self-hosted. The
Control Plane runs on a NAS. A Backup Agent runs on each source machine.

Backup data is deduplicated, compressed and encrypted on the source machine before it leaves that machine. The Control
Plane coordinates the work and records what happened. It does not move backup data and it never holds repository keys.

## 2. Components

| Component | Where it runs | Responsibility | Plaintext data | Repository keys |
|---|---|---|---|---|
| Control Plane (`backup-*` modules, Milestone 4) | NAS, Docker Compose | REST API, authentication, devices, storage providers, repositories, jobs, schedules, execution history, snapshot catalog, retention policies, agent orchestration | No | No |
| Catalog database (PostgreSQL) | NAS | Operational and catalog state. It is rebuildable from the bucket and is not the only copy of backup metadata. | No | No |
| Backup Agent (`agent-*` modules, Milestone 3) | Each source machine | Registers with the Control Plane, receives jobs, runs the backup engine, uploads to and downloads from object storage, reports status and metrics | Yes, transiently | Yes, only while a repository is unlocked |
| Backup Engine (`engine-*` modules, Milestone 1) | Embedded in the agent | Scan, chunk, deduplicate, compress, encrypt, build and encrypt manifests, restore | Yes | Yes, through `engine-crypto` |
| Storage port and adapters (`backup-storage-*`) | Embedded in agent and Control Plane | Provider-neutral object storage operations | No (ciphertext only) | No |
| Object storage (S3-compatible) | External provider | Stores encrypted chunks, encrypted manifests, descriptors and repository configuration | No | No |

## 3. Context

```mermaid
flowchart LR
    operator["Operator (browser)"]
    subgraph nas["NAS: Docker Compose"]
        cp["Control Plane<br/>REST API, scheduling, catalog"]
        db[("PostgreSQL<br/>catalog")]
    end
    subgraph machine["Source machine"]
        agent["Backup Agent<br/>backup engine"]
    end
    s3[("S3-compatible storage<br/>ciphertext only")]

    operator -->|HTTPS| cp
    cp --- db
    agent -->|"HTTPS, outbound only: jobs and status"| cp
    agent -->|"HTTPS, S3 API: chunks, manifests, descriptors"| s3
```

The agent initiates every connection. Source machines do not need inbound ports (section 4.2).

## 4. Trust boundaries

| Zone | Trusted for | Not trusted for |
|---|---|---|
| Source machine (agent) | Plaintext data and key material, while a repository is unlocked | Holding long-lived storage credentials beyond what the job requires |
| Control Plane | Orchestration, policy and catalog | Plaintext data, repository keys, passphrases |
| Object storage provider | Durability and availability | Confidentiality and integrity of backup content. It can read object sizes and timing, and it can delete objects. |
| Network | Nothing | Every connection uses TLS with certificate validation |

## 5. Data flows

### 5.1 Backup

1. The operator defines a backup job in the Control Plane: sources, repository, schedule and retention.
2. The scheduler creates an execution request. The agent receives it through an outbound request.
3. The agent unlocks the repository locally, using the passphrase or protected local key storage. The Control Plane does
   not see the key.
4. The engine scans the sources, compares them with the previous snapshot, reads changed files, cuts them into 4 MiB
   chunks, computes HMAC-SHA-256 chunk identifiers over the uncompressed content, checks which chunks already exist,
   compresses new chunks with Zstandard, encrypts them with AES-256-GCM and uploads them.
5. The engine builds the manifest, encrypts it and uploads it.
6. The engine publishes the snapshot descriptor. This is the only step that makes the snapshot visible.
7. The agent reports status and metrics. The Control Plane records the snapshot in its catalog.

### 5.2 Restore

1. The operator requests a restore of a snapshot, directory or file, and chooses a destination.
2. The agent unlocks the repository, reads the descriptor and manifest, and downloads the chunks it needs.
3. Each chunk is authenticated, decrypted, decompressed under a size limit, and checked against its HMAC identifier.
4. Files are written only to validated destinations. Existing files are never overwritten silently.
5. Any missing, corrupted or undecryptable chunk stops the restore. The restore never produces a result that looks
   complete when it is not.

## 6. Repository object layout

The bucket must contain everything needed to recover a repository. A recovery needs the bucket, the passphrase or
recovery key, and a version of the engine that can read the repository format (section 8).

```text
bucket/
└── repositories/
    └── {repository-id}/
        ├── config/
        │   └── repository-config.json      KDF parameters, salts, wrapped master key
        ├── chunks/
        │   ├── ab/{chunk-id}.bin           encrypted chunks, sharded by identifier prefix
        │   └── cd/{chunk-id}.bin
        ├── snapshots/
        │   ├── {snapshot-id}.manifest      encrypted, immutable manifest
        │   └── {snapshot-id}.descriptor    publication marker, written last
        └── indexes/                        reserved, not used before Milestone 2
```

## 7. Consistency and failure behaviour

| Scenario | Behaviour | Recovery |
|---|---|---|
| Agent stops during a backup | No descriptor is published, so the snapshot does not exist. Chunks already uploaded remain unreferenced. | Run a new backup. Existing chunks are reused. Garbage collection removes orphans later, after a grace period. |
| Chunk upload fails | The upload is retried. Re-uploading a chunk is safe, because its identifier is derived from its content. Each encryption produces different ciphertext that decrypts to the same plaintext. | Retry with backoff. |
| Manifest or descriptor upload fails | The snapshot stays invisible. | Retry, or let garbage collection clean up. |
| A file changes while it is being backed up | The change is detected and reported. The policy for re-reading or warning is decided in Milestone 1. | Re-run the backup. |
| The Control Plane is unavailable during a backup | The agent keeps running and buffers its status reports. | Status is reported when the Control Plane returns. |
| Two agents write the same repository at the same time | Not yet designed. Locking or leasing is an open question (section 9). | Must be resolved before Milestone 2 completes. |
| Stored object is missing or corrupted | Restore fails safely. Authentication tags and chunk identifiers detect the corruption. | Restore from another copy, or accept the loss of the affected files. |

## 8. Deployment view

- **NAS:** Docker Compose runs the Control Plane, PostgreSQL and, from Milestone 5, the frontend. The Control Plane
  serves the REST API and the frontend, or the frontend runs in its own container. This is decided in Milestone 5.
- **Source machines:** the agent runs as an installed program. Its packaging (native image, JAR or container) is decided
  in Milestone 3.
- **Object storage:** external and configured per provider. Each repository lives under its own prefix (section 6).
  Credentials should be scoped to a single repository wherever the provider allows it (section 12 of the specification).
- **Disaster recovery:** the Control Plane database is not required to restore data. It is needed for operational
  history and for the convenience of the catalog.

## 9. Open architecture questions

These questions are not decided. Each one is listed with the milestone that needs the answer.

| # | Question | Why it matters | Needed by | Proposed direction |
|---|---|---|---|---|
| 1 | Should snapshot descriptors be plaintext or encrypted? | The Control Plane can rebuild its catalog only from data it can read. Plaintext descriptors leak metadata to anyone who can read the bucket. | Milestone 2 | Minimal plaintext fields only: format version, repository ID, snapshot ID, creation time and the manifest digest. No file names, sizes or device names. The manifest is authenticated after unlock. |
| 2 | How do agents authenticate, rotate and lose their credentials? | Section 6.7 requires a design that is separate from repository keys. | Milestone 3 | Per-device credentials, server-side hashes only, revocation, and short-lived tokens. |
| 3 | How is a repository locked when several agents or a garbage collector use it? | Without a lock, two writers can corrupt the state that a descriptor depends on. | Milestone 2 | Leases stored in the bucket, using conditional writes only where the provider supports them. Do not assume conditional writes. |
| 4 | Which immutability features does each provider actually enforce? | Section 12 forbids claiming immutability that the provider does not enforce. | Milestone 2 | Verify per provider (object lock, versioning, append-only credentials) and document the result. |
| 5 | How does an agent know that a job came from the operator and not from a compromised Control Plane? | A compromised Control Plane could direct an agent to read other directories or write to another bucket. | Milestone 3 | Agent-side allowlists of source paths and repository IDs, pinned locally, plus signed job definitions. |
| 6 | Are `backup-scheduler` and `backup-worker` separate responsibilities? | The two names overlap, and separate processes add operational cost. | Milestone 4 | Keep them separate only if they run as separate processes. Otherwise merge them into one module. |
| 7 | How are agent-to-Control-Plane DTOs shared? | Duplicated DTOs drift apart. | Milestone 3 | Generate the client from the OpenAPI document, or add a small shared contract module. Decide with its own ADR. |
| 8 | Is the agent a plain Java application or a Spring Boot application? | A plain application is smaller and easier to install on many machines. | Milestone 3 | Plain Java with `java.net.http`, unless a concrete need appears. |
| 9 | Which logging facade is used, and are null-safety annotations used? | Logs must never leak secrets, and the choice affects routing in the agent and the Control Plane. | Milestone 1 | See the register in [ADR-0005](../decisions/0005-third-party-dependency-policy.md). |
| 10 | Should the engine use JPMS module descriptors? | Encapsulation is stronger with JPMS, but dependency handling becomes more complex. | Milestone 1 | Start with package conventions and ArchUnit tests. Reconsider with real code. |
| 11 | What is the NAS CPU architecture, and which container platforms are needed? | Native libraries and container images depend on the architecture. | Milestone 6 | Confirm the hardware. The chosen native library supports amd64 and arm64. |
| 12 | Is the base package final? | It is cheap to change before the first write, and the format labels depend on the name. | Resolved on 2026-12-26 | Resolved: `com.nb_central.backthisup`, from the owner's domain `nb-central.com`. See [ADR-0004](../decisions/0004-package-naming-conventions.md). |
| 13 | What exactly is repository format v1? | Format-critical parameters must be fixed before any data is written. | Milestone 1, first task | Draft in [repository-format.md](repository-format.md). The constants, key labels and associated data are implemented in `engine-core` and recorded in [ADR-0007](../decisions/0007-repository-format-v1-constants-and-associated-data.md) (Proposed). The open items in the draft must be decided before the chunk pipeline. |
| 14 | How many encryptions can one data key perform? | Random 96-bit nonces allow at most 2^32 encryptions per key. The repository-wide data key has no per-chunk bound, and the security model (section 2) requires one. | Milestone 1, before the first chunk is written | Derive per-snapshot or per-chunk data keys with HKDF. The options are in [repository-format.md](repository-format.md#9-open-items). Decide in an ADR. |
| 15 | What operations does the object storage port provide? | ADR-0003 places the port in `backup-storage-api`. The operations listed in AGENTS section 7 (existence, upload, multipart upload, download, listing, metadata, deletion) are not designed. | Milestone 1, before the first storage call | Proposed in [ADR-0008](../decisions/0008-object-storage-port.md), awaiting owner review. Multipart upload is an S3 adapter detail, not a port operation. Engine modules depend only on the port. |
