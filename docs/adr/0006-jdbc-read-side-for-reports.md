# ADR 0006 — Reports read the database with SQL (JdbcClient), not with JPA entities

## Status
Accepted

## Context
Reports and dashboard counters aggregate thousands of timesheet entries (sums per project, client,
department or week, filtered by status and period). Loading entities and adding them up in Java
would read far more data than needed, and JPQL is awkward for conditional aggregates.

## Decision
- The domain defines a read port, `ReportQueries`, returning small records (`HoursRow`,
  `ProfitabilityRow`, `WeekHours`). The application service (`ReportService`) validates the period
  and fills gaps (weeks without hours become zeros).
- The adapter `JdbcReportQueries` implements it with `JdbcClient` and explicit SQL:
  `sum(...) filter (where ...)` splits project, activity and vacation hours in one pass, and the
  rows map to records by column name (`.query(Record.class)`).
- Only approved and invoiced weeks count. Amounts use the rate and cost snapshot frozen when each
  week was approved, so later rate changes don't rewrite past reports.
- The write side (timesheets, projects, employees) keeps using JPA aggregates.

## Consequences
- The SQL is PostgreSQL specific (`filter`, casts). It is tested against a real PostgreSQL with
  Testcontainers (`JdbcReportQueriesTest`) and end to end with Cucumber (`reports.feature`).
- The hexagonal rules still hold: the domain only knows the port; ArchUnit checks it.
- Schema changes must be reflected in two places (entities and report SQL); the tests catch mismatches.
