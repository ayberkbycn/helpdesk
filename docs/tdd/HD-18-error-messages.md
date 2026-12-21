# TDD Cycle – HD-18 (cycle 3) – A rejected transition names the current and requested status

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-01 (error naming the current and the requested status) / HD-18
- **Date:** 2026-12-21

## Test description

When a New ticket is closed directly, the rejection must say which change was refused:
"Cannot change status from NEW to CLOSED".
Test: `TicketStatusTransitionTest.rejectedTransitionNamesCurrentAndRequestedStatus`.

## RED

- **Commit / tag:** `tdd/HD-18c-red` → [5c3ecf8](https://github.com/ayberkbycn/helpdesk/commit/5c3ecf894412a0e237527afa04580206bf85078a)
- **Failure output (`docs/tdd/HD-18c-red-output.txt`):**

```text
[ERROR]   TicketStatusTransitionTest.rejectedTransitionNamesCurrentAndRequestedStatus:51 expected: <Cannot change status from NEW to CLOSED> but was: <null>
[ERROR] Tests run: 36, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour:** The transition was already rejected (the exception was thrown), but
  the exception carried no message, so `getMessage()` returned null. The other 35 tests passed.

## GREEN

- **Commit:** [01af82a](https://github.com/ayberkbycn/helpdesk/commit/01af82a8f7fe59657f3b0d4b8643e975e011edd3)
- **What was implemented:** `InvalidStatusTransitionException(TicketStatus current, TicketStatus requested)` builds the
  message; the New → Closed rejection in `changeStatus` uses it. The no-argument constructor stays, because
  `assign`, `startWork` and `resolve` still use it.
- **Passing output:** local `mvn test`: `Tests run: 36, Failures: 0, Errors: 0` (`docs/tdd/HD-18c-green-output.txt`).
  CI: checks of the HD-18 pull request.

## REFACTOR

*No refactoring in this cycle:* the change is one constructor and one call, with no duplication yet.

## Still open (each needs its own RED test, since adding a message changes behaviour)

- The final-state rejection in `changeStatus` (Closed, Cancelled) still throws without a message.
- `assign`, `startWork` and `resolve` throw `InvalidStatusTransitionException` without a message.
- Reopened → Closed only by the manager (US-13 criteria 4 and 5), to be planned with HD-10 and HD-11.

## Notes

The test and the code were given by Claude as exact code and typed in, run and committed by the member; see
`docs/process/ai-usage-log.md`.
