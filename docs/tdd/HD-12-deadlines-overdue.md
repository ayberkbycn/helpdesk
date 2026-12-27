# TDD Cycles - HD-12 (part 2) - Deadlines on the ticket and overdue flag

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-04, SR-12, FS-2, US-11 (acceptance criteria 2, 3, 4 and 5) / HD-12
- **Date:** 2026-12-27

Part 1 (`HD-12-working-hours.md`) delivered the calculation of working time. This part uses it: the deadlines
are stored on the ticket when the priority is set, and the ticket can say whether it is overdue.

## Test description (documented cycle)

A manager sets priority High on Monday at 10:00. The response deadline of the ticket is Monday 11:00.
Test: `TicketDeadlineTest.settingThePriorityStoresTheResponseDeadline`.

## RED

- **Commit / tag:** `tdd/HD-12-deadlines-red` -> [af4e9f2](https://github.com/ayberkbycn/helpdesk/commit/af4e9f2)
- **Failure output (saved in `docs/tdd/HD-12-deadlines-red-output.txt`):**

```text
[ERROR]   TicketDeadlineTest.settingThePriorityStoresTheResponseDeadline:29 expected: <2026-12-21T08:00:00Z> but was: <null>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and all 116 existing tests passed with the skeleton (full run with the database, 0 skipped).
  `setPriority` already accepted the clock but calculated nothing, so the deadline was null. The expected value
  is printed in UTC: 08:00Z is 11:00 in Istanbul.

## GREEN

- **Commit:** [652a58c](https://github.com/ayberkbycn/helpdesk/commit/652a58c)
- **What was implemented:** `setPriority` adds the allowed response time of the priority to the time of the
  clock, in working hours (`WorkingHours.add`).
- **Passing output / CI run:** local `mvn test -Dtest=TicketDeadlineTest`: 1 test, 0 failures. The saved file
  `docs/tdd/HD-12-deadlines-green-output.txt` is the full run after the last step of this branch (140 tests,
  0 skipped). CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. The helper `isWaitingForResolution` was introduced in GREEN 5 as part of making
the test pass.

## All cycles on this branch

Only the named test class was run in each step, except for the skeleton and the full runs. Times in the failure
messages are in UTC, three hours behind Istanbul.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | efa6126 | Two deadline fields and migration V3, `setPriority` takes a clock, `isOverdue` returns false. Full run: 116 tests pass, 0 skipped |
| RED 1 | af4e9f2 | Response deadline: `expected: <2026-12-21T08:00:00Z> but was: <null>` (1 test, 1 failure) |
| GREEN 1 | 652a58c | Response deadline calculated when the priority is set (1 pass) |
| RED 2 | caea5c9 | Resolution deadline: `expected: <2026-12-22T07:00:00Z> but was: <null>` (2 tests, 1 failure) |
| GREEN 2 | 0f66d2b | Resolution deadline calculated from the same moment (2 pass) |
| Guard tests | 738e987 | Six tests that passed on the first run: High on Friday 17:00 is due on Monday 09:00 (US-11 criterion 3); Medium; Low; no priority, no deadlines; a rejected request stores no deadline; a changed priority calculates both deadlines again (8 pass) |
| RED 3 | 8f4fd12 | New ticket one minute after the response deadline: `expected: <true> but was: <false>` (1 test, 1 failure) |
| GREEN 3 | 09ce682 | A New ticket is overdue after its response deadline. The check for a ticket without deadlines was written in the same step (1 pass) |
| Guard tests | 6982b57 | Four tests that passed on the first run: not overdue at the deadline (A5); not overdue one minute before; never overdue without priority; a ticket that left New is not flagged by the response deadline (5 pass) |
| RED 4 | b05323b | Assigned ticket one minute after the resolution deadline: `expected: <true> but was: <false>` (6 tests, 1 failure) |
| GREEN 4 | b5390b6 | A ticket that is not New is checked against the resolution deadline (6 pass) |
| RED 5 | 8f92173 | Resolved ticket after the resolution deadline: `expected: <false> but was: <true>` (7 tests, 1 failure) |
| GREEN 5 | bc70f82 | Only Assigned, In Progress and Reopened tickets can miss the resolution deadline (7 pass) |
| Guard tests | ac4cc83 | Five tests that passed on the first run: not overdue at the resolution deadline; In Progress overdue; Reopened overdue; Closed and Cancelled not overdue (12 pass). Full run: 136 tests pass, 0 skipped |

The database and API part of this branch (commits 6ef6c23, 1ccab5c, 1b36b52) is recorded in
`docs/quality/integration-tests.md` and `docs/quality/api-tests.md` (Part 7).

## Scope and interpretation

- Both deadlines are calculated at the moment the manager sets the priority and are stored on the ticket (SR-04).
  A ticket without priority has no deadlines and is never overdue (FS-2).
- Overdue (SR-12): the ticket is New and the time is after the response deadline, or the ticket is Assigned,
  In Progress or Reopened and the time is after the resolution deadline. At the deadline itself the ticket is not
  overdue (assumption A5).
- A ticket that left New, even late, is no longer flagged by the response deadline (SR-12: "still New").
- Resolved, Closed and Cancelled tickets are never overdue.
- **Reopened (team reading, not confirmed by the client):** SR-12 says "has not reached Resolved" and does not
  name Reopened. A reopened ticket is open work again, so it is checked against its unchanged resolution deadline.
  Recorded as open question A9 in the SRS.
- **Changed priority (team reading, not confirmed by the client):** both deadlines are calculated again from the
  moment of the change (FS-2: counting starts when the priority is set). Recorded as open question A10.
- The priority can still be set in any status (unchanged since HD-6). Set after New, the response deadline is
  stored but has no effect.
- Tickets that received their priority before this version keep empty deadline columns and are not flagged.
  There is no backfill.
- Migration V3 only adds two nullable columns, so the previous release still runs on the new schema (team rule in
  `docs/delivery/deployment-and-rollback.md`).
- Not covered: `setPriority` with a null priority. After the manager check it now fails with a
  NullPointerException and leaves the priority empty with the old deadlines. The API cannot send it (an empty
  priority is answered with 400 `MISSING_FIELDS` before the domain is called).
- Deadlines are not paused while waiting for the requester (deferred, "Won't" in the backlog).

## Notes

- The skeleton, the tests and the production code were drafted with AI assistance (Claude), including the two
  readings above. This is logged in `docs/process/ai-usage-log.md`. The member ran every step on his own machine
  and made the commits.
