# TDD Cycle - HD-6 - Only the manager may set priority

- **Member(s):** Ayberk Bayçın
- **Requirement / work item:** SR-04, US-04 (acceptance criteria 1 and 2) / HD-6
- **Date:** 2026-12-17

## Test description

Only a user with the role MANAGER may set a ticket's priority. Anyone else is rejected with
`UnauthorizedActionException` and the priority stays unchanged (criterion 2). When the manager sets a
priority, the ticket stores it (criterion 1).
Tests: `TicketPriorityTest.nonManagerCannotSetPriority`, `TicketPriorityTest.managerCanSetPriority`.

## Skeleton

- **Commit:** [3ea51f4](https://github.com/ayberkbycn/helpdesk/commit/3ea51f4). Adds `Priority`, `Role`, `User`,
  `UnauthorizedActionException` and two empty methods on `Ticket` (`getPriority()` returns `null`,
  `setPriority(priority, actor)` does nothing), so that the RED test fails on behaviour, not on compilation.
  8 existing tests still passed.

## RED (cycle 1)

- **Commit / tag:** `tdd/HD-6-red` -> [8c1fde4](https://github.com/ayberkbycn/helpdesk/commit/8c1fde4)
- **Failure output (copied from `mvn test`, saved in `docs/tdd/HD-6-red-output.txt`):**

```text
[ERROR] Failures:
[ERROR]   TicketPriorityTest.nonManagerCannotSetPriority:20 Expected edu.cbu.team11.helpdesk.domain.UnauthorizedActionException to be thrown, but nothing was thrown.
[ERROR] Tests run: 9, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour (not a compile or environment error):**
  The code compiled and the 8 existing tests passed. Only the new assertion failed, because
  `setPriority` accepted any user without checking the role.

## GREEN (cycle 1)

- **Commit:** [dc13c54](https://github.com/ayberkbycn/helpdesk/commit/dc13c54)
- **What was implemented:** `setPriority` throws `UnauthorizedActionException` when the actor is not a
  manager. The priority value is deliberately not stored yet; no test required it.
- **Passing output:** local `mvn test`: `Tests run: 9, Failures: 0, Errors: 0`.

## RED (cycle 2)

- **Commit / tag:** `tdd/HD-6-red-2` -> [c2dae32](https://github.com/ayberkbycn/helpdesk/commit/c2dae32)
- **Failure output (Surefire report, saved in `docs/tdd/HD-6-red-2-output.txt`):**

```text
edu.cbu.team11.helpdesk.domain.TicketPriorityTest.managerCanSetPriority <<< FAILURE!
org.opentest4j.AssertionFailedError: expected: <HIGH> but was: <null>
Tests run: 10, Failures: 1, Errors: 0, Skipped: 0
```

- **Why this failure shows missing behaviour:** the manager passed the role check, but the ticket did not
  keep the priority; `getPriority()` still returned `null`. The cycle-1 test kept passing.

## GREEN (cycle 2)

- **Commit:** [9c2976c](https://github.com/ayberkbycn/helpdesk/commit/9c2976c)
- **What was implemented:** a `priority` field on `Ticket`; `setPriority` stores the value after the role
  check and `getPriority()` returns it.
- **Passing output:** local `mvn test`: `Tests run: 10, Failures: 0, Errors: 0` (17 December 2026, 20:40).
  CI run on pull request #8 (head of the branch, after the refactoring): [run 50117632468](https://github.com/ayberkbycn/helpdesk/actions/runs/50117632468/job/154530988320)

## REFACTOR

- **Commit:** [66cfe2f](https://github.com/ayberkbycn/helpdesk/commit/66cfe2f). The role check was extracted from
  `setPriority` into the private helper `requireManager(User actor)`, because the same manager-only rule is
  planned for assignment (US-05) and closing a Reopened ticket (US-13 criterion 4). No test was changed.
- **Tests still green:** local `mvn test` after the refactoring: `Tests run: 10, Failures: 0, Errors: 0` (17 December 2026, 20:43). CI run on pull request #8 (head of the branch, after the refactoring): [run 50117632468](https://github.com/ayberkbycn/helpdesk/actions/runs/50117632468/job/154530988320)

## Scope

Delivered: US-04 criteria 1 and 2 at domain level (role check, stored priority).
Not delivered here: deadline calculation when the priority is set (US-04 criterion 1, second half; covered by
US-11 / HD-12) and rejecting a `null` priority or a `null` actor.

## Notes

- The skeleton and both tests were written by AI (Claude) and copied into the project. The production code for
  the two GREEN steps and the refactoring was given by Claude line by line and typed in by the member.
  The member ran every RED and GREEN step on his own machine and made every commit.
  Logged in `docs/process/ai-usage-log.md`.
