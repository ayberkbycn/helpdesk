# TDD Cycles - HD-14 - Manager dashboard (US-12)

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-15 (changed by CHG-01), US-12 (acceptance criteria 1, 2 and 3) / HD-14
- **Date:** 2026-12-28

## Test description (documented cycle)

The dashboard needs the number of tickets closed in the last 7 days, but the closing time was not stored. A
resolved ticket is confirmed on Monday 2026-12-21 at 10:00; afterwards the ticket must know that moment.
Test: `TicketConfirmTest.confirmRecordsTheClosingTime`.

## RED

- **Commit / tag:** `tdd/HD-14-red` -> [84bc30e](https://github.com/ayberkbycn/helpdesk/commit/84bc30e)
- **Failure output (saved in `docs/tdd/HD-14-red-output.txt`):**

```text
[ERROR]   TicketConfirmTest.confirmRecordsTheClosingTime:94 expected: <2026-12-21T07:00:00Z> but was: <null>
[ERROR] Tests run: 7, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The skeleton (63449f2) added the column (`V4__add_closed_at.sql`), the field and the clock parameter of
  `confirm`; the full run with the database passed with it (175 tests, 0 skipped,
  `HD-14-skeleton-output.txt`). Only `getClosedAt()` still returned null. The expected time is printed in UTC,
  three hours behind Istanbul.

## GREEN

- **Commit:** [c3db59b](https://github.com/ayberkbycn/helpdesk/commit/c3db59b)
- **What was implemented:** `confirm(actor, clock)` stores `closedAt = clock.instant()` when the ticket becomes
  Closed; `getClosedAt()` returns it.
- **Passing output:** `mvn test -Dtest=TicketConfirmTest`: 7 tests, 0 failures (`HD-14-green-output.txt`).
  CI: checks of the pull request.

## REFACTOR

No separate refactoring commit.

## All cycles on this branch

Only the named test class was run in each step, except for the skeletons and the last step.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 63449f2 | `V4__add_closed_at.sql` (nullable column), field `closedAt`, `getClosedAt()` returns null, `confirm(actor, clock)` (14 calls in seven domain test classes and `TicketService` updated). Full run: 175 tests pass, 0 skipped |
| RED 1 | 84bc30e | Closing time: `expected: <2026-12-21T07:00:00Z> but was: <null>` (7 tests, 1 failure) |
| GREEN 1 | c3db59b | `confirm` stores the closing time (7 pass) |
| Skeleton | 82aed7d | Record `Dashboard` with `of(tickets, clock)` returning empty counts. Full run: 176 pass, 0 skipped |
| RED 2 | f3d4463 | Open tickets per technician: `expected: <{tech2=1, tech1=3}> but was: <{}>` (1 test, 1 failure) |
| GREEN 2 | 2de152f | Assigned, In Progress and Reopened tickets grouped by assignee name (1 pass) |
| RED 3 | e56719d | Overdue, escalated and closed in the last 7 days: two tests, `expected: <2> but was: <0>` each (3 tests, 2 failures) |
| GREEN 3 | e349d35 | Counts with `isOverdue(clock)`, `isEscalated(clock)` and the closing time after now minus 7 days (3 pass) |
| Skeleton | 37b7d1b | `Dashboard.of(viewer, tickets, clock)` without a role check. Full run: 179 pass, 0 skipped |
| RED 4 | 6e2714c | Technician, requester and no user open the dashboard: `Expected UnauthorizedActionException to be thrown, but nothing was thrown` (5 tests, 1 failure; the manager test passed as a guard) |
| GREEN 4 | 7e6924a | Only the manager; everyone else is unauthorized (5 pass) |
| API RED | 2fca2a8 | `TicketDashboardApiTest`: 3 tests, 3 failures, `Status expected:<200> but was:<400>` (the path was read as a ticket ID) |
| API GREEN | b175da4 | `GET /api/tickets/dashboard`, `TicketService.dashboard`, `DashboardResponse` (3 pass) |
| Full run | this commit | `mvn verify` with the database: 184 tests, 0 failures, 0 errors, 0 skipped (`HD-14-full-output.txt`) |

The API part is recorded in `docs/quality/api-tests.md` (Part 10).

## Regression

No rule was changed. The signature of `confirm` changed (it takes the clock), so 14 calls in existing domain
tests got the extra argument `TicketFixtures.CLOCK`; no assertion changed. The full run has 184 tests: the 175
before HD-14 and 9 new ones (one in `TicketConfirmTest`, five in `DashboardTest`, three in
`TicketDashboardApiTest`).

## Scope and interpretation

- Open tickets per technician lists only technicians with at least one Assigned, In Progress or Reopened ticket;
  a technician with no open ticket does not appear (the domain has no list of technicians).
- "Closed in the last 7 days" means closed after the moment exactly 7 × 24 hours before the request and not after
  the request. A ticket closed exactly 7 days ago is not counted.
- Overdue and escalated are counted with the existing rules (SR-12, SR-17) at the time of the request.
- Tickets closed before V4 have no closing time and are not counted (no backfill); in the course database this
  affects only test data.
- Nothing of the dashboard is stored; it is calculated from all tickets on every request. Its response time is
  part of the NFR-01 measurement.

## Notes

Tests, production code, the migration and this record were written by Claude (Anthropic) directly into the files;
Kaan ran every step on his computer, compared the outputs with the expected ones and made the commits. See
`docs/process/ai-usage-log.md`.
