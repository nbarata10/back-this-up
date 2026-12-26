# Module Structure and Dependency Rules

- Status: Milestone 1 in progress. `engine-core` is implemented. The layout follows [ADR-0003](../decisions/0003-module-structure-and-dependency-rules.md), as amended by [ADR-0006](../decisions/0006-engine-core-contracts-and-domain-model.md).
- Package names: [ADR-0004](../decisions/0004-package-naming-conventions.md)
- Third-party libraries: [ADR-0005](../decisions/0005-third-party-dependency-policy.md)

## 1. Maven parent structure

```text
back-this-up                             pom   root parent: versions, plugins, Enforcer baseline, internal dependency management
├── backup-engine                        pom   group parent: framework-isolation rules for all engine modules
│   ├── engine-core                      jar   contracts and domain model (no project dependencies)
│   ├── engine-scanner                   jar   NIO filesystem scanning, change detection
│   ├── engine-chunking                  jar   fixed-size 4 MiB chunker (Chunker contract is in engine-core)
│   ├── engine-compression               jar   Zstandard codec with decompression limits
│   ├── engine-crypto                    jar   key hierarchy, AES-256-GCM, HKDF, HMAC, Argon2id
│   ├── engine-manifest                  jar   versioned manifest serialization (snapshot model is in engine-core)
│   ├── engine-restore                   jar   restore pipeline with integrity validation
│   └── engine-application               jar   public facade: init, unlock, backup, restore
└── backup-storage                       pom   group parent: provider-neutral storage port and adapters
    ├── backup-storage-api               jar   ObjectStorage port (no project or framework dependencies)
    └── backup-storage-local             jar   local filesystem adapter for development and tests
```

Responsibilities of each parent:

| POM | Owns |
|---|---|
| Root (`pom.xml`) | Java 25 release, encoding, reproducible-build timestamp, all plugin versions, JUnit BOM, the internal module catalogue in `dependencyManagement`, the Enforcer baseline (JDK, Maven, convergence), Failsafe for `*IT` |
| `backup-engine/pom.xml` | Banned dependencies for every engine module: frameworks, persistence, cloud SDKs, S3 adapter, agent and Control Plane modules |
| `backup-storage/pom.xml` | Grouping only. Adapter-specific rules live in each adapter's POM. |
| Module POMs | Their own dependencies on other modules. Versions come from the root, never from the module. |

## 2. Module catalogue

| Artifact | Base package | Status | Responsibility | Depends on |
|---|---|---|---|---|
| `engine-core` | `com.nb_central.backthisup.engine.core` | Implemented (Milestone 1) | Identifiers, repository format constants, exception hierarchy, domain model, service contracts | nothing |
| `engine-scanner` | `com.nb_central.backthisup.engine.scanner` | Created, empty | Implements `FileScanner`: traversal, metadata, exclusions, symbolic links, change detection | `engine-core` |
| `engine-chunking` | `com.nb_central.backthisup.engine.chunking` | Created, empty | Implements `Chunker`: fixed-size 4 MiB chunking. The contract is in `engine-core`. | `engine-core` |
| `engine-compression` | `com.nb_central.backthisup.engine.compression` | Created, empty | Implements `CompressionService`: Zstandard codec, bounded decompression | `engine-core` |
| `engine-crypto` | `com.nb_central.backthisup.engine.crypto` | Created, empty | Implements `EncryptionService`, `KeyManagementService` and `ChunkIdentifier`: Argon2id, HKDF, AES-256-GCM, HMAC chunk identifiers, key wrapping | `engine-core` |
| `engine-manifest` | `com.nb_central.backthisup.engine.manifest` | Created, empty | Implements `ManifestService`: versioned serialization. The snapshot model is in `engine-core`. | `engine-core` |
| `engine-restore` | `com.nb_central.backthisup.engine.restore` | Created, empty | Snapshot, directory and file restore; destination safety | `engine-core`, `engine-manifest`, `engine-compression`, `engine-crypto`, `backup-storage-api` |
| `engine-application` | `com.nb_central.backthisup.engine.application` | Created, empty | Implements `BackupEngine`. Use cases: repository init and unlock, backup, restore; progress and cancellation | every other engine module, `backup-storage-api` |
| `backup-storage-api` | `com.nb_central.backthisup.storage.api` | Created, package stub only | `ObjectStorage` port, object keys, storage exceptions | nothing |
| `backup-storage-local` | `com.nb_central.backthisup.storage.local` | Created, package stub only | Atomic local filesystem storage | `backup-storage-api` |

