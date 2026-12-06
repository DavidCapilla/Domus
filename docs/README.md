# Docs

Durable project documentation. All documents are written in English.

## Map

| Path | Purpose |
| --- | --- |
| [AGENTS.md](../AGENTS.md) | Team rules, workflow, and conventions |
| [README.md](README.md) | This docs map and ownership rules |
| [scripts/check-md-links.py](../scripts/check-md-links.py) | Relative Markdown link checker |
| `prds/` | Product requirements (#128) |
| `adrs/` | Architecture decisions (#127) |
| `../.github/ISSUE_TEMPLATE/` | Issue forms (#129) |
| `../.github/pull_request_template.md` | Pull request template (#129) |
| `../skills/` | Portable agent skills (#130) |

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
