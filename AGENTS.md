# AGENTS.md

## Project

Domus is a Spring Boot 3 / Kotlin app with a server-rendered Thymeleaf dashboard,
a JSON API, and CSV persistence. The code is organised in hexagonal layers:
`core` (domain), `application` (use cases), and `adapters` (web and persistence).

## Methodology: Spec-Driven Development

Every change starts from a GitHub Issue that states the problem and acceptance
criteria. Beyond that, the flow adapts to the change:

1. **Specify** — add a PRD in `docs/prds/` when product intent is non-trivial
   or the scope is unclear. Deliver it in its own documentation pull request.
2. **Plan** — add an ADR in `docs/adrs/` when a decision is hard to reverse.
   Deliver it in its own documentation pull request. Many changes need neither a
   PRD nor an ADR; the issue is enough.
3. **Tasks** — implementation is tracked as GitHub Issues, never as prose task
   lists in docs. Break an epic into tracer-bullet tickets and record the
   blocking edges between them.

No implementation without a linked issue. When one exists, follow its spec or
ADR. Accepted ADRs are binding: a change that contradicts one must update or
supersede it in the same pull request.

**Specs and docs ship separately from code.** A PRD, ADR, glossary change, or
process change gets its own documentation-only pull request; implementation code
goes in separate pull requests. A spec pull request merges before the
implementation pull requests that depend on it. Never bundle a spec or docs
change with feature code, even when they were written in the same session.

## Team rules

- Delivery goes through pull requests with review; no direct pushes to `master`.
- The backlog and tasks live in GitHub Issues.
- Small follow-ups reuse an existing issue — the epic or the issue that
  introduced the area — instead of opening a new one. Do not file an issue per
  trivial documentation tweak.
- Schema and persistence changes follow **expand-then-contract**: add the new
  form first, migrate, then remove the old form.
- Never commit secrets or real personal data.
- All documentation, code, and comments are in English.
- The agent is a tool and the human is the pilot. Make the smallest complete
  change; skip speculative code.
- Non-trivial logic (a branch, a loop, a parser, money, or security) leaves a
  test. Never trade away validation, error handling, security, or accessibility.

## Design and delivery guidelines

- **Backend first.** Define the domain, the application use cases, and the JSON
  API before building the UI. The UI calls the same application use cases; it
  does not drive the backend contract.
- **Model bounded contexts around aggregates.** Choose aggregate roots by the
  invariants that must hold in one transaction. Keep child entities inside their
  root's aggregate, reference other aggregates by id only, and enforce
  aggregate-wide rules (uniqueness, bulk transitions, ordering) inside the
  aggregate.
- **Persist an aggregate as one atomic unit.** When a concept has metadata plus
  child records, prefer one document per aggregate (for example, one JSON file
  per list) over flat rows or type-discriminated CSV. Decide the representation
  during planning and record a hard-to-reverse choice in an ADR.
- **No magic ids or constants.** Do not hardcode entity ids or
  environment-specific values. Resolve them through repositories or application
  services, or generate them; make configurable anything that may vary.
- **Evolve state in place.** Prefer updating a value over remove-and-re-add.
  Move or re-add only when ordering is the actual requirement, and keep the
  item's identity.
- **Duplicate only when the copies evolve separately.** Keep duplicated code
  when the copies genuinely change independently; if two pieces must change
  together, merge them. Keep any copies you do keep equivalent and tested.
- **Clean up for real duplication or future bugs, not for purity.** Skip a fix
  when it adds complexity for a theoretical gain, such as avoiding a harmless
  no-op write.
- **Keep test doubles neutral.** Put fakes and fixtures in the test root or the
  layer under test, not inside another layer's package.
- **Delete unused options.** No speculative parameters, options, or config.
- **Settle design before code.** During grilling and planning, confirm the
  aggregate boundary, persistence representation, and API shape. Stop and ask
  when a required input is missing.

## Workflow

1. Pick an issue; confirm its linked spec or ADR.
2. If the change needs a PRD or ADR, write it on its own branch and open a
   documentation-only pull request. Merge it before starting implementation.
3. For each implementation issue, branch from an up-to-date `master`, write or
   confirm a failing test (red), then the minimal implementation (green).
   Implement backend first (domain, then use cases, then the JSON API); build the
   UI on the same use cases.
4. Run the checks below.
5. Commit with the issue prefix and open a pull request that links the issue,
   its spec, and any ADRs.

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
- Keep one branch per issue. A spec branch and each implementation branch are
  separate branches.

## Commits

- Prefix every commit with the issue number:
  `#<issue-number> <imperative summary>`, for example
  `#123 Order dashboard and list chores by due date`.
- Keep commits focused. Documentation and specification commits never share a
  branch or pull request with feature work.
- Do not amend or force-push shared branches.

## Pull requests

- Title: `#<issue-number> <summary>`.
- Target `master`. Master history is squash-merged, so merged entries appear as
  `#123 Summary (#PR)`.
- Link the issue and any spec or ADR, and include evidence that the change works.
- Reference the relevant ADRs and say whether the change conforms, updates, or
  supersedes them.
- One concern per pull request: documentation and specification pull requests
  stay separate from implementation pull requests.

## Definition of done

- The issue's acceptance criteria are met.
- Tests are added or updated and `mvn test` passes.
- Docs and ADRs are updated and `python3 scripts/check-md-links.py` is green.
- Spec and documentation changes are in their own pull request, not mixed with
  implementation code.
- No secrets or personal data were added.
- Schema changes follow expand-then-contract.
