# ADR-0005: Multiple named shopping lists with list-scoped routes and cascade delete

## Status

Accepted

## Date

2026-12-13

## Context

PRD-0002 first shipped one implicit default list and a single-list route surface
(`/api/shopping`, `/shopping/items...`). [#165](https://github.com/DavidCapilla/Domus/issues/165)
adds multiple named lists. A default list is not required: the web can show a list
index and let members choose a list, and there are no existing consumers of the
shopping API to keep compatible.

## Decision

- A household keeps zero or more named `ShoppingList` aggregates. Each is persisted
  as its own JSON document under [ADR-0004](0004-shopping-list-aggregate-and-json-persistence.md).
- There is **no default list**. List selection is explicit: `/shopping` is a list
  index, a list lives at `/shopping/lists/{listId}`, and every item route carries a
  list id.
- The v1 single-list routes (`/api/shopping...`, `/shopping/items...`) are removed.
  No default-list alias is kept; it would add selection state with no consumer.
- List names are unique case-insensitively.
- Deleting a list deletes its items with it, behind a confirmation. The list is one
  JSON document, so deleting the document is the cascade. Items never move between
  lists.
- The API exposes list CRUD at `/api/shopping/lists` and item routes under
  `/api/shopping/lists/{listId}/items`.

## Consequences

- A breaking URL/API change; accepted because there are no consumers.
- No default or "current list" state to maintain; navigation always carries an id.
- Deleting a list is destructive; the UI confirms, and the list returns 404
  afterwards.
- Existing item data needs no migration: items already live inside their list.
- Multi-device synchronization still needs a version and merge strategy later.

## Alternatives considered

- **A `default` flag or pointer file**, keeping `/api/shopping` and `/shopping` as
  aliases. Adds selection state and aliasing for no current consumer.
- **A `?listId=` query parameter** on the v1 routes. Less clear and keeps the old
  route surface.
- **Refusing to delete a non-empty list.** Safer, but adds a clear-then-delete flow;
  a confirmation is enough here.
- **A separate items table with a transaction.** The JSON document is the
  aggregate, so deleting the file is already atomic.

## References

- [PRD-0002: Shopping list](../prds/0002-shopping-list.md)
- [ADR-0004: Shopping list aggregate and JSON persistence](0004-shopping-list-aggregate-and-json-persistence.md)
- [Issue #165](https://github.com/DavidCapilla/Domus/issues/165)
