# Architecture Decision Records

One file per decision. New decisions copy [template.md](template.md) and use the
next number. Superseded decisions stay in place and point to their replacement.

| ID | Title | Status | Date |
| --- | --- | --- | --- |
| [ADR-0001](0001-adopt-spec-driven-development.md) | Adopt Spec-Driven Development | Accepted | 2026-12-06 |
| [ADR-0002](0002-csv-persistence-and-expand-then-contract.md) | Use CSV persistence and expand-then-contract schema changes | Accepted | 2026-12-06 |
| [ADR-0003](0003-chore-history-persistence.md) | Persist chore history in an append-only CSV with compensating writes | Accepted | 2026-12-08 |
| [ADR-0004](0004-shopping-list-aggregate-and-json-persistence.md) | Model the shopping list as an aggregate and persist one JSON document per list | Accepted | 2026-12-09 |
| [ADR-0005](0005-multiple-shopping-lists.md) | Multiple named shopping lists with list-scoped routes and cascade delete | Accepted | 2026-12-13 |
| [ADR-0006](0006-cookie-selected-member.md) | Selected household member in a dedicated persistent cookie behind a shared resolver | Accepted | 2027-01-01 |
