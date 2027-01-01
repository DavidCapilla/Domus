# PRD-0003: Selected household member per session

## Status

Accepted

## Date

2027-01-01

## Related issue

[#217 Selected household member per session](https://github.com/DavidCapilla/Domus/issues/217)

## Context

Domus has no identity or session state. People are configuration-driven
**Household members** (`id`, `name`, plus `emoji` and `colour` in the web view),
and a **Chore** stores an optional **Assignee** id. Every action is anonymous:
new chores default to Unassigned, the dashboard assignee filter resets on reload,
and **Chore history** records a snapshot of a chore but not who changed it.

The household is a single shared household, and no authentication or accounts
are wanted ([PRD-0001](0001-chore-history.md), [PRD-0002](0002-shopping-list.md)).
A lightweight, sticky choice of "who am I on this browser", like Spliit's active
user picker, is enough to remove repetitive selection and to attribute actions.

## Problem

Household members must re-pick their identity on every form and filter, and the
system cannot tell who completed a chore. This also makes it impossible to tell
apart the member a chore is planned for from the member who actually did it.

## Goals

- Let a browser pick one **Selected member** and keep it sticky across requests
  and restarts.
- Use the selected member as the default **Assignee** when adding a chore and
  as the default dashboard assignee filter (selected member plus unassigned
  chores).
- Record an **Actor** on every chore history event, defaulting to the selected
  member.
- Let the completion flow override who completed a chore (`Completed by`), since
  the actor and the assignee can differ.
- Keep the assignee when someone other than the assignee completes an
  auto-rotating chore.
- Backend-first: define the JSON API contract before the UI, and reuse one shared
  resolver across the web and the API.

## Non-goals

- Authentication, login, passwords, or user accounts. The selected member is
  attribution and convenience, not access control.
- A new `User` entity or member management. The selectable identities are the
  configured household members, validated against `HouseholdMembers`.
- Multiple households or tenants.
- Shopping attribution (who added or bought an item). Shopping has no history or
  assignee concept; it is a separate follow-up.
- A manual next-assignee override in the completion flow. Reassigning remains
  the edit flow.
- Per-user dashboards, cross-device synchronization, or server-side persistence
  of the selection.
- Real-time updates when another browser changes its selection.

## Users

- Household members using the web dashboard on a phone or desktop.
- API consumers reading or mutating chores, including non-browser clients.

## Functional requirements

- **FR-1 Selected member.** A **Selected member** is one configured
  **Household member**, identified by its id. Unselected is a valid state. The
  selection is optional and clearable.
- **FR-2 Sticky storage.** The selection lives in a dedicated persistent cookie,
  `domus.selected-user` (name and max-age configurable in `application.yml`,
  default max-age 30 days), renewed on use, following
  [ADR-0006](../adrs/0006-cookie-selected-member.md). One shared resolver reads
  the cookie for Thymeleaf controllers, HTMX fragments, and JSON API controllers.
- **FR-3 Validation and stale state.** The selection is validated against the
  configured **Household members**. On read, an unset, unknown, or no-longer
  configured id resolves to unselected without an error. Setting an unknown
  member id is rejected as bad input.
- **FR-4 Session API and web setter.** `GET /api/session` returns the selected
  member (or null). `PUT /api/session/user` sets or clears the selection and
  returns the new state. The web sets or clears it through `POST /session/user`.
- **FR-5 Switcher and first visit.** A persistent top-navigation switcher shows
  the current **Selected member** (emoji/avatar and name) and lets the user pick
  any configured member or clear the selection. When no selection is stored and
  the prompt has not been dismissed, a dismissable first-visit prompt offers the
  same choices; dismissing it stores "none" so it does not reappear.
- **FR-6 Default assignee.** The add-chore form preselects the selected member as
  the assignee; the user can still change it to any member or Unassigned. The
  JSON API does not apply this default: `POST /api/chores` without `assigneeId`
  still means unassigned.
- **FR-7 Default dashboard filter.** The dashboard assignee filter defaults to a
  combined view of the selected member plus unassigned chores on page load. The
  combined option (for example `🙂 David + Unassigned`) is a first-class filter chip
  shown only when a selected member exists, alongside Everyone, each member, and
  Unassigned. One filter is active at a time; manual switching keeps working as
  today; the filter choice is not persisted. With no selected member, the
  default stays Everyone.
- **FR-8 Actor on history events.** Every **History event** records an optional
  **Actor** id. Create, edit, manual rotate, complete, and delete are silently
  attributed to the **Selected member** when one is selected, and to none when
  unselected. The actor is stored as an optional `actor` column in the history
  CSV, following expand-then-contract so old rows read as none.
- **FR-9 Actor resolution boundary.** Application use cases take an explicit
  `actorId: String?`; HTTP and cookie resolution live in the adapters. No cookie
  or HTTP types enter the domain or application layer.
- **FR-10 Completion popup.** Completing a chore in the web UI opens a form modal
  instead of a confirm dialog. It has a **Completed by** select that defaults to
  the **Selected member** and can be changed to any configured member or to
  none. The chore's **Assignee** is not rewritten by completion.
- **FR-11 Completion API override.** `POST /api/chores/{id}/complete` accepts an
  optional body `{ "actorId"?: string | null }`. An explicit `actorId` overrides
  the cookie-derived actor, an omitted field uses the cookie default, and an
  explicit `null` means none. An unknown `actorId` is rejected as bad input.
- **FR-12 History display.** The chore history UI shows the actor when known
  (for example "completed by David") and degrades gracefully when the actor is
  none or no longer configured.
- **FR-13 Rotation with a different actor.** With auto-rotate enabled, completing
  a recurring chore advances the assignee only when the actor equals the chore's
  assignee or the actor is unknown (none). A known actor who is not the assignee
  leaves the current assignee in place for the next occurrence. Unassigned
  auto-rotating chores keep today's behavior and rotate to the first household
  member. One-time and non-rotating chores are unchanged.

## Non-functional requirements

- **Validation and errors.** Unknown member ids in set requests and unknown
  `actorId` overrides return `400` through the JSON API and toast feedback in the
  web UI. Unset, stale, or removed selections in the cookie never fail a request;
  they resolve to unselected.
- **No magic constants.** Cookie name and max-age are configuration properties
  with documented defaults.
- **Persistence.** The selection is not persisted server-side; only the cookie
  holds it. History changes follow expand-then-contract
  ([ADR-0002](../adrs/0002-csv-persistence-and-expand-then-contract.md),
  [ADR-0003](../adrs/0003-chore-history-persistence.md)).
- **Privacy.** The cookie holds only a household member id, which is not a
  secret. No new personal data is stored.
- **Accessibility.** The switcher and completion popup have labels, are
  keyboard-operable, and convey the current selection in text, not colour alone.
- **Backend-first.** The session API, actor resolution, and completion override
  contract are defined before the UI and tested without the browser.
- **Language.** All content is in English.
- **Tests.** Non-trivial logic (cookie resolution and stale ids, actor
  override precedence, history CSV compatibility, rotation rule, completion
  popup defaults) leaves a test.

## Conceptual data model

- **Selected member**: an optional reference to a configured **Household
  member** id, held per browser in the `domus.selected-user` cookie. It is not
  persisted in chores, history, or any server-side store. Unselected is valid.
- **Actor**: an optional **Household member** id recorded on a **History
  event**, resolved from the request (cookie by default, explicit override for
  completion). It may differ from the event snapshot's **Assignee**.
- **History event** (existing): gains an optional `actor` column in the CSV. Old
  rows without the column read as none. The snapshot, assignee, and outcome are
  unchanged.

## Acceptance criteria

- [ ] A selected household member can be set, read, and cleared through
      `GET /api/session` and `PUT /api/session/user`, and through the web
      switcher (`POST /session/user`).
- [ ] The selection persists in a dedicated cookie (name and max-age
      configurable, default 30 days, `HttpOnly`, `SameSite=Lax`, renewed on use);
      unset, unknown, or stale ids resolve to unselected.
- [ ] A nav switcher and a dismissable first-visit prompt let the user pick or
      clear the selected member; dismissing the prompt stores none.
- [ ] The add-chore form preselects the selected member; `POST /api/chores`
      without `assigneeId` still means unassigned.
- [ ] The dashboard assignee filter defaults to the selected member plus
      unassigned chores when a selected member exists, with Everyone as the
      fallback.
- [ ] Every chore history event records the actor (selected member by default,
      none when unselected), stored in an optional CSV column that reads old rows
      as none.
- [ ] The completion modal records `Completed by`, defaulting to the selected
      member and overridable to any member or none; the API accepts an optional
      `actorId` override with explicit > cookie > none precedence.
- [ ] Auto-rotation advances only when the actor equals the assignee or the
      actor is unknown; a known differing actor preserves the assignee;
      unassigned auto-rotating chores behave as before.
- [ ] History UI shows the actor when known and degrades gracefully otherwise.
- [ ] `mvn test`, `mvn ktlint:check`, `python3 scripts/check-md-links.py`, and
      `git diff --check` pass.

## Open questions

- Shopping attribution and actor attribution for shopping actions are out of
  scope and need their own spec.
- A manual next-assignee override was considered and deferred; reassigning stays
  in the edit flow.
- If selection later needs to be shared across devices or tied to real
  authentication, that is a new decision and likely supersedes
  [ADR-0006](../adrs/0006-cookie-selected-member.md).

## References

- [Issue #217: Selected household member per session](https://github.com/DavidCapilla/Domus/issues/217)
- [ADR-0006: Selected household member in a dedicated persistent cookie](../adrs/0006-cookie-selected-member.md)
- [ADR-0003: Chore history persistence](../adrs/0003-chore-history-persistence.md)
- [ADR-0002: CSV persistence and expand-then-contract](../adrs/0002-csv-persistence-and-expand-then-contract.md)
- [ADR-0001: Adopt Spec-Driven Development](../adrs/0001-adopt-spec-driven-development.md)
- [PRD-0001: Chore history](0001-chore-history.md)
- [PRD-0002: Shopping list](0002-shopping-list.md)

## Method

Grilling, then specification; backend-first with the API contract defined before
the UI. Non-goals chosen to keep the feature to a sticky browser-level selection
and actor attribution, without authentication or accounts.
