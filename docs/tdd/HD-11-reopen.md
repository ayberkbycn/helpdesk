# TDD Cycles - HD-11 - The owner reopens a resolved ticket, at most twice

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-09, US-09 (acceptance criteria 1-3), DT-1 rows 6 and 7 / HD-11
- **Date:** 2026-12-23

## Test description (documented cycle)

When the owner reopens a Resolved ticket, the ticket becomes Reopened, the reopen count becomes 1 and the
assignee stays the same. Test: `TicketReopenTest.ownerReopensResolvedTicket`.

## RED

- **Commit / tag:** `tdd/HD-11-red` -> [8e82081](https://github.com/ayberkbycn/helpdesk/commit/8e82081)
- **Failure output (saved in `docs/tdd/HD-11-red-output.txt`):**

```text
[ERROR]   TicketReopenTest.ownerReopensResolvedTicket:32 expected: <REOPENED> but was: <RESOLVED>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled with the empty skeleton method `Ticket.reopen`. The method did nothing, so the ticket
  stayed Resolved.

## GREEN

- **Commit:** [5312795](https://github.com/ayberkbycn/helpdesk/commit/5312795)
- **What was implemented:** `reopen` increases the count by one and sets the status to Reopened. The assignee is
  not touched. The limit, who may reopen and in which status were left for the next cycles.
- **Passing output / CI run:** full local `mvn test` after this step: `Tests run: 73, Failures: 0, Errors: 0,
  Skipped: 0`. The saved file `docs/tdd/HD-11-green-output.txt` is the full run after the last step of this
  branch (85 tests pass). CI: checks of the HD-11 pull request.

## REFACTOR

No refactoring commit. `reopen` has three checks, each used once in this form. `!actor.equals(owner)` also
appears in `confirm`, but there it is combined with the manager role, so a shared helper would not replace
either check as it is.

## All cycles on this branch

During the cycles only `TicketReopenTest` was run unless stated otherwise.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | a409947 | Empty `reopen(actor)`, field `reopenCount`, `ReopenLimitReachedException`, Flyway migration `V2__add_reopen_count.sql` |
| RED 1 | 8e82081 | Owner reopens: `expected: <REOPENED> but was: <RESOLVED>` (1 test, 1 failure) |
| GREEN 1 | 5312795 | Count increased, status Reopened (full run: 73 tests pass, 0 skipped) |
| RED 2 | f1243e6 | Assigned technician starts work on a reopened ticket: `startWork` threw `InvalidStatusTransitionException` (2 tests, 1 error) |
| GREEN 2 | da39c35 | `startWork` accepts Assigned and Reopened (7 pass, with `TicketStartWorkTest`) |
| RED 3 | 9b212a7 | Third reopen: `ReopenLimitReachedException` expected, nothing thrown (4 tests, 1 failure). `ticketCanBeReopenedTwice` was added in the same commit and passed at once; it guards the boundary |
| GREEN 3 | eae7939 | Reopen rejected when the count is 2 (4 pass) |
| RED 4 | 424def3 | Manager, and another requester, reopen: `UnauthorizedActionException` expected, nothing thrown (6 tests, 2 failures) |
| GREEN 4 | cdd28e2 | The actor must be the owner (6 pass) |
| RED 5 | 89748ac | Closed ticket, and a ticket that is already Reopened: `InvalidStatusTransitionException` expected, nothing thrown (8 tests, 2 failures) |
| GREEN 5 | ae663f5 | Status must be Resolved, checked first (`Ticket*Test`: 79 pass, 0 skipped) |

After the rule, the endpoint was added test-first as well: API RED 9a0ff67 (5 tests, 5 failures with 404),
API GREEN e2897e6. See `docs/quality/api-tests.md`, part 4.

## Deviation: the skeleton was committed before the database tests had run

The skeleton adds a column and a mapped field, so it has to be checked against the database. The full run before
the skeleton commit reported `Tests run: 72, Failures: 0, Errors: 0, Skipped: 30`: Docker Desktop was not
running, and the 30 Spring and database tests were skipped without an error. This was noticed from the
`Skipped` number after the commit. Docker was started and the full run after GREEN 1 passed with 73 tests and
0 skipped, which is the first proof that the migration and the field match. Lesson: read the `Skipped` number
in every full run; a skipped database test looks like a passing build.

## Scope and interpretation

- Delivers US-09 criteria 1-3 and SR-09 in the domain and over HTTP, and DT-1 rows 6 (Resolved -> Reopened) and
  7 (Reopened -> In Progress).
- Order of the checks: status, actor, limit.
- Only the owner can reopen. The manager is rejected; SR-09 names the owner only (unlike confirm, SR-08).
- The limit has its own exception, `ReopenLimitReachedException`, because the status is allowed and only the
  count is not. Over HTTP it is 409 `REOPEN_LIMIT_REACHED`, so a client can tell the requester to open a new
  ticket.
- Database: `V2__add_reopen_count.sql` adds `reopen_count INTEGER NOT NULL DEFAULT 0`. Tickets that existed
  before get 0. An application version without the field still works on this schema, because the column has a
  default.
- Not covered: DT-1 row 8 (Reopened -> Closed by the manager); `confirm` rejects a Reopened ticket with 409.
  The rejection of `startWork` still has no message (HD-18). A second resolve replaces the first note and time
  (see HD-9). No history record is written (SR-16).

## Notes

- The skeleton, the tests, the migration and the production code were drafted with AI assistance (Claude). This
  is logged in `docs/process/ai-usage-log.md`. The member ran every step on his own machine and made the commits.
