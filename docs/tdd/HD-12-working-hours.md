# TDD Cycles - HD-12 (part 1) - Working hours and allowed times

- **Member(s):** Onur Fidan
- **Requirement / work item:** SR-11, FS-2, US-11 (acceptance criteria 1 and 3) / HD-12
- **Date:** 2026-12-27

HD-12 is delivered in two pull requests. This record covers part 1: the calculation of working time and the
allowed time of each priority. Part 2 stores the deadlines on the ticket when the priority is set and flags
overdue tickets (US-11 criteria 2, 4 and 5, SR-12).

## Test description (documented cycle)

One working hour added to Monday 10:00 gives Monday 11:00.
Test: `WorkingHoursTest.timeIsAddedWithinTheSameWorkingDay`.

## RED

- **Commit / tag:** `tdd/HD-12-red` -> [fdf6400](https://github.com/ayberkbycn/helpdesk/commit/fdf6400)
- **Failure output (saved in `docs/tdd/HD-12-red-output.txt`):**

```text
[ERROR]   WorkingHoursTest.timeIsAddedWithinTheSameWorkingDay:23 expected: <2026-12-21T08:00:00Z> but was: <null>
[ERROR] Tests run: 1, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the existing tests passed with the skeleton (102 tests in the `Ticket*Test` run, 0
  skipped). `WorkingHours.add` returned null. The expected value is printed in UTC: 08:00Z is 11:00 in Istanbul.

## GREEN

- **Commit:** [10beb9f](https://github.com/ayberkbycn/helpdesk/commit/10beb9f)
- **What was implemented:** the duration is added to the start time. Working hours are not considered yet; each
  later cycle forces one more part of the rule.
- **Passing output / CI run:** local `mvn test -Dtest=WorkingHoursTest`: 1 test, 0 failures. The saved file
  `docs/tdd/HD-12-green-output.txt` is the full run after the last step of this branch (116 tests, 0 skipped).
  CI: checks of the pull request.

## REFACTOR

No separate refactoring commit. The helper methods `nextWorkingDayStart`, `isWeekend` and `firstWorkingMoment`
were introduced in GREEN 3 and GREEN 4 as part of making the tests pass, and `add` stayed a single short loop.

## All cycles on this branch

Only the named test class was run in each step, except for the skeleton and the last step. Times in the failure
messages are in UTC, three hours behind Istanbul.

| Step | Commit | What happened |
| --- | --- | --- |
| Skeleton | 829d5b5 | `WorkingHours.add(from, workingTime)` returns null |
| RED 1 | fdf6400 | Same day: `expected: <2026-12-21T08:00:00Z> but was: <null>` (1 test, 1 failure) |
| GREEN 1 | 10beb9f | Plain addition (1 pass) |
| RED 2 | 140938c | Monday 17:00 + 1 h: `expected: <2026-12-22T06:00:00Z> but was: <2026-12-21T15:00:00Z>`, that is Monday 18:00 instead of Tuesday 09:00 (2 tests, 1 failure) |
| GREEN 2 | f233f2d | Count only up to 17:30, continue at 08:30 on the next day (2 pass) |
| RED 3 | 3fb063e | Friday 17:00 + 1 h (US-11 criterion 3): `expected: <2026-12-28T06:00:00Z> but was: <2026-12-26T06:00:00Z>`, that is Saturday instead of Monday (3 tests, 1 failure) |
| GREEN 3 | 61f5400 | Continue on the next working day (3 pass) |
| RED 4 | 2e60583 | Start outside working hours, + 1 h (6 tests, 3 failures). Monday 07:00: `expected: <2026-12-21T06:30:00Z> but was: <2026-12-21T05:00:00Z>`, 08:00 instead of 09:30. Monday 20:00: `expected: <2026-12-22T06:30:00Z> but was: <2026-12-22T09:00:00Z>`, Tuesday 12:00 instead of 09:30. Saturday 12:00: `expected: <2026-12-28T06:30:00Z> but was: <2026-12-26T10:00:00Z>`, Saturday 13:00 instead of Monday 09:30 |
| GREEN 4 | 0b6b73d | A start outside working hours is moved to the next opening time (6 pass) |
| Guard tests | 59c0226 | Four tests that passed on the first run: a full day from 08:30 ends at 17:30 of the same day; 17:30 itself is outside working hours; 3 working days; 5 working days across a weekend (10 pass) |
| Skeleton | 8b51f45 | `Priority.responseTime()` and `resolutionTime()` return null |
| RED 5 | fb146ad | Allowed times: `expected: <PT1H> but was: <null>`, `<PT4H>`, `<PT9H>` (3 tests, 3 failures) |
| GREEN 5 | 11ac684 | Each priority carries its two durations (full run: 116 tests pass, 0 skipped) |

## Scope and interpretation

- Working hours are Monday to Friday, 08:30 to 17:30, Europe/Istanbul. 08:30 is inside, 17:30 is outside.
- A duration that fills the rest of the day exactly ends at 17:30 of that day, not at 08:30 of the next.
- If the start is outside working hours, counting starts at the next 08:30 of a working day (FS-2).
- One working day is 9 working hours and no lunch break is excluded (assumption A2). Public holidays are
  working days (assumption A3).
- Allowed times (FS-2): High 1 h and 9 h, Medium 4 h and 27 h, Low 9 h and 45 h (response and resolution).
- `Priority` is stored by name, so the database and the JSON of the API are not affected; the full run with the
  database confirms it.
- Not covered: zero or negative durations. Nothing uses the calculation yet; part 2 connects it to the ticket.
- The private constructor of `WorkingHours` is never called, so the line coverage of the domain package is
  slightly below the 100% recorded in HD-34.

## Notes

- The skeletons, the tests and the production code were drafted with AI assistance (Claude). This is logged in
  `docs/process/ai-usage-log.md`. The member ran every step on his own machine and made the commits.
