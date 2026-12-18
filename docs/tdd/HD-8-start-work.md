# TDD Cycles - HD-8 - The assigned technician starts work

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-06, US-06 (acceptance criteria 1-2), DT-1 row 3 / HD-8
- **Date:** 2026-12-18

## Test description (documented cycle)

When the assigned technician starts work on an Assigned ticket, the ticket becomes In Progress.
Test: `TicketStartWorkTest.assignedTechnicianStartsWork`.

## RED

- **Commit / tag:** `tdd/HD-8-red` -> [ff3ef9f](https://github.com/ayberkbycn/helpdesk/commit/ff3ef9f)
- **Failure output (saved in `docs/tdd/HD-8-red-output.txt`):**

```text
[ERROR]   TicketStartWorkTest.assignedTechnicianStartsWork:25 expected: <IN_PROGRESS> but was: <ASSIGNED>
[ERROR] Tests run: 18, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the 17 existing tests passed. `Ticket.startWork` existed only as an empty skeleton
  method, so the ticket stayed Assigned.

## GREEN

- **Commit:** [f649f1e](https://github.com/ayberkbycn/helpdesk/commit/f649f1e)
- **What was implemented:** `startWork` sets the status to In Progress. Who may start work and in which
  status were left for the next cycles.
- **Passing output / CI run:** local `mvn test`: `Tests run: 18, Failures: 0, Errors: 0` (saved in
  `docs/tdd/HD-8-green-output.txt`). CI: checks of the HD-8 pull request.

## REFACTOR

None. `startWork` consists of two guard clauses and one assignment. No duplication was found.

## All cycles on this branch

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | a896f7f | Empty `Ticket.startWork(actor)` |
| RED 1 | ff3ef9f | Assigned technician starts work: `expected: <IN_PROGRESS> but was: <ASSIGNED>` (18 tests, 1 failure) |
| GREEN 1 | f649f1e | Status set to In Progress (18 pass) |
| RED 2 | 0017411 | Another technician, or the manager, starts work: `UnauthorizedActionException` expected, nothing thrown (20 tests, 2 failures) |
| GREEN 2 | 88be089 | The actor must be the assignee (20 pass) |
| RED 3 | 7fb16dd | New ticket: `InvalidStatusTransitionException` expected but `UnauthorizedActionException` thrown; second start: nothing thrown (22 tests, 2 failures) |
| GREEN 3 | 782c4ea | Status must be Assigned, checked before the actor (22 pass) |

## Scope and interpretation

- Delivers US-06 criteria 1-2 and SR-06.
- The status is checked before the actor, so a ticket that cannot be started is rejected with
  `InvalidStatusTransitionException` whoever asks.
- "Only the assigned technician" was read as the same user as the assignee, not any user with the role
  TECHNICIAN. The manager cannot start work either.
- Not covered: Reopened -> In Progress (DT-1 row 7, assumption A4). `startWork` rejects a Reopened ticket
  until reopening exists (HD-11). A null actor ends in a NullPointerException (tracked in HD-22).

## Notes

- The skeleton, the tests and the production code were drafted with AI assistance (Claude).
  This is logged in `docs/process/ai-usage-log.md`.
  The member ran every step on his own machine and made the commits.
