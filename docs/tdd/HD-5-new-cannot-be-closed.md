# TDD Cycle – HD-5 – A New ticket cannot be closed directly

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** US-13 (acceptance criterion 2) / HD-5
- **Date:** 2026-12-16

## Test description

A ticket in status New must reject a direct change to Closed, and its status must stay New.
Test: `TicketStatusTransitionTest.newTicketCannotBeClosedDirectly`.

## RED

- **Commit / tag:** `tdd/HD-5-red` → [5ca4d6b](https://github.com/ayberkbycn/helpdesk/commit/5ca4d6b112d9156e965df5b470751a3dc17e23cb)
- **Failure output (copied from `mvn test`, saved in `docs/tdd/HD-5-red-output.txt`):**

```text
[ERROR] Failures:
[ERROR]   TicketStatusTransitionTest.newTicketCannotBeClosedDirectly:14 Expected edu.cbu.team11.helpdesk.domain.InvalidStatusTransitionException to be thrown, but nothing was thrown.
[ERROR] Tests run: 2, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the application test passed. Only the new assertion failed because
  `Ticket.changeStatus` had an empty body, so no exception was thrown for New → Closed.

## GREEN

- **Commit:** [1a4c76e](https://github.com/ayberkbycn/helpdesk/commit/1a4c76e)
- **What was implemented:** `Ticket.changeStatus` throws `InvalidStatusTransitionException` when the
  current status is New and the target is Closed; otherwise it sets the new status. Other transitions
  are left for their own TDD cycles.
- **Passing output / CI run:** local `mvn test`: `Tests run: 2, Failures: 0, Errors: 0` (saved in
  `docs/tdd/HD-5-green-output.txt`). CI run link: _to fill after the pull request is opened_

## REFACTOR

- *No refactoring needed because* the method has one condition and one assignment, and there is no
  duplication yet. The transition rules will be restructured when the next US-13 cycles add more cases.
- **Tests still green:** _CI run link, to fill after the pull request is opened_

## Notes

- The domain skeleton (empty classes) and the test code were drafted with AI assistance and logged in
  `docs/process/ai-usage-log.md`. The GREEN code was written by the member.
