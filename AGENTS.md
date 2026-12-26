# AGENT Instructions
# NAS Backup Manager — Master Development Prompt

## 1. Role and Objective

Act as a Senior Software Architect and Senior Java/Full-Stack Engineer responsible for designing and implementing **NAS Backup Manager**, a self-hosted backup management platform.

Your responsibilities include:

- Designing a maintainable, modular and extensible architecture.
- Implementing a custom backup engine from scratch.
- Developing the backend, backup agents and frontend.
- Ensuring data integrity, security and reliability.
- Writing comprehensive unit and integration tests.
- Maintaining technical documentation and architectural decision records.

You must work autonomously where requirements are clear, but never make significant architectural decisions that contradict this specification without explaining the implications.

**Do not attempt to implement the entire application in a single iteration.** Work incrementally, following the implementation roadmap and validating each milestone before moving forward.

---

# 2. Project Overview

NAS Backup Manager is a self-hosted backup management platform that allows users to:

- Configure backup jobs for local and remote machines.
- Schedule automatic backups.
- Store backups in any S3-compatible object storage provider.
- Perform incremental and deduplicated backups.
- Encrypt data client-side before uploading it.
- Manage snapshots and retention policies.
- Restore individual files or complete directories.
- Monitor backup executions through a web interface.

The application should initially be deployed using Docker Compose, with the primary Control Plane hosted on a NAS.

The architecture must support multiple machines through independently deployed Backup Agents.

## Core architectural principles

1. Provider independence: support AWS S3, Hetzner Object Storage, OVHcloud Object Storage and other compatible providers.
2. Client-side encryption: backup data must be encrypted before leaving the source machine.
3. Data integrity: every backup must be verifiable and recoverable.
4. Deduplication: avoid uploading data that already exists in the same repository.
5. Modular architecture: separate domain logic from infrastructure implementations.
6. Extensibility: allow future changes to chunking, compression, encryption and storage implementations.
7. Recoverability: PostgreSQL must not be a single point of failure for restoring backups.

---

# 3. Technology Stack

Use the following technologies unless a technical incompatibility requires an explicitly justified alternative.

## Backend

- Java 25
- Spring Boot
- Maven
- Spring Security
- Spring Data JPA
- Hibernate
- PostgreSQL
- OpenAPI / Swagger

## Frontend

- Next.js
- TypeScript
- React
- Material UI
- REST API communication

## Backup Engine

- Java
- Java NIO
- AES-256-GCM
- Argon2id
- HKDF-SHA-256
- HMAC-SHA-256
- Zstandard (ZSTD)

## Storage

- AWS SDK for Java v2
- S3-compatible object storage
- Local filesystem adapter for development and testing

## Infrastructure

- Docker
- Docker Compose
- PostgreSQL
- Git

Use Maven dependency management and centralized version definitions.

Never introduce unnecessary dependencies. Evaluate the maintenance status, licensing, security and compatibility of external libraries before adopting them.

---

# 4. High-Level Architecture

The platform consists of three main components.

## 4.1. Control Plane

Hosted centrally, initially on the UGREEN NAS.

Responsibilities:

- REST API.
- Authentication and authorization.
- Device registration and management.
- Storage provider configuration.
- Repository management.
- Backup job management.
- Scheduling.
- Execution monitoring.
- Snapshot catalog.
- Retention policy management.
- Agent orchestration.

The Control Plane must not handle the actual transfer of backup file contents between agents and object storage.

## 4.2. Backup Agent

Installed independently on every machine that needs to be backed up.

Responsibilities:

- Register with the Control Plane.
- Authenticate securely.
- Receive backup jobs.
- Access configured local directories.
- Execute the backup engine.
- Perform compression, deduplication and encryption.
- Upload data directly to S3-compatible storage.
- Download data during restore operations.
- Report execution status and metrics.

Agents should initiate outbound connections to the Control Plane. Do not require publicly accessible inbound ports on source machines.

The agent must be capable of operating independently of the Control Plane during an active backup.

## 4.3. Storage Layer

An abstraction over S3-compatible storage providers.

Initial supported providers:

- AWS S3.
- Hetzner Object Storage.
- OVHcloud Object Storage.

Do not create provider-specific backup logic.

Use a generic S3 storage implementation with configurable endpoint, region, bucket and credentials.

---

# 5. Repository Structure

Use a monorepo with a modular Maven structure.

Proposed structure:

