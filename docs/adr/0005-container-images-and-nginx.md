# ADR 0005 — Container images: layered Spring Boot jar and nginx in front of the SPA

## Status
Accepted

## Context
The whole application has to start with one command (`docker compose --profile app up`) and look
like a real deployment: no dev server, both languages available, and the API reachable from the
browser without CORS configuration.

## Decision
- **Backend image** (`backend/Dockerfile`): three stages. Maven builds the jar (with a BuildKit
  cache for `~/.m2`; tests run in CI, not in the image build). Then `java -Djarmode=tools ... extract --layers`
  splits it into dependency and application layers, which are copied in that order onto
  `eclipse-temurin:25-jre`. A code change only rebuilds and pushes the last, small layer.
  The process runs as a non-root user, and `-XX:MaxRAMPercentage` sizes the heap from the container limit.
- **Frontend image** (`frontend/Dockerfile`): Node builds both locales (`/en/`, `/es/`) and nginx
  serves them:
  - `/` redirects to the language preferred by the browser (`Accept-Language`).
  - Unknown paths under a language prefix get that build's `index.html` (Angular routes).
  - Hashed assets are cached for a year; `index.html` is always revalidated.
  - `/api/` is proxied to the backend container, so the browser talks to one origin and the
    backend publishes no port.
- **Security headers** in nginx, including a Content-Security-Policy with `script-src 'self'`. Angular's
  critical CSS inlining (`optimization.styles.inlineCritical`) is turned off because it adds an
  inline `onload` script that such a policy blocks. Inline styles stay allowed: Angular component
  styles and Chart.js need them.
- **Healthchecks** gate the start order: PostgreSQL → backend (actuator health) → frontend. The JRE image
  has no curl or wget, so the backend check uses bash's `/dev/tcp` instead of adding a package.

## Consequences
- The demo stack uses a default JWT secret so it starts without setup; any shared environment must
  set `GEP_JWT_SECRET`.
- Turning off critical CSS inlining costs a little first-paint time. Angular's `autoCsp` (hash-based
  CSP for inline scripts) would keep it, at the cost of a policy that changes with every build.
- Startup could be faster with an AOT cache training run (Java 25), but that run starts the
  application context, which needs a database during the image build. It was left out.
