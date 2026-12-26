# ADR-0004: Package naming conventions

- Status: Accepted
- Date: 2026-12-25. Base package confirmed on 2026-12-26.

## Context

Package and class names appear in every file. They are expensive to change once code exists, and they are the basis for
the dependency rules in [ADR-0003](0003-module-structure-and-dependency-rules.md). Repository data must stay independent
of Java names, so renaming Java packages must never change what is stored. Format labels are not Java names. They are
fixed by [ADR-0007](0007-repository-format-v1-constants-and-associated-data.md).

## Decision

1. **Base package: `com.nb_central.backthisup`.** The owner controls the domain `nb-central.com`, so the reversed domain
   is `com.nb-central`. A Java package name cannot contain a hyphen. Following the Oracle naming convention for hyphenated
   domains, the hyphen becomes an underscore. `backthisup` is the product name, taken from the repository folder
   `back-this-up`.
2. **Maven coordinates.** The `groupId` is `com.nb-central.backthisup` and the root `artifactId` is `back-this-up`. The
   `groupId` keeps the hyphen so that it still maps to the domain. The display name is "Back This Up".
3. **Module-to-package mapping.** Each module uses `com.nb_central.backthisup.<area>.<role>`:

   | Artifact | Base package |
   |---|---|
   | `engine-core` | `com.nb_central.backthisup.engine.core` |
   | `engine-scanner` | `com.nb_central.backthisup.engine.scanner` |
   | `engine-chunking` | `com.nb_central.backthisup.engine.chunking` |
   | `engine-compression` | `com.nb_central.backthisup.engine.compression` |
   | `engine-crypto` | `com.nb_central.backthisup.engine.crypto` |
   | `engine-manifest` | `com.nb_central.backthisup.engine.manifest` |
   | `engine-restore` | `com.nb_central.backthisup.engine.restore` |
   | `engine-application` | `com.nb_central.backthisup.engine.application` |
   | `backup-storage-api` | `com.nb_central.backthisup.storage.api` |
   | `backup-storage-local` | `com.nb_central.backthisup.storage.local` |
   | `backup-storage-s3` (planned) | `com.nb_central.backthisup.storage.s3` |
   | `agent-*` (planned) | `com.nb_central.backthisup.agent.<role>`, for example `com.nb_central.backthisup.agent.communication` |
   | `backup-*` Control Plane modules (planned) | `com.nb_central.backthisup.backend.<role>`, for example `com.nb_central.backthisup.backend.api` |

4. **Public API and internals.** The public types of a module live in its base package. Implementation details live in
   an `internal` sub-package, for example `com.nb_central.backthisup.engine.crypto.internal`. Until ArchUnit tests enforce
   this (Milestone 1), it is a review rule.
5. **Forbidden package names:** `util`, `utils`, `common`, `misc`, `helpers`, `base`, `shared`. Such packages become
   dumping grounds with no clear owner.
6. **Test packages mirror main packages.** A class in `com.nb_central.backthisup.engine.crypto` is tested from
   `com.nb_central.backthisup.engine.crypto` in `src/test/java`.
7. **Type naming:**
   - Capabilities are interfaces named by the capability, without an `I` prefix or an `Interface` suffix:
     `Chunker`, `ObjectStorage`, `ManifestSerializer`, `FileScanner`.
   - Implementations name the technique or provider: `FixedSizeChunker`, `ZstdCodec`, `AesGcmCipher`,
     `LocalObjectStorage`, `S3ObjectStorage`. The `Impl` suffix is not used.
   - Exceptions end in `Exception` and name the failure: `ChunkIntegrityException`, `DecryptionFailedException`,
     `UnsupportedFormatVersionException`.
   - Immutable values are records where possible, with validation in the compact constructor.
   - The word "Repository" is reserved for two uses: the Spring Data persistence interfaces in the Control Plane, and
     qualified engine names such as `RepositoryId` and `RepositoryConfig`.
8. **Format names are not Java names.** Field names and labels in repository objects are defined by the format
   specification. They are never derived by reflection from Java class or field names. The HKDF labels and the
   associated-data prefix use the product name (`backthisup/v1/...`), not the Java package.

## Consequences

- Package names are part of the module contract and are checked in review. ArchUnit tests will check them in Milestone 1.
- The base package changed on 2026-12-26, before any repository data existed. The change covered the Java sources, the
  POMs, the enforcer rules, the tests and the documents. It also changed the format labels in ADR-0007. Once data is
  written, a change like this needs a migration. Stored data does not depend on Java package names (rule 8), but it does
  depend on the labels.

## Alternatives considered

- **The provisional `io.` base package with the earlier product name.** Rejected: the owner had not shown control of the
  matching domain, and the name contained "nas", which suggests a product for one kind of device.
- **`io.backthisup`.** Not chosen: it needs the owner to control `backthisup.io`. The owner stated control of
  `nb-central.com`.
- **`com.nbcentral.backthisup`.** Not chosen: removing the hyphen makes the package hard to map back to the domain, and it
  departs from the convention for hyphenated domains.
- **`io.github.<user>.backthisup`.** Not chosen: the owner controls a domain, and a code-hosting namespace would tie the
  project to one account.
- **`dev.<person>.*`.** Not chosen: it ties the project to one person's namespace, and the code is intended to be
  maintainable by others.
- **`org.*`.** Not chosen: it implies a non-profit or open-source organization that does not exist.
- **`com.example.*`.** Rejected: placeholder naming that must not reach production code.
