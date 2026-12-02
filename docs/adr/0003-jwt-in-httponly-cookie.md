# ADR 0003: Stateless JWT Authentication in an HttpOnly Cookie

- **Status:** Accepted
- **Date:** 2026-12-03

## Context

Perfume Advisor needs multi-user authentication where a React SPA communicates with a Spring Boot REST API. We need a stateless authentication mechanism that:

- Works cleanly across horizontally scalable or sleeping free-tier backend instances (Render) without server-side session storage.
- Protects the access token from Cross-Site Scripting (XSS) exfiltration.
- Integrates with Spring Security's standard OAuth2 Resource Server JWT support.

## Decision

Store an **HS256-signed JWT** inside an **`HttpOnly` cookie** named `access_token` with a **24-hour** lifetime:

- Signed using `NimbusJwtEncoder` and verified using `NimbusJwtDecoder` (`spring-boot-starter-security-oauth2-resource-server`) with an `HmacSHA256` secret loaded from `JWT_SECRET` (minimum 32 bytes; application fails fast at startup if missing outside tests).
- A custom `CookieBearerTokenResolver` extracts the token from the `access_token` cookie instead of an `Authorization: Bearer` header.
- Cookie attributes: `HttpOnly`, `SameSite=Lax`, `Path=/`, and `Secure` controlled by config (`false` in `dev`, `true` in `prod`).
- Because browsers automatically attach cookies to requests, **SPA Double-Submit Cookie CSRF protection** (`CookieCsrfTokenRepository` + `SpaCsrfTokenRequestHandler` via Spring Security 7's `.csrf(csrf -> csrf.spa())`) is enabled for authenticated state-changing endpoints (such as `/api/v1/auth/logout`), while `/api/v1/auth/register` and `/api/v1/auth/login` are exempted as unauthenticated entry points.

## Consequences

- **Positive:**
  - JavaScript cannot read the JWT (`HttpOnly`), mitigating token theft via XSS.
  - Stateless verification requires no database or Redis lookup on every API request.
  - Standard Spring Security `Jwt` principal and `@AuthenticationPrincipal Jwt` work out of the box.
- **Known Limitations (Negative):**
  - **No server-side revocation:** Logging out clears the cookie on the client, and an issued token remains valid until its **24-hour** expiration if copied before logout. (A token denylist or short-lived access + refresh token rotation can be added later if needed.)
  - **24-hour fixed lifetime:** Users must log in again after 24 hours; there is no silent refresh token flow in v1.
  - **CSRF awareness:** Cookie-based auth requires sending the `X-XSRF-TOKEN` header alongside the `XSRF-TOKEN` cookie on state-changing requests.
