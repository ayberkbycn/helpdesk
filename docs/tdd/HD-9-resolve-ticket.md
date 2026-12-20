# TDD Cycles - HD-9 - The assigned technician resolves a ticket

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-07, US-07 (acceptance criteria 1-2), DT-1 In Progress -> Resolved / HD-9
- **Date:** 2026-12-19 to 2026-12-20

## Test description (documented cycle)

When the assigned technician resolves a ticket that is In Progress, the ticket becomes Resolved.
Test: `TicketResolveTest.assignedTechnicianResolvesTicketInProgress`.

## RED

- **Commit / tag:** `tdd/HD-9-red` -> [8c265f0](https://github.com/ayberkbycn/helpdesk/commit/8c265f0)
- **Failure output (saved in `docs/tdd/HD-9-red-output.txt`):**

```text
[ERROR]   TicketResolveTest.assignedTechnicianResolvesTicketInProgress:30 expected: <RESOLVED> but was: <IN_PROGRESS>
[ERROR] Tests run: 27, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the 26 existing tests passed. `Ticket.resolve` existed only as an empty skeleton
  method, so the ticket stayed In Progress.

## GREEN

- **Commit:** [ce5a1c7](https://github.com/ayberkbycn/helpdesk/commit/ce5a1c7)
- **What was implemented:** `resolve` sets the status to Resolved. The note, the resolution time, who may
  resolve and in which status were left for the next cycles.
- **Passing output / CI run:** local `mvn test`: `Tests run: 27, Failures: 0, Errors: 0`. The saved file
  `docs/tdd/HD-9-green-output.txt` is the run after the last step of this branch (34 tests pass).
  CI: checks of the HD-9 pull request.

## REFACTOR

- **Commit:** [1081566](https://github.com/ayberkbycn/helpdesk/commit/1081566)
- `startWork` and `resolve` both contained the same three lines that check that the actor is the assignee.
  They were moved into `requireAssignee(actor)`, next to the existing `requireManager(actor)`.
- **Tests still green:** `Tests run: 34, Failures: 0, Errors: 0` (saved in `docs/tdd/HD-9-green-output.txt`).

## All cycles on this branch

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | a954166 | Empty `resolve(note, actor, clock)`; `resolutionNote`, `resolvedAt` and their getters |
| RED 1 | 8c265f0 | Assigned technician resolves: `expected: <RESOLVED> but was: <IN_PROGRESS>` (27 tests, 1 failure) |
| GREEN 1 | ce5a1c7 | Status set to Resolved (27 pass) |
| RED 2 | e676a7b | Note and resolution time: `expected: <Replaced the projector lamp> but was: <null>` (28 tests, 1 failure) |
| GREEN 2 | 5c01cd3 | Note stored; resolution time read from the given clock (28 pass) |
| RED 3 | 5b6ac58 | Blank note and null note: `MissingFieldsException` expected, nothing thrown (30 tests, 2 failures) |
| GREEN 3 | 538717e | A non-empty note is required (30 pass) |
| RED 4 | d2d0c2d | Another technician, or the manager, resolves: `UnauthorizedActionException` expected, nothing thrown (32 tests, 2 failures) |
| GREEN 4 | f97cd53 | The actor must be the assignee (32 pass) |
| RED 5 | d20a6a5 | Assigned ticket, and a second resolve: `InvalidStatusTransitionException` expected, nothing thrown (34 tests, 2 failures) |
| GREEN 5 | 2516bf1 | Status must be In Progress, checked first (34 pass) |
| REFACTOR | 1081566 | `requireAssignee` extracted (34 pass) |

The outputs of RED 2 to RED 5 were read in the terminal and not saved to files.

## Scope and interpretation

- Delivers US-07 criteria 1-2 and SR-07.
- Order of the checks: status, then actor, then note. This is the same order as in `startWork` (HD-8).
- An empty note is reported with the existing `MissingFieldsException` and the field name `resolutionNote`.
  A note that contains only spaces counts as empty.
- A rejected request leaves the ticket unchanged: status, note and resolution time keep their values.
- The resolution time comes from the `Clock` given to `resolve`, as the creation time does in HD-21.
- Not covered: a ticket that is reopened and resolved again will overwrite the first note and time; reopening
  does not exist yet (HD-11). A null actor or clock is not handled (HD-22). No history record is written
  (SR-16).

## Notes

- The skeleton, the tests, the production code and the refactoring were drafted with AI assistance (Claude).
  This is logged in `docs/process/ai-usage-log.md`.
  The member ran every step on his own machine and made the commits.
