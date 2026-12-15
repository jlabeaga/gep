# GEP frontend

Angular 22 application. See the [root README](../README.md) for how to run it.

```
src/app/
├── core/       singletons: generated API client, layout shell, theme, i18n, auth, interceptors, guards
├── shared/     reusable components, directives, pipes and validators
└── features/   one folder per business area, lazy loaded
```

| Script | Purpose |
|--------|---------|
| `npm start` / `npm run start:es` | dev server in English / Spanish (proxy `/api` → `localhost:8080`) |
| `npm test` | Vitest unit tests |
| `npm run e2e` | Playwright end-to-end tests |
| `npm run lint` | ESLint (angular-eslint) |
| `npm run generate:api` | regenerate the HTTP client from `../api/openapi.json` |
| `npm run i18n:check` | extract messages and check the Spanish translation |

## Loading data: three patterns

The app deliberately uses three ways of reading from the API, each where it fits best.

| Pattern | Where | Good for | Watch out |
|---------|-------|----------|-----------|
| `httpResource(() => url)` | `features/clients/client-list` | simple reads driven by signals; no subscribe/unsubscribe | takes a URL, so it bypasses the generated client (only its types are reused) |
| `rxResource({ params, stream })` | `features/catalogs/catalog-page`, `client-dialog` | the same signal API (`value`, `isLoading`, `error`, `reload`) over any Observable, e.g. a generated service method | `params` must change for a reload; call `reload()` after writes |
| RxJS pipeline (`debounceTime` + `switchMap`) | employee search (phase 3) | user input that fires many requests: debounce, cancel stale ones, combine streams | more code; convert to a signal with `toSignal` for the template |

Writes (create, update, delete) stay plain Observables from the generated client: they are
commands triggered by the user, not state that the template reads.

### Testing resources

A resource registers its request as a *pending task*, so `fixture.whenStable()` waits for it to
finish. While a request is unanswered, use `TestBed.tick()` to run the effects that start it,
`HttpTestingController.expectOne(...).flush(...)` to answer it, and only then `whenStable()`
(see `catalog-page.spec.ts`).