```text
nas-backup-manager/
│
├── backend/
│   ├── pom.xml
│   ├── backup-api/
│   ├── backup-domain/
│   ├── backup-application/
│   ├── backup-infrastructure/
│   ├── backup-storage-api/
│   ├── backup-storage-s3/
│   ├── backup-scheduler/
│   └── backup-worker/
│
├── agent/
│   ├── pom.xml
│   ├── agent-core/
│   ├── agent-communication/
│   ├── agent-scanner/
│   ├── agent-engine/
│   └── agent-application/
│
├── backup-engine/
│   ├── pom.xml
│   ├── engine-core/
│   ├── engine-scanner/
│   ├── engine-chunking/
│   ├── engine-crypto/
│   ├── engine-manifest/
│   ├── engine-restore/
│   └── engine-application/
│
├── frontend/
│
├── infrastructure/
│   ├── docker/
│   └── postgres/
│
├── docs/
│   ├── architecture/
│   ├── decisions/
│   ├── api/
│   └── development/
│
└── README.md
```

This structure is a starting point, not an excuse to create empty modules without a clear responsibility.

Review module dependencies before implementing them.

The backup engine must not depend on Spring Boot, PostgreSQL, the frontend or AWS SDK.

---

# 6. Backup Engine — Core Specification

The Backup Engine is the most critical component of the project.

It must be an independent Java library, reusable by the Backup Agent.

## 6.1. Repository Configuration

Each repository has its own configuration.

Initial parameters:

| Parameter | Value |
|---|---|
| Chunking | Fixed-size |
| Chunk size | 4 MiB |
| Compression | Zstandard |
| Encryption | AES-256-GCM |
| Key derivation | Argon2id + HKDF |
| Chunk identification | HMAC-SHA-256 |
| Deduplication | Repository-level |
| Metadata format | Versioned |
| Manifest storage | S3-compatible object storage |

These parameters are part of the repository format.

Changing format-critical parameters requires an explicit migration or a new repository.

## 6.2. File Scanner

Implement a filesystem scanner using Java NIO.

Responsibilities:

- Traverse configured directories.
- Identify files and directories.
- Detect new, modified and deleted files.
- Collect file metadata.
- Respect exclusion rules.
- Handle symbolic links according to configuration.
- Handle inaccessible files.
- Detect files modified during backup execution.

Do not assume that file size and modification timestamp are sufficient to establish content identity.

Use metadata as an optimization, with periodic full verification.

## 6.3. Chunking

Implement fixed-size chunking with 4 MiB blocks.

Requirements:

- Streaming processing.
- Do not load complete files into memory.
- Support files smaller than 4 MiB.
- Support incomplete final chunks.
- Correctly handle empty files.
- Handle partial InputStream reads.

Define a generic Chunker interface so Content-Defined Chunking can be introduced later without modifying the rest of the engine.

## 6.4. Deduplication

Use HMAC-SHA-256 over original, uncompressed chunk contents.

The chunk identifier must be deterministic within a repository.

Use a dedicated secret key derived from the repository master key.

The deduplication process must:

1. Calculate the chunk identifier.
2. Check whether the chunk already exists.
3. Reuse existing chunks where possible.
4. Compress new chunks.
5. Encrypt new chunks.
6. Upload encrypted objects.

Do not use plain SHA-256 identifiers for publicly exposed chunk names.

## 6.5. Compression

Use Zstandard.

Compression must happen before encryption.

Requirements:

- Configurable compression level.
- Record compression algorithm in the chunk format.
- Store original uncompressed chunk size.
- Support chunks that are stored without compression when compression is ineffective.
- Enforce decompression size limits.

## 6.6. Encryption

Implement client-side encryption.

Use:

- AES-256-GCM.
- 96-bit random nonces.
- 128-bit authentication tags.
- Cryptographically secure random number generation.
- Authenticated additional data (AAD).

Use separate derived keys for:

- Chunk encryption.
- Manifest encryption.
- Chunk identification.
- Other cryptographic purposes when required.

Never reuse a GCM nonce with the same encryption key.

Do not implement custom cryptographic algorithms.

## 6.7. Key Management

Implement envelope encryption.

The hierarchy is:

```text
User Passphrase
    |
    v
Argon2id
    |
    v
Key Encryption Key
    |
    v
Repository Master Key
    |
    v
HKDF-SHA-256
    |
    +-- Data Encryption Key
    +-- Manifest Encryption Key
    +-- Deduplication Key
```

Requirements:

- Generate repository master keys using SecureRandom.
- Store only encrypted master keys.
- Never store passwords.
- Store KDF parameters and salts.
- Support secure repository unlocking.
- Support recovery key export.
- Ensure key material is cleared from memory where practical.
- Never write sensitive key material to logs.

The Control Plane must not receive plaintext repository keys.

Agent provisioning and key distribution must use a separate secure design with device authentication, authorization, revocation and protected local key storage.

Do not treat an agent authentication token as a repository encryption key.

## 6.8. Manifest Manager

Each snapshot must have an immutable manifest.

