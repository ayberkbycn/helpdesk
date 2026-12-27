# TDD Cycles - HD-22 - Missing arguments

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-04, SR-05 and the rule of FS-1 that a rejected request leaves the ticket
  unchanged / HD-22 (follow-up card from the review of HD-6: null actor, null priority, requester test)
- **Date:** 2026-12-27

## Test description (documented cycle)

An operation is called without an acting user. It must be rejected like any other unauthorized call, and the
ticket must stay as it was. Eight tests, one for each operation that looks at the user; the first one is
`TicketMissingArgumentTest.priorityCannotBeSetWithoutAnActingUser`.

## RED

- **Commit / tag:** `tdd/HD-22-red` -> [48e9d3e](https://github.com/ayberkbycn/helpdesk/commit/48e9d3e)
- **Failure output (saved in `docs/tdd/HD-22-red-output.txt`):**

```text
[ERROR]   TicketMissingArgumentTest.priorityCannotBeSetWithoutAnActingUser:42 Unexpected exception type thrown, expected: <edu.cbu.team11.helpdesk.domain.UnauthorizedActionException> but was: <java.lang.NullPointerException>
[ERROR] Tests run: 8, Failures: 8, Errors: 0, Skipped: 0
```

  The other seven tests failed with the same message (lines 51, 60, 68, 78, 86, 95 and 103).

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the tests ran. No new method was needed, so there is no skeleton commit; the branch
  started from `main` at 72edc18, the code of the full run of HD-36 (157 tests, 0 skipped). Each operation ended
  in a NullPointerException instead of a rejection: the rule for a missing user did not exist.

## GREEN

- **Commit:** [1a88c13](https://github.com/ayberkbycn/helpdesk/commit/1a88c13)
- **What was implemented:** a private check `requireActor`, called before the user is looked at in `confirm`,
  `reopen`, `cancel`, `requireVisibleTo`, `requireAssignee` (start work, resolve) and `requireManager` (set
  priority, assign). The order of the existing checks is unchanged.
- **Passing output / CI run:** local `mvn test -Dtest=TicketMissingArgumentTest`: 8 tests, 0 failures. The saved
  file `docs/tdd/HD-22-green-output.txt` is the full run after the last step of this branch (168 tests,
  0 skipped). CI: checks of the pull request.

## REFACTOR

No separate refactoring commit.

## All cycles on this branch

Only `TicketMissingArgumentTest` was run in each step, except for the last one.

| Step | Commit | What happened |
| --- | --- | --- |
| RED 1 | 48e9d3e | Eight operations without an acting user: NullPointerException instead of `UnauthorizedActionException` (8 tests, 8 failures) |
| GREEN 1 | 1a88c13 | `requireActor` before every look at the user (8 pass) |
| RED 2 | d542ebd | Empty priority: `expected: <...MissingFieldsException> but was: <java.lang.NullPointerException>` (9 tests, 1 failure). Before the fix the old priority was erased before the failure |
| GREEN 2 | 5bfb515 | The priority is checked before the ticket is changed; the old priority and deadlines stay (9 pass) |
| RED 3 | 6c90a8e | No technician: `expected: <...InvalidAssigneeException> but was: <java.lang.NullPointerException>` (10 tests, 1 failure) |
| GREEN 3 | 4b396c8 | A missing technician is an invalid assignee (10 pass) |
| Guard test | 0261722 | `requesterCannotSetPriority` passed on the first run; the rule has existed since HD-6, only the test was missing (11 pass) |
| Full run | 2c17241 | 168 tests, 0 failures, 0 errors, 0 skipped |

## Scope and interpretation

- A missing acting user is treated as unauthorized (`UnauthorizedActionException`), not as a separate error.
- Where the status is checked before the user (start work, resolve, confirm, reopen, cancel), it still is: a
  call without a user on a ticket in the wrong status gets the status error, like any other user.
- An empty priority is a missing field (`MissingFieldsException` with `priority`); a missing technician is an
  invalid assignee. In both cases the ticket is unchanged.
- This closes the gap noted in `HD-12-deadlines-overdue.md` (null priority) and in the records of HD-8 and HD-9
  (null actor).
- No change in the API and no API test: these paths cannot be reached over HTTP. The service answers an unknown
  or missing user with 401, and an empty priority or technician with 400, before the domain is called. The
  tests protect the rules themselves.
- Not covered: a null requester in `Ticket.create` and a null clock. Both are supplied by the application, never
  by a user. `Ticket.create` still does not check the role of the requester.

## Notes

- The tests and the production code were drafted with AI assistance (Claude). This is logged in
  `docs/process/ai-usage-log.md`. The member ran every step on his own machine and made the commits.
