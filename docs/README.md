# Docs

Durable project documentation. All documents are written in English.

## Map

| Path | Purpose |
| --- | --- |
| [AGENTS.md](../AGENTS.md) | Team rules, workflow, and conventions |
| [CONTRIBUTING.md](../CONTRIBUTING.md) | Local setup and contribution workflow |
| [GLOSSARY.md](../GLOSSARY.md) | Domain and process language |
| [README.md](README.md) | This docs map and ownership rules |
| [scripts/check-md-links.py](../scripts/check-md-links.py) | Relative Markdown link checker |
| [prds/](prds/README.md) | Product requirements |
| [adrs/](adrs/README.md) | Architecture decisions |
| [agents/](agents/) | Agent configuration for the engineering skills |
| [agents/ui.md](agents/ui.md) | UI conventions |
| [.github/ISSUE_TEMPLATE/](../.github/ISSUE_TEMPLATE/) | Issue forms |
| [.github/pull_request_template.md](../.github/pull_request_template.md) | Pull request template |
| [skills/](../skills/README.md) | Portable agent skills |

Current product requirements:
[PRD-0001](prds/0001-chore-history.md),
[PRD-0002](prds/0002-shopping-list.md), and
[PRD-0003](prds/0003-standardized-item-catalogue.md).

Current architecture decisions:
[ADR-0001](adrs/0001-adopt-spec-driven-development.md),
[ADR-0002](adrs/0002-csv-persistence-and-expand-then-contract.md),
[ADR-0003](adrs/0003-chore-history-persistence.md),
[ADR-0004](adrs/0004-shopping-list-aggregate-and-json-persistence.md),
[ADR-0005](adrs/0005-multiple-shopping-lists.md), and
[ADR-0006](adrs/0006-standardized-item-catalogue.md).

## Ownership

Ownership is role-based:

- **Product** owns the PRDs in `prds/`.
- **Engineering** owns the ADRs in `adrs/` and `GLOSSARY.md`.
- **Maintainers** own `AGENTS.md`, `CONTRIBUTING.md`, the GitHub templates, the
  skills, the scripts, and `docs/agents/`.

Each artifact has one owner. Changes to an owned artifact need that owner's
review.

## Where work lives

Pending work lives in GitHub Issues, not in these documents. Docs describe
intent and decisions; issues track tasks. Link to issues instead of listing
tasks here.
