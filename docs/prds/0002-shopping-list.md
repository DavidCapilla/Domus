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
- Show one or more shared **Shopping lists** to every household member.
- Mark items bought during a trip, and clear them in one sweep afterwards.
- Remove items that are no longer needed.
- Optional grouping by **Shopping category**, and a simple manual order.
- A fast, mobile-first UI, backed by a JSON API defined before the UI.

## Non-goals

- Quantity, units, prices, or budgets.
- Store-based grouping or store selection.
- Multi-user accounts or authentication; the list is shared and unauthenticated.
- Attribution of who added or bought an item. Shopping has no history or
  assignee concept; the chore actor attribution in
  [PRD-0003](0003-selected-member.md) does not cover shopping.
- Multi-device or real-time synchronization.
- Smart suggestions, inventory depletion, or integration with the future
  inventory system ([#32](https://github.com/DavidCapilla/Domus/issues/32)).
- Scheduling, recurrence, or reminders.
- Cross-household or multi-tenant lists.

## Users

- Household members capturing items and shopping from a phone.
- API consumers reading or mutating the list.

## Functional requirements

- **FR-1 Add.** Add an item by name. The name is trimmed and must be non-blank,
  at most 100 characters, and free of line breaks. Commas are allowed because
  storage is JSON (see FR-13). A name that matches a pending item
  case-insensitively in the same list is rejected as a duplicate.
- **FR-2 List.** List items with their state. Pending items and purchased items
  are shown in separate sections; pending items come first.
- **FR-3 Sorting.** Pending items sort by **Recent** (newest-added first,
  default), **Name** (A–Z, case-insensitive), **Category** (configuration order,
  A–Z inside a group), or **Manual** (the saved position, unpositioned items
  last). The chosen sort is a presentation preference kept in the browser, not
  persisted server-side.
- **FR-4 Mark purchased.** Mark a pending item as purchased; it moves to the
  purchased section. Un-purchase it to move it back to pending, undoing a
  mistap.
- **FR-5 Clear purchased.** Remove all purchased items at once, behind a
  confirmation. Individual purchased items can also be deleted.
- **FR-6 Delete.** Delete an item permanently. Deleting is distinct from the
  purchased state; only purchased items are soft, and clearing is what removes
  them in bulk.
- **FR-7 Rename.** Rename an item, applying the same name rules as FR-1.
  Re-adding a name that belongs to a purchased item reactivates that item instead
  of creating a duplicate.
- **FR-8 Category.** An item may carry one **Shopping category**, or none.
  Categories are configuration reference data (`domus.shopping.categories`, each
  with an id, display name, and emoji); items store the category id. Unset means
  ungrouped. Items can be shown grouped by category and sorted by category, in
  configuration order. A stored id that is no longer configured keeps working and
  is shown with the id as its fallback label.
- **FR-9 Manual order.** Members can reorder pending items by hand. Each item
  carries an optional `position`; a **Manual** sort orders pending items by
  position with unpositioned items last, then by name. The order persists across
  restarts and is renumbered on each reorder. Purchased items keep their position
  but are not dragged.
- **FR-10 Multiple named lists.** A **Shopping list** is an aggregate that owns
  its items, and a household can keep several named lists. There is no default
  list: list selection is explicit in the route, and `/shopping` is a list index.
  List names are unique case-insensitively. Deleting a list deletes its items with
  it. Items never move between lists; each item belongs to exactly one list.
- **FR-11 JSON API.** Lists are managed at `/api/shopping/lists`, and items under
  `/api/shopping/lists/{listId}/items`. The v1 single-list routes are removed;
  there is no default-list alias. The UI consumes the same application use cases;
  the API contract is defined first.
- **FR-12 Web UI.** `/shopping` lists the household's shopping lists; a specific
  list is at `/shopping/lists/{listId}` with quick add, list, buy, and clear,
  optimized for a phone. The chores dashboard stays at `/`. A shared top
  navigation links Chores and Shopping on both pages.
- **FR-13 Persistence.** Each **Shopping list** aggregate is stored as one JSON
  document per list under `domus.persistence.shopping.dir` (default
  `./data/shopping`), named `<listId>.json`, written atomically, following
  [ADR-0004](../adrs/0004-shopping-list-aggregate-and-json-persistence.md).
  Multiple lists are multiple documents; deleting a list removes its document.
  Optional fields (purchased, category, manual position) are added later and read
  with defaults, following expand-then-contract. Chores and history remain CSV
  under [ADR-0002](../adrs/0002-csv-persistence-and-expand-then-contract.md).

## Non-functional requirements

- **Validation and errors.** Invalid input and duplicate or missing items return
  clear outcomes: `400` for bad input, `409` for duplicates, `404` for missing
  items, and toast feedback in the UI.
- **Aggregate consistency.** List-wide rules (duplicate prevention, purchase
  transitions, clear purchased, ordering) are enforced inside the **Shopping
  list** aggregate and saved atomically.
- **Accessibility.** Forms have labels, controls are keyboard-operable, and
  status changes are conveyed in text, not colour alone.
- **Mobile-first.** Primary actions are reachable one-handed; no hover-only
  interactions.
- **Atomic writes.** A list save is a single atomic file write; repository
  access is serialized within the JVM.
- **Privacy.** No secrets or personal data beyond item names and the existing
  household configuration.
- **Language.** All content is in English.
- **Tests.** Non-trivial logic (name validation, duplicate handling, sorting,
  purchase transitions, JSON round-trips) leaves a test.

## Conceptual data model

A **Shopping list** is the aggregate root and records:

- `id`: a unique identifier, also the storage file name.
- `name`: the list name, following the name rules.
- `items`: the list's **Shopping items**.

A **Shopping item** is an entity inside the list and records:

- `id`: a unique identifier used to target the item.
- `name`: the item's name, following FR-1.
- `purchased`: whether it has been bought. Added in the purchased-lifecycle
  slice via expand-then-contract.
- `categoryId`: the id of an optional **Shopping category**. Added in the
  category slice.
- `position`: optional manual order. Added in the manual-order slice.

There is no default list. A household may keep zero or more lists; the web shows a
list index, and every item route carries a list id. List selection is explicit,
not part of the aggregate. Optional fields are appended to the JSON document and
read with defaults, so existing documents stay valid.

## Acceptance criteria

- [ ] An item can be added, listed, and deleted through the JSON API.
- [ ] Lists can be created, renamed, and deleted through the JSON API; list names
      are unique case-insensitively, and deleting a list removes its items.
- [ ] Every item belongs to exactly one **Shopping list**, addressed by its list
      id; there is no default-list alias.
- [ ] Names are trimmed, non-blank, at most 100 characters, and reject line
      breaks; duplicates of pending items are rejected case-insensitively per
      list.
- [ ] Pending items sort by Recent (default) and Name; the choice is a browser
      preference.
- [ ] An item can be marked purchased and un-purchased; purchased items stay
      visible until cleared.
- [ ] All purchased items can be cleared at once behind a confirmation.
- [ ] An item can be renamed under the same name rules.
- [ ] An item can carry one configured category, or none; items group and sort by
      category, and an unconfigured stored id falls back to its raw label.
- [ ] Pending items can be reordered by drag or move buttons, and the Manual sort
      reflects the saved order across restarts.
- [ ] `/shopping` lists the household's shopping lists and `/shopping/lists/{id}`
      shows one; a selector switches lists; the chores dashboard remains at `/`.
- [ ] Each list persists as one JSON document and survives a restart.
- [ ] `mvn test`, `mvn ktlint:check`,
      `python3 scripts/check-md-links.py`, and `git diff --check` pass.

## Open questions

- Category ids are stable configuration keys. Removing an id leaves existing
  items pointing at it; they are shown with the raw id as a fallback label.
- Multi-device synchronization later needs a version and merge strategy on the
  aggregate; it is out of scope here.

## References

- [Issue #31: Shopping List Management](https://github.com/DavidCapilla/Domus/issues/31)
- [ADR-0005: Multiple named shopping lists](../adrs/0005-multiple-shopping-lists.md)
- [ADR-0004: Shopping list aggregate and JSON persistence](../adrs/0004-shopping-list-aggregate-and-json-persistence.md)
- [ADR-0002: CSV persistence and expand-then-contract](../adrs/0002-csv-persistence-and-expand-then-contract.md)
- [ADR-0001: Adopt Spec-Driven Development](../adrs/0001-adopt-spec-driven-development.md)

## Method

Grilling, then specification, then domain modeling; BE-first, with the UI built
on the application use cases. Ponytail non-goals to curb over-build.
