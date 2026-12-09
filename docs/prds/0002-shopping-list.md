# PRD-0002: Shopping list

## Status

Accepted

## Date

2026-12-09

## Related issue

[#31 Shopping List Management](https://github.com/DavidCapilla/Domus/issues/31)

## Context

Domus manages household **chores** with a name, due date, schedule, area, and
assignee, and persists them to CSV. There is no place to record goods the
household needs to buy. Shopping is a different kind of work from chores: items
are captured quickly, bought and cleared within days, and carry no schedule or
long-term state.

## Problem

Household members have nowhere to capture "we need milk" or "we ran out of
dish soap" as it comes up, and no shared list to carry during a shopping trip.
Ad-hoc notes and memory do not survive between people or devices.

## Goals

- Capture a **Shopping item** quickly by name.
- Show a single shared **Shopping list** to every household member.
- Mark items bought during a trip, and clear them in one sweep afterwards.
- Remove items that are no longer needed.
- Optional grouping by **Shopping category**, and a simple manual order.
- A fast, mobile-first UI, backed by a JSON API defined before the UI.

## Non-goals

- Quantity, units, prices, or budgets.
- Store-based grouping or store selection.
- Multi-user accounts, authentication, or attribution of who added or bought an
  item. The list is shared and unauthenticated.
- Multi-device or real-time synchronization.
- Smart suggestions, inventory depletion, or integration with the future
  inventory system ([#32](https://github.com/DavidCapilla/Domus/issues/32)).
- Scheduling, recurrence, or reminders.
- Cross-household or multi-tenant lists.
- Config-driven categories in the first version; the category set starts as a
  fixed enum and may become configurable later.

## Users

- Household members capturing items and shopping from a phone.
- API consumers reading or mutating the list.

## Functional requirements

- **FR-1 Add.** Add an item by name. The name is trimmed and must be non-blank,
  at most 100 characters, and free of commas and line breaks (the CSV format
  splits on commas and has no quoting, see
  [ADR-0002](../adrs/0002-csv-persistence-and-expand-then-contract.md)). A name
  that matches a pending item case-insensitively is rejected as a duplicate.
- **FR-2 List.** List items with their state. Pending items and purchased items
  are shown in separate sections; pending items come first.
- **FR-3 Sorting.** Pending items sort by **Recent** (newest-added first,
  default) or by **Name** (A–Z, case-insensitive). The chosen sort is a
  presentation preference kept in the browser, not persisted server-side.
- **FR-4 Mark purchased.** Mark a pending item as purchased; it moves to the
  purchased section. Un-purchase it to move it back to pending, undoing a
  mistap.
- **FR-5 Clear purchased.** Remove all purchased items at once, behind a
  confirmation. Individual purchased items can also be deleted.
- **FR-6 Delete.** Delete an item permanently. Deleting is distinct from the
  purchased state; only purchased items are soft, and clearing is what removes
  them in bulk.
- **FR-7 Rename.** Rename an item, applying the same name rules as FR-1.
  Re-adding a name that belongs to a purchased item reactivates that row instead
  of creating a duplicate.
- **FR-8 Category.** An item may carry one **Shopping category** from a fixed
  set, or none. Items can be shown grouped by category and sorted by category.
- **FR-9 Manual order.** Members can reorder pending items by hand; the order is
  persisted and used when sorting by manual order.
- **FR-10 Single shared list.** There is exactly one shopping list per
  deployment. There is no per-user or per-household separation.
- **FR-11 JSON API.** The list is available at `/api/shopping`: list, add,
  delete, and later mark purchased, un-purchase, clear purchased, rename, and set
  category. The UI consumes the same application use cases; the API contract is
  defined first.
- **FR-12 Web UI.** A `/shopping` page provides quick add, list, buy, and clear,
  optimized for a phone. The chores dashboard stays at `/`. A shared top
  navigation links Chores and Shopping on both pages.
- **FR-13 Persistence.** Items persist to CSV at a configurable path, defaulting
  to `./data/shopping.csv`, following
  [ADR-0002](../adrs/0002-csv-persistence-and-expand-then-contract.md). Schema
  additions (purchased, category, manual position) follow expand-then-contract.

## Non-functional requirements

- **Validation and errors.** Invalid input and duplicate or missing items return
  clear outcomes: `400` for bad input, `409` for duplicates, `404` for missing
  items, and toast feedback in the UI.
- **Accessibility.** Forms have labels, controls are keyboard-operable, and
  status changes are conveyed in text, not colour alone.
- **Mobile-first.** Primary actions are reachable one-handed; no hover-only
  interactions.
- **Atomic writes.** CSV writes reuse the atomic-write approach from
  [ADR-0002](../adrs/0002-csv-persistence-and-expand-then-contract.md);
  repository access is serialized within the JVM.
- **Privacy.** No secrets or personal data beyond item names and the existing
  household configuration.
- **Language.** All content is in English.
- **Tests.** Non-trivial logic (name validation, duplicate handling, sorting,
  purchase transitions, parsing) leaves a test.

## Conceptual data model

A **Shopping item** records:

- `id`: a unique identifier.
- `name`: the item's identifier, following FR-1.
- `purchased`: whether it has been bought. Added in the purchased-lifecycle
  slice via expand-then-contract.
- `category`: an optional **Shopping category**. Added in the category slice via
  expand-then-contract.
- `position`: optional manual order. Added in the manual-order slice via
  expand-then-contract.

The first slice persists only `id` and `name`; later slices expand the row and
the reader tolerates missing trailing columns.

## Acceptance criteria

- [ ] An item can be added, listed, and deleted through the JSON API.
- [ ] Names are trimmed, non-blank, at most 100 characters, and reject commas and
      line breaks; duplicates of pending items are rejected case-insensitively.
- [ ] Pending items sort by Recent (default) and Name; the choice is a browser
      preference.
- [ ] An item can be marked purchased and un-purchased; purchased items stay
      visible until cleared.
- [ ] All purchased items can be cleared at once behind a confirmation.
- [ ] An item can be renamed under the same name rules.
- [ ] An optional fixed-set category can be set; items can be grouped and sorted
      by category.
- [ ] Pending items can be manually reordered and the order persists.
- [ ] `/shopping` is a mobile-first page reachable from a shared top navigation;
      the chores dashboard remains at `/`.
- [ ] Items persist to CSV and survive a restart.
- [ ] `mvn test`, `mvn ktlint:check`,
      `python3 scripts/check-md-links.py`, and `git diff --check` pass.

## Open questions

- The delivered form of the **Shopping category** set (exact labels, emoji, and
  whether it becomes config-driven) is decided in the category slice.
- Whether manual ordering needs an explicit `position` column or can reuse row
  order is decided in the manual-order slice; either way it follows
  expand-then-contract.
- A future migration from CSV to JSON or an embedded database is out of scope
  here. CSV with the stricter name validation is sufficient for one household;
  revisit with a new ADR if free-text or volume makes it painful.

## References

- [Issue #31: Shopping List Management](https://github.com/DavidCapilla/Domus/issues/31)
- [ADR-0002: CSV persistence and expand-then-contract](../adrs/0002-csv-persistence-and-expand-then-contract.md)
- [ADR-0001: Adopt Spec-Driven Development](../adrs/0001-adopt-spec-driven-development.md)

## Method

Grilling, then specification, then domain modeling; BE-first, with the UI built
on the application use cases. Ponytail non-goals to curb over-build.
