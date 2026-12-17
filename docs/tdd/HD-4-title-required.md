# TDD Cycle - HD-4 - A ticket without a title is rejected

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-03, US-01 (acceptance criterion 2) / HD-4
- **Date:** 2026-12-17

## Test description

Creating a ticket with an empty title must be rejected with `MissingFieldsException`, and no ticket is created.
Test: `TicketCreationTest.ticketWithoutTitleIsRejected`.

## RED

- **Commit / tag:** `tdd/HD-4-red` -> [deab2aa](https://github.com/ayberkbycn/helpdesk/commit/deab2aa)
- **Failure output (copied from `mvn test`, saved in `docs/tdd/HD-4-red-output.txt`):**

```text
[ERROR] Failures:
[ERROR]   TicketCreationTest.ticketWithoutTitleIsRejected:11 Expected edu.cbu.team11.helpdesk.domain.MissingFieldsException to be thrown, but nothing was thrown.
[ERROR] Tests run: 4, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the three existing tests passed. Only the new assertion failed, because
  `Ticket.create` ignored its arguments and returned a ticket without checking the title.

## GREEN

- **Commit:** [ebb8d4a](https://github.com/ayberkbycn/helpdesk/commit/ebb8d4a)
- **What was implemented:** `Ticket.create` throws `MissingFieldsException` when the title is null or blank;
  otherwise it returns a new ticket. The other mandatory fields were left for the next cycles.
- **Passing output / CI run:** local `mvn test`: `Tests run: 4, Failures: 0, Errors: 0` (saved in
  `docs/tdd/HD-4-green-output.txt`). CI: [checks of pull request #7](https://github.com/ayberkbycn/helpdesk/pull/7/checks), run on the head of the branch (c64af28)

## REFACTOR

- **Commit:** [c91f0d1](https://github.com/ayberkbycn/helpdesk/commit/c91f0d1). After the second cycle repeated the
  null-or-blank check for description and location, the check was extracted into the private helper
  `isMissing` and the four conditions were combined. No test was changed.
- **Tests still green:** local `mvn test`: `Tests run: 7, Failures: 0, Errors: 0`. CI: [checks of pull request #7](https://github.com/ayberkbycn/helpdesk/pull/7/checks), run on the head of the branch (c64af28)

## Further cycles on the same branch

| Step | Commit | What happened |
| --- | --- | --- |
| RED | ae2e54b | Three tests added (category null, description blank, location null): `Tests run: 7, Failures: 3` |
| GREEN | 68216b9 | Checks added for category, description and location; 7 tests pass |
| REFACTOR | c91f0d1 | `isMissing` helper extracted; 7 tests still pass |
| Skeleton | 069109c | `MissingFieldsException.getMissingFields()` added, returning an empty list |
| RED | 9e63d13 | `missingFieldsAreReportedByName` fails: `expected: <[title, location]> but was: <[]>` |
| GREEN | 45891ad | All missing fields are collected and reported by name; 8 tests pass |
| Review | af683a3 | Valid-case test `ticketWithAllMandatoryFieldsIsCreated` added after a review comment on PR #7; it passed immediately (guard test, not a RED-GREEN cycle) |
| Fix | a1e2c73 | af683a3 was pushed 15 minutes after PR #7 had been merged and did not reach `main`; restored by cherry-pick in HD-23 (defect D-01) |

## Scope

This work item delivers US-01 acceptance criterion 2 (mandatory fields; missing fields are reported).
Not delivered here: criterion 1 (owner, creation time, stored field values), criterion 3 at the API level
(a category value outside the list) and criterion 4 (no priority at creation). They are tracked in HD-21.

## Notes

- The skeleton, the test code and the production code of these cycles were drafted with AI assistance
  (Claude) and are logged in `docs/process/ai-usage-log.md`. The member ran every step on his own machine,
  compared the tests with US-01 criterion 2 and SR-03, and made the commits.
