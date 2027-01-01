# Glossary

Shared language for Domus. Use these terms in issues, PRDs, ADRs, tests, and
code.

## Domain

### Chore

A household task with a unique name, a due date, a schedule, an area, an
optional assignee, and an auto-rotate flag.

### Chore name

The chore's identifier. It is trimmed, non-blank, and unique case-insensitively.

### Schedule

How a chore repeats: `OneTime` or `EveryNDays(n)`.

### Recurrence

A schedule that repeats every N days.

### Due date

The next date the chore is due.

### Area

The location a chore belongs to: Kitchen, Bathroom, Exterior, Living Room,
Bedroom, Entire House, or None.

### Assignee

The household member responsible for a chore. It is optional.

### Household member

A person in the household, identified by an id and a name.

### Selected member

The household member a browser has chosen as "you", held in a persistent cookie
and used as the default assignee and default actor. It is optional and
clearable. See [PRD-0003](docs/prds/0003-selected-member.md).

### Actor

The household member who performed a chore action, recorded on **History
events**. It defaults to the **Selected member** and may differ from the chore's
**Assignee**; the completion flow can override it.

### Auto-rotate

When enabled, completing a recurring chore assigns the next household member,
unless a known **Actor** other than the assignee completed it, in which case the
assignee stays.

### Completion

Marking a chore done. A one-time chore is removed; a recurring chore moves to the
next due date and rotates its assignee when auto-rotate is enabled, unless a
known **Actor** other than the assignee completed it.

### Dashboard

The grouped view of chores: Overdue, Due today, and Upcoming, sorted by due date
then name.

### Chore history

The append-only record of a chore's changes over time. It is kept for completed
and deleted chores too.

### History event

One recorded change to a chore, with its type, a timestamp, and a snapshot of the
chore at that moment.

### Shopping list

One of the shared lists of goods a household needs to buy, optimized for quick
capture and clearing during a shopping trip. A household may keep several named
lists.

### Shopping item

One entry on the **Shopping list**, identified by its name; it is either pending or
purchased.

### Pending item

A **Shopping item** that has not yet been bought, and so still needs buying.

### Purchased item

A **Shopping item** that has been marked bought. It stays on the **Shopping list**
until it is cleared, then it is removed.

### Clear purchased

The action that removes all **Purchased items** from the **Shopping list** at once.

### Shopping category

An optional label used to group **Shopping items**, for example Produce, Dairy, or
Household. An item without one is ungrouped.

## Process

Canonical rules live in [AGENTS.md](AGENTS.md) and the ADRs; this is a quick
reference for the shared terms.

### Spec-Driven Development (SDD)

The repo's workflow: start from an issue, add a PRD when product intent is
non-trivial, add an ADR when a decision is hard to reverse, and track tasks in
GitHub Issues. See [AGENTS.md](AGENTS.md) and
[ADR-0001](docs/adrs/0001-adopt-spec-driven-development.md).

### Issue

A GitHub issue. Every change starts from one; the backlog and tasks live there.

### Spec

The issue's requirements plus any PRD or ADR it links. Many changes need only the
issue.

### PRD

Product Requirements Document. It describes product intent, scope, and acceptance
criteria for a non-trivial change, and lives in `docs/prds/`.

### ADR

Architecture Decision Record. It records a hard-to-reverse decision in
[docs/adrs/](docs/adrs/README.md); accepted ADRs are binding.

### Task

Implementation work tracked as a GitHub issue, never as a prose task list in docs.

### Definition of done

The completion conditions in [AGENTS.md](AGENTS.md) that every change must
satisfy.

### Expand-then-contract

A schema or persistence change pattern: add the new form first, migrate and read
both forms, then remove the old form. See
[ADR-0002](docs/adrs/0002-csv-persistence-and-expand-then-contract.md).

### Bounded context

A part of the system with its own domain model and language. Domus keeps separate
contexts such as chores and shopping.

### Aggregate

A cluster of domain objects treated as one consistency boundary, accessed through
a single root. A change inside an aggregate is saved atomically; other aggregates
are referenced by id.

### Backend-first

The delivery order that builds the domain, application use cases, and JSON API
before the UI, which reuses the same use cases.
