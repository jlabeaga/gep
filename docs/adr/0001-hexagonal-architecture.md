# ADR 0001 — Hexagonal architecture in a single Maven module

## Status
Accepted

## Context
The backend must show a clean separation between business rules and technology, and stay simple
enough to navigate as a learning reference.

## Decision
One Maven module with three top-level packages:

- `domain`: entities, value objects, domain services and **ports** (interfaces such as `EmployeeRepository`).
  Plain Java: no Spring, JPA, Jackson or Bean Validation.
- `application`: use cases. They orchestrate the domain, define transactions and depend only on ports.
  Spring stereotypes (`@Service`, `@Transactional`) are allowed here as a pragmatic trade-off; web and
  persistence APIs are not.
- `infrastructure`: **adapters**. `rest` (controllers, DTOs), `persistence` (JPA entities, Spring Data
  repositories implementing the ports), `security`, `config`.

The rules are enforced by `HexagonalArchitectureTest` (ArchUnit), so a wrong import breaks the build.

Other consequences:
- JPA entities are separate from domain objects and mapped with MapStruct. This costs some mapping code, but the domain
  stays free of annotations, lazy-loading proxies and persistence-driven setters.
- Pagination uses our own `PageQuery`/`PageResult`; adapters translate to Spring Data `Pageable`.
- Reports are a read model: a query port implemented with SQL projections, not by loading aggregates.

## Alternatives considered
- **Multi-module Maven** (`domain`, `application`, `infrastructure` modules): the compiler would enforce the
  boundaries, but the build and IDE setup get heavier. ArchUnit gives the same guarantee with less ceremony.
- **Layered architecture with JPA entities as the domain model**: less code, but business rules end up coupled to
  the persistence model.
