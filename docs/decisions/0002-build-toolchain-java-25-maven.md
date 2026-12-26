# ADR-0002: Java 25 and Maven Wrapper build toolchain

- Status: Accepted
- Date: 2026-12-25

## Context

- The specification requires Java 25 and Maven (`AGENTS.md`, section 3).
- On the reference machine (macOS, arm64) the installed JDKs are Eclipse Temurin 25.0.5.1, Eclipse Temurin 27.0.1.1 and
  Oracle JDK 23.0.1. JDK 27 is the default `java` on the `PATH`. `JAVA_HOME` is not set, and no `mvn` is on the `PATH`.
- A Maven 3.9.16 distribution was already cached by an earlier Maven Wrapper download. Its SHA-512 matches the checksum
  published on Maven Central.
- `.idea/misc.xml` configures the IntelliJ project SDK and language level as JDK 23.
- Maven 4 is still at release-candidate stage (latest `4.0.0-rc-7` on Maven Central when checked).

## Decision

1. **Java 25 (LTS) is the target.** The root POM sets `maven.compiler.release` to 25. The Enforcer baseline requires a
   JDK 25 or newer. CI and release builds use JDK 25 exactly.
2. **Maven 3.9.16 through the Maven Wrapper.** The wrapper is `only-script` type, so no binary jar is committed. The
   `distributionSha512Sum` property pins the distribution to the checksum published on Maven Central.
   Verified: a fresh download with the correct checksum succeeds, and a corrupted checksum aborts the build with
   "Failed to validate Maven distribution SHA-512".
3. **Every plugin version is pinned in the root POM**, including the lifecycle plugins (clean, resources, install,
   deploy), so that Maven does not fall back to its built-in defaults.
4. **Reproducible artifacts.** `project.build.outputTimestamp` is fixed. It is updated at each release.
5. **Compiler warnings are errors.** The compiler runs with `-Xlint:all -Werror`.
6. **Enforcer baseline** in the root POM: JDK 25 or newer, Maven 3.9.16 or newer, and dependency convergence.
7. **Tests.** JUnit Jupiter 5.14.5 is used, as the specification requires. Surefire runs `*Test` classes during `test`.
   Failsafe runs `*IT` classes during `verify`.

## Consequences

- Contributors install JDK 25 or set `JAVA_HOME` to a JDK 25. Instructions are in
  [docs/development/setup.md](../development/setup.md).
- The IntelliJ project SDK and language level must be changed from 23 to 25. This ADR does not change the IDE files.
- The first `./mvnw` run downloads about 9 MB from Maven Central.
- Verified: the full reactor also builds with JDK 27 when it is the default `java`, because bytecode is emitted with
  `--release 25`. JDK 27 is not the target, and results on it are not authoritative.
- Upgrading Maven means changing `required.maven.version` and regenerating the wrapper, and updating the checksum from
  Maven Central.
- Not adopted yet: a code formatter (Spotless), a coverage gate (JaCoCo), and static analysis (SpotBugs, PMD). Each
  will be decided when Milestone 1 code exists, so that tools are not introduced before there is code to check.

## Alternatives considered

- **Gradle.** Rejected: the specification mandates Maven.
- **Maven 4.** Rejected for now: release candidates only. Revisit when it is generally available.
- **Maven 3.10.x.** Not chosen: 3.9.x is the long-used stable line, and 3.10 adds nothing this project needs. Revisit at
  a milestone boundary.
- **A globally installed Maven.** Rejected: versions drift between developers, CI and the NAS.
- **JDK 27 as target.** Rejected: it is not an LTS release and is not what the specification requires.