"Empty" means the module has no implementation yet. Its `package-info.java` documents the responsibility and the
dependency rule. The service contracts that the engine modules implement, and the domain model, are defined in
`engine-core` (ADR-0006).

## 3. Dependency graph

### 3.1 Current

```mermaid
flowchart TD
    core["engine-core"]
    scanner["engine-scanner"]
    chunking["engine-chunking"]
    compression["engine-compression"]
    crypto["engine-crypto"]
    manifest["engine-manifest"]
    restore["engine-restore"]
    application["engine-application"]
    storageApi["backup-storage-api"]
    storageLocal["backup-storage-local"]

    scanner --> core
    chunking --> core
    compression --> core
    crypto --> core
    manifest --> core
    restore --> core
    restore --> manifest
    restore --> compression
    restore --> crypto
    restore --> storageApi
    application --> scanner
    application --> chunking
    application --> compression
    application --> crypto
    application --> manifest
    application --> restore
    application --> storageApi
    storageLocal --> storageApi
```

### 3.2 Target (planned, not created)

Modules marked with a milestone are added in that milestone. The diagram may change when those milestones start.

```mermaid
flowchart LR
    storageApi["backup-storage-api"]
    storageS3["backup-storage-s3 (M2)"]
    engineApp["engine-application"]

    agentApp["agent-application (M3)"]
    agentEngine["agent-engine (M3)"]
    agentComm["agent-communication (M3)"]
    agentCore["agent-core (M3)"]

    api["backup-api (M4)"]
    appl["backup-application (M4)"]
    domain["backup-domain (M4)"]
    infra["backup-infrastructure (M4)"]
    sched["backup-scheduler (M4)"]
    worker["backup-worker (M4)"]

    storageS3 --> storageApi
    agentEngine --> engineApp
    agentEngine --> storageApi
    agentComm --> agentCore
    agentApp --> agentEngine
    agentApp --> agentComm
    agentApp --> storageS3
    appl --> domain
    appl --> storageApi
    infra --> appl
    infra --> domain
    api --> appl
    sched --> appl
    worker --> appl
```

The Control Plane has no edge to any `engine-*` module. That absence is deliberate (rule R6).

## 4. Dependency rules

| ID | Rule | Enforcement |
|---|---|---|
| R1 | `engine-core` depends on no other project module. | Enforced: `engine-core/pom.xml` bans `com.nb-central.backthisup:*`. |
| R2 | Engine modules may depend on other engine modules and on `backup-storage-api`. They must not depend on frameworks, cloud SDKs, persistence technology, the agent or the Control Plane. | Enforced: `backup-engine/pom.xml` bans Spring, JPA, Hibernate, PostgreSQL, AWS SDK, `backup-storage-s3`, `agent-*` and Control Plane artifact names. |
| R3 | `backup-storage-api` depends on no project module and no framework or cloud SDK. | Enforced: `backup-storage-api/pom.xml`. |
| R4 | `backup-storage-local` depends only on `backup-storage-api`, never on the engine, a framework or a cloud SDK. | Enforced: `backup-storage-local/pom.xml`. |
| R5 | `backup-storage-s3` depends only on `backup-storage-api` and the AWS SDK. It never depends on the engine. | Planned for Milestone 2, in its own POM. |
| R6 | Control Plane modules never depend on `engine-*` modules. The Control Plane never handles keys or plaintext manifests. | Planned for Milestone 4, in the `backend` group POM. |
| R7 | The agent reaches the engine only through `engine-application`. | Planned for Milestone 3, in the `agent` group POM. |
| R8 | Business logic depends on the storage port only. Only composition modules depend on `backup-storage-s3`: `agent-application` always, and `backup-infrastructure` only if catalog import from the bucket is built (open question 1 in overview.md). | Planned for Milestones 3 and 4. |
| R9 | The module graph has no cycles. | Enforced by Maven. |
| R10 | The rules above apply to test scope as well. Tests may not use a framework or cloud SDK to work around a rule. | Enforced: `bannedDependencies` applies to test-scope artifacts. Confirmed by the negative test in Section 5. |

