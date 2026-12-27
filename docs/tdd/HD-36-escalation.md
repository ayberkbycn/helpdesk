# TDD Cycles - HD-36 - Priority-based escalation (change CHG-01)

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-17, US-11 (acceptance criteria 6, 7 and 8), change CHG-01 / HD-36
- **Date:** 2026-12-27

The change request was recorded and approved first (`docs/requirements/change-log.md`, merged to `main` as
106ef27). This record covers its implementation.

## Test description (documented cycle)

A High ticket gets its priority on Monday at 10:00 and stays New. Its response deadline is 11:00, and the
escalation delay of High is one working hour, so at 12:01 the ticket is escalated.
Test: `TicketEscalationTest.newHighTicketIsEscalatedOneMinuteAfterOneWorkingHourOverdue`.

## RED

- **Commit / tag:** `tdd/HD-36-red` -> [c38e636](https://github.com/ayberkbycn/helpdesk/commit/c38e636)
- **Failure output (saved in `docs/tdd/HD-36-red-output.txt`):**

```text
[ERROR]   TicketEscalationTest.newHighTicketIsEscalatedOneMinuteAfterOneWorkingHourOverdue:41 expected: <true> but was: <false>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled, all 140 existing tests passed with the skeleton (full run with the database, 0 skipped) and
  the escalation delays were already in place (cycle 1). `Ticket.isEscalated` still returned false for every
  ticket.

## GREEN

- **Commit:** [6597f01](https://github.com/ayberkbycn/helpdesk/commit/6597f01)
- **What was implemented:** for a New ticket with deadlines, the escalation time is the response deadline plus
  the escalation delay of the priority, in working hours (`WorkingHours.add`); the ticket is escalated after it.
- **Passing output / CI run:** local `mvn test -Dtest=TicketEscalationTest`: 1 test, 0 failures. The saved file
  `docs/tdd/HD-36-green-output.txt` is the full run after the last step of this branch (157 tests, 0 skipped).
  CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. GREEN 3 replaced the body written in GREEN 2 by the general rule, which reuses
`isOverdue`.

## All cycles on this branch

Only the named test class was run in each step, except for the skeleton and the last step.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 1bc346f | `Priority.escalationDelay()` returns null, `Ticket.isEscalated` returns false. Full run: 140 tests pass, 0 skipped |
| RED 1 | 1c1cebe | Escalation delay per priority: `expected: <PT1H> but was: <null>` (4 tests, 1 failure) |
| GREEN 1 | 56f68d3 | High 1 h, Medium 4 h, Low 9 h (4 pass) |
| RED 2 | c38e636 | New High ticket at 12:01: `expected: <true> but was: <false>` (1 test, 1 failure) |
| GREEN 2 | 6597f01 | A New ticket is escalated after its response deadline plus the delay (1 pass) |
| Guard tests | 0a8cd4b | Four tests that passed on the first run: not escalated at the escalation time; overdue but not yet escalated; never escalated without priority; a ticket that left New is not escalated by the response deadline (5 pass) |
| RED 3 | 60ea80c | Assigned High ticket one minute after its resolution deadline plus one working hour: `expected: <true> but was: <false>` (6 tests, 1 failure) |
| GREEN 3 | a0da0ec | General rule: not overdue, not escalated; otherwise the missed deadline plus the delay (6 pass) |
| Guard tests | b0c7365 | Nine tests that passed on the first run: not escalated at the escalation time of the resolution deadline; Medium (4 working hours, over night); Low (1 working day); High due on Friday 17:00 is escalated after Monday 09:00 (US-11 criterion 7); In Progress and Reopened escalated; Resolved, Closed and Cancelled not (15 pass) |

The API part of this branch (commits 760feff and 19b0c6a) is recorded in `docs/quality/api-tests.md` (Part 8).

## Regression

The change adds a rule and modifies no implemented one, so no existing test was changed or removed:
`git diff main --numstat -- src/test` on the branch shows three test files with 177 added and 0 deleted lines.
The full run has 157 tests: the 140 that existed before the change and 17 new ones.

## Scope and interpretation

- A ticket is escalated when it is overdue (SR-12) and the time is after the missed deadline plus the escalation
  delay of its priority, counted in working hours. At the escalation time itself it is not escalated yet.
- The missed deadline is the response deadline while the ticket is New. A New ticket that is past both deadlines
  is therefore escalated from the first one it missed. Once the ticket leaves New, only the resolution deadline
  counts.
- A ticket that is assigned after it was escalated is no longer escalated until it also misses the resolution
  deadline by more than the delay.
- Escalated is calculated like overdue. It is not a status, it is not stored and nothing is sent to anyone.
- The readings A9 and A10 apply: a Reopened ticket can be escalated; a changed priority moves the deadlines and
  with them the escalation time.
- The delays are a choice of the team, not confirmed by a client (assumption A11).
- Not in this work item: the number of escalated tickets on the dashboard (changed SR-15, HD-14).

## Notes

- The policy, the skeleton, the tests and the production code were drafted with AI assistance (Claude). This is
  logged in `docs/process/ai-usage-log.md`. The team agreed to the policy before it was recorded; the member ran
  every step on his own machine and made the commits.