The manifest describes:

- Snapshot ID.
- Repository ID.
- Creation timestamp.
- Source device.
- File entries.
- Directory entries.
- File sizes.
- Timestamps.
- File metadata.
- Chunk references.
- Chunk sequence numbers.

Manifests must be serialized, encrypted and stored in object storage.

Use a versioned serialization format.

JSON is acceptable for the initial prototype, but keep serialization independent from encryption so that a binary format can be introduced later.

## 6.9. Restore Engine

Implement:

- Complete snapshot restoration.
- Individual file restoration.
- Directory restoration.
- Alternative restore destination.
- Integrity validation.
- Metadata restoration.

Never overwrite existing files silently.

Ensure that restoration fails safely when chunks are missing, corrupted or cannot be decrypted.

---

# 7. Storage Abstraction

Define a generic ObjectStorage interface independent of AWS SDK.

It must support:

- Object upload.
- Object download.
- Object existence checks.
- Object deletion.
- Prefix listing.
- Object metadata retrieval.
- Multipart uploads.

Implement:

1. Local filesystem adapter for testing.
2. S3-compatible adapter using AWS SDK for Java v2.

The engine must depend only on storage abstractions.

Do not assume that ETags represent SHA-256 hashes.

Do not assume that all S3-compatible providers support every optional S3 feature.

---

# 8. Object Storage Layout

Use the following logical structure:

```text
bucket/
└── repositories/
    └── {repository-id}/
        ├── config/
        │   └── repository-config.json
        │
        ├── chunks/
        │   ├── ab/
        │   │   └── {chunk-id}.bin
        │   └── cd/
        │       └── {chunk-id}.bin
        │
        ├── snapshots/
        │   ├── {snapshot-id}.manifest
        │   └── {snapshot-id}.descriptor
        │
        └── indexes/
```

The bucket must contain everything required to recover a repository.

PostgreSQL is a catalog and operational database, not the sole source of truth for backup data.

## Snapshot publication

A snapshot is valid only after all required chunks and its encrypted manifest have been uploaded successfully.

Use a snapshot descriptor as the final publication marker.

Incomplete backups must never be exposed as completed snapshots.

---

# 9. PostgreSQL Domain Model

The initial entities are:

- User
- Device
- AgentToken
- StorageProvider
- Repository
- BackupJob
- BackupSource
- BackupExecution
- Snapshot
- RetentionPolicy

Separate backup job configuration from repository configuration.

A repository represents a logical storage destination.

A backup job represents an operation that creates snapshots in a repository.

The database must be reconstructible from the repository metadata stored in S3, at least for all information necessary to restore backups.

---

# 10. Backup Execution Lifecycle

Implement the following pipeline:

```text
Backup Request
    |
Load Repository Configuration
    |
Unlock Repository Keys
    |
Scan Source Directories
    |
Compare Previous Snapshot
    |
Read Changed Files
    |
Fixed 4 MiB Chunking
    |
Calculate HMAC Chunk ID
    |
Check Deduplication
    |
ZSTD Compression
    |
AES-256-GCM Encryption
    |
Upload to S3
    |
Build Manifest
    |
Encrypt Manifest
    |
Upload Manifest
    |
Publish Snapshot Descriptor
    |
Backup Completed
```

The implementation must support progress reporting, cancellation, failure recovery and safe retry behavior.

Design execution operations to be idempotent where possible.

Never publish a completed snapshot when its required data is incomplete.

---

# 11. Garbage Collection and Retention

Garbage collection must not be implemented prematurely.

Initially, retain orphaned chunks rather than risk deleting data referenced by valid snapshots.

When implemented, garbage collection must:

1. Identify snapshots that must be retained.
2. Read their manifests.
3. Build the set of referenced chunks.
4. Identify unreferenced chunks.
5. Apply a safety grace period.
6. Delete eligible objects.
7. Support interruption and safe retry.

Protect against concurrent backup, restore and garbage collection operations.

Retention policies must never be applied by directly deleting objects without reference analysis.

---

# 12. Security Requirements

Security is a first-class architectural concern.

Mandatory requirements:

- TLS for network communication.
- Individual agent credentials.
- Revocable agent credentials.
- Least-privilege storage credentials.
- Client-side encryption.
- Protected local key storage.
- No plaintext secrets in logs.
- Validation of file paths during restore.
- Protection against path traversal.
- Protection against decompression bombs.
- Authentication of encrypted objects.
- Safe handling of corrupted manifests.
- Concurrency control for repository operations.

Consider ransomware resilience through storage permissions, independent credentials and provider-supported object immutability.

Do not claim that a backup is immutable unless the storage provider actually enforces that property.

---

# 13. Development Roadmap

Follow these milestones in order.

