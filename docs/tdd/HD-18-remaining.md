# TDD Cycles – HD-18 (cycles 5–7) – Remaining US-13 rules and SR-01 messages

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** SR-01, DT-1 row 8, US-13 acceptance criteria 4 and 5 / HD-18
- **Date:** 2026-12-23
- **Tests:** `TicketStatusTransitionTest` (domain); full suite run with Docker for regression

## Cycle 5 – assign, startWork and resolve rejections name both statuses (SR-01)

- **RED:** `tdd/HD-18e-red` → [99175d0](https://github.com/ayberkbycn/helpdesk/commit/99175d0). Three tests (`rejectedAssignNamesBothStatuses`,
  `rejectedStartWorkNamesBothStatuses`, `rejectedResolveNamesBothStatuses`) failed with
  `expected: <Cannot change status from ...> but was: <null>` (`Tests run: 8, Failures: 3`,
  `docs/tdd/HD-18e-red-output.txt`). The rejections already happened; only the messages were missing.
- **GREEN:** [0dc0914](https://github.com/ayberkbycn/helpdesk/commit/0dc0914). The three throws use `InvalidStatusTransitionException(status, target)`.
  Domain tests: 8 passing. Full run with Docker: `Tests run: 88, Failures: 0, Errors: 0, Skipped: 0`
  ([e912338](https://github.com/ayberkbycn/helpdesk/commit/e912338), `docs/tdd/HD-18e-full-test-output.txt`). The API's 409 answers now carry these
  messages, because `ApiExceptionHandler` passes the exception message through.

## Cycle 6 – the manager closes a reopened ticket (DT-1 row 8, US-13 criterion 4)

- **RED:** `tdd/HD-18f-red` → [540ce80](https://github.com/ayberkbycn/helpdesk/commit/540ce80). `managerClosesReopenedTicket` ended with
  `InvalidStatusTransitionException: Cannot change status from REOPENED to CLOSED` (`Tests run: 9, Errors: 1`,
  `docs/tdd/HD-18f-red-output.txt`): `confirm` accepted only Resolved tickets.
- **GREEN:** [656c7cc](https://github.com/ayberkbycn/helpdesk/commit/656c7cc). `confirm` also accepts Reopened tickets. This deliberately let the owner close
  a reopened ticket too; cycle 7 restricts it.

## Cycle 7 – the owner cannot close a reopened ticket (US-13 criterion 5)

- **RED:** `tdd/HD-18g-red` → [fc2f580](https://github.com/ayberkbycn/helpdesk/commit/fc2f580). `ownerCannotCloseReopenedTicket` failed with
  `Expected UnauthorizedActionException to be thrown, but nothing was thrown` (`Tests run: 10, Failures: 1`,
  `docs/tdd/HD-18g-red-output.txt`).
- **GREEN:** [28d8722](https://github.com/ayberkbycn/helpdesk/commit/28d8722). For a Reopened ticket only the manager may confirm; order of checks: status,
  then person. A technician was already rejected by the existing owner-or-manager check.
- **REFACTOR:** [b715080](https://github.com/ayberkbycn/helpdesk/commit/b715080). No code path used the message-less constructor any more, so it was removed:
  every `InvalidStatusTransitionException` now names the current and requested status (SR-01).
  Full run with Docker: `Tests run: 90, Failures: 0, Errors: 0, Skipped: 0`
  (`docs/tdd/HD-18-remaining-full-test-output.txt`).

## Result for HD-18

All five US-13 acceptance criteria and SR-01 are now implemented in the domain. The fallback text in
`ApiExceptionHandler` ("The ticket is not in a status that allows this action") can no longer be reached; it was
left in place because the file belongs to the API work.

## Notes

- The tests and the code of cycles 5 and 6 were given by Claude as exact code and pasted by the member. From
  cycle 7 on, Claude wrote the test and the code directly into the member's working copy; the member ran every
  test, checked the outputs and made every commit. See `docs/process/ai-usage-log.md`.
- Indentation of pasted lines was corrected by Claude (whitespace only) before the commits.
