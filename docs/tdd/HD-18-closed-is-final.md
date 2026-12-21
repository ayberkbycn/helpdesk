# TDD Cycle – HD-18 (cycle 2) – A Closed ticket cannot change status

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-02, US-13 acceptance criterion 3 (Closed part), US-09 criterion 3 / HD-18
- **Date:** 2026-12-21

## Test description

A ticket that reached Closed through the normal flow (assign, start work, resolve, close) must reject any further
status change, here a reopen, and its status must stay Closed.
Test: `TicketStatusTransitionTest.closedTicketCannotChangeStatus`.

## RED

- **Commit / tag:** `tdd/HD-18b-red` → [eda3b0f](https://github.com/ayberkbycn/helpdesk/commit/eda3b0f88e61936dcb83b692a8ce66ba93836e94)
- **Failure output (`docs/tdd/HD-18b-red-output.txt`):**

```text
[ERROR]   TicketStatusTransitionTest.closedTicketCannotChangeStatus:39 Expected edu.cbu.team11.helpdesk.domain.InvalidStatusTransitionException to be thrown, but nothing was thrown.
[ERROR] Tests run: 35, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour:** The test compiled and the other 34 tests passed. Only Cancelled was
  treated as final, so `changeStatus` accepted Closed → Reopened and threw nothing.

## GREEN

- **Commit:** [e4ad200](https://github.com/ayberkbycn/helpdesk/commit/e4ad200)
- **What was implemented:** the final-state check in `changeStatus` covers Closed as well as Cancelled.
- **Passing output:** local `mvn test`: `Tests run: 35, Failures: 0, Errors: 0` (`docs/tdd/HD-18b-green-output.txt`).
  CI: checks of the HD-18 pull request.

## REFACTOR

- **Commit:** [660679f](https://github.com/ayberkbycn/helpdesk/commit/660679f)
- **What changed:** the condition is extracted into `isFinal(TicketStatus)`, so SR-02 lives in one place. The
  misaligned `throw` line from cycle 1 (promised in the PR #4 review) is re-indented. Tests: 35 passing.

## Notes

- The tag is `tdd/HD-18b-red` because `tdd/HD-18-red` belongs to cycle 1 (Cancelled).
- The test uses `TicketFixtures.newTicket()` and the real flow, so it stays valid when later cycles restrict
  `changeStatus`. The two older tests in the class still use `new Ticket()`.
- Still open in HD-18: Reopened → Closed only by the manager (criteria 4 and 5), and error messages naming the
  current and requested status (SR-01).
- The test and the GREEN and REFACTOR code were given by Claude as exact code and typed in, run and committed by the
  member; see `docs/process/ai-usage-log.md`.
