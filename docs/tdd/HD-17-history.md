# TDD Cycles - HD-17 - Status history (US-14)

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-16, US-14 (acceptance criteria 1 and 2) / HD-17
- **Date:** 2026-12-29

## Test description (documented cycle)

A ticket is created by the requester (2026-12-18 12:00 Istanbul time) and assigned by the manager on Monday
2026-12-21 at 10:00. Afterwards its history must hold two entries in this order: (no status → New, Requester,
creation time) and (New → Assigned, Manager, 10:00).
Test: `TicketHistoryTest.creationAndAssignmentAreRecorded`.

## RED

- **Commit / tag:** `tdd/HD-17-red` -> [8d0f75b](https://github.com/ayberkbycn/helpdesk/commit/8d0f75b)
- **Failure output (saved in `docs/tdd/HD-17-red-output.txt`):**

```text
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
expected: <[StatusChange[fromStatus=null, toStatus=NEW, changedBy=Requester, changedAt=2026-12-18T09:00:00Z],
StatusChange[fromStatus=NEW, toStatus=ASSIGNED, changedBy=Manager, changedAt=2026-12-21T07:00:00Z]]> but was: <[]>
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The skeleton (39d270c) added the table (`V5__create_ticket_status_change.sql`), the record `StatusChange`, the
  history field and the clock parameter of `assign`, `startWork`, `reopen`, `cancel` and `changeStatus`; the
  full run with the database passed with it (190 tests, 0 skipped, `HD-17-skeleton-output.txt`).
  `getHistory()` still returned an empty list.

## GREEN

- **Commit:** [6a8af72](https://github.com/ayberkbycn/helpdesk/commit/6a8af72)
- **What was implemented:** `Ticket.create` records the creation; a private `changeTo(target, user, clock)`
  records the change and sets the status, and `assign` uses it; `getHistory()` returns an unmodifiable copy.
- **Passing output:** `mvn clean test -Dtest=TicketHistoryTest`: 1 test, 0 failures (`HD-17-green-output.txt`).
  CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. GREEN 2 replaced every remaining `this.status = ...` by `changeTo`, so the status
is now set in one place only.

## All cycles on this branch

Every step was run with `mvn clean test`, so all sources were compiled again (see "Notes" for why).

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 39d270c | V5 table, `StatusChange`, history field, `getHistory()` empty; clock added to five methods (111 calls in the domain tests, `TicketPersistenceTest` and `TicketService`). Full run: 190 pass, 0 skipped |
| RED 1 | 8d0f75b | Creation and assignment: `... but was: <[]>` (1 test, 1 failure) |
| GREEN 1 | 6a8af72 | Creation and assignment recorded (1 pass) |
| RED 2 | 8f96bde | Whole workflow in time order (assign, start, resolve, reopen, start, resolve, confirm), cancel, auto-close and generic change: 5 tests, 4 failures |
| GREEN 2 | f85e34c | `startWork`, `resolve`, `confirm`, `reopen`, `cancel`, `autoClose` and `changeStatus` record their change; automatic close and generic change as user `system`. `TicketService.confirm` got `@Transactional` (5 pass) |
| Guard tests | cd1cf1d | Passed on the first run: a rejected request adds no history; a reassignment (CHG-02) is recorded; the history cannot be changed from outside; `TicketPersistenceTest.statusHistoryIsReadBackInOrder` reads three entries back from PostgreSQL in order. `TicketHistoryTest` 8 and `TicketPersistenceTest` 5 pass |
| API RED | 2d532dd | `TicketHistoryApiTest`: 2 tests, 2 failures, `Status expected:<200> but was:<404>` and `expected:<403> but was:<404>` (no endpoint) |
| API GREEN | 8e5764d | `GET /api/tickets/{id}/history`, `TicketService.history`, `StatusChangeResponse` (2 pass) |
| Full run | this commit | `mvn clean verify` with the database: 201 tests, 0 failures, 0 errors, 0 skipped (`HD-17-full-output.txt`) |

The API part is recorded in `docs/quality/api-tests.md` (Part 11).

## Regression

No rule was changed. Five method signatures changed (they take the clock), so 111 existing calls in tests got the
extra argument; no assertion changed. The full run has 201 tests: the 190 before HD-17 and 11 new ones (eight in
`TicketHistoryTest`, one in `TicketPersistenceTest`, two in `TicketHistoryApiTest`).

## Scope and interpretation

- The creation is the first entry (no previous status). Every later status change is one entry: previous
  status, new status, user name, time.
- A reassignment (CHG-02) is a change from the current status to Assigned and is recorded like the first
  assignment. Setting the priority is not a status change and is not recorded.
- The automatic close (SR-13) and the generic `changeStatus` (used only in tests) record the user `system`.
- A rejected request changes nothing, so it records nothing.
- The history is visible to the same users as the ticket (a requester only for their own tickets). It is loaded
  only when it is read; `spring.jpa.open-in-view` is off, so `TicketService.history` reads it inside its
  transaction, and `TicketService.confirm`, which now changes the history, got the `@Transactional` the other
  changing methods already had.
- Tickets created before V5 have no history rows (no backfill); in the course database this affects only test
  data.

## Notes

- A first attempt of the steps after the skeleton was discarded on 2026-12-29 before anything was pushed. The
  prepared files had been copied with their old modification time, so Maven reported "Nothing to compile" and ran
  the previously compiled classes; in addition Docker was not running for the first skeleton run (54 errors).
  The branch was reset and every step repeated with `mvn clean test` and Docker running. Only the repeated
  outputs are in the repository.
- Tests, production code, the migration and this record were written by Claude (Anthropic); the code was
  prepared in stages and the domain tests were compiled and run in Claude's environment against stand-ins for
  JUnit and the JPA annotations (Spring and the database were not available there). Kaan copied each stage into
  the project, ran every step with Docker on his computer, compared the outputs with the expected ones and made
  the commits. See `docs/process/ai-usage-log.md`.
