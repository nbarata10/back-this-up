# Architecture Decision Records

Significant architectural, security, data-format and dependency decisions are recorded here as Architecture Decision
Records (ADRs). See [ADR-0001](0001-record-architecture-decisions.md) for the process.

| ADR | Title | Status |
|---|---|---|
| [0001](0001-record-architecture-decisions.md) | Record architecture decisions | Accepted |
| [0002](0002-build-toolchain-java-25-maven.md) | Java 25 and Maven Wrapper build toolchain | Accepted |
| [0003](0003-module-structure-and-dependency-rules.md) | Module structure and dependency rules | Accepted |
| [0004](0004-package-naming-conventions.md) | Package naming conventions | Accepted |
| [0005](0005-third-party-dependency-policy.md) | Third-party dependency policy and register | Accepted |
| [0006](0006-engine-core-contracts-and-domain-model.md) | Engine-core contracts and domain model | Proposed |
| [0007](0007-repository-format-v1-constants-and-associated-data.md) | Repository format v1 constants, key labels and associated data | Proposed |
| [0008](0008-object-storage-port.md) | Object storage port | Proposed |

## Template

```markdown
# ADR-NNNN: Title

- Status: Proposed | Accepted | Superseded by ADR-NNNN
- Date: YYYY-MM-DD

## Context
Forces, constraints and facts that make a decision necessary.

## Decision
What is decided. Be specific enough to be checked in review.

## Consequences
What becomes easier, what becomes harder, and what must be done as a result.

## Alternatives considered
Options that were rejected, and why.
```
