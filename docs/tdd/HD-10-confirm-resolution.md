# TDD Cycles - HD-10 - The owner or the manager confirms a resolved ticket

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-08, US-08 (acceptance criteria 1-3), DT-1 Resolved -> Closed / HD-10
- **Date:** 2026-12-22

## Test description (documented cycle)

When the owner of a ticket confirms it while it is Resolved, the ticket becomes Closed.
Test: `TicketConfirmTest.ownerConfirmsResolvedTicket`.

## RED

- **Commit / tag:** `tdd/HD-10-red` -> [2e38ac0](https://github.com/ayberkbycn/helpdesk/commit/2e38ac0)
- **Failure output (saved in `docs/tdd/HD-10-red-output.txt`):**

```text
[ERROR]   TicketConfirmTest.ownerConfirmsResolvedTicket:36 expected: <CLOSED> but was: <RESOLVED>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and all existing tests passed with the empty skeleton method `Ticket.confirm`
  (61 tests in the `Ticket*Test` run). The method did nothing, so the ticket stayed Resolved.

## GREEN

- **Commit:** [df6acac](https://github.com/ayberkbycn/helpdesk/commit/df6acac)
- **What was implemented:** `confirm` sets the status to Closed. Who may confirm and in which status were left
  for the next cycles.
- **Passing output / CI run:** local `mvn test -Dtest=TicketConfirmTest`: 1 test, 0 failures. The saved file
  `docs/tdd/HD-10-green-output.txt` is the full run after the last step of this branch (72 tests pass).
  CI: checks of the HD-10 pull request.

## REFACTOR

No refactoring commit. `confirm` has two checks and one assignment. The "owner or manager" check is used in one
place only, so extracting it would add a method without removing any duplication. It can become
`requireOwnerOrManager` when a second action needs it.

## All cycles on this branch

During the cycles only `TicketConfirmTest` was run (`mvn test -Dtest=TicketConfirmTest`), so the numbers below
count the tests of that class.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 4fcac63 | Empty `confirm(actor)` |
| RED 1 | 2e38ac0 | Owner confirms: `expected: <CLOSED> but was: <RESOLVED>` (1 test, 1 failure) |
| GREEN 1 | df6acac | Status set to Closed (1 pass) |
| RED 2 | d6bc15d | Another requester, and the assigned technician, confirm: `UnauthorizedActionException` expected, nothing thrown (4 tests, 2 failures). `managerClosesResolvedTicket` was added in the same commit and passed at once; it guards US-08 criterion 2 |
| GREEN 2 | de53fbe | The actor must be the owner or the manager (4 pass) |
| RED 3 | 6bb9017 | Ticket In Progress, and a second confirm: `InvalidStatusTransitionException` expected, nothing thrown (6 tests, 2 failures) |
| GREEN 3 | 91e82b5 | Status must be Resolved, checked first; the exception names both statuses (6 pass) |

The output of RED 2 was read in the terminal and not saved to a file.

After the rule, the endpoint was added test-first as well: API RED 0a1e433 (4 tests, 4 failures with 404),
API GREEN 164ec50. See `docs/quality/api-tests.md`, part 3.

## Scope and interpretation

- Delivers US-08 criteria 1-3 and SR-08 in the domain and over HTTP.
- Order of the checks: status, then actor, as in `startWork` and `resolve`.
- The rejection names the current and the requested status ("Cannot change status from IN_PROGRESS to
  CLOSED"), as SR-01 asks. `assign`, `startWork` and `resolve` still throw the exception without a message.
- "Another requester" was read as: every user who is neither the owner nor the manager. The assigned
  technician is rejected too; the client did not state this case.
- Not covered: the time of closing is not stored (the dashboard, US-12, counts tickets closed in the last
  7 days and will need it). Reopened -> Closed by the manager (DT-1 row 8) belongs to HD-11. Automatic closing
  after 7 days is HD-15. No history record is written (SR-16).

## Notes

- The skeleton, the tests and the production code were drafted with AI assistance (Claude). This is logged in
  `docs/process/ai-usage-log.md`. The member ran every step on his own machine and made the commits.
