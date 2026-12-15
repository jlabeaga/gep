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

### Input ports are implicit
There are no `XxxUseCase` interfaces: the input (driving) port of each feature is the public API of its
application service (`TimesheetService`, `EmployeeService`...), and controllers depend on that class.

The two sides of the hexagon are not symmetric:
- **Output ports need an interface.** Without `EmployeeRepository` the application would depend on JPA; the
  interface inverts the dependency so the persistence adapter points inwards.
- **Input ports do not.** A controller already depends inwards on the service, so there is nothing to invert.
  The port still exists as a contract (the service's public methods); a Java interface would only restate it.

One interface per service, each with a single implementation, would add ceremony without changing the dependency
direction. Controller tests are not affected either: `@MockitoBean` replaces a class as easily as an interface.
The price is that the boundary is implicit, so every public method of a service is callable by any controller.
Services are kept small, one per aggregate or feature, to keep that boundary readable.

Other consequences:
- JPA entities are separate from domain objects and mapped with MapStruct. This costs some mapping code, but the domain
  stays free of annotations, lazy-loading proxies and persistence-driven setters.
- Pagination uses our own `PageQuery`/`PageResult`; adapters translate to Spring Data `Pageable`.
- Reports are a read model: a query port implemented with SQL projections, not by loading aggregates.

## Alternatives considered
- **Multi-module Maven** (`domain`, `application`, `infrastructure` modules): the compiler would enforce the
  boundaries, but the build and IDE setup get heavier. ArchUnit gives the same guarantee with less ceremony.
- **Explicit input ports**: one interface per use case in `application/<feature>/port/in` (`SubmitTimesheetUseCase`,
  `ApproveTimesheetUseCase`...), with an ArchUnit rule forbidding controllers to use services directly. The boundary
  becomes explicit and each controller sees only what it needs (interface segregation). Worth it when there are several
  delivery adapters (REST, messaging, CLI) or many teams; here it would mean dozens of single-implementation interfaces.
- **Layered architecture with JPA entities as the domain model**: less code, but business rules end up coupled to
  the persistence model.
