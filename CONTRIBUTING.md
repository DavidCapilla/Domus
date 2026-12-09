# Contributing

## Local setup

- JDK 21+ and Maven 3.9+.
- `mvn test` runs the full test suite.
- `mvn ktlint:check` checks Kotlin style (formatting, import order, no
  wildcard/unused imports); `mvn ktlint:format` auto-fixes what it can.
- `mvn spring-boot:run` starts the application at http://localhost:8080.
- Chores persist to `./data/chores.csv` and their history to
  `./data/history.csv`; the shopping list persists as JSON files under
  `./data/shopping/`. All are gitignored. Household members are configured in
  `src/main/resources/application.yml`.

## Pick a task

Work lives in GitHub Issues. Pick an issue and read its acceptance criteria
before writing code. Many issues are enough on their own; add a PRD in
`docs/prds/` when product intent is non-trivial, and an ADR in
[docs/adrs/README.md](docs/adrs/README.md) when a decision is hard to reverse.
Accepted ADRs are binding. A PRD or ADR ships in its own documentation-only pull
request; merge it before the implementation pull requests that depend on it.

Branch from an up-to-date `master` and name the branch
`<issue-number>-<kebab-case-summary>`.

## Checks before pushing

- `mvn test`
- `mvn ktlint:check`
- `python3 scripts/check-md-links.py`
- `git diff --check`

All four must pass. CI runs `mvn test`, `mvn ktlint:check`, and an offline lychee
Markdown link check (`--offline --include-fragments`) on every push and pull
request; keep the local checks above as the pre-push gate. If a change touches an
ADR, state in the pull request whether it conforms, updates, or supersedes it.

## Branch, commit, and pull requests

[AGENTS.md](AGENTS.md) is the source of truth for the workflow. In short:

- Branch per issue: `<issue-number>-<kebab-case-summary>`.
- Commit with the issue prefix: `#<issue-number> <imperative summary>`.
- Open a pull request against `master` with the template, link the issue and any
  spec or ADR, and include evidence that the change works.
- Keep specs and docs in their own pull request, separate from implementation
  code, and merge the spec before the implementation that depends on it.

## Optional AI tooling

External skills and plugins are optional. The repo skills in
[skills/README.md](skills/README.md) are canonical. Install at the user/host
level (global), not in the repository, so no host plugin configuration is
committed and other contributors are not forced onto one agent. The
`docs/agents/` files are project documentation for the engineering skills, not
host configuration. The versions below were verified at the time of writing;
re-check before installing.

- **Ponytail** (5.3.3): `npx skills@1.10.1 add DietrichGebert/ponytail --agent
  <your-agent> --global`, or use your agent's plugin marketplace. See
  https://github.com/DietrichGebert/ponytail.
- **AI Hero** (skills CLI 1.10.1): `npx skills@1.10.1 add mattpocock/skills
  --agent <your-agent> --global`, then run `/setup-matt-pocock-skills` in the
  agent. See https://github.com/mattpocock/skills.
- Other agents: follow the upstream install instructions and use the
  global/host-level option where the tool offers one. Do not commit host plugin
  configuration such as a project plugin file.

## Docs

- [AGENTS.md](AGENTS.md): team rules, workflow, and conventions.
- [GLOSSARY.md](GLOSSARY.md): domain and process language.
- [docs/README.md](docs/README.md): docs map and ownership rules.
- [docs/adrs/README.md](docs/adrs/README.md): architecture decisions.
- [docs/agents/](docs/agents/): agent configuration for the engineering skills.
- [skills/README.md](skills/README.md): portable agent skills.
