# PRD-0001: Chore history

## Status

Proposed

## Date

2026-12-07

## Related issue

[#36 Add history to chores](https://github.com/DavidCapilla/Domus/issues/36)

## Context

Domus stores chores with a name, due date, schedule, area, assignee, and an
auto-rotate flag, and persists them to CSV. Completion is handled in the domain:
a one-time chore is removed, while a recurring chore moves to its next due date
and may rotate its assignee. Updates, manual rotation, and deletion overwrite or
remove the current row. Nothing durable records what happened.

## Problem

There is no history. Once a chore is completed, edited, rotated, or deleted, its
previous state is gone. Household members cannot see what was done or how a chore
changed, and there is no record that survives a restart.

## Goals

- Record the history of completions and lifecycle changes: create, update,
  rotate, complete, and delete.
- Keep history after a chore is deleted.
- Surface history on the chore detail page and through the JSON API.
- Keep the record robust to future changes in the chore definition.

## Non-goals

- User identity or actor attribution. The app has no authentication.
- Analytics, reporting, undo or restore, and editing history.
- Browsing deleted chores from the UI. See the follow-up issue in
  [Open questions](#open-questions).
- Retention limits or pruning. History is unbounded for now.
- Cross-household or multi-tenant history.
- Real-time streaming.

## Users

- Household members viewing a chore's history on the detail page.
- API consumers reading a chore's history.

## Functional requirements

- **FR-1 One event per successful mutation.** Create, update, complete, rotate,
  and delete each append exactly one history event.
- **FR-2 Event types.** Each event has a type from the set below.
- **FR-3 Snapshot model.** Each event stores the full chore state as of the event.
  For an event that removes the chore (one-time completion or deletion), it stores
  the final state before removal. Changes are derived by comparing consecutive
  snapshots; deltas are not stored.
- **FR-4 Removal semantics.** A one-time chore completed records `COMPLETED` only.
  An explicit delete records `DELETED`.
- **FR-5 Rotation.** Auto-rotation during completion is part of the `COMPLETED`
  snapshot. Manual rotation records `ROTATED`.
- **FR-6 Retention after deletion.** History survives chore deletion, and the
  snapshot preserves the chore name for display.
- **FR-7 Detail page.** The chore detail page shows its history newest first
  while the chore exists.
- **FR-8 REST API.** `GET /api/chores/{id}/history` returns events newest first.
  It resolves by chore id even after the chore is deleted. There is no
  pagination.
- **FR-9 Timestamps.** Events carry an `Instant` from the application `Clock`.
  Completion stops using `LocalDate.now()` directly.
- **FR-10 No-op update.** An update that changes no field records no event.
- **FR-11 Failure.** A failed mutation records no event.

### Event types

| Type | Recorded when | Snapshot |
| --- | --- | --- |
| `CREATED` | A chore is created | State after creation |
| `UPDATED` | An update succeeds and changes at least one field | State after update |
| `COMPLETED` | Completion succeeds | Recurring: state after reschedule and rotation. One-time: final state before removal |
| `ROTATED` | A manual rotation succeeds | State after rotation |
| `DELETED` | An explicit delete succeeds | Final state before removal |

## Non-functional requirements

- **Transactional.** A mutation and its event are one atomic unit: if either
  fails, neither persists. Crash recovery follows the persistence decision.
- **Append-only and unbounded.** History is only appended. A single household's
  volume is small.
- **Persistence.** History lives in a separate CSV file with denormalized snapshot
  columns. Its path is configurable, defaulting to `./data/history.csv`.
- **Expand-then-contract.** Schema additions follow the team rule; old rows stay
  readable with missing fields defaulted.
- **Privacy.** No secrets or personal data beyond the existing household member
  ids.
- **Language.** All content is in English.

## Conceptual data model

A `HistoryEvent` records:

- `eventId`: a unique identifier.
- `choreId`: the chore the event belongs to.
- `type`: one of `CREATED`, `UPDATED`, `COMPLETED`, `ROTATED`, `DELETED`.
- `occurredAt`: an `Instant` in ISO-8601 UTC.
- `snapshot`: the chore's name, due date, schedule, area, assignee, and
  auto-rotate flag at that moment.
- `outcome`: optional; for `COMPLETED`, whether it finished or continued.

What changed is derived by comparing an event's snapshot to the previous event
for the same chore.

## Acceptance criteria

- [ ] Creating, updating, completing, rotating, and deleting a chore each append
      exactly one event.
- [ ] One-time completion records `COMPLETED` only; an explicit delete records
      `DELETED`.
- [ ] History survives deletion and the deleted chore's name is available from
      the snapshot.
- [ ] The detail page shows newest-first history for an existing chore.
- [ ] `GET /api/chores/{id}/history` returns newest-first events and resolves
      after deletion.
- [ ] Timestamps come from the injected `Clock`.
- [ ] A failed mutation records no event; the mutation and event are atomic.
- [ ] `mvn test` and `python3 scripts/check-md-links.py` pass.

## Open questions

- Browsing deleted chores and their history from the UI is tracked separately in
  [#144](https://github.com/DavidCapilla/Domus/issues/144).
- The exact atomic-write and crash-recovery mechanism is recorded as an ADR in
  [#36](https://github.com/DavidCapilla/Domus/issues/36).
- Free-text chore fields with commas or newlines would need a history format
  change. That is out of scope now.

## References

- [Issue #36: Add history to chores](https://github.com/DavidCapilla/Domus/issues/36)
- [Issue #128: First PRD, chore history](https://github.com/DavidCapilla/Domus/issues/128)
- [ADR-0002: CSV persistence and expand-then-contract](../adrs/0002-csv-persistence-and-expand-then-contract.md)
- [ADR-0001: Adopt Spec-Driven Development](../adrs/0001-adopt-spec-driven-development.md)

## Method

Grilling, then specification, then domain modeling; Ponytail non-goals to curb
over-build.
