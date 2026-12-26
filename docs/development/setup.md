# Development Setup

## 1. Prerequisites

| Tool | Required version | Status on the reference machine (macOS, arm64) | Notes |
|---|---|---|---|
| JDK | 25 (LTS) | Installed: Eclipse Temurin 25.0.5.1 | `java -version` must report 25 for the build to be authoritative. |
| Maven | not required | Maven 3.9.16 is in the Maven Wrapper cache | Always use `./mvnw`. Do not install Maven globally. |
| Git | any recent version | Installed | The repository is not yet a Git repository. See section 6. |
| Docker or a compatible runtime | not required yet | Not installed | Needed from Milestone 2 for Testcontainers and a local S3-compatible test service. |
| Node.js | not required yet | Installed | Needed from Milestone 5 for the frontend. |

Other JDKs installed on the reference machine (Temurin 27.0.1.1 and Oracle 23.0.1) are not used by the build. JDK 27 is
the default `java` on the `PATH`. It can build the reactor, but it is not the verified target. See
[ADR-0002](../decisions/0002-build-toolchain-java-25-maven.md).

## 2. Select JDK 25

macOS:

```sh
export JAVA_HOME="$(/usr/libexec/java_home -v 25)"
java -version     # must print 25.x
```

Linux, or any system without `java_home`:

```sh
export JAVA_HOME=/path/to/jdk-25
export PATH="$JAVA_HOME/bin:$PATH"
```

## 3. Build and test

Run from the repository root.

```sh
./mvnw -B verify                                    # full reactor: compile, unit tests, integration tests, packaging
./mvnw -B -pl backup-engine/engine-core -am verify  # one module and the modules it depends on
./mvnw -B clean verify                              # from scratch
```

- `-B` runs Maven in batch mode, which is suitable for logs and CI.
- Unit tests are classes named `*Test` (Surefire, `test` phase).
- Integration tests are classes named `*IT` (Failsafe, `verify` phase).
- There are no tests yet. The foundation build verifies the structure, the Enforcer rules and the compilation.

The first run downloads Maven 3.9.16 into `~/.m2/wrapper` after checking its SHA-512 checksum. The checksum is pinned in
`.mvn/wrapper/maven-wrapper.properties`. Do not bypass the check if it fails. Find out why first.

## 4. Guardrails that fail the build

| Guardrail | Where | Fails when |
|---|---|---|
| JDK 25 or newer | Root POM, Enforcer | The build runs on an older JDK |
| Maven 3.9.16 or newer | Root POM, Enforcer | The build runs on an older Maven |
| Dependency convergence | Root POM, Enforcer | Two versions of one library are resolved for the same module |
| Warnings are errors | Root POM, compiler | Any `javac -Xlint:all` warning is produced |
| Engine isolation | `backup-engine/pom.xml`, Enforcer | An engine module depends on Spring, JPA, PostgreSQL, the AWS SDK, the agent or the Control Plane |
| Storage port isolation | `backup-storage-api/pom.xml`, Enforcer | The port depends on any project module, framework or cloud SDK |
| Local storage isolation | `backup-storage-local/pom.xml`, Enforcer | The local adapter depends on the engine, a framework or a cloud SDK |

The rules and their verification are in [modules.md](../architecture/modules.md#4-dependency-rules).

## 5. IntelliJ IDEA

1. **Set the project SDK to 25.** The committed `.idea/misc.xml` currently specifies JDK 23 for both the project SDK and
   the language level. Change it to 25 in File → Project Structure → Project. Set the language level to 25 as well.
   This foundation step did not change the IDE files.
2. Import the project as a Maven project from the root `pom.xml`. Use the bundled Maven wrapper, or let IntelliJ read
   `.mvn/wrapper/maven-wrapper.properties`. Do not configure a different Maven installation.
3. Run `./mvnw -B verify` once from a terminal after the import, to confirm that the IDE and the command line agree.

## 6. Repository and Git

- The directory is not yet a Git repository. Initializing it is a decision for the owner, because it determines the first
  commit, the remote and the line-ending rules. The `.gitignore` excludes build output, IDE workspace files, OS files,
  and secret and key material.
- `mvnw` uses LF line endings. `mvnw.cmd` uses CRLF line endings. `.editorconfig` records both. A `.gitattributes` file
  should be added together with `git init`, so that the line endings are preserved on every platform.
- Before the first commit, confirm the base package name. See [ADR-0004](../decisions/0004-package-naming-conventions.md).

## 7. Troubleshooting

| Symptom | Cause | Fix |
|---|---|---|
| Enforcer reports that the `requireJavaVersion` rule failed | `JAVA_HOME` points to a JDK older than 25, or to no JDK at all | Set `JAVA_HOME` as in section 2 |
| `Failed to validate Maven distribution SHA-512` | The downloaded distribution does not match the pinned checksum | Do not bypass it. Check the network path and the pinned value. |
| `Non-parseable POM` | A POM was edited incorrectly. A common cause is a duplicated `<dependencies>` element. | Fix the XML. Maven reports the file and the line. |
| A `BannedDependencies` failure | An engine or storage module gained a forbidden dependency | Remove the dependency. Changing the rule requires an ADR. |
| `-Werror` compile failure | A compiler warning was introduced | Fix the warning. Do not remove `-Werror`. |
