# Back This Up

A self-hosted backup platform. A control plane on a NAS manages backup jobs. Backup agents on each source machine
deduplicate, compress and encrypt data before it reaches any S3-compatible object storage.

> **Status: Milestone 1 in progress.** The Maven structure, build guardrails, architecture documents and the `engine-core`
> contracts and domain model exist. No backup, restore or storage functionality is implemented yet. Do not use this code
> to protect data.

## Goals

- Client-side encryption (AES-256-GCM). Keys are derived from a passphrase with Argon2id and HKDF-SHA-256.
- Fixed 4 MiB chunks, HMAC-SHA-256 chunk identifiers and repository-level deduplication.
- Zstandard compression before encryption.
- Provider independence: AWS S3, Hetzner Object Storage, OVHcloud Object Storage and other S3-compatible services.
- Snapshots that are published only when complete. Versioned, immutable manifests.
- Recovery that does not depend on the PostgreSQL database.

## Prerequisites

- **JDK 25.** Check with `java -version`. On macOS, `export JAVA_HOME="$(/usr/libexec/java_home -v 25)"`.
- **Maven is not required.** Use the included wrapper, `./mvnw`, which runs Maven 3.9.16 after verifying its checksum.

## Build

```sh
./mvnw -B verify
```

See [docs/development/setup.md](docs/development/setup.md) for single-module builds, IDE setup and troubleshooting.

## Repository layout

```text
.
├── pom.xml                        root parent: versions, plugins, Enforcer baseline
├── mvnw, mvnw.cmd, .mvn/          Maven Wrapper (Maven 3.9.16)
├── backup-engine/                 backup engine library (framework-free)
│   ├── engine-core
│   ├── engine-scanner
│   ├── engine-chunking
│   ├── engine-compression
│   ├── engine-crypto
│   ├── engine-manifest
│   ├── engine-restore
│   └── engine-application
├── backup-storage/                provider-neutral object storage
│   ├── backup-storage-api
│   └── backup-storage-local
└── docs/                          architecture, decisions, development guides
```

Planned, not created yet: `backup-storage-s3` (Milestone 2), `agent/` (Milestone 3), `backend/` (Milestone 4),
`frontend/` (Milestone 5) and `infrastructure/` (Milestone 6). Their layout is described in
[docs/architecture/modules.md](docs/architecture/modules.md).

## Documentation

- [Documentation index](docs/README.md)
- [Architecture overview](docs/architecture/overview.md)
- [Module structure and dependency rules](docs/architecture/modules.md)
- [Security model](docs/architecture/security-model.md)
- [Architecture decisions](docs/decisions/README.md)
- [Development setup](docs/development/setup.md) and [conventions](docs/development/conventions.md)

## Security

- Never commit passphrases, keys, recovery keys, credentials, tokens or `.env` files. `.gitignore` excludes common
  patterns, but it does not replace care.
