# ADR 0002 — Angular HTTP client generated from the OpenAPI contract

## Status
Accepted

## Context
Hand-written Angular services duplicate the backend DTOs as TypeScript interfaces, and the two drift apart silently.

## Decision
- The backend publishes its OpenAPI document with springdoc.
- `OpenApiContractTest` stores it in `api/openapi.json` and works like a snapshot test: if the API changed,
  it rewrites the file and fails once, so every contract change is reviewed in the diff.
- The frontend generates its client with `openapi-generator` (`typescript-angular`) via `npm run generate:api`,
  into `src/app/core/api`. The generated code is committed, so it can be read and reviewed.
- CI regenerates the client and fails if it differs from the committed one.

Generated services use Angular's `HttpClient`, so interceptors (auth, errors, loading) apply to them.
Feature code wraps them in small feature services or stores when it needs extra logic (caching, signals, mapping).

## Consequences
- Compile-time errors in Angular when the API changes in an incompatible way.
- A Java runtime is needed to generate the client (openapi-generator is a Java tool).
- Server-side annotations (`@Schema`, `@Operation`) matter: they shape the generated TypeScript.
