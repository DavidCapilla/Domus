# ADR-0006: Standardized item catalogue as local config with deterministic matching

## Status

Accepted

## Date

2026-12-15

## Context

Shopping items are free-text names, so variants, typos, and translations such as
`platano`, `platanos`, `banana`, `plátano`, `paltano`, and `pltano` do not share
an identity. [PRD-0003](../prds/0003-standardized-item-catalogue.md) introduces a
canonical item catalogue, normalization, suggestions, and an optional link from a
shopping item to a canonical item. The app is a small, offline-friendly local
household application; configuration-driven reference data already exists for
shopping categories.

Two investigations informed this decision:

- [#206](https://github.com/DavidCapilla/Domus/issues/206) compared catalogue
  sources: Wikidata (CC0, item-level, multilingual labels/aliases, food and
  non-food), Open Food Facts taxonomies (hierarchical categories, multilingual
  but with Catalan gaps; server code AGPL-3.0, taxonomy/data licence to verify),
  EFSA FoodEx2 (food-safety hierarchy, food-only, unclear reuse terms), and GS1
  GPC (licensed, no open offline snapshot).
- [#207](https://github.com/DavidCapilla/Domus/issues/207) evaluated the
  deterministic baseline, a small model/NLP candidate
  (`intfloat/multilingual-e5-small`, MIT, ONNX available; quantised ONNX artifact
  ~118 MB, O4 ~235 MB, full ~470 MB, plus runtime/index cost), and the
  `Link and rename` feasibility.

## Decision

- **Catalogue representation and configuration.** The catalogue is a standalone
  JSON data file loaded and validated at startup. The application bundles a
  default seed and accepts a configurable path override
  (`domus.catalogue.path`, defaulting to the bundled resource). Malformed
  configuration, duplicate ids, and the same normalized alias mapping to
  different canonical items fail startup with a clear error. Aliases mapping to
  the same canonical item are allowed. There is no hot reload and no runtime
  external call.
- **Canonical items and aliases.** Canonical items are flat, generic products
  with stable, human-readable slug ids, unique and never reused. Each item has
  localized names and aliases tagged by language. Languages and aliases are
  configuration data, not code; matching considers all languages. Language-
  agnostic normalization (trim, case folding, accent removal, punctuation and
  whitespace cleanup) is used; plurals and inflections are supplied as alias
  data, not language-specific code.
- **Display language preference.** The preferred display language order lives in
  application configuration (initial order Catalan, Spanish, English) and only
  selects a canonical display name or rename fallback. It never affects matching.
- **Seed source.** The bundled seed is extracted from a fixed list of Wikidata
  items (CC0) covering food plus common household consumables, with curated
  additions for Catalan forms, plurals, variants, and household items. Provenance
  and licence are recorded in the seed or its documentation. Open Food Facts
  categories may be used at curation time as a cross-check/supplement after
  confirming taxonomy data licence; GS1 GPC is rejected; FoodEx2 is an optional
  future mapping. No runtime synchronization occurs.
- **Matching baseline.** Matching is deterministic and local: normalized alias
  lookup first, then bounded fuzzy/typo matching. Results carry match
  type/confidence and candidates. A small model/NLP fallback is not adopted in
  v1: the deterministic baseline resolved the fixture, while an offline model
  adds a large artifact, a new runtime dependency, and indexing cost. The
  conditional ticket for a model fallback is deferred; it is revisited only if
  real data shows unmatched synonyms that curated aliases and fuzzy matching
  cannot cover.
- **Suggestion-only integration.** A `ShoppingItem` gains an optional
  `canonicalItemId` following expand-then-contract. Matching runs on add/rename
  only; there is no backfill or startup rewrite. Nothing auto-links or
  auto-renames; the raw name is kept by default and unlinked items are valid.
  Suggestions are computed for the affected item and not persisted, offering
  Link (keep name), Link and rename to the suggested spelling when reliable, and
  Dismiss. Rename is applied only on explicit acceptance and follows existing
  name validation/duplicate rules; the target is the matched alias spelling,
  falling back to the preferred-language display name.
- **Duplicate and missing-id rules.** If a pending item in the same list is
  linked to the same canonical item under another raw name, adding is allowed
  with a warning; the raw-name hard duplicate rule is unchanged and there is no
  automatic merging. A stored `canonicalItemId` missing from the catalogue is
  kept and treated as unresolved/unlinked at runtime without crashing, clearing,
  or re-pointing.

## Consequences

- The catalogue and matching are offline, deterministic, explainable, and
  small; no new runtime dependency or model artifact is required.
- Languages and aliases can be extended by editing data, not code.
- Seed curation and provenance/licence checks are ongoing maintenance; Wikidata
  and Open Food Facts both have Catalan gaps (for example `plàtan` for banana),
  so curation is required.
- Configuration changes require a restart; there is no hot reload.
- Unknown synonyms are not matched unless curated or handled by fuzzy matching;
  a model fallback remains a future option with a measured cost.
- Suggestions require user confirmation; existing items remain unlinked until
  edited, and no data is rewritten automatically.
- The optional link field is backward compatible with existing list JSON
  documents.
- The preferred display language order is configuration, not catalogue data;
  missing names fall back to another localized name or the id.

## Alternatives considered

- **Small model/NLP or LLM fallback in v1.** Better handling of unseen synonyms,
  but significant artifact (~118 MB quantised ONNX and up), new Java runtime
  dependency, embedding index cost, and non-deterministic behavior; deferred
  until aliases/fuzzy prove insufficient.
- **Runtime external catalogue or API sync.** Would keep data fresh, but breaks
  offline use and introduces credentials, latency, and outside availability.
- **Catalogue in code or inline in `application.yml`.** Simple for a few values
  but makes a large multilingual dictionary hard to maintain and violates the
  data-not-code constraint.
- **Open Food Facts as primary seed source.** Broad taxonomy with multilingual
  entries and mappings, but hierarchical category-shaped and sparse Catalan
  coverage; its server code is AGPL-3.0 and taxonomy data licence needs
  confirmation. Kept as a cross-check/supplement.
- **EFSA FoodEx2 or GS1 GPC as primary source.** FoodEx2 is exposure-oriented and
  food-only with unclear reuse terms; GPC is licensed and not an open offline
  snapshot.
- **Hand-curated seed only.** Full control but high curation effort and limited
  coverage; a fixed Wikidata extraction plus curated additions is a better fit.
- **Automatic linking, automatic rename, or startup backfill.** Faster in theory
  but risks incorrect changes and hidden data rewriting; suggestions keep the
  user in control.
- **Hard rejection on canonical duplicates.** Too strict for household lists;
  warning plus allowing the add preserves flexibility.
- **Language-specific stemming/plural rules in code.** Would put languages in
  code and complicate additions; alias data already covers inflections.

## References

- [PRD-0003: Standardized item catalogue and name normalization](../prds/0003-standardized-item-catalogue.md)
- [PRD-0002: Shopping list](../prds/0002-shopping-list.md)
- [Issue #191: Standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/191)
- [Issue #194: Spec for standardized item catalogue and name normalization](https://github.com/DavidCapilla/Domus/issues/194)
- [Issue #206: Catalogue source investigation](https://github.com/DavidCapilla/Domus/issues/206)
- [Issue #207: Matching and rename feasibility investigation](https://github.com/DavidCapilla/Domus/issues/207)
- [ADR-0004: Shopping list aggregate and JSON persistence](0004-shopping-list-aggregate-and-json-persistence.md)
- [ADR-0005: Multiple named shopping lists](0005-multiple-shopping-lists.md)
- [ADR-0001: Adopt Spec-Driven Development](0001-adopt-spec-driven-development.md)
