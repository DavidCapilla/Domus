See [AGENTS.md](../AGENTS.md) for the workflow and
[docs/README.md](../docs/README.md) for the docs map.

## Linked issue

Closes #<issue>

Part of #<parent> (if any)

## Summary

<what changed and why>

## Spec and ADR

- PRD/spec: <link or "none">
- ADRs: <link or "none">
- ADR conformance: <conforms | updates ADR-XXXX | supersedes ADR-XXXX | not applicable>

## Change type

<feature | bug fix | docs | refactor | chore>

## Evidence

- Before: <screenshot, output, or failing test>
- After: <screenshot, output, or passing test>

## Checklist

- [ ] Issue acceptance criteria met
- [ ] Tests added or updated and `mvn test` passes
- [ ] `python3 scripts/check-md-links.py` exits 0
- [ ] Schema changes follow expand-then-contract (or N/A)
- [ ] No secrets or personal data
- [ ] Docs in English

## Merge danger

- **Door:** <one-way | two-way>
- **Blast radius:** <low | medium | high>

## Skipped or risk

<what was skipped, not checked, or what could go wrong>
