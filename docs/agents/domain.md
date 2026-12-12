# Domain Docs

How the engineering skills should consume this repo's domain documentation when exploring the codebase.

## Before exploring, read these

- **`GLOSSARY.md`** at the repo root.
- **`docs/adrs/`**: read ADRs that touch the area you're about to work in.

If any of these files don't exist, **proceed silently**. Don't flag their absence; don't suggest creating them upfront. Domain modeling creates them lazily when terms or decisions actually get resolved.

## File structure

Single-context repo:

```
/
├── GLOSSARY.md
├── docs/adrs/
│   ├── 0001-adopt-spec-driven-development.md
│   └── 0002-csv-persistence-and-expand-then-contract.md
└── src/
```

## Use the glossary's vocabulary

When your output names a domain concept (in an issue title, a refactor proposal, a hypothesis, a test name), use the term as defined in `GLOSSARY.md`. Don't drift to synonyms the glossary explicitly avoids.

If the concept you need isn't in the glossary yet, that's a signal: either you're inventing language the project doesn't use (reconsider) or there's a real gap (note it for domain modeling).

## Model around aggregates

When shaping a change, choose aggregate roots by the invariants that must hold in
one transaction, keep child entities inside their root, and reference other
aggregates by id. See the design and delivery guidelines in
[AGENTS.md](../../AGENTS.md) and record hard-to-reverse choices in an ADR.

## Flag ADR conflicts

If your output contradicts an existing ADR, surface it explicitly rather than silently overriding:

> _Contradicts an existing ADR, but worth reopening because…_
