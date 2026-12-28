# TDD Cycles - HD-37 - Reassignment of an open ticket (change CHG-02)

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-05, US-05 (acceptance criteria 4, 5 and 6), change CHG-02 / HD-37
- **Date:** 2026-12-28

The change request was recorded and approved first (`docs/requirements/change-log.md`, pull request #39,
merged to `main` as db1a02c with the approval of Onur Fidan and Ayberk Bayçın). This record covers its
implementation. Unlike CHG-01, this change modifies an implemented rule, so existing tests were replaced on
purpose (see "Regression").

## Test description (documented cycle)

A New ticket is assigned to one technician. The manager then assigns it to another active technician. Before
the change this was rejected because the ticket was no longer New; after the change the other technician is
the assignee and the ticket is Assigned. The same is tested for an In Progress and a Reopened ticket.
Tests: `TicketAssignmentTest.managerReassignsAssignedTicketToAnotherTechnician`,
`managerReassignsInProgressTicketAndItBecomesAssigned`, `managerReassignsReopenedTicketAndItBecomesAssigned`.

## RED

- **Commit / tag:** `tdd/HD-37-red` -> [f7ab5f1](https://github.com/ayberkbycn/helpdesk/commit/f7ab5f1)
- **Failure output (saved in `docs/tdd/HD-37-red-output.txt`):**

```text
[ERROR] Tests run: 8, Failures: 0, Errors: 3, Skipped: 0
[INFO] BUILD FAILURE
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the five unchanged tests of the class passed. The three new tests ended in
  `InvalidStatusTransitionException`, which is exactly the old rule of SR-05 ("a ticket that is not New cannot
  be assigned") that the change replaces. In the same commit the old test
  `ticketThatIsNotNewCannotBeAssignedAgain` was removed, because it asserts the rule that is no longer valid.

## GREEN

- **Commit:** [bdd329a](https://github.com/ayberkbycn/helpdesk/commit/bdd329a)
- **What was implemented:** the status check in `Ticket.assign` uses `canBeAssigned(status)`: New, Assigned,
  In Progress and Reopened are accepted, Resolved, Closed and Cancelled are still rejected. The status becomes
  Assigned and the new technician the assignee, as before.
- **Passing output:** `mvn test -Dtest=TicketAssignmentTest`: 8 tests, 0 failures, 0 errors
  (`docs/tdd/HD-37-green-output.txt`). CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. The allowed statuses are named in one private method, `canBeAssigned`.

## All cycles on this branch

Only the named test classes were run in each step, except for the last step.

| Step | Commit | What happened |
| --- | --- | --- |
| RED 1 | f7ab5f1 | Old test removed; reassignment from Assigned, In Progress and Reopened: 8 tests, 3 errors (`InvalidStatusTransitionException`) |
| GREEN 1 | bdd329a | `canBeAssigned`: 8 pass |
| RED 2 | c0e33d1 | In Progress ticket assigned again to its own technician: `Expected InvalidAssigneeException to be thrown, but nothing was thrown` (9 tests, 1 failure) |
| GREEN 2 | 50b6432 | The current assignee is rejected as an invalid assignee (9 pass) |
| Replaced test and guard tests | ff537eb | `TicketStatusTransitionTest.rejectedAssignNamesBothStatuses` uses a Resolved ticket now (message `Cannot change status from RESOLVED to ASSIGNED`); guard tests that passed on the first run: Closed ticket cannot be reassigned, Cancelled ticket cannot be assigned, reassignment keeps both deadlines. `TicketAssignmentTest` 12 and `TicketStatusTransitionTest` 10 pass (`HD-37-guard-output.txt`) |
| API | 6c4cf9c | Replaced API test and one new API test, both passed on the first run (no API RED, the endpoint already calls `Ticket.assign`); recorded in `docs/quality/api-tests.md` Part 9 |
| Full run | this commit | `mvn verify` with the database: 175 tests, 0 failures, 0 errors, 0 skipped (`HD-37-full-output.txt`) |

## Regression

The change modifies SR-05, so three existing tests became invalid and were replaced on purpose:

| Old test | Why it is invalid | Replaced by |
| --- | --- | --- |
| `TicketAssignmentTest.ticketThatIsNotNewCannotBeAssignedAgain` | Expected the second assignment of an Assigned ticket to be rejected | `managerReassignsAssignedTicketToAnotherTechnician` (and the In Progress and Reopened variants) |
| `TicketStatusTransitionTest.rejectedAssignNamesBothStatuses` | Used an Assigned ticket as the example of a rejected assignment | The same test with a Resolved ticket |
| `TicketWorkflowApiTest.assignedTicketCannotBeAssignedAgain` | Expected 409 for the second assignment | `managerReassignsAssignedTicketToAnotherTechnician` (200, assignee `tech2`) |

`git diff main --numstat -- src/test` on the branch:

```text
15      3       src/test/java/edu/cbu/team11/helpdesk/api/TicketWorkflowApiTest.java
83      3       src/test/java/edu/cbu/team11/helpdesk/domain/TicketAssignmentTest.java
6       2       src/test/java/edu/cbu/team11/helpdesk/domain/TicketStatusTransitionTest.java
```

The full run has 175 tests: the 168 on `main` before the change, minus the two removed tests, plus nine new ones
(seven domain, two API; the third replaced test keeps its name). Every other test passed unchanged.

## Scope and interpretation

- Reassignment uses the existing endpoint `POST /api/tickets/{id}/assign`; no new endpoint or error code.
- The deadlines, the priority, the reopen count and the resolution data are kept (A12), so an escalated ticket
  stays escalated after the reassignment.
- No history of former assignees is kept (US-14, HD-17).

## Notes

Tests, production code and this record were written by Claude (Anthropic) directly into the files; Kaan ran every
step on his computer, compared the outputs with the expected ones and made the commits. See
`docs/process/ai-usage-log.md`.