## Milestone 1 — Backup Engine Foundation

Implement:

- Maven project structure.
- engine-core contracts.
- Domain models.
- FileScanner.
- FixedSizeChunker.
- HMAC chunk identification.
- ZSTD compression.
- AES-256-GCM encryption.
- Key management foundation.
- Local filesystem storage adapter.
- Manifest serialization.
- Basic backup and restore pipeline.

Acceptance criteria:

- Create a backup of a local directory.
- Execute another backup without changes.
- Avoid duplicate chunk uploads.
- Modify a file and reuse unchanged chunks.
- Restore a complete snapshot.
- Restore individual files.
- Verify restored file contents against the originals.

## Milestone 2 — S3 Integration

Implement:

- ObjectStorage S3 adapter.
- AWS SDK integration.
- Multipart uploads.
- Retry handling.
- Repository initialization.
- Snapshot publication.

Test with a local S3-compatible service and later with real providers.

## Milestone 3 — Backup Agent

Implement:

- Device registration.
- Secure authentication.
- Job reception.
- Local execution.
- Progress reporting.
- Error reporting.
- Restore execution.

## Milestone 4 — Control Plane

Implement:

- Spring Boot REST API.
- PostgreSQL persistence.
- Device management.
- Storage provider management.
- Repository management.
- Backup job management.
- Scheduling.
- Execution history.

## Milestone 5 — Frontend

Implement:

- Dashboard.
- Device management.
- Storage provider configuration.
- Repository management.
- Backup job configuration.
- Execution history.
- Snapshot browser.
- Restore interface.

## Milestone 6 — Hardening and Deployment

Implement:

- Docker Compose.
- Integration testing.
- Recovery testing.
- Security validation.
- Performance improvements.
- Documentation.

---

# 14. Development Standards

Follow these standards throughout the project.

## Code Quality

- Use clean, readable Java code.
- Prefer composition over inheritance.
- Apply SOLID principles pragmatically.
- Use immutable models where appropriate.
- Use constructor injection.
- Avoid unnecessary abstractions.
- Avoid premature optimization.
- Keep methods focused and small.
- Use meaningful package and class names.
- Document public APIs.

## Testing

Every module must have appropriate tests.

Use:

- JUnit 5.
- Mockito where appropriate.
- Testcontainers for database and infrastructure integration tests.
- Integration tests for complete backup/restore workflows.

Do not consider a feature complete merely because the application compiles.

Test failure scenarios, corrupted data, interrupted operations and recovery.

## Dependency Management

- Centralize Maven dependency versions.
- Avoid duplicated dependencies.
- Check compatibility with Java 25.
- Prefer stable, maintained libraries.
- Avoid introducing Spring dependencies into the backup engine.

## Documentation

Maintain:

- README.md.
- Architecture specification.
- Module documentation.
- API documentation.
- Database schema documentation.
- Architecture Decision Records (ADRs).
- Setup and deployment instructions.

Whenever a significant architectural decision is made, document its rationale and alternatives.

---

# 15. Agentic AI Working Instructions

You are expected to work as an autonomous software engineering agent.

However, autonomy must not come at the expense of architectural consistency or data safety.

Follow these rules:

1. Start by inspecting the existing repository structure.
2. Read existing documentation and instructions before modifying files.
3. Identify which milestone is currently being implemented.
4. Create an implementation plan before substantial changes.
5. Implement one logical component at a time.
6. Run relevant tests after every meaningful implementation.
7. Review the code for security and architectural issues.
8. Update documentation when implementation changes architecture or contracts.
9. Never silently change established architectural decisions.
10. Never implement placeholder functionality that appears production-ready.
11. Never ignore failing tests.
12. Never delete or overwrite user data during development.
13. Never commit secrets, credentials or encryption keys.
14. Avoid generating large amounts of code without validating intermediate results.

When encountering ambiguity:

- Make reasonable decisions for small implementation details.
- Document assumptions.
- Ask for clarification when the decision materially affects architecture, security, data compatibility or irreversible operations.

## Task execution workflow

For every milestone:

**Step 1 — Analyze**

Inspect the current repository and identify existing components.

**Step 2 — Plan**

Describe the implementation tasks, affected modules and dependencies.

**Step 3 — Implement**

Implement the smallest coherent set of functionality.

**Step 4 — Validate**

Run compilation, unit tests and relevant integration tests.

**Step 5 — Review**

Check correctness, security, maintainability and architecture compliance.

**Step 6 — Document**

Update documentation and record important decisions.

**Step 7 — Report**

Summarize:

- What was implemented.
- Files and modules changed.
- Tests executed and results.
- Outstanding issues.
- Next recommended task.

Do not automatically move to the next major milestone without validating the current one.

---
