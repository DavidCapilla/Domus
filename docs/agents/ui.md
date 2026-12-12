# UI conventions

How the server-rendered UI is built. Keep it small, local, and testable.

## Pages and the shared shell

- A page is a Thymeleaf document served by a web controller.
- Context-agnostic fragments live in `templates/fragments/`:
  - `assets.html` — local CSS and scripts.
  - `nav.html` — `nav(active)` renders the top navigation with `aria-current`.
  - `toast.html` — the single toast element.
- Feature templates and scripts live in their context's folder
  (`templates/chores/`, `templates/shopping/`, `static/js/dashboard.js`,
  `static/js/shopping.js`). Do not import one context's feature code into another.

## Offline assets

- Serve HTMX, SweetAlert, and Tailwind CSS from `static/`; never from a CDN.
- Vendor versions are pinned under `static/vendor/`.
- Tailwind CSS is generated from the templates: run `scripts/build-css.sh` and
  commit `static/css/app.css`. Regenerate it whenever template classes change.

## HTMX and fragments

- A mutation returns the fragment it changes (for example, the shopping list
  root). Controllers signal feedback with an `HX-Trigger` toast and do not
  redirect.
- Give fragment roots stable ids (`#chore-list`, `#shopping-list`).
- Filtering and sorting are server-side fragment requests. Preferences that are
  only presentation (for example, the chosen sort) live in `localStorage`.

## JavaScript

- `app.js` holds context-agnostic helpers: `showToast`, `dismissToast`, and
  `confirmAction`.
- Feature scripts use event delegation and `data-action` attributes. New code
  does not use inline `onclick`.
- Put DOM hooks in `data-*` attributes; JavaScript and tests must not depend on
  styling class names.

## Testing

- `@WebMvcTest` covers pages, fragments, HTMX attributes, and toast headers.
- HtmlUnit covers small JavaScript behaviours with a minimal HTML harness.
- Assert that a page references local assets only and contains no CDN URLs.
