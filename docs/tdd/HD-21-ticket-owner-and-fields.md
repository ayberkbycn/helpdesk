# TDD Cycles - HD-21 - A created ticket keeps its fields, owner and creation time

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-03, US-01 (acceptance criteria 1 and 4) / HD-21
- **Date:** 2026-12-18

## Test description (documented cycle)

A ticket created with a title, category, description and location keeps these four values.
Test: `TicketCreationTest.createdTicketKeepsItsFields`.

## RED

- **Commit / tag:** `tdd/HD-21-red` -> [a2d7827](https://github.com/ayberkbycn/helpdesk/commit/a2d7827)
- **Failure output (saved in `docs/tdd/HD-21-red-output.txt`):**

```text
[ERROR]   TicketCreationTest.createdTicketKeepsItsFields:62 expected: <Projector broken> but was: <null>
[ERROR] Tests run: 23, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the 22 existing tests passed. The getters existed only as a skeleton. `Ticket.create`
  checked the mandatory fields (HD-4) but returned an empty ticket, so the title was null.

## GREEN

- **Commit:** [709941d](https://github.com/ayberkbycn/helpdesk/commit/709941d)
- **What was implemented:** `create` copies the four values into the new ticket.
- **Passing output / CI run:** local `mvn test`: `Tests run: 23, Failures: 0, Errors: 0`. The saved file
  `docs/tdd/HD-21-green-output.txt` is the run after the last step of this branch (26 tests pass).
  CI: checks of the HD-21 pull request.

## REFACTOR

- **Commit:** [11f2f18](https://github.com/ayberkbycn/helpdesk/commit/11f2f18)
- After the three cycles there were three `create` methods: without owner, with owner, and with owner and
  clock. They were merged into one, `create(requester, title, category, description, location, clock)`, so a
  ticket cannot be created without an owner and a creation time.
- Test code: all calls were moved to the new method. `TicketFixtures.newTicket()` was added for tests that
  only need a valid ticket (assignment, start work, priority). No test was added or removed and no assertion
  was changed.
- **Tests still green:** `Tests run: 26, Failures: 0, Errors: 0` (saved in `docs/tdd/HD-21-green-output.txt`).

## All cycles on this branch

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton A | 25069a1 | Four fields and their getters; nothing fills them |
| RED 1 | a2d7827 | Created ticket keeps its fields: `expected: <Projector broken> but was: <null>` (23 tests, 1 failure) |
| GREEN 1 | 709941d | `create` stores title, category, description and location (23 pass) |
| Guard test | ec196f5 | A new ticket has no priority. Passed on the first run (24 pass), so it is not a RED-GREEN cycle |
| Skeleton B | b7ed27f | `owner`, `getOwner()` and a `create` that takes the requester and ignores it |
| RED 2 | d6941b2 | Ticket is owned by its requester: `expected: <User[name=Requester, role=REQUESTER, active=true]> but was: <null>` (25 tests, 1 failure) |
| GREEN 2 | fe299d8 | `create` records the requester as owner (25 pass) |
| Skeleton C | 2f69d14 | `createdAt`, `getCreatedAt()` and a `create` that takes a clock and ignores it |
| RED 3 | cab867c | Ticket records its creation time: `expected: <2026-12-18T09:00:00Z> but was: <null>` (26 tests, 1 failure) |
| GREEN 3 | 704a145 | `create` reads the creation time from the given clock (26 pass) |
| REFACTOR | 11f2f18 | One `create` method; shared test fixture (26 pass) |

The outputs of RED 2 and RED 3 were read in the terminal and not saved to files.

## Scope and interpretation

- Delivers US-01 criterion 1 (status New, requester as owner, creation time) and criterion 4 (`create` has no
  priority parameter; the guard test checks that a new ticket has none). Criterion 2 was delivered in HD-4.
- Not delivered: criterion 3 (a category outside the list). In the domain the category is the enum
  `Category`, so no other value can be passed. Rejecting an unknown category text belongs to the API layer
  and will be tested there.
- The creation time comes from a `java.time.Clock` given to `create` and is stored as an `Instant`. Tests use
  a fixed clock, so the expected time is exact.
- Open question: `create` does not check the role of the requester. US-01 and SR-03 do not say whether a
  technician or the manager may create a ticket for their own problem.
- A null requester or clock is not handled (tracked in HD-22).
- `TicketStatusTransitionTest` (HD-5, HD-18) still builds tickets with `new Ticket()`. These have no owner
  and no creation time. It was left unchanged and can move to the fixture with the rest of HD-18.

## Notes

- The skeletons, the tests, the production code and the refactoring were drafted with AI assistance (Claude).
  This is logged in `docs/process/ai-usage-log.md`.
  The member ran every step on his own machine and made the commits.
