# ADR-0004: Model the shopping list as an aggregate and persist one JSON document per list

## Status

Accepted

## Date

2026-12-09

## Context

[PRD-0002](../prds/0002-shopping-list.md) introduces a shared shopping list. Its
operations are list-wide: duplicate-name prevention, purchase and clear-purchased
transitions, and manual ordering all span a whole list. Several named lists for the
same household are a stated future extension. A shopping list also has metadata
(an id and a name) plus child items, which a flat CSV row does not represent
cleanly. [ADR-0002](0002-csv-persistence-and-expand-then-contract.md) chose CSV for
chores and history.

## Decision

- The shopping context models `ShoppingList` as the aggregate root, holding
  `ShoppingItem` entities. An item has its own `UUID` but is only addressed through
  its list; there is no item-level repository.
- The application resolves the current list. In v1 it auto-creates a single
  default list named `Shopping` with a generated `UUID`; there is no hardcoded id.
- Each aggregate is persisted as **one JSON document per list** at
  `domus.persistence.shopping.dir` (default `./data/shopping`), file
  `<listId>.json`, written atomically (temporary file renamed over the target).
  The document shape is `{ "id", "name", "items": [{ "id", "name" }] }`.
  Optional fields added later are read with defaults, following
  expand-then-contract.
- Chores and history keep CSV under
  [ADR-0002](0002-csv-persistence-and-expand-then-contract.md); this decision
  applies to the shopping context only.

## Consequences

- The aggregate is the atomic write unit, so a list save is a single file write.
- Multiple lists become more files; discovery is a directory scan.
- The shopping context no longer uses CSV. It relies on Jackson, already a
  dependency, and is less spreadsheet-friendly though still easy to read and back
  up.
- Loading and saving are whole-list operations. That is fine for a household list;
  multi-device synchronization later needs a version and merge strategy.
- Cross-list operations (move, copy, delete-with-items) span aggregates and need
  coordination later.
- Names are no longer constrained by CSV quoting, though they are still validated
  for display.

## Alternatives considered

- **Flat CSV with a `listId` column, or separate `lists.csv` and `items.csv`.**
  Keeps CSV, but splits one aggregate across files (cross-file atomicity) or needs
  awkward metadata rows.
- **A type-discriminated single CSV table (metadata row plus item rows).** Atomic,
  but an unusual hybrid shape that is harder to read.
- **Item-per-aggregate.** Simpler per-item writes, but duplicate prevention, clear
  purchased, and ordering become multi-aggregate operations.
- **Move the whole app to JSON or an embedded database.** Larger migration and out
  of scope; chores and history fit CSV.

## References

- [PRD-0002: Shopping list](../prds/0002-shopping-list.md)
- [ADR-0002: CSV persistence and expand-then-contract](0002-csv-persistence-and-expand-then-contract.md)
- Issue #31, #156, and the multi-list follow-up #165.
