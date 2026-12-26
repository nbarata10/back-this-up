# ADR-0003: Module structure and dependency rules

- Status: Accepted
- Date: 2026-12-25

## Context

`AGENTS.md` (section 5) proposes a module tree and asks that module dependencies be reviewed before implementation. The
review found the following:

1. **The storage abstraction is in `backend/` in the proposed tree.** But the engine must depend only on storage
   abstractions (section 6 and 7), the agent uploads directly to S3 (section 4.2), and the Control Plane may need
   read-only access to repository metadata to rebuild its catalog (section 9). A port owned by the backend would make the
   engine and the agent depend on the Control Plane.
2. **Compression has no module.** ZSTD compression (section 6.5) is not assigned to any engine module.
3. **`agent-scanner` duplicates `engine-scanner`.** Two scanners would diverge.
4. **`backup-scheduler` and `backup-worker` overlap** and their responsibilities are not defined.
5. **Empty modules for backend, agent, frontend and infrastructure** would have no content for several milestones.
   Section 5 explicitly warns against creating empty modules.
6. **The Control Plane never handles keys or plaintext manifests** (sections 4.1 and 6.7), so it must not depend on any
   engine module.

## Decision

1. **Groups are created when they are needed.** Two groups are created now, `backup-engine` (8 modules) and
   `backup-storage` (2 modules), because Milestone 1 needs them. The `agent`, `backend`, `frontend` and `infrastructure`
   groups are created with their first module in their own milestones.
2. **The storage abstraction lives in `backup-storage`,** not in `backend/`. It contains `backup-storage-api` (the
   port), `backup-storage-local` (Milestone 1) and `backup-storage-s3` (Milestone 2). All three consumers depend on it:
   the engine, the agent and the Control Plane.
3. **`engine-compression` is added.** It isolates the ZSTD native-library dependency and the decompression limits, and
   keeps `engine-crypto` free of compression concerns.
4. **`agent-scanner` is not created.** Scanning is implemented once in `engine-scanner`. Agent-specific source-access
   policy belongs in `agent-core`.
5. **The Control Plane has no dependency on engine modules.** It never handles keys or plaintext manifests.
6. **Dependency rules** are listed in [docs/architecture/modules.md](../architecture/modules.md). They are enforced by
   Maven Enforcer `bannedDependencies` rules in the group and module POMs.
   Verified with five negative tests on scratch copies of the repository: Spring Core in `engine-core`, the AWS SDK in
   `engine-crypto`, an engine dependency in `backup-storage-api`, an engine dependency in `backup-storage-local`, and a
   test-scoped Spring dependency in `engine-crypto`. Each one failed the build. See
   [modules.md](../architecture/modules.md#5-verification-of-the-enforcement).
7. **Parent structure:** root POM (versions, plugin management, Enforcer baseline, internal-module dependency management)
   → group POMs (`packaging=pom`, isolation rules) → module POMs (one `jar` each).

## Consequences

- The layout deliberately differs from `AGENTS.md` section 5. The differences are listed in
  [docs/architecture/modules.md](../architecture/modules.md#6-deviations-from-the-initial-specification-layout).
- The storage port is shared by three consumers. Changing it affects all of them, so any change to the port needs an ADR.
- The engine modules are empty until their Milestone 1 tasks land. Their package names and dependency edges are fixed
  now, so later work cannot drift from them.
- Adding a module to the engine, or relaxing a rule, needs an ADR.
- Decisions still open, and not blocking this ADR: whether `backup-scheduler` and `backup-worker` stay separate, the
  shared contract between the agent and the Control Plane, and whether to use JPMS module descriptors. See the open
  questions in [docs/architecture/overview.md](../architecture/overview.md#9-open-architecture-questions).

## Alternatives considered

- **Create every module from section 5 now.** Rejected: roughly 20 modules with no content, and the specification warns
  against this.
- **Keep the storage port in `backend/`.** Rejected for the reasons in the Context.
- **Put the storage port in `engine-core`.** Rejected: the agent and the Control Plane would then depend on the engine's
  domain model. The port is technology-neutral and should stay independent.
- **A single flat module.** Rejected: the boundaries could not be enforced.
- **JPMS module descriptors now.** Deferred to a later ADR. Package conventions and Enforcer rules come first. JPMS is
  reconsidered in Milestone 1, once there is code to encapsulate.
- **Gradle multi-project build.** Rejected: the specification mandates Maven.
