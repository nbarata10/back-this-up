# ADR-0005: Third-party dependency policy and register

- Status: Accepted
- Date: 2026-12-25

## Context

The specification requires that external libraries be evaluated for maintenance status, licensing, security and
compatibility before adoption, and that no unnecessary dependency be introduced (`AGENTS.md`, sections 3 and 14). A
backup tool that encrypts data is also a supply-chain target, so every runtime dependency is a risk.

On 2026-12-25 the candidates were checked against Maven Central (versions, POM license declarations, and the JAR
contents where it matters) and against GitHub repository metadata (last push and archive status). The JDK capability
checks were run on JDK 25.0.5.1.

## Decision

### Policy

1. **The JDK comes first.** JDK 25 already provides HKDF-SHA-256, AES-GCM, HMAC-SHA-256 and `SecureRandom`.
2. **Licenses.** Runtime dependencies must use a permissive licence: Apache-2.0, MIT, BSD, or the Bouncy Castle
   licence. Copyleft licences (LGPL, GPL, AGPL) are not accepted for runtime dependencies. Test-only dependencies are
   reviewed case by case.
3. **Maintenance.** The upstream project must have had activity in the last 12 months at the time of adoption, and must
   not be archived.
4. **Native code.** Pure Java is preferred. A native library is isolated in a single module, and its supported platforms
   are documented in that module's description.
5. **Supply chain.** Versions are pinned in the root POM. A new dependency is checked with `mvn dependency:tree`, and
   the Enforcer convergence rule must still pass.
6. **Register.** A dependency is added to the register below in the same change that adds it to a POM.
7. **Module isolation.** Engine modules never depend on frameworks or cloud SDKs ([ADR-0003](0003-module-structure-and-dependency-rules.md)).

### Register

| Need | Choice | Version checked | Licence | Status | Evidence and notes |
|---|---|---|---|---|---|
| HKDF-SHA-256 | JDK `javax.crypto.KDF`, algorithm `HKDF-SHA256` | JDK 25 | OpenJDK (GPLv2 with Classpath Exception) | Adopt, no dependency | Available in JDK 25.0.5.1 through the SunJCE provider. Verified with `jshell`. |
| AES-256-GCM, HMAC-SHA-256, secure random | JDK `javax.crypto` and `java.security` | JDK 25 | OpenJDK | Adopt, no dependency | Standard JDK algorithms. |
| Argon2id | Bouncy Castle `org.bouncycastle:bcprov-jdk18on` | 1.87 | Bouncy Castle Licence (MIT-style) | Adopt in Milestone 1 (`engine-crypto`) | Pure Java. `Argon2BytesGenerator` and `Argon2Parameters` are present in the JAR (verified). Upstream pushed 2026-12-22. |
| Argon2id, rejected | `de.mkammerer:argon2-jvm` | 2.12 | LGPL-3.0 | Rejected | Copyleft licence. Depends on JNA and native libraries. Last upstream push 2025-11-24. |
| Zstandard compression | `com.github.luben:zstd-jni` | 1.6.0-3 | BSD-2-Clause | Adopt in Milestone 1 (`engine-compression`) | JNI binding with bundled native libraries for darwin (aarch64, x86_64), linux (amd64, aarch64 and others) and windows (verified in the JAR). Upstream pushed 2026-12-22. |
| Zstandard, fallback | `io.airlift:aircompressor` | 2.0.3 | Apache-2.0 | Fallback, not adopted | Pure Java, no native code. Use only if native loading is unacceptable on the NAS or in the container image. Upstream pushed 2026-12-25. |
| JSON manifest (format v1) | `tools.jackson.core:jackson-databind` (Jackson 3) | 3.3.1 | Apache-2.0 | Adopt in Milestone 1 (`engine-manifest`) | Upstream pushed 2026-11-29 (FasterXML/jackson). Spring Boot 4.2.1 manages `jackson-bom` 3.1.9, so Jackson 3 is the ecosystem direction. The format is JSON, not Jackson-specific. |
| JSON, not chosen | `com.fasterxml.jackson.core:jackson-databind` (Jackson 2) | 2.23.1 | Apache-2.0 | Not chosen | Previous major line. Chosen against for new code. |
| Object storage | `software.amazon.awssdk:s3` (AWS SDK for Java v2) | 2.61.7 | Apache-2.0 | Adopt in Milestone 2, only in `backup-storage-s3` | Upstream pushed 2026-12-24. Must never be a dependency of an engine module. |
| Unit and integration test framework | JUnit Jupiter | 5.14.5 | EPL-2.0 | Adopt now (test scope, root POM) | Required by the specification. Spring Boot 4.2.1 manages JUnit Jupiter 6.1.3. The backend must either override it or accept JUnit 6, a decision for Milestone 4. |
| Mocking | Mockito | 5.25.0 | MIT | Adopt when first needed | Use sparingly, as the specification requires. |
| Container-based integration tests | Testcontainers BOM | 2.0.5 | MIT | Adopt in Milestone 2 | Requires a Docker-compatible runtime, which is not installed on the reference machine yet. |
| Control Plane framework | Spring Boot | 4.2.1 | Apache-2.0 | Adopt in Milestone 4 | Java 25 compatibility to be verified at that milestone. Not used by the engine or the agent. |
| Logging facade | SLF4J API or `System.Logger` | none | MIT or JDK | Open, decide in Milestone 1 | Must not leak secrets. Choice affects how the agent and Control Plane route logs. |
| Null-safety annotations | `org.jspecify:jspecify` (candidate) | 1.0.1 | Apache-2.0 | Open, decide in Milestone 1 | Candidate only. Not added to any POM. |

### Dependency maintenance

- Versions are maintained only in the root POM (`<properties>` and `<dependencyManagement>`).
- The register is reviewed at each milestone boundary. Upstream activity and licences are rechecked before the next
  milestone, because they change.

## Consequences

- Only three runtime dependencies are needed for Milestone 1 (Bouncy Castle, zstd-jni and Jackson 3). Everything else
  uses the JDK.
- `zstd-jni` is a native dependency. It is isolated in `engine-compression`, so it can be replaced by `aircompressor`
  without touching other modules.
- Bouncy Castle is a large dependency (about 7 MB). It is accepted because Argon2id is required and Java has no
  built-in implementation. Only the lightweight API is used.
- Tests of native-platform behaviour need an explicit platform matrix once the NAS architecture is known.
- Open question for the owner: the NAS CPU architecture (amd64 or arm64). The chosen native library supports both, but
  the container image and test matrix depend on it.

## Alternatives considered

- **Implement HKDF and Argon2 in-house.** Rejected: custom cryptography is prohibited by the specification.
- **`argon2-jvm`.** Rejected: LGPL, and native libraries complicate the container image.
- **Apache Commons Compress for Zstandard.** Rejected: it delegates to the same native library and adds a layer.
- **Pure-Java Zstandard only.** Kept as a fallback rather than chosen, because the native binding is the reference
  implementation and performs better on large backups.
- **Jackson 2.** Rejected for new code, as described above.
- **Adding AssertJ and other test utilities now.** Rejected: JUnit assertions are sufficient until there is code that
  needs more.
