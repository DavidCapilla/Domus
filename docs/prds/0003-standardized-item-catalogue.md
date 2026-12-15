# PRD-0003: Standardized item catalogue and name normalization

## Status

Accepted

## Date

2026-12-15

## Related issue

[#194 Spec: standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/194)

Part of [#191 EPIC: Standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/191).

## Context

Domus shopping lists store free-text **Shopping item** names (PRD-0002). Household
members write variants and translations for the same product: `platano`,
`platanos`, `banana`, `plátano`, `planato`, and `pltano` all refer to one thing.
Today they are separate names with no shared identity. Duplicate prevention is
only a case-insensitive raw-name check within one list.

Purchase history ([#192](https://github.com/DavidCapilla/Domus/issues/192)),
receipt OCR matching ([#193](https://github.com/DavidCapilla/Domus/issues/193)),
and a future inventory system ([#32](https://github.com/DavidCapilla/Domus/issues/32))
need one standardized item identity across languages.

## Problem

There is no canonical item catalogue and no normalization. Item names cannot be
matched across spellings, accents, plurals, typos, or languages, so the household
cannot build a reliable record of what it buys and future features cannot
compare items across lists or receipts.

## Goals

- Configure a local catalogue of flat, generic **Canonical items** with
  multilingual **Aliases** in Catalan, Spanish, and English, covering food and
  common household consumables.
- Normalize and match raw **Shopping item** names to canonical items with a
  deterministic, offline baseline.
- Link a **Shopping item** to a canonical item through an optional
  `canonicalItemId`, keeping the raw name unless the user explicitly renames it.
- Make matching non-blocking, suggestion-based, explainable, and data-driven:
  languages and aliases live in configuration, not code.
- Require no network access or external service at runtime.

## Non-goals

- Receipt upload and OCR ([#193](https://github.com/DavidCapilla/Domus/issues/193)),
  purchase history ([#192](https://github.com/DavidCapilla/Domus/issues/192)),
  inventory ([#32](https://github.com/DavidCapilla/Domus/issues/32)), or
  cross-domain suggestions ([#33](https://github.com/DavidCapilla/Domus/issues/33)).
- Prices, quantities, sizes, brands, stores, or package variants. A catalogued
  item is a generic product; meaningful variants are separate canonical items.
- Automatic item linking, automatic renaming, startup backfill, or rewriting
  existing shopping items.
- Automatic shopping-category assignment from a canonical item.
- A dictionary-management UI or API. The catalogue is edited as configuration.
- Language-specific stemming or plural rules in code; inflections are alias data.
- A small model or NLP fallback in v1. It was investigated and deferred; see
  [ADR-0006](../adrs/0006-standardized-item-catalogue.md).
- Autocomplete while typing before submit.
- Runtime synchronization with an external catalogue or taxonomy.
- Multi-user attribution or authentication.

## Users

- Household members adding and renaming shopping items, usually on a phone.
- API consumers reading or mutating shopping items and suggestions.
- Operators maintaining the local catalogue configuration.

## Functional requirements

- **FR-1 Local catalogue configuration.** Canonical items and aliases come from
  a standalone JSON file loaded at startup. The application ships a bundled
  default seed; an operator can override the path through configuration. The
  configuration is validated at startup and malformed or conflicting data stops
  startup with a clear error. There is no hot reload and no external call at
  runtime.
- **FR-2 Canonical items.** Each canonical item is a flat, generic product with a
  stable, human-readable slug id defined in configuration (for example
  `banana-fruit` or `whole-milk`). Ids are unique and never reused. Changing a
  display name or alias keeps the id; changing an id is a breaking configuration
  change. There are no brands, sizes, or variant hierarchy.
- **FR-3 Multilingual aliases.** Each canonical item carries names and aliases
  tagged by language; multiple aliases and languages may refer to one canonical
  item. Initial data covers Catalan, Spanish, and English. Languages and aliases
  are data, not code; adding a language or alias is a configuration change.
- **FR-4 Catalogue validation.** Names and aliases are trimmed and non-blank.
  Ids are unique. The same normalized alias cannot map to two different
  canonical items; startup fails with a clear error when it does. Aliases mapping
  to the same canonical item are valid.
- **FR-5 Normalization.** Matching normalizes names in a language-agnostic way:
  trimming, case folding, accent/diacritic removal, and punctuation and
  whitespace cleanup. Plurals and inflected variants are supplied as aliases in
  data; no language-specific rules live in code.
- **FR-6 Matching.** Matching is deterministic and local. It checks normalized
  aliases first, then applies bounded fuzzy/typo matching, considering all
  language aliases. A match returns the canonical item, the matched alias or
  suggested spelling when available, the match type/confidence, and candidates
  for ambiguous or weak matches. No confident match returns no suggestion. A
  small model or NLP fallback is not part of v1.
- **FR-7 Trigger.** Matching runs when a **Shopping item** is added or renamed.
  Existing items are not backfilled or rewritten on startup; existing items with
  no link remain valid and unlinked.
- **FR-8 Suggestions only.** All matches are suggestions; nothing auto-links.
  The user's raw name is kept by default, and unlinked names are always allowed.
  Suggestions are non-blocking, appear on the affected item after add or rename,
  and are not persisted. No pre-submit autocomplete is included in this scope.
- **FR-9 Suggestion actions and optional rename.** A suggestion offers **Link**
  (keep the raw name), **Link and rename** to the suggested spelling when a
  reliable spelling is available, and **Dismiss**. Rename is applied only after
  explicit user acceptance. The target spelling is the matched alias spelling,
  falling back to the preferred-language canonical display name; if no reliable
  spelling exists, the rename action is not offered. A rename follows the
  existing item-name validation and duplicate rules; a conflict shows the
  existing feedback and applies neither the rename nor the link.
- **FR-10 Same canonical item already on the list.** If a pending item in the
  same list is already linked to the same canonical item under another raw name,
  adding the new name warns that the item is already on the list but is allowed.
  The existing raw-name duplicate rule is unchanged. There is no hard rejection
  on canonical identity and no automatic merging.
- **FR-11 Unknown canonical id.** If a **Shopping item** stores a
  `canonicalItemId` that is not present in the loaded catalogue, the stored id
  and raw name are kept. Matching and UI treat it as unresolved/unlinked
  without crashing, clearing, or re-pointing the stored id.
- **FR-12 Display language preference.** The preferred display language order
  is configurable and initially ordered Catalan, Spanish, English. It is used
  only to choose a canonical display name or rename fallback; matching
  considers all language aliases regardless of order. If no preferred language
  has a name, the first available localized name or the id is used.
- **FR-13 Seed catalogue.** The bundled default seed covers food and common
  household consumables with Catalan, Spanish, and English aliases. It is
  derived from a fixed list of Wikidata items (CC0) with curated additions for
  missing Catalan forms, plurals, variants, and household consumables.
  Provenance and licence are recorded; only generic catalogue data is stored.
- **FR-14 API and UI.** The JSON API exposes matching suggestions and
  link/dismiss actions for **Shopping items**; the web UI uses the same
  application use cases. The backend is defined before the UI. UI controls are
  accessible, keyboard-operable, mobile-first, and not hover-only.
- **FR-15 Preserved shopping behavior.** Existing add, list, rename, delete,
  purchase, category, and manual-order behavior stays as in PRD-0002. List JSON
  documents without `canonicalItemId` remain valid.

## Non-functional requirements

- **Offline and local.** Matching and catalogue loading work without network
  access, credentials, or an external service.
- **Deterministic and explainable.** The same input and catalogue produce the
  same suggestion; results expose match type/confidence so the UI can explain
  them.
- **Config validation.** Invalid or conflicting catalogue configuration fails
  fast at startup. Removed canonical ids are tolerated at runtime.
- **Expand-then-contract.** `canonicalItemId` is an optional added field read
  with a default.
- **Privacy.** The catalogue holds only generic item names and aliases; no
  secrets, receipts, or personal data are stored in it.
- **Accessibility and mobile-first.** Suggestion controls are reachable
  one-handed, labelled, and keyboard-operable; status is conveyed in text.
- **Tests.** Normalization, alias matching, fuzzy matching, config validation,
  suggestions, same-canonical warnings, unknown ids, and rename behavior have
  tests, including a Catalan/Spanish/English fixture.
- **Language.** Documentation and UI text are in English; aliases are
  multilingual data.

## Conceptual data model

An **Item catalogue** is configured data containing:

- `canonicalItems`: the flat list of canonical items.
- Each **Canonical item** records a stable `id` (slug), localized names and
  aliases tagged by language, and optional source metadata for provenance.
- Each **Alias** is a trimmed, non-blank text with a language tag that refers to
  exactly one canonical item.

A **Shopping item** (PRD-0002) gains an optional `canonicalItemId`. A **Match
suggestion** is computed when an item is added or renamed and is not persisted:
it carries the canonical item, matched alias/suggested spelling, match
type/confidence, and candidates. Only `canonicalItemId` is stored on the item.

The preferred display language order is application configuration, separate from
the catalogue data. There is no runtime synchronization with an external
catalogue.

## Acceptance criteria

- [ ] The catalogue loads from the bundled default and from a configured path
      override; malformed configuration, duplicate ids, and normalized aliases
      shared by different canonical items fail startup; aliases shared by one
      canonical item are accepted.
- [ ] Languages and aliases are configuration data; the initial seed covers
      Catalan, Spanish, and English without code changes for a new alias.
- [ ] The variants `platano`, `platanos`, `banana`, `plátano`, `paltano`,
      `pltano`, and `planato` match the same canonical item; unmatched and
      ambiguous names produce no confident link or candidates.
- [ ] Matching runs on add/rename only; no backfill occurs; the raw name is
      preserved by default; suggestions offer Link, Link and rename when a
      reliable spelling exists, and Dismiss; nothing auto-links and suggestion
      state is not persisted.
- [ ] A pending item already linked to the same canonical item under another
      name triggers a warning but adding is allowed; the raw-name duplicate rule
      is unchanged.
- [ ] A stored canonical id missing from the catalogue remains stored and is
      treated as unresolved/unlinked without crashing.
- [ ] The preferred display language order is configurable and does not affect
      matching.
- [ ] The seed includes food and common household consumables with provenance
      and licence recorded; no runtime network access or model fallback is
      required.
- [ ] `mvn test`, `mvn ktlint:check`, `python3 scripts/check-md-links.py`, and
      `git diff --check` pass.

## Open questions

- A small model or NLP fallback is deferred until real usage shows unmatched
  synonyms that curated aliases and fuzzy matching cannot cover. See the
  investigation in [#207](https://github.com/DavidCapilla/Domus/issues/207) and
  [ADR-0006](../adrs/0006-standardized-item-catalogue.md).
- Autocomplete while typing before submit is left for a later refinement.
- Receipt OCR and purchase history consume canonical ids in their own tickets
  ([#192](https://github.com/DavidCapilla/Domus/issues/192) and
  [#193](https://github.com/DavidCapilla/Domus/issues/193)).
- The seed snapshot is curated and pinned locally; refreshing it from the source
  is a maintenance task, not a runtime feature.

## References

- [Issue #191: Standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/191)
- [Issue #194: Spec for standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/194)
- [Issue #206: Catalogue source investigation](https://github.com/DavidCapilla/Domus/issues/206)
- [Issue #207: Matching and rename feasibility investigation](https://github.com/DavidCapilla/Domus/issues/207)
- [PRD-0002: Shopping list](0002-shopping-list.md)
- [ADR-0006: Standardized item catalogue as local config with deterministic matching](../adrs/0006-standardized-item-catalogue.md)
- [ADR-0005: Multiple named shopping lists](../adrs/0005-multiple-shopping-lists.md)
- [ADR-0004: Shopping list aggregate and JSON persistence](../adrs/0004-shopping-list-aggregate-and-json-persistence.md)
- [ADR-0001: Adopt Spec-Driven Development](../adrs/0001-adopt-spec-driven-development.md)

## Method

Grilling, then spikes for catalogue sources and matching feasibility, then
specification and domain modeling; Ponytail non-goals to curb over-build.
