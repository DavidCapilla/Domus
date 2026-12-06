# Docs

Durable project documentation. All documents are written in English.

## Map

| Path | Purpose | Language | Owner |
| --- | --- | --- | --- |
| [AGENTS.md](../AGENTS.md) | Team rules, workflow, and conventions | English | Maintainers |
| [README.md](README.md) | This docs map and ownership rules | English | Maintainers |
| [scripts/check-md-links.py](../scripts/check-md-links.py) | Relative Markdown link checker | English | Maintainers |
| `prds/` | Product requirements (#128) | English | Product |
| `adrs/` | Architecture decisions (#127) | English | Engineering |
| `../.github/ISSUE_TEMPLATE/` | Issue forms (#129) | English | Maintainers |
| `../.github/pull_request_template.md` | Pull request template (#129) | English | Maintainers |
| `../skills/` | Portable agent skills (#130) | English | Maintainers |

Planned paths are listed as code until they land; convert them to links in the
same pull request that adds the artifact so the link check stays green.

## Ownership

Ownership is role-based:

- **Product** owns the PRDs in `prds/`.
- **Engineering** owns the ADRs in `adrs/`.
- **Maintainers** own `AGENTS.md`, `CONTRIBUTING.md`, the GitHub templates, the
  skills, and the scripts.

Each artifact has one owner. Changes to an owned artifact need that owner's
review.

## Where work lives

Pending work lives in GitHub Issues, not in these documents. Docs describe
intent and decisions; issues track tasks. Link to issues instead of listing
tasks here.
