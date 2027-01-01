# ADR-0006: Selected household member in a dedicated persistent cookie behind a shared resolver

## Status

Accepted

## Date

2027-01-01

## Context

[PRD-0003](../prds/0003-selected-member.md) needs a sticky per-browser
**Selected member** that the server-rendered Thymeleaf views, HTMX fragment
requests, and the JSON API can all read, plus an explicit override for who
completed a chore. Domus has no authentication, no Spring Security, and no
`HttpSession` usage today, and its architecture is backend-first with hexagonal
layers. The selection is convenience and attribution, not access control, and
the app is a single-household, in-process deployment.

## Decision

- We will store the selection in a dedicated persistent cookie,
  `domus.selected-user`, holding a configured household member id. The cookie
  name and max-age are configuration properties (default max-age 30 days). The
  cookie is `HttpOnly`, `SameSite=Lax`, `Path=/`, and its lifetime is renewed
  whenever a valid selection is read.
- One shared resolver in the web adapter turns the cookie into an optional
  validated `HouseholdMember` via `HouseholdMembers`. Unset, unknown, or
  no-longer-configured ids resolve to unselected without an error; the resolver
  is used by Thymeleaf model attributes, HTMX fragments, and JSON API
  controllers alike.
- The selection is written only through endpoints: `POST /session/user` for the
  web switcher and `PUT /api/session/user` for the API, both validating the
  member id. `GET /api/session` exposes the current selection.
- Application and domain layers never see cookies or HTTP types. Use cases take
  an explicit `actorId: String?`; adapters resolve it from the shared resolver,
  and the completion endpoint may pass an explicit override with precedence
  explicit field > cookie > none.
- We will not use `HttpSession`, Spring Security, or `localStorage` for the
  selection, and we will not persist it server-side.

## Consequences

- The selection survives application restarts and is held by the client, so no
  server-side session store or cleanup is needed.
- All requests carry the small id cookie; the resolver validates it per read, so
  a removed or stale member id degrades to unselected instead of failing.
- Clearing cookies loses the selection; behavior falls back to unselected, which
  is always valid.
- Each browser/device keeps its own selection; there is no cross-device sync.
- There is no CSRF protection in the app today, so the setter is a plain POST
  like the existing forms. Adding CSRF later must cover the session setter.
- The cookie is not a security boundary: anyone can set it to any configured
  member id. That is acceptable for attribution in a shared household.

## Alternatives considered

- **`HttpSession` with `JSESSIONID`.** The app has no other session state, and
  the default session cookie dies on browser close, fighting the persistent
  default; enabling persistence would change session behavior globally.
- **`localStorage` (like Spliit).** Keeps the server stateless, but
  server-rendered pages cannot know the selection on first paint, HTMX and forms
  must attach the id via JavaScript, defaults would live in the UI, and the JSON
  API could not read the selection unless every client sent it.
- **Explicit id on every request (query parameter or header) with no cookie.**
  Simple and stateless, but every page, fragment, and form must thread the id,
  and a sticky default is not achieved.
- **A server-side selected-member file or database row.** Adds shared state,
  concurrency, and persistence without a requirement, and is wrong for multiple
  browsers.
- **Adding Spring Security or real authentication.** Solves identity and CSRF
  properly, but contradicts the explicit non-goal of authentication and accounts
  for a shared household.

## References

- [PRD-0003: Selected household member per session](../prds/0003-selected-member.md)
- [Issue #217: Selected household member per session](https://github.com/DavidCapilla/Domus/issues/217)
- [Issue #218: Docs — PRD and ADR for selected member and actor attribution](https://github.com/DavidCapilla/Domus/issues/218)
- [ADR-0005: Multiple named shopping lists](0005-multiple-shopping-lists.md)
- [ADR-0003: Chore history persistence](0003-chore-history-persistence.md)
