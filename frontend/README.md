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
| `httpResource(() => ({ url, params }))` + `debouncedSignal` | `features/projects/project-list` | the same search-as-you-type as the employee list, with signals only: the debounced signal changes the params and the resource cancels the previous request | debouncing lives in `shared/signals.ts` (a `toObservable` → `debounceTime` → `toSignal` bridge) |
| RxJS pipeline (`debounceTime` + `switchMap`) | `features/employees/employee-list` | user input that fires many requests: debounce, cancel stale ones, combine streams | more code; convert to a signal with `toSignal` for the template |

Writes (create, update, delete) stay plain Observables from the generated client: they are
commands triggered by the user, not state that the template reads.

### Testing resources

A resource registers its request as a *pending task*, so `fixture.whenStable()` waits for it to
finish. While a request is unanswered, use `TestBed.tick()` to run the effects that start it,
`HttpTestingController.expectOne(...).flush(...)` to answer it, and only then `whenStable()`
(see `catalog-page.spec.ts`).

## Reusable form controls (ControlValueAccessor)

`shared/autocomplete/entity-autocomplete.ts` is a Material autocomplete that behaves like any
other form control: `<gep-entity-autocomplete formControlName="employeeId" [lookup]="employeeLookup" />`.
The form only sees the selected id; what the user types is the component's own state.

- It implements `ControlValueAccessor` (`writeValue`, `registerOnChange`, `registerOnTouched`,
  `setDisabledState`) and, instead of providing `NG_VALUE_ACCESSOR`, injects its own `NgControl`
  and registers itself. That gives it the outer control's validity, so it can show `required`
  errors inside its `mat-form-field`.
- What to search is injected as an `EntityLookup` (`search(text)` and `resolve(id)`), e.g.
  `features/employees/employee-lookup.ts`. The same component can pick projects or clients.
- `entity-autocomplete.spec.ts` tests it through a host component with a real `FormControl`, the
  way it's used.

## Dynamic forms (FormArray)

`features/projects/project-form` edits the hourly rates as a table backed by a `FormArray` of
`FormGroup`s: rows are added and removed at runtime, each row has its own validators, and a
validator on the array checks a rule across rows (a job role only once). Its values become a
signal (`toSignal(valueChanges)`) so `computed` can derive the average rate and the roles still
missing while the user types.

## The weekly timesheet grid

`features/timesheets/my-timesheet` is the most complex form of the app:

- **Nested FormArrays**: the rows are a `FormArray` of lines, and each line has a `FormArray` of
  7 cells (Monday to Sunday). Rows are added from a menu (assigned projects, activities, vacation)
  and removed at runtime.
- **Validators at each level**: every cell checks its own value (0 to 12, half hours), and a
  validator on the array of lines checks a rule that no single cell can see: at most 12 hours per
  day across all lines (`hours.validators.ts`).
- **Totals with signals**: `toSignal(lines.valueChanges)` turns the form value into a signal;
  totals per row, per day and per week are `computed` from it and update while typing.
- **Query parameters as inputs**: `?week=2026-12-14` arrives as the `week` input
  (`withComponentInputBinding`), and the week shown is `computed` from it.
- **Guards on query parameter changes**: moving to another week only changes `?week=`, which
  doesn't run `canDeactivate` by default. The route sets
  `runGuardsAndResolvers: 'paramsOrQueryParamsChange'` so unsaved hours are not lost silently.
- **Save then submit**: `persist()` saves pending changes (or reuses the stored week) and
  `switchMap` submits with the version the save returned.

## Dashboard state with signals

`core/dashboard/dashboard.store.ts` keeps the dashboard counters in `signal`s, with `computed`
values for the numbers the menu shows (weeks to submit, timesheets pending approval):

- An `effect` on `auth.isAuthenticated()` loads the counters after login and clears them after
  logout, so no component has to remember to do it.
- Pages that change a timesheet call `dashboard.refresh()`. The menu badges and the home page
  read the same signals, so they update without reloading the page.
- In tests the store is replaced by an object of plain signals: components only read them.

## Charts and reports

- `shared/chart/bar-chart` wraps Chart.js in a component with signal inputs. `afterRenderEffect`
  (re)creates the chart once the `<canvas>` is in the DOM, and `DestroyRef` destroys it.
- Colours follow the theme: the config is `computed` from `ThemeService.darkMode()`, and the
  Material tokens are resolved to plain `rgb()` values before they reach the canvas.
- Each kind of hours keeps its colour in every chart (projects, activities, vacation), and every
  chart can be switched to a table: the numbers never depend on colour alone.
- jsdom has no canvas: specs swap the chart for `BarChartStub` with
  `TestBed.overrideComponent(..., { remove: { imports: [BarChart] }, add: { imports: [BarChartStub] } })`.
- `features/reports` keeps the period in the page and passes it to each tab as inputs. A
  `computed` with a custom `equal` avoids reloading the reports when the dates don't change.
- `shared/csv.ts` builds RFC 4180 CSV (with a BOM so Excel reads accents) and downloads it from a
  `Blob`.
- On the backend the reports skip JPA: `JdbcReportQueries` runs SQL aggregates with `JdbcClient`
  and maps the rows to records (read side vs. write side).
