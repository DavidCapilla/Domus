# ADR-0001: Adopt Spec-Driven Development

## Status

Accepted

## Date

2026-12-06

Updated: 2026-12-07 (framework evaluation in #137).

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
- The flow adapts to the change. Add a PRD in `docs/prds/` when product intent
  is non-trivial or the scope is unclear. Add an ADR in `docs/adrs/` when a
  decision is hard to reverse. Many changes need neither; the issue is enough.
- Implementation tasks live in GitHub Issues, not as prose task lists in docs.
- Delivery goes through pull requests with review; nobody pushes directly to
  `master`.
- External agent skills and plugins are optional references, not dependencies.
- Accepted ADRs are binding. A change that contradicts one must update or
  supersede it in the same pull request.

## Consequences

- More work before code when the change needs it: a PRD or ADR comes first.
- The process stays proportional: small changes remain light, while PRDs and
  ADRs are reserved for the cases that need them.
- Decisions and intent stay traceable next to the code, and accepted ADRs
  constrain later changes; review checks conformance.
- Docs and ADRs need maintenance, and the Markdown link check keeps them
  reachable.
- The workflow stays model- and tool-agnostic; no vendor is required to
  contribute.

## Alternatives considered

- **Ad-hoc conventions.** Lowest upfront cost, but no shared context for humans
  or agents and no record of hard-to-reverse decisions.
- **Heavyweight process frameworks (GSD, BMAD, Spec-Kit).** They own the
  process, which makes process bugs hard to fix and reduces control. See the
  evaluation below.
- **Tool-specific plugins as the workflow.** Fast for one agent, but locks the
  team into a vendor and breaks for contributors using other tools.

## Evaluation of heavyweight frameworks

Issue #137 (2026-12-07) re-checked this decision against primary sources:

| Framework | What it adds | Why we do not adopt it |
| --- | --- | --- |
| GSD | Phase loop, fresh-context subagents, durable `.planning/` state, verification gates | Mandatory ceremony and state files; Claude-centric with ports; the original project was archived and moved |
| BMAD | Explicit roles, a ticket tree, right-sized routes | Persona and nested-artifact overhead for small changes; installer and migration churn |
| Spec Kit | Spec as the source of truth, clarification markers, consistency gates | Five to nine commands per feature, constitution gates, generated agent skills |

The decision stands: keep the lightweight SDD. Borrow only two low-cost ideas
that already fit it: explicit clarification or open-question markers in specs,
and the requirement and consistency check the review skill already performs. No
framework dependency is added.

## References

- Issue #125: establish the SDD framework.
- Issue #137: evaluate heavyweight process frameworks (primary sources linked
  there).
- [AGENTS.md](../../AGENTS.md): the team rules and workflow.
- [docs/README.md](../README.md): docs map and ownership rules.
- AI Hero skills and Ponytail: conceptual references only, not dependencies.
