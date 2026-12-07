# AGENTS.md

## Project

Domus is a Spring Boot 3 / Kotlin app with a server-rendered Thymeleaf dashboard,
a JSON API, and CSV persistence. The code is organised in hexagonal layers:
`core` (domain), `application` (use cases), and `adapters` (web and persistence).

## Methodology: Spec-Driven Development

Every change starts from a GitHub Issue that states the problem and acceptance
criteria. Beyond that, the flow adapts to the change:

1. **Specify** — add a PRD in `docs/prds/` when product intent is non-trivial
   or the scope is unclear.
2. **Plan** — add an ADR in `docs/adrs/` when a decision is hard to reverse.
   Many changes need neither a PRD nor an ADR; the issue is enough.
3. **Tasks** — implementation is tracked as GitHub Issues, never as prose task
   lists in docs.

No implementation without a linked issue. When one exists, follow its spec or
ADR. Accepted ADRs are binding: a change that contradicts one must update or
supersede it in the same pull request.

## Team rules

- Delivery goes through pull requests with review; no direct pushes to `master`.
- The backlog and tasks live in GitHub Issues.
- Schema and persistence changes follow **expand-then-contract**: add the new
  form first, migrate, then remove the old form.
- Never commit secrets or real personal data.
- All documentation, code, and comments are in English.
- The agent is a tool and the human is the pilot. Make the smallest complete
  change; skip speculative code.
- Non-trivial logic (a branch, a loop, a parser, money, or security) leaves a
  test. Never trade away validation, error handling, security, or accessibility.

## Workflow

1. Pick an issue; confirm its linked spec or ADR.
2. Branch from an up-to-date `master`.
3. Write or confirm a failing test (red), then the minimal implementation (green).
4. Run the checks below.
5. Commit with the issue prefix and open a pull request for review.

## Build and test

- `mvn test` — run the full test suite.
- `mvn spring-boot:run` — run the application locally.
- `python3 scripts/check-md-links.py` — verify relative Markdown links.

## Docs map

See [docs/README.md](docs/README.md) for the artifact map, ownership rules, and
where work lives. Product requirements live in `docs/prds/`, architecture
decisions in `docs/adrs/`, and the link checker is
[scripts/check-md-links.py](scripts/check-md-links.py). Domain language lives in
[GLOSSARY.md](GLOSSARY.md), and agent configuration in `docs/agents/`.

## Skills

Portable agent skills live in [skills/](skills/README.md). Load
[skills/implement-task/SKILL.md](skills/implement-task/SKILL.md) to implement a
task and [skills/review-pr/SKILL.md](skills/review-pr/SKILL.md) to review a pull
request.

## Agent skills

Configuration for the external engineering skills.

### Issue tracker

Issues and specs live in GitHub. See
[docs/agents/issue-tracker.md](docs/agents/issue-tracker.md).

### Domain docs

Single-context (one glossary and one ADR directory for the whole repo). See
[docs/agents/domain.md](docs/agents/domain.md).

## Branching

- Branch from an up-to-date `master`.
- Name branches `<issue-number>-<kebab-case-summary>`, for example
  `123-order-chores-by-due-date` (mirroring existing branches such as
  `112-assignee-dashboard-filter`).
- Keep one branch per issue.

## Commits

- Prefix every commit with the issue number:
  `#<issue-number> <imperative summary>`, for example
  `#123 Order dashboard and list chores by due date`.
- Keep commits focused; split refactors or documentation from feature work when
  practical.
- Do not amend or force-push shared branches.

## Pull requests

- Title: `#<issue-number> <summary>`.
- Target `master`. Master history is squash-merged, so merged entries appear as
  `#123 Summary (#PR)`.
- Link the issue and any spec or ADR, and include evidence that the change works.
- Reference the relevant ADRs and say whether the change conforms, updates, or
  supersedes them.

## Definition of done

- The issue's acceptance criteria are met.
- Tests are added or updated and `mvn test` passes.
- Docs and ADRs are updated and `python3 scripts/check-md-links.py` is green.
- No secrets or personal data were added.
- Schema changes follow expand-then-contract.
