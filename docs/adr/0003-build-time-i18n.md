# ADR 0003 — Build-time i18n with @angular/localize

## Status
Accepted

## Context
The UI must be available in English and Spanish.

## Decision
Use Angular's built-in i18n (`@angular/localize`):

- Texts are marked in templates (`i18n="@@id"`) and code (`` $localize`:@@id:Text` ``) with **explicit ids**,
  so translations don't break when the English text changes.
- `npm run i18n:extract` writes `src/locale/messages.json` (English source). The Spanish translation lives in
  `src/locale/messages.es.json` (JSON format, easy to edit by hand).
- The production build produces one bundle per language (`dist/gep/browser/en`, `.../es`). nginx serves each under
  its own path, and switching language reloads the page under the other path.
- `i18nMissingTranslation: error` fails the build if a message has no translation; `npm run i18n:check` also reports
  obsolete keys.
- The backend never sends user-facing text: errors carry a stable `code` that the frontend translates.

## Alternatives considered
- **Runtime libraries (ngx-translate, Transloco)**: switch language without reloading, but they are third-party,
  add a runtime cost and lose compile-time checks. Built-in i18n is the official approach and the one to learn.
