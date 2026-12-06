# ADR-0001: Adopt Spec-Driven Development

## Status

Accepted

## Date

2026-12-06

## Context

Domus has grown with ad-hoc conventions scattered across commits and issues.
Humans and AI agents need a shared, provider-agnostic way to agree on what to
build, record hard-to-reverse decisions, and deliver changes. Issue #125 tracks
the framework itself.

## Decision

We adopt a lightweight Spec-Driven Development workflow, documented in
[AGENTS.md](../../AGENTS.md):

- Every change starts from a GitHub Issue that states the problem and acceptance
  criteria.
- The order is specify → plan (ADR) → tasks. Product behaviour gets a PRD in
  `docs/prds/`; hard-to-reverse technical decisions get an ADR in `docs/adrs/`.
- Implementation tasks live in GitHub Issues, not as prose task lists in docs.
- Delivery goes through pull requests with review; nobody pushes directly to
  `master`.
- Documentation, code, and comments are in English.
- External agent skills and plugins are optional references, not dependencies.

## Consequences

- More work before code: issues, and where needed a PRD or ADR, come first.
- Decisions and intent stay traceable next to the code.
- Docs and ADRs need maintenance, and the Markdown link check keeps them
  reachable.
- The workflow stays model- and tool-agnostic; no vendor is required to
  contribute.

## Alternatives considered

- **Ad-hoc conventions.** Lowest upfront cost, but no shared context for humans
  or agents and no record of hard-to-reverse decisions.
- **Heavyweight process frameworks (GSD, BMAD, Spec-Kit).** They own the
  process, which makes process bugs hard to fix and reduces control.
- **Tool-specific plugins as the workflow.** Fast for one agent, but locks the
  team into a vendor and breaks for contributors using other tools.

## References

- Issue #125: establish the SDD framework.
- [AGENTS.md](../../AGENTS.md): the team rules and workflow.
- [docs/README.md](../README.md): docs map and ownership rules.
- AI Hero skills and Ponytail: conceptual references only, not dependencies.
