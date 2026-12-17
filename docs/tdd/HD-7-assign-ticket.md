# TDD Cycles - HD-7 - The manager assigns a ticket to an active technician

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-05, US-05 (acceptance criteria 1-3), DT-1 row 1, scenario S3 / HD-7
- **Date:** 2026-12-17

## Test description (documented cycle)

When the manager assigns a New ticket to an active technician, the ticket becomes Assigned and the
technician is stored as assignee. Test: `TicketAssignmentTest.managerAssignsNewTicketToActiveTechnician`.

## RED

- **Commit / tag:** `tdd/HD-7-red` -> [e4a886c](https://github.com/ayberkbycn/helpdesk/commit/e4a886c)
- **Failure output (saved in `docs/tdd/HD-7-red-output.txt`):**

```text
[ERROR]   TicketAssignmentTest.managerAssignsNewTicketToActiveTechnician:23 expected: <ASSIGNED> but was: <NEW>
[ERROR] Tests run: 12, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the 11 existing tests passed. `Ticket.assign` existed only as an empty skeleton
  method, so the ticket stayed New.

## GREEN

- **Commit:** [d588304](https://github.com/ayberkbycn/helpdesk/commit/d588304)
- **What was implemented:** `assign` stores the technician as assignee and sets the status to Assigned.
  Permission and assignee checks were left for the next cycles.
- **Passing output / CI run:** local `mvn test`: `Tests run: 12, Failures: 0, Errors: 0` (saved in
  `docs/tdd/HD-7-green-output.txt`). CI: checks of the HD-7 pull request.

## REFACTOR

None. After the four cycles `assign` consists of three guard clauses and two assignments, and the manager
check reuses `requireManager` from HD-6. No duplication was found.

## All cycles on this branch

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 4e26b36 | `User.active` (two-argument constructor kept, active by default), `Ticket.assignee`, empty `assign`, `InvalidAssigneeException` |
| RED 1 | e4a886c | Manager assigns: `expected: <ASSIGNED> but was: <NEW>` (12 tests, 1 failure) |
| GREEN 1 | d588304 | Assignee stored, status Assigned (12 pass) |
| RED 2 | 2d0babe | Technician or requester tries to assign: `UnauthorizedActionException` expected, nothing thrown (14 tests, 2 failures) |
| RED 3 | a3e0edc | Inactive technician, or a user who is not a technician, as assignee: `InvalidAssigneeException` expected, nothing thrown (16 tests, 2 failures) |
| GREEN 2 | e29b898 | `requireManager(actor)` added; see the deviation below |
| GREEN 3 | 7849b34 | Assignee must have role TECHNICIAN and be active (16 pass) |
| RED 4 | fb77c30 | Second assignment of an Assigned ticket: `InvalidStatusTransitionException` expected, nothing thrown (17 tests, 1 failure) |
| GREEN 4 | 70079b8 | Only a New ticket can be assigned (17 pass) |

## Deviation: commit order of GREEN 2

The GREEN 2 change (`requireManager(actor)`) was made before the RED 3 tests were written, but the member
forgot to commit it. It was committed as e29b898 after RED 3 (a3e0edc). The RED 3 run already reported only
the two `InvalidAssigneeException` failures while the two authorization tests passed (terminal output, not
saved to a file). The history was not rewritten.

## Scope and interpretation

- Delivers US-05 criteria 1-3 and the "ticket that is not New" part of SR-05 (scenario S3: the first assignment wins).
- "Active technician" was read as role TECHNICIAN and active. Assigning to a user with another role is
  rejected with `InvalidAssigneeException`. To be confirmed in the requirement review.
- A rejected assignment leaves status and assignee unchanged; every negative test asserts this.
- Not covered: tickets of a technician who is deactivated later (SRS assumption A6) and the history record
  of the assignment (US-14, HD-17).

## Notes

- The skeleton, the tests and the production code were drafted with AI assistance (Claude), which also ran
  the four stages in its own sandbox before giving them. This is logged in `docs/process/ai-usage-log.md`.
  The member ran every step on his own machine and made the commits.
