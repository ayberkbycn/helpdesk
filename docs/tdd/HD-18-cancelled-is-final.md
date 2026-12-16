# TDD Cycle – HD-18 – A Cancelled ticket cannot change status

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** US-13 (acceptance criterion 3, Cancelled part) / HD-18
- **Date:** 2026-12-16

## Test description

A ticket in the final status Cancelled must reject any status change, and its status must stay Cancelled.
Test: `TicketStatusTransitionTest.cancelledTicketCannotChangeStatus`.

## RED

- **Commit / tag:** `tdd/HD-18-red` → [d2808bc](https://github.com/ayberkbycn/helpdesk/commit/d2808bc051a23e1129327587ef559b4bcfaf1964)
- **Failure output (copied from `mvn test`, saved in `docs/tdd/HD-18-red-output.txt`):**

```text
[ERROR] Failures:
[ERROR]   TicketStatusTransitionTest.cancelledTicketCannotChangeStatus:24 Expected edu.cbu.team11.helpdesk.domain.InvalidStatusTransitionException to be thrown, but nothing was thrown.
[ERROR] Tests run: 3, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the other two tests passed. Only the new assertion failed, because
  `Ticket.changeStatus` accepted any change from Cancelled and threw nothing.

## GREEN

- **Commit:** [83ee175](https://github.com/ayberkbycn/helpdesk/commit/83ee175)
- **What was implemented:** `Ticket.changeStatus` throws `InvalidStatusTransitionException` when the
  current status is Cancelled. Closed as a final state (criterion 3, Closed part) is left for the next cycle.
- **Passing output / CI run:** local `mvn test`: `Tests run: 3, Failures: 0, Errors: 0` (saved in
  `docs/tdd/HD-18-green-output.txt`). CI run link: _to fill after the pull request is opened_

## REFACTOR

- *No refactoring needed yet because* there are two short conditions with the same exception. They will
  be replaced by an allowed-transitions table once the Closed and Reopened rules are added.
- **Tests still green:** _CI run link, to fill after the pull request is opened_

## Notes

- The evidence output files were first written by PowerShell as UTF-16 (unreadable on GitHub) and were
  converted to UTF-8 in commit `ccff688`; the content did not change.
- The RED test code was drafted with AI assistance and logged in `docs/process/ai-usage-log.md`.
  The GREEN code was written by the member.
