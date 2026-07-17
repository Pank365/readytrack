# ReadyTrack

**Secure Equipment Readiness & Maintenance Tracking System**

A backend system modeling the equipment readiness and maintenance
workflow used in military maintenance operations, built as a properly
engineered, secured, and audited web application rather than a class
CRUD exercise.

Built by Richard Pinkham — U.S. Army veteran, Patriot Missile Operator/
Maintainer, and Software Engineer.

## Why this project exists

Most portfolio projects are generic (todo apps, blogs). This one models a
domain I actually operated in: tracking whether equipment is mission-ready,
who touched it, and when — with the accountability that real operational
environments require. The goal is to demonstrate:

- **Real domain modeling** — an equipment status state machine that
  reflects how readiness actually transitions (see `docs/ADR-002`), not a
  free-form enum.
- **Security as a first-class concern** — JWT auth, role-based access
  control enforced at both the URL and method level, BCrypt password
  hashing, and an append-only audit trail (see `docs/ADR-001`).
- **Engineering judgment, documented** — the `docs/` folder contains
  Architecture Decision Records explaining *why*, not just *what*.

## Tech stack

- **Java 21 / Spring Boot 3** — REST API, layered architecture
  (controller → service → repository)
- **Spring Security + JWT** (jjwt) — stateless authentication, RBAC
- **Spring Data JPA** — H2 for zero-config local dev, PostgreSQL profile
  for production-like persistence
- **JUnit 5 + Mockito** — unit tests on business logic, not padding
- **springdoc-openapi** — auto-generated Swagger UI for exploring the API

## Roles

| Role | Can do |
|---|---|
| `OPERATOR` | View equipment/readiness for their unit |
| `MAINTAINER` | Everything Operator can, plus update equipment status and log maintenance |
| `COMMANDER` | Read access across units, readiness reports |
| `ADMIN` | Full read/write, manage users and units |

## Running locally

Requires JDK 21 and Maven.

```bash
mvn spring-boot:run
```

This starts the app on `http://localhost:8080` with an in-memory H2
database, seeded with demo data on startup:

- `admin / ChangeMe123!` (ADMIN)
- `maintainer1 / ChangeMe123!` (MAINTAINER)
- `commander1 / ChangeMe123!` (COMMANDER)

Explore the API at `http://localhost:8080/swagger-ui.html`.

### Try it end to end

```bash
# 1. Log in
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"maintainer1","password":"ChangeMe123!"}'

# -> copy the returned token

# 2. View equipment for unit 1
curl http://localhost:8080/api/equipment/unit/1 \
  -H "Authorization: Bearer <token>"

# 3. Update equipment status (valid transition)
curl -X PATCH http://localhost:8080/api/equipment/1/status \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"SCHEDULED_MAINTENANCE","notes":"Routine PM"}'

# 4. Try an invalid transition and watch it get rejected with 409
curl -X PATCH http://localhost:8080/api/equipment/1/status \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{"newStatus":"DECOMMISSIONED","notes":"Skipping steps"}'
```

### Running against PostgreSQL

```bash
# with a local Postgres running and a `readytrack` database created:
mvn spring-boot:run -Dspring-boot.run.profiles=postgres \
  -DDB_USER=readytrack -DDB_PASSWORD=yourpassword
```

### Running tests

```bash
mvn test
```

`EquipmentServiceTest` exercises the status state machine directly —
valid transitions succeed and are recorded, invalid transitions are
rejected and leave no trace in the maintenance or audit history.

## Project structure

```
src/main/java/com/pinkham/readytrack/
├── config/       # Security config, JWT filter, dev data seeder
├── controller/   # REST endpoints
├── dto/          # Request/response records
├── exception/    # Custom exceptions + global handler
├── model/        # JPA entities
├── repository/   # Spring Data repositories
└── service/      # Business logic (this is where the real engineering lives)

docs/             # Architecture Decision Records
```

## Roadmap

This is being built incrementally over several weeks. Current state and
what's next, roughly in priority order:

- [x] Core domain model (Unit, Equipment, User, MaintenanceEvent, AuditLog)
- [x] JWT auth + RBAC (URL and method level)
- [x] Equipment status state machine with validated transitions
- [x] Audit logging on status changes and login attempts
- [x] Unit tests on state machine business logic
- [ ] Readiness report endpoint (aggregate status counts per unit, for Commander role)
- [ ] Maintenance event history endpoint (`GET /api/equipment/{id}/history`)
- [ ] Integration tests with `@WithMockUser` specifically testing authorization boundaries (not just business logic)
- [ ] Flyway migrations instead of `ddl-auto` (needed before this touches real data)
- [ ] Refresh-token flow so JWTs can be short-lived without re-login friction
- [ ] Simple React/Angular frontend: login, equipment dashboard, status update form, readiness report view
- [ ] GitHub Actions CI running `mvn test` on every push
- [ ] Deploy live demo (Render/Railway + managed Postgres)
- [ ] Rate limiting on `/api/auth/login` to slow brute-force attempts

## Design decisions

See `docs/` for full write-ups:
- [ADR-001: RBAC and Security Design](docs/ADR-001-rbac-and-security-design.md)
- [ADR-002: Equipment Status as a State Machine](docs/ADR-002-status-state-machine.md)
