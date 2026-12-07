---
name: review-pr
description: Review a pull request against the repo's standards and the originating spec, then apply the Ponytail review. Use when asked to review a PR or a branch diff.
---

# Review a pull request

## 1. Pin the diff

- Use the pull request base branch, or the fixed point the human names. This works
  for stacked pull requests: use the base of the stack.
- Run `git diff --merge-base <base>` plus untracked files, and list the commits
  (`git log <base>..HEAD --oneline`).
- Stop if the ref is invalid or the diff is empty.
- Done when you have the exact changed files and commit list.

## 2. Find the spec

- Read the pull request body: linked issue, PRD/spec, ADRs, and the conformance
  statement.
- Fetch the issue and spec. If none exists, the Spec pass reports "no spec
  available" instead of inventing one.
- Done when the spec source is identified or explicitly absent.

## 3. Standards and Spec, separately

Run the two axes as separate passes so one does not mask the other.

- **Standards:** [AGENTS.md](../../AGENTS.md), the
  [ADRs](../../docs/adrs/README.md), the code conventions around the change, and
  the smell baseline below. Report documented violations and judgement-call
  smells separately. A documented repo standard overrides the baseline. Skip
  anything tooling already enforces.
- **Spec:** missing or partial requirements, behavior that was not asked for, and
  requirements that look implemented but wrong. Quote the spec line for each.
- **ADR conformance:** if the change contradicts an accepted ADR, flag it unless
  the pull request updates or supersedes it.
- Done when each axis has findings with file, hunk, and quoted standard or spec.

## 4. Ponytail review

Review the code the change touches, not just the diff:

- bugs and unhandled edge cases
- security and trust boundaries
- real load and performance
- risky logic without a test
- slow paths
- what can be cut

For each finding, state what the code does, what goes wrong, the fix, and the
consequence of skipping it.

## 5. Report

- Use separate `## Standards`, `## Spec`, and `## Ponytail` sections.
- Give each finding a severity: must fix, should fix, or nice to have.
- Do not rerank across axes.
- End with totals and the worst issue per axis.
- Approve only when no must-fix remains; otherwise request changes.
- End with one or two lines: what you did not check, and any risk.

## Smell baseline

Judgement calls, not hard violations:

- **Mysterious Name:** a name that does not reveal what it does or holds.
- **Duplicated Code:** the same shape in more than one hunk or file.
- **Feature Envy:** a method that reaches into another object's data.
- **Data Clumps:** the same fields or parameters always travelling together.
- **Primitive Obsession:** a primitive standing in for a domain concept.
- **Repeated Switches:** the same switch or if-cascade on the same type.
- **Shotgun Surgery / Divergent Change:** one change scatters edits, or one module
  changes for unrelated reasons.
- **Speculative Generality:** abstraction for needs the spec does not have.
- **Message Chains:** long navigation the caller should not depend on.
- **Middle Man / Refused Bequest:** a type that mostly delegates or ignores what
  it inherits.
