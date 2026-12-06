# ADR-0002: Use CSV persistence and expand-then-contract schema changes

## Status

Accepted

## Date

2026-12-06

## Context

Domus stores chores through the `ChoreRepository` port. The current adapter is
`CsvChoreRepository`, configured by `domus.persistence.csv.path` (default
`./data/chores.csv`). The data directory is gitignored, so each deployment keeps
its own file.

The file format is:

- Header: `id,name,dueDate,scheduleType,area,assignee,autoRotate`.
- One chore per line.
- `id`: UUID.
- `dueDate`: ISO-8601 local date.
- `scheduleType`: `one_time` or `every_n_days(<days>)`.
- `area`: an `Area` enum name (for example `KITCHEN`, `NONE`).
- `assignee`: an optional household member id, blank when unset.
- `autoRotate`: `true` or `false`.

Reads skip the header and blank lines; a missing file yields an empty list.
Writes create the parent directory and rewrite the header plus every row.
Repository access is `@Synchronized`, so writes are serialized within one JVM.

## Decision

We keep CSV file persistence for now. Every schema or persistence change follows
**expand-then-contract**:

1. **Expand:** add the new field or format beside the old one and make the reader
   accept both forms.
2. **Migrate:** write or backfill the new form for existing data.
3. **Contract:** remove the old form once no reader or writer depends on it.

The reader must tolerate both row shapes during the expand phase. This matters
because parsing currently splits each line with a limit of seven fields.

## Consequences

- Simple to run, inspect, and back up; no database to operate.
- Each write rewrites the whole file, which is fine for a single household but
  not for large data sets.
- Synchronization is per JVM. Multiple instances or external editors are not
  coordinated.
- Fields are joined with commas and are not quoted, so values cannot contain
  commas without a format change.
- Adding a column is not free with the current seven-field split limit; the
  reader has to accept both shapes during the expand phase.
- Data lives outside version control, so backups and deployment volumes are the
  operator's responsibility.
- No secrets or real personal data are stored in the file.

## Alternatives considered

- **Embedded database (SQLite/H2/Postgres).** Stronger queries, concurrency, and
  migrations, but more operational and dependency cost than the current single
  household needs.
- **JSON file.** Easier nested data, but still a whole-file rewrite and no
  inherent querying.
- **CSV without a migration rule.** Simplest short term, but schema changes then
  break old data or old readers.

## References

- Issue #57: add CSV persistence.
- Issue #95: change schedule encoding.
- Issue #108: add assignee to the domain and CSV.
- `src/main/kotlin/com/domus/chores/adapters/persistence/CsvChoreRepository.kt`.
- `src/main/resources/application.yml`.
- [AGENTS.md](../../AGENTS.md): expand-then-contract team rule.