Each engine module exposes its public API from its base package. Dependency rules are between modules, not between
packages inside one module. Package-level rules will be checked with ArchUnit tests in Milestone 1.

## 5. Verification of the enforcement

Negative tests were run on scratch copies of the repository. None of the tests changed the project. Tests C, D and F were
re-run on 2026-12-26 after the base package rename, and all three failed as expected. Tests A, B and E were not re-run
after the rename.

| Test | Change in the scratch copy | Expected | Observed |
|---|---|---|---|
| A | Add `org.springframework:spring-core` to `engine-core` | Build fails | Build fails: "The backup engine must not depend on frameworks ..." |
| B | Add `software.amazon.awssdk:annotations` to `engine-crypto` | Build fails | Build fails: banned via the exclude list |
| C | Add `engine-core` to `backup-storage-api` | Build fails | Build fails: `com.nb-central.backthisup:engine-core` banned by the `com.nb-central.backthisup:*` rule |
| D | Add `engine-core` to `backup-storage-local` | Build fails | Build fails: banned by the `com.nb-central.backthisup:engine-*` pattern |
| E | Add `org.springframework:spring-core` with `test` scope to `engine-crypto` | Build fails | Build fails: banned by the `org.springframework*:*` pattern, which also covers test scope |
| F | Add `backup-storage-api` to `engine-core` | Build fails | Build fails: `com.nb-central.backthisup:backup-storage-api` banned by the `com.nb-central.backthisup:*` rule (R1) |

## 6. Deviations from the initial specification layout

The layout in `AGENTS.md` section 5 is described there as a starting point. The following deviations were made after
the dependency review. Each one has a reason and an ADR reference.

| Specification | This layout | Reason | ADR |
|---|---|---|---|
| `backend/backup-storage-api` and `backend/backup-storage-s3` | `backup-storage/backup-storage-api`, `backup-storage/backup-storage-local` (now), `backup-storage-s3` (Milestone 2) | The engine, the agent and the Control Plane all use the storage port. A backend-owned port would make the engine and agent depend on the Control Plane. | 0003 |
| No module for compression | `backup-engine/engine-compression` | Zstandard is a native-library dependency that should be isolated. Keeps `engine-crypto` free of compression concerns. | 0003 |
| `agent/agent-scanner` | Not created | It would duplicate `engine-scanner`. Agent-specific source policy goes to `agent-core`. | 0003 |
| `backend/`, `agent/`, `frontend/`, `infrastructure/` created now | Created when their milestone starts | The specification warns against empty modules. | 0003 |
| `backup-scheduler` and `backup-worker` | Not created. Responsibilities must be defined first. | Overlapping responsibilities. Open question 6 in [overview.md](overview.md#9-open-architecture-questions). | 0003 |

## 7. Module lifecycle

A module is created when the milestone task that first implements it starts. Each module needs:

1. A responsibility stated in its POM `<description>` and in its `package-info.java`.
2. The dependencies it is allowed to have, declared in its POM.
3. The banned-dependency rules that protect its boundary, if it is in a protected group.
4. Tests for each behaviour it provides, including the failure paths.
5. An entry in the catalogue in Section 2 of this document.

The modules created in the foundation step are empty by design. Their package names and dependency edges are fixed now,
so that Milestone 1 implementation cannot drift from them.
