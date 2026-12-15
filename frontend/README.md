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
