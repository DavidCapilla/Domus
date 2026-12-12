---
name: implement-task
description: Implement a linked GitHub Issue through the repo's Spec-Driven Development flow. Use when asked to build or fix a ticketed change.
---

# Implement a task

Follow this order. Stop and ask when a required input is missing.

## 1. Read the issue

- Fetch the issue and state its title and acceptance criteria.
- Follow links to the PRD in `docs/prds/` and the ADRs in
  [docs/adrs/README.md](../../docs/adrs/README.md).
- Decide whether the change needs a PRD or ADR. Many changes need neither; do not
  invent one.
- If a PRD or ADR is needed, it ships in its own documentation-only pull request.
  Stop and deliver that before writing implementation code.
- If a hard-to-reverse decision appears, propose an ADR before coding.
- Done when you can restate the goal, acceptance criteria, and ADR conformance.

## 2. Branch

- Confirm a clean tree and branch from an up-to-date `master`.
- Name the branch `<issue-number>-<kebab-case-summary>`; keep one branch per
  issue. A spec branch is separate from every implementation branch.
- Done when the branch exists and tracks the issue.

## 3. Read the code and tests

- Read the touched layers: `core` (domain), `application` (use cases), and
  `adapters` (web and persistence).
- Identify the aggregate boundaries and the invariants they own, and confirm the
  persistence representation and API shape.
- Read the existing tests and fixtures and follow their patterns.
- Identify the public seams to test: use case, controller, repository contract,
  or integration. Confirm the seams with the human when the interface is
  unclear.
- Done when each seam has a one-line note on what it catches and what it misses.

## 4. Red, then green, one slice at a time

- Write a failing test at a confirmed seam and watch it fail.
- Implement the minimal change that passes it.
- Implement backend first: domain, then use cases, then the JSON API. Build the
  UI on the same use cases; it does not drive the backend contract.
- Keep infrastructure local to its context; do not extract a shared helper for
  two call sites.
- Test behavior through public interfaces; avoid implementation-coupled and
  tautological tests.
- Leave a test for non-trivial logic: a branch, a loop, a parser, money, or
  security.
- Done when every acceptance criterion has a passing test or evidence.

## 5. Update docs and decisions

- Update PRDs or ADRs when behavior or a decision changed.
- A spec or docs change that is not part of this implementation ships in its own
  documentation-only pull request; do not bundle it here.
- If the change contradicts an accepted ADR, update or supersede it in this pull
  request.
- Done when the docs match the change and ADR conformance is stated.

## 6. Run the checks

- `mvn test`
- `python3 scripts/check-md-links.py`
- `git diff --check`

Run targeted tests during the loop and the full suite before committing. Done
when all checks exit 0.

## 7. Commit and open the pull request

- Commit `#<issue-number> <imperative summary>`; keep commits focused.
- Push the branch and open a pull request against `master` using
  [.github/pull_request_template.md](../../.github/pull_request_template.md).
- Fill the linked issue, spec/ADR and conformance, change type, evidence
  (before/after), checklist, merge danger, and skipped/risk.
- Request review. Done when the pull request is open and links the issue.

## Guardrails

- Make the smallest complete change; skip speculative code.
- For a small follow-up, reuse the issue that introduced the area instead of
  opening a new one.
- Do not hardcode entity ids; resolve or generate them.
- Evolve state in place; move or re-add only when ordering matters, and keep
  identity.
- Merge code that must change together; keep duplicates only when the copies
  evolve separately.
- Skip cleanups that add complexity for a theoretical gain.
- Keep fakes and fixtures in a neutral test package.
- Delete unused parameters, options, and config.
- Never trade away validation, error handling, security, or accessibility.
- No secrets or real personal data; all docs, code, and comments in English.
- Schema changes follow expand-then-contract.
- Do not amend or force-push shared branches.
- End your reply with one or two lines: what you skipped or did not check, and
  any risk the human should know.
