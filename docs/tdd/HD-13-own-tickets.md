# TDD Cycles – HD-13 – Requesters see only their own tickets

- **Member(s):** Ayberk Bayçın
- **Requirement / work item:** US-02, SR-14 (requester part), NFR-02 / HD-13
- **Date:** 2026-12-27
- **Tests:** `TicketVisibilityTest` (domain, 1 test), `TicketVisibilityApiTest` (API, 3 tests)

## Skeleton

[2c6825d](https://github.com/ayberkbycn/helpdesk/commit/2c6825d): `Ticket.requireVisibleTo(User viewer)` with an empty body, so the first RED fails on
behaviour, not on compilation.

## Cycle 1 – another requester cannot open a ticket (US-02 criterion 2, NFR-02)

- **RED:** `tdd/HD-13-red` → [1207d6b](https://github.com/ayberkbycn/helpdesk/commit/1207d6b). `otherRequesterCannotOpenTicket`: `Expected
  UnauthorizedActionException to be thrown, but nothing was thrown` (`Tests run: 1, Failures: 1`,
  `docs/tdd/HD-13-red-output.txt`).
- **GREEN:** [c0d3b4d](https://github.com/ayberkbycn/helpdesk/commit/c0d3b4d). A viewer with the role Requester who is not the owner gets
  `UnauthorizedActionException` (`docs/tdd/HD-13-green-output.txt`).

## API – opening and listing tickets (US-02 criteria 1 and 2)

- **RED:** [e09c2c6](https://github.com/ayberkbycn/helpdesk/commit/e09c2c6). `TicketVisibilityApiTest` alone, with Docker: 3 tests, 3 failures,
  0 skipped. `GET /api/tickets/{id}` by `requester2` returned **200 instead of 403**, so another requester's ticket
  could be read before this change; `GET /api/tickets` returned 405 because the list endpoint did not exist
  (`docs/quality/HD-13-api-red-output.txt`). The production files of the GREEN step were already written and were
  set aside with `git stash` for this run.
- **GREEN:** [64dd860](https://github.com/ayberkbycn/helpdesk/commit/64dd860). `TicketService.get` calls `requireVisibleTo`; new `TicketService.list` and
  `GET /api/tickets`; repository queries `findByOwnerNameOrderByIdAsc` and `findAllByOrderByIdAsc`. 3 tests pass
  (`docs/quality/HD-13-api-green-output.txt`). No new error mapping: the 403 mapping already exists.
- **Full run with Docker:** `Tests run: 103, Failures: 0, Errors: 0, Skipped: 0` (`docs/tdd/HD-13-full-test-output.txt`).

## REFACTOR

*No refactoring needed:* `requireVisibleTo` follows the same pattern as the other person checks in `Ticket`.

## Decisions

- Technicians and the manager can open and list all tickets; US-02 restricts only requesters. The dashboard part of
  SR-14 (only the manager opens it) belongs to HD-14.
- The other endpoints already reject other requesters (role checks, or owner checks in confirm, reopen and cancel),
  so `GET /api/tickets/{id}` was the only open path for NFR-02.

## Notes

A first API RED run was made with Docker Desktop not yet started: the 3 tests were skipped (`Skipped: 3`). That
output was overwritten by the run above and is not used as evidence.
The skeleton, the tests and the code were written by Claude directly in the member's working copy; the member ran
every RED and GREEN, the full suite with Docker, and made every commit. See `docs/process/ai-usage-log.md`.
