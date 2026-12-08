# ADR-0003: Persist chore history in an append-only CSV with compensating writes

## Status

Accepted

## Date

2026-12-08

## Context

[PRD-0001](../prds/0001-chore-history.md) requires a durable, append-only
history of chore changes, kept after a chore is deleted. Domus persists chores
through `CsvChoreRepository` (see
[ADR-0002](0002-csv-persistence-and-expand-then-contract.md)); there is no
database. A mutation and its history event must be atomic in process: if either
fails, neither persists. Crash recovery has to be decided here because two
files cannot be replaced as one atomic unit on a plain filesystem.

## Decision

- History lives in its own CSV at `domus.persistence.history.path`, default
  `./data/history.csv`. Rows are append-only; the application never edits or
  deletes them.
- Each row is a denormalized snapshot with the columns
  `eventId,choreId,type,occurredAt,name,dueDate,scheduleType,area,assignee,autoRotate,outcome`.
  The reader tolerates missing trailing columns, following expand-then-contract.
- Files are written atomically: a temporary file in the same directory is
  renamed over the target (`ATOMIC_MOVE`, falling back to `REPLACE_EXISTING`).
  Repository access is `@Synchronized`, so writes are serialized within one JVM.
- A mutation is written to `chores.csv` first, then its event is appended. If
  the append fails, the mutation is compensated by restoring the previous chore
  state and the failure is rethrown. If the mutation fails, no event is
  appended. This gives in-process atomicity.
- We accept a crash window between the two writes. A crash there can leave the
  current state without its event. The next successful mutation still records
  history; there is no cross-file transaction or recovery journal.
  `shortcut: two CSV files are not crash-atomic, add a redo journal or a
  database if that guarantee is needed`.

## Consequences

- History is simple to inspect and back up, matching the existing CSV approach.
- A process crash between the chore write and the history append can lose one
  event; in-process failures roll back cleanly.
- Each write rewrites a whole file; fine for one household, not for large data.
- Fields remain unquoted, so names with commas or newlines need a format change.
- Snapshot columns are denormalized, so history reads do not depend on the
  current chore row and survive deletion.

## Alternatives considered

- **Event log as the commit point with startup reconciliation.** True crash
  consistency with one durable append, but adds a replay step and makes history
  the source of truth; more machinery than the household needs.
- **Redo journal for both files.** Crash-atomic pair of files, but the most code
  and I/O for a single-household app.
- **Embedded database.** Stronger transactions and queries, but a new
  operational dependency; rejected under ADR-0002.

## References

- Issue #36: add history to chores.
- [PRD-0001: Chore history](../prds/0001-chore-history.md).
- [ADR-0002: CSV persistence and expand-then-contract](0002-csv-persistence-and-expand-then-contract.md).
- `src/main/kotlin/com/domus/chores/adapters/persistence/CsvHistoryRepository.kt`.
- `src/main/kotlin/com/domus/chores/application/ChoreMutationService.kt`.
