# AGENTS.md

## Project

Domus is a Spring Boot 3 / Kotlin app with a server-rendered Thymeleaf dashboard,
a JSON API, and CSV persistence. The code is organised in hexagonal layers:
`core` (domain), `application` (use cases), and `adapters` (web and persistence).

## Build and test

- `mvn test` — run the full test suite.
- `mvn spring-boot:run` — run the application locally.

## Branching

- Branch from an up-to-date `master`.
- Name branches `<issue-number>-<kebab-case-summary>`, for example
  `123-order-chores-by-due-date` (mirroring existing branches such as
  `112-assignee-dashboard-filter`).
- Keep one branch per issue.

## Commits

- Prefix every commit with the issue number:
  `#<issue-number> <imperative summary>`, for example
  `#123 Order dashboard and list chores by due date`.
- Keep commits focused; split refactors or documentation from feature work when
  practical.
- Do not amend or force-push shared branches.

## Pull requests

- Title: `#<issue-number> <summary>`.
- Target `master`. Master history is squash-merged, so merged entries appear as
  `#123 Summary (#PR)`.
