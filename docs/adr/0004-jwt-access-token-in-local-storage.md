# ADR 0004 — Stateless JWT access token stored in localStorage

## Status
Accepted

## Context
The SPA needs to authenticate against a stateless REST API. Options range from server sessions with cookies to
access + refresh tokens. This project favours a simple, easy-to-follow setup.

## Decision
- `POST /api/auth/login` returns a JWT access token signed with HMAC-SHA256 (Spring Security OAuth2 Resource Server,
  `NimbusJwtEncoder` / `NimbusJwtDecoder`). Claims: `sub` (user id), `email`, `name`, `roles`.
- The token lasts 8 hours. **There is no refresh token**: when it expires the user logs in again.
- The backend is stateless (`SessionCreationPolicy.STATELESS`) and CSRF protection is disabled, because the token
  travels in the `Authorization` header and browsers never attach it automatically.
- Angular keeps the token in `localStorage` (the session survives reloads), adds it with a functional HTTP
  interceptor, and logs out on the token expiry time or on any 401.
- Roles are hierarchical (`ADMIN > MANAGER > EMPLOYEE`) through Spring Security's `RoleHierarchy`; the frontend
  mirrors it to decide what to show, but authorization is always enforced by the backend.

## Consequences and risks
- **XSS**: any script running in the page can read `localStorage` and steal the token. Mitigations: Angular escapes
  bindings by default, no `innerHTML` with user data, and a Content-Security-Policy in nginx ([ADR 0005](0005-container-images-and-nginx.md)).
  A more robust design keeps a short-lived access token in memory and a refresh token in an `HttpOnly`,
  `SameSite=Strict` cookie.
- **No revocation**: a stolen token is valid until it expires. Deactivating a user blocks new logins only.
- The HMAC secret (`GEP_JWT_SECRET`) must be at least 32 characters and come from the environment outside local
  development.
