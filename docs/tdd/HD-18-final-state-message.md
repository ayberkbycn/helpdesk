# TDD Cycle – HD-18 (cycle 4) – Rejecting a change of a final ticket names both statuses

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-01, SR-02 / HD-18
- **Date:** 2026-12-21

## Test description

When a Cancelled ticket is moved to Assigned, the rejection must say "Cannot change status from CANCELLED to ASSIGNED".
Test: `TicketStatusTransitionTest.rejectedChangeOfFinalTicketNamesBothStatuses`.

## RED

- **Commit / tag:** `tdd/HD-18d-red` → [dab89b1](https://github.com/ayberkbycn/helpdesk/commit/dab89b1027a84ad3aa7bab95d2cfbcff326bcef5)
- **Failure output (`docs/tdd/HD-18d-red-output.txt`):**

```text
[ERROR]   TicketStatusTransitionTest.rejectedChangeOfFinalTicketNamesBothStatuses:62 expected: <Cannot change status from CANCELLED to ASSIGNED> but was: <null>
[ERROR] Tests run: 37, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour:** The change was already rejected, but the final-state check threw the
  exception without a message (cycle 3 added the message only to the New → Closed check).

## GREEN

- **Commit:** [834e479](https://github.com/ayberkbycn/helpdesk/commit/834e4792f52fa987a304962402db252eb61c4e0b)
- **What was implemented:** the final-state rejection uses `InvalidStatusTransitionException(status, target)`.
- **Passing output:** `Tests run: 37, Failures: 0, Errors: 0` (`docs/tdd/HD-18d-green-output.txt`).

## REFACTOR

- **Commit:** [ff2253a](https://github.com/ayberkbycn/helpdesk/commit/ff2253a6c8f5848152b05b6d696587d81bb4f329)
- **What changed:** the two checks in `changeStatus` threw the same exception with the same arguments, so they are
  merged into one condition; the misaligned `throw` lines are gone. Tests: 37 passing.

## Still open in HD-18

- Reopened → Closed only by the manager (US-13 criteria 4 and 5), to be planned with HD-10 and HD-11.
- `assign`, `startWork` and `resolve` still throw `InvalidStatusTransitionException` without a message (Onur's
  methods; agreed in the PR #16 review that he moves them in his next card).

## Notes

The test and the code were given by Claude as exact code and typed in, run and committed by the member; see
`docs/process/ai-usage-log.md`.
