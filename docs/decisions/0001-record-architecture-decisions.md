# ADR-0001: Record architecture decisions

- Status: Accepted
- Date: 2026-12-25

## Context

This project makes decisions that are expensive to change after data exists: the repository format, cryptographic
parameters, module boundaries and dependency choices. The project specification (`AGENTS.md`, section 15) requires
significant decisions to be documented with their rationale and alternatives. Decisions made in chat or in code
comments are lost, and reviewers cannot check them.

## Decision

- Record each significant decision as an ADR in `docs/decisions/`, named `NNNN-short-title.md`, with sequential numbers.
- Use the template in [README.md](README.md).
- Significant means it affects architecture, security, data compatibility, dependencies or irreversible operations.
  Small, easily reversed implementation choices do not need an ADR.
- An accepted ADR is not rewritten to change its decision. A new ADR supersedes it, and the old ADR's status is changed
  to `Superseded by ADR-NNNN`.

## Consequences

- Architecture decisions are reviewed in the same way as code.
- Each milestone that changes a format, a boundary or a dependency starts with an ADR, which adds a small amount of
  upfront writing.

## Alternatives considered

- **Project wiki.** Rejected: not versioned with the code and not reviewed with it.
- **One architecture document, updated in place.** Rejected: decisions are overwritten and the reasoning is lost.
