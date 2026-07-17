# ADR-001: RBAC and Security Design

## Status
Accepted

## Context
ReadyTrack tracks equipment readiness and maintenance history for military
units. Two things make security non-negotiable here rather than a nice-to-have:

1. Different roles need genuinely different capabilities, not just different
   UI views. An Operator should never be able to silently mark equipment as
   Fully Mission Capable. A Commander needs read access across units but has
   no operational reason to edit records directly.
2. Every status change needs to be attributable to a specific person, at a
   specific time - this is what makes the system trustworthy for readiness
   reporting.

## Decision

**Stateless JWT authentication.** No server-side session state. Each request
carries a signed token; the server validates the signature and expiration on
every call. This keeps the API horizontally scalable (no session affinity
needed) and matches how most modern API-first backends are built.

**Role-based access control at two layers:**
- **URL-level** (`SecurityConfig`) for coarse rules - e.g. `/api/admin/**`
  requires `ADMIN`, `/api/reports/**` requires `COMMANDER` or `ADMIN`.
- **Method-level** (`@PreAuthorize` in service classes) for fine-grained
  business rules - e.g. only `MAINTAINER` or `ADMIN` can call
  `updateStatus()`, regardless of which URL fronts it. This matters because
  business rules should live with business logic, not be reconstructed from
  URL patterns.

**Passwords hashed with BCrypt, cost factor 12** (Spring Security's default
is 10). This is a deliberate tradeoff: higher cost factor means slower
hashing, which is exactly the point - it raises the cost of offline
brute-force attempts against a stolen hash. 12 was chosen as a reasonable
balance between login latency and attack resistance for this threat model.

**Generic authentication error messages.** `AuthService.login()` and
`GlobalExceptionHandler` deliberately return the same "Invalid username or
password" message whether the username doesn't exist or the password is
wrong. Distinguishing between the two lets an attacker enumerate valid
usernames - a small leak that's easy to avoid.

**Every status change and login attempt is written to an append-only
AuditLog table.** `AuditService` only ever inserts rows. Nothing in the
codebase updates or deletes an AuditLog row. This is what makes the audit
trail meaningful - if it could be edited, it wouldn't be evidence of
anything.

## Consequences

- Method-level security means authorization logic is co-located with the
  code it protects, which is easier to reason about but requires discipline
  to keep `@PreAuthorize` annotations from drifting out of sync with actual
  business rules. Mitigation: EquipmentServiceTest exercises the state
  machine directly; a future iteration should add `@WithMockUser`-based
  integration tests specifically for authorization boundaries (see roadmap).
- JWTs can't be revoked before expiration without an additional denylist
  mechanism. Chose a short 1-hour expiration as a mitigation for v1; a
  refresh-token flow is on the roadmap.
