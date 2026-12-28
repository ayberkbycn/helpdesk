# TDD Cycles - HD-15 - Auto-close of resolved tickets (US-10)

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-13, US-10 (acceptance criteria 1 and 2) / HD-15
- **Date:** 2026-12-28

## Test description (documented cycle)

A ticket is resolved on Monday 2026-12-14 at 10:00 and the requester does nothing. On Monday 2026-12-21 at 10:00,
exactly 7 calendar days later, the auto-close rule closes it and records the closing time.
Test: `TicketAutoCloseTest.resolvedTicketIsClosedSevenDaysAfterItsResolution`.

## RED

- **Commit / tag:** `tdd/HD-15-red` -> [a2c4d26](https://github.com/ayberkbycn/helpdesk/commit/a2c4d26)
- **Failure output (saved in `docs/tdd/HD-15-red-output.txt`):**

```text
[ERROR]   TicketAutoCloseTest.resolvedTicketIsClosedSevenDaysAfterItsResolution:32 expected: <true> but was: <false>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The skeleton `Ticket.autoClose(clock)` (8bb0b26) compiled and the full run with the database passed with it
  (184 tests, 0 skipped, `HD-15-skeleton-output.txt`); it returned false for every ticket.

## GREEN

- **Commit:** [27dcfea](https://github.com/ayberkbycn/helpdesk/commit/27dcfea)
- **What was implemented:** a Resolved ticket whose resolution time is 7 × 24 hours or more before the clock is
  set to Closed with `closedAt` = now, and `autoClose` returns true; every other ticket is left unchanged and it
  returns false.
- **Passing output:** `mvn test -Dtest=TicketAutoCloseTest#resolvedTicketIsClosedSevenDaysAfterItsResolution`:
  1 test, 0 failures (`HD-15-green-output.txt`). CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. The period is one named constant, `AUTO_CLOSE_AFTER`.

## All cycles on this branch

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 8bb0b26 | `Ticket.autoClose(clock)` returns false. Full run: 184 pass, 0 skipped |
| RED 1 | a2c4d26 | Resolved 7 days ago: `expected: <true> but was: <false>` (1 test, 1 failure) |
| GREEN 1 | 27dcfea | Close after 7 × 24 hours (1 pass) |
| Guard tests | 48b7c76 | Passed on the first run: 6 days 23 hours stays Resolved (US-10 criterion 2); Reopened and New tickets are not closed; a confirmed ticket keeps its closing time (5 pass, `HD-15-guard-output.txt`) |
| Skeleton | fb8553f | `AutoCloseJob` (hourly, `@Scheduled(cron = "0 0 * * * *", zone = "Europe/Istanbul")`) and `TicketService.autoCloseResolvedTickets()` doing nothing. Full run: 189 pass, 0 skipped |
| RED 2 | 06c05c9 | `AutoCloseJobTest` with the database and a test clock: ticket resolved 7 days before the run still `RESOLVED`, `expected:<CLOSED> but was:<RESOLVED>` (1 test, 1 failure) |
| GREEN 2 | 6badad8 | The service loads the tickets, calls `autoClose` on each and saves the closed ones (1 pass) |
| Full run | this commit | `mvn verify` with the database: 190 tests, 0 failures, 0 errors, 0 skipped (`HD-15-full-output.txt`) |

## Regression

No existing rule or test was changed. The full run has 190 tests: the 184 before HD-15 and 6 new ones (five in
`TicketAutoCloseTest`, one in `AutoCloseJobTest`).

## Scope and interpretation

- "7 calendar days" is 7 × 24 hours from the stored resolution time; Europe/Istanbul has no daylight saving time.
  At exactly 7 days the ticket is closed ("7 calendar days ago or earlier", US-10 criterion 1).
- "Without requester action": confirming closes the ticket and reopening makes it Reopened, so a ticket that is
  still Resolved has had no requester action. A ticket resolved again after a reopen counts from the new
  resolution time.
- The job runs at the start of every hour, so a ticket can stay Resolved for up to one hour after it became due.
  The test calls the job directly instead of waiting for the schedule.
- The closing time is stored (`closedAt`, HD-14), so auto-closed tickets count on the dashboard as closed. No
  user is recorded for the automatic close; the status history is HD-17.
- No new endpoint; nothing changes in the API answers except that such tickets are now `CLOSED`.

## Notes

Tests, production code and this record were written by Claude (Anthropic) directly into the files; Kaan ran every
step on his computer, compared the outputs with the expected ones and made the commits. See
`docs/process/ai-usage-log.md`.
