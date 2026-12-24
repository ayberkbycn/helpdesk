# TDD Cycles – HD-16 – Cancel a new ticket

- **Member(s):** Kaan Durusoy
- **Requirement / work item:** US-03, SR-10, DT-1 row 2 / HD-16
- **Date:** 2026-12-24
- **Tests:** `TicketCancelTest` (domain, 3 tests), `TicketCancelApiTest` (API, 3 tests)

## Skeleton

[7b0a1bb](https://github.com/ayberkbycn/helpdesk/commit/7b0a1bb): `Ticket.cancel(User actor)` with an empty body, so the first RED fails on behaviour, not on
compilation.

## Cycle 1 – the owner cancels a New ticket (US-03 criterion 1)

- **RED:** `tdd/HD-16-red` → [55aed33](https://github.com/ayberkbycn/helpdesk/commit/55aed33). `ownerCancelsNewTicket`: `expected: <CANCELLED> but was: <NEW>`
  (`Tests run: 1, Failures: 1`, `docs/tdd/HD-16-red-output.txt`).
- **GREEN:** [839917b](https://github.com/ayberkbycn/helpdesk/commit/839917b). `cancel` sets the status to Cancelled, with no checks yet.

## Cycle 2 – only a New ticket can be cancelled (US-03 criterion 2, SR-01)

- **RED:** [2ae255c](https://github.com/ayberkbycn/helpdesk/commit/2ae255c). `assignedTicketCannotBeCancelled`: `Expected InvalidStatusTransitionException to be
  thrown, but nothing was thrown` (`Tests run: 2, Failures: 1`).
- **GREEN:** [7e394bf](https://github.com/ayberkbycn/helpdesk/commit/7e394bf). Any status other than New is rejected with "Cannot change status from ... to
  CANCELLED"; the ticket stays unchanged.

## Cycle 3 – only the owner can cancel (SR-10)

- **RED:** [b507aae](https://github.com/ayberkbycn/helpdesk/commit/b507aae). `otherRequesterCannotCancel`: `Expected UnauthorizedActionException to be thrown, but
  nothing was thrown` (`Tests run: 3, Failures: 1`).
- **GREEN:** [164d60b](https://github.com/ayberkbycn/helpdesk/commit/164d60b). A caller who is not the owner gets `UnauthorizedActionException`. Order of checks:
  status, then person. Domain tests: 3 passing (`docs/tdd/HD-16-green-output.txt`).

## API

- **RED:** [eaa028d](https://github.com/ayberkbycn/helpdesk/commit/eaa028d). `TicketCancelApiTest` alone: 3 tests, 3 failures, 404 instead of 200, 409 or 403,
  because the endpoint did not exist (`docs/quality/HD-16-api-red-output.txt`).
- **GREEN:** [957c5e1](https://github.com/ayberkbycn/helpdesk/commit/957c5e1). `TicketService.cancel` and `POST /api/tickets/{id}/cancel`. No new error mapping:
  the 403 and 409 mappings already exist.
- **Full run with Docker:** `Tests run: 99, Failures: 0, Errors: 0, Skipped: 0` (`docs/tdd/HD-16-full-test-output.txt`).

## REFACTOR

*No refactoring needed:* `cancel` has the same shape as `confirm` and `reopen` (status check, person check, change).

## Notes

The skeleton, the tests and the code were written by Claude directly in the member's working copy; the member ran
every RED and GREEN, the full suite with Docker, and made every commit. See `docs/process/ai-usage-log.md`.
