# ADR-002: Equipment Status as a State Machine, Not a Free-Form Enum

## Status
Accepted

## Context
The obvious, lazy implementation of "update equipment status" is:
`equipment.setStatus(newStatus); save();` - any status to any other status,
no questions asked.

That's not how readiness actually works operationally. Equipment doesn't
jump from Decommissioned back to Fully Mission Capable. It doesn't go
straight from Not Mission Capable to Fully Mission Capable without passing
through a maintenance step. Modeling status as an unconstrained enum would
let the software represent states that can't happen in reality, which
means the software would be lying about what it's tracking.

## Decision
`EquipmentService` defines an explicit transition table
(`VALID_TRANSITIONS`) mapping each status to the set of statuses it's
legally allowed to move to. `updateStatus()` checks the requested transition
against this table before touching the database, and throws
`InvalidStatusTransitionException` (mapped to HTTP 409 Conflict) if the
transition isn't allowed.

Every *valid* transition is recorded twice:
1. As a `MaintenanceEvent` row (the operational record - what happened, who
   did it, what the notes were).
2. As an `AuditLog` row (the security/accountability record - that this
   actor performed this action on this resource at this time).

Every *rejected* transition writes neither - a rejected request never
touches the equipment record and never enters the maintenance history, only
returns an error to the caller.

## Consequences
- Adding a new status or changing what transitions are legal is a one-line
  change to `VALID_TRANSITIONS`, not a hunt through scattered `if`
  statements.
- The state machine is unit-testable in complete isolation from HTTP,
  security, or the database (see `EquipmentServiceTest`), which is what
  let me test the actual business rule directly instead of only testing
  "does the endpoint return 200."
- This is intentionally a simple in-memory transition table, appropriate for
  five statuses. If the domain grows more complex (e.g. approval workflows,
  multi-step maintenance state), a dedicated state machine library (like
  Spring Statemachine) would be the next step rather than growing this map
  further - noted in the roadmap.
