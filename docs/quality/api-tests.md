# API Tests – Create and read tickets (HD-30)

- **Work item:** HD-30 – REST API: create and read tickets
- **Member:** Onur Fidan
- **Date:** 2026-12-22

## What is tested

The tests send HTTP requests with MockMvc to the started Spring application. A request passes through
`TicketController`, `TicketService`, the domain class `Ticket` and `TicketRepository` into a real PostgreSQL 16
database that Testcontainers starts for the test run. Nothing is mocked.

| Test (`TicketApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `requesterCreatesTicket` | `POST /api/tickets` returns 201, a `Location` header and a ticket with status New, the caller as owner and a creation time | SR-03, US-01 criterion 1 |
| `createdTicketCanBeReadBack` | The address in `Location` returns the stored ticket with the same values | SR-03 |
| `priorityInTheCreateRequestIsIgnored` | A `priority` sent with the create request has no effect; the new ticket has no priority | US-01 criterion 4 |
| `ticketWithMissingFieldsIsRejectedWithTheirNames` | Empty title and no location: 400 `MISSING_FIELDS`, and both field names are listed | SR-03, US-01 criterion 2 |
| `ticketWithUnknownCategoryIsRejected` | Category `FURNITURE`: 400 `UNKNOWN_CATEGORY` | SR-03, US-01 criterion 3 |
| `requestWithoutUserHeaderIsRejected` | No `X-User` header: 401 `UNKNOWN_USER` | SRS "Users and roles" |
| `requestFromUnknownUserIsRejected` | `X-User: nobody`: 401 `UNKNOWN_USER` | SRS "Users and roles" |
| `unknownTicketIsNotFound` | `GET /api/tickets/999999`: 404 `TICKET_NOT_FOUND` | – |

US-01 criterion 3 was left open in HD-21, because the domain uses the enum `Category`. It is delivered here.

## Test-first evidence

The eight tests were written and run before any production code of this work item existed.

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 5324c92 | 48 tests, 8 failures, all in `TicketApiTest`. Seven tests got 404 instead of 201, 400 or 401, because the endpoints did not exist. `unknownTicketIsNotFound` got the 404 it expects but no error body | `HD-30-api-red-output.txt` |
| GREEN | 2ae4963 | 48 tests, 0 failures, 0 errors, 0 skipped | `HD-30-api-green-output.txt` |

This is one step for the whole API slice, not one cycle per rule. The business rules behind these endpoints were
written test-first earlier, one rule at a time (HD-4, HD-21); their records are in `docs/tdd/`.

## Design decisions (input for the architecture section)

- **Layers:** `api` (HTTP, JSON, status codes) -> `application` (use cases, transactions, user lookup) ->
  `domain` (business rules) -> `persistence`. `TicketService` contains no business rule; it finds the acting
  user, calls the domain class and saves the result.
- **Simulated authentication:** the `X-User` header names one of seven fixed synthetic users in
  `UserDirectory`. The role comes from the directory, not from the request. There is no password; this is not
  suitable for real use.
- **Errors:** a rejected request returns `{"error": CODE, "message": TEXT}`; `MISSING_FIELDS` adds
  `missingFields`.
- **Time:** one `Clock` bean (`ClockConfiguration`) is passed to the domain methods that record a time.
- **Category** is received as text and checked in the service. An empty category is left to `Ticket.create`,
  so that it is reported together with the other missing fields.

## Not covered

- `GET /api/tickets/{id}` does not yet limit a requester to their own tickets (US-02 criterion 2, NFR-02).
  This belongs to HD-13.
- Any known user can create a ticket, not only requesters. US-01 and SR-03 do not decide this.
- Setting the priority, assigning, starting work and resolving were added in HD-31 (part 2 of this document).

## Results

| Where | Result | Evidence |
| --- | --- | --- |
| Local (Onur, Windows 11, Docker Engine 29.10.2), 2026-12-22 19:51 | `Tests run: 48, Failures: 0, Errors: 0, Skipped: 0` | `HD-30-api-green-output.txt` |
| CI (GitHub Actions, `ubuntu-latest`) | Checks of the HD-30 pull request | Pull request page |

# Part 2 – Ticket workflow (HD-31)

- **Work item:** HD-31 – REST API: priority, assign, start work, resolve
- **Member:** Onur Fidan
- **Date:** 2026-12-22

## What is tested

Same setup as part 1: MockMvc requests through controller, service, domain class and repository into a real
PostgreSQL database. The business rules themselves were written test-first in HD-6, HD-7, HD-8 and HD-9; these
tests show that each rule is reachable over HTTP and that a rejection becomes the right status code.

| Test (`TicketWorkflowApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `managerSetsPriority` | `PUT .../priority` by the manager returns 200 and the priority | SR-04, US-04 |
| `requesterCannotSetPriority` | The same request by a requester: 403 `FORBIDDEN` | SR-04 |
| `unknownPriorityIsRejected` | Priority `URGENT`: 400 `UNKNOWN_PRIORITY` | SR-04 |
| `managerAssignsTicket` | `POST .../assign` by the manager: 200, status Assigned, assignee `tech1` | SR-05, US-05 |
| `technicianCannotAssign` | Assign by a technician: 403 `FORBIDDEN` | SR-05 |
| `inactiveTechnicianCannotBeAssigned` | Assign to the inactive `tech3`: 400 `INVALID_ASSIGNEE` | SR-05 |
| `unknownTechnicianCannotBeAssigned` | Assign to a name that is not in the user directory: 400 `INVALID_ASSIGNEE` | SR-05 |
| `assignedTicketCannotBeAssignedAgain` | Second assign: 409 `INVALID_STATUS_TRANSITION` | SR-01, SR-05 |
| `assignedTechnicianStartsWork` | `POST .../start` by the assignee: 200, status In Progress | SR-06, US-06 |
| `otherTechnicianCannotStartWork` | Start by another technician: 403 `FORBIDDEN` | SR-06 |
| `workCannotStartOnNewTicket` | Start on a New ticket: 409 `INVALID_STATUS_TRANSITION` | SR-01, SR-06 |
| `ticketGoesFromNewToResolvedAndIsStored` | Create, set priority, assign, start, resolve; a later `GET` returns status Resolved with priority, assignee, note and resolution time | SR-03 to SR-07 |
| `resolveWithoutNoteIsRejected` | Resolve with a blank note: 400 `MISSING_FIELDS` naming `resolutionNote` | SR-07, US-07 |
| `operationOnUnknownTicketIsNotFound` | Start on ticket 999999: 404 `TICKET_NOT_FOUND` | – |

## Test-first evidence

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 5c6161f | 62 tests, 14 failures, all in `TicketWorkflowApiTest`. Thirteen tests got 404 instead of 200, 400, 403 or 409, because the endpoints did not exist. `operationOnUnknownTicketIsNotFound` got 404 but no error body | `HD-31-api-red-output.txt` |
| GREEN | c351df7 | 62 tests, 0 failures, 0 errors, 0 skipped | `HD-31-api-green-output.txt` |

## Design decisions

- **Status codes:** 401 the caller is unknown; 403 the caller is known but may not do this; 409 the ticket is
  not in a status that allows the action; 400 the request itself is wrong (missing or unknown value).
- **Every use case has the same shape:** find the user, load the ticket, call one method of `Ticket`, save.
- **The technician is named by user name** in the assign request and looked up in `UserDirectory`. A name that
  is not in the directory is treated like any other invalid assignee.

## Not covered

- `InvalidStatusTransitionException` carries a message only when it comes from `changeStatus` (HD-18). For
  assign, start and resolve the API returns a general text, so SR-01 ("name the current and the requested
  status") is not met for these three actions yet.
- Two users changing the same ticket at the same time (SRS scenario S3): the database rejects the second save
  (HD-27), but the API does not map this to a status code yet.
- A request that has both an invalid value and a caller who is not allowed can return 400 instead of 403,
  because the value is checked before the domain rule runs.
- Confirm, reopen, cancel, the ticket list and the dashboard have no endpoints yet (HD-10 to HD-16).

## Results

| Where | Result | Evidence |
| --- | --- | --- |
| Local (Onur, Windows 11, Docker Engine 29.10.2), 2026-12-22 20:14 | `Tests run: 62, Failures: 0, Errors: 0, Skipped: 0` | `HD-31-api-green-output.txt` |
| CI (GitHub Actions, `ubuntu-latest`) | Checks of the HD-31 pull request | Pull request page |

# Part 3 – Confirm resolution (HD-10)

- **Work item:** HD-10 – US-08 Confirm resolution
- **Member:** Onur Fidan
- **Date:** 2026-12-22

The rule was written test-first in the domain (`docs/tdd/HD-10-confirm-resolution.md`). These tests show that it
is reachable over HTTP. Setup as in parts 1 and 2.

| Test (`TicketConfirmApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `ownerConfirmsResolvedTicketAndItIsStoredAsClosed` | `POST .../confirm` by the owner returns 200 and status Closed; a later `GET` returns Closed | SR-08, US-08 criterion 1 |
| `managerClosesResolvedTicket` | The same request by the manager: 200, Closed | SR-08, US-08 criterion 2 |
| `otherRequesterCannotConfirm` | The same request by `requester2`: 403 `FORBIDDEN`; the ticket is still Resolved | SR-08, US-08 criterion 3 |
| `newTicketCannotBeConfirmed` | Confirm on a New ticket: 409 `INVALID_STATUS_TRANSITION` with the message "Cannot change status from NEW to CLOSED" | SR-01, SR-08 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 0a1e433 | `TicketConfirmApiTest` alone: 4 tests, 4 failures; 404 instead of 200, 403 or 409, because the endpoint did not exist | `HD-10-api-red-output.txt` |
| GREEN | 164ec50 | Full run: 72 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-10-green-output.txt` |

No new status code or error mapping was needed: the 403 and 409 mappings of HD-31 apply. For confirm the 409
message names both statuses, because `Ticket.confirm` throws the exception with them.

# Part 4 – Reopen (HD-11)

- **Work item:** HD-11 – US-09 Reopen (limit)
- **Member:** Onur Fidan
- **Date:** 2026-12-23

The rule was written test-first in the domain (`docs/tdd/HD-11-reopen.md`). These tests show that it is
reachable over HTTP and that the reopen count is stored in the database (new column, migration V2).

| Test (`TicketReopenApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `ownerReopensResolvedTicketAndItIsStored` | `POST .../reopen` by the owner: 200, status Reopened, `reopenCount` 1, assignee still `tech1`; a later `GET` returns the same | SR-09, US-09 criterion 1 |
| `reopenedTicketCanBeWorkedOnAndResolvedAgain` | After a reopen, `tech1` starts work (In Progress) and resolves again (Resolved, `reopenCount` still 1) | DT-1 row 7 |
| `thirdReopenIsRejectedAndTheTicketStaysResolved` | After two reopens the third returns 409 `REOPEN_LIMIT_REACHED`; a later `GET` returns Resolved and `reopenCount` 2 | SR-09, US-09 criterion 2 |
| `managerCannotReopen` | Reopen by the manager: 403 `FORBIDDEN` | SR-09 |
| `closedTicketCannotBeReopened` | Reopen after confirm: 409 `INVALID_STATUS_TRANSITION`, "Cannot change status from CLOSED to REOPENED" | SR-09, US-09 criterion 3, SR-01 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 9a0ff67 | `TicketReopenApiTest` alone: 5 tests, 5 failures; 404 instead of 200, 403 or 409, because the endpoint did not exist | `HD-11-api-red-output.txt` |
| GREEN | e2897e6 | Full run: 85 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-11-green-output.txt` |

New in the API: the ticket response has the field `reopenCount`, and `ReopenLimitReachedException` is mapped to
409 `REOPEN_LIMIT_REACHED`.

# Part 5 – Cancel (HD-16)

- **Work item:** HD-16 – US-03 Cancel
- **Member:** Kaan Durusoy
- **Date:** 2026-12-24

The rule was written test-first in the domain (`docs/tdd/HD-16-cancel.md`). These tests show it over HTTP with
the database.

| Test (`TicketCancelApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `ownerCancelsNewTicketAndItIsStored` | `POST .../cancel` by the owner: 200, status Cancelled; a later `GET` returns the same | SR-10, US-03 criterion 1 |
| `assignedTicketCannotBeCancelled` | Cancel after assignment: 409 `INVALID_STATUS_TRANSITION`, "Cannot change status from ASSIGNED to CANCELLED" | SR-10, US-03 criterion 2, SR-01 |
| `otherRequesterCannotCancel` | Cancel by `requester2`: 403; a later `GET` returns New | SR-10 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | eaa028d | `TicketCancelApiTest` alone: 3 tests, 3 failures; 404 instead of 200, 409 or 403, because the endpoint did not exist | `HD-16-api-red-output.txt` |
| GREEN | 957c5e1 | Full run: 99 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-16-full-test-output.txt` |

No new status code or error mapping was needed.

# Part 6 – Own tickets (HD-13)

- **Work item:** HD-13 – US-02 Own tickets
- **Member:** Ayberk Bayçın
- **Date:** 2026-12-27

The rule was written test-first in the domain (`docs/tdd/HD-13-own-tickets.md`). These tests show it over HTTP
with the database. Other test classes share the database, so the list tests check the owner of every returned
ticket and the IDs created in the test instead of an exact total.

| Test (`TicketVisibilityApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `otherRequesterCannotOpenTicket` | `GET /api/tickets/{id}` of `requester1`'s ticket by `requester2`: 403 `FORBIDDEN` | US-02 criterion 2, SR-14, NFR-02 |
| `requesterListsOnlyTheirOwnTickets` | `requester3` creates 3 tickets, `requester1` one: `GET /api/tickets` by `requester3` returns only tickets owned by `requester3`, including the 3, and not `requester1`'s | US-02 criterion 1, SR-14 |
| `managerListsTicketsOfAllRequesters` | `GET /api/tickets` by `manager1` contains tickets of `requester1` and `requester2` | SR-14 (decision: staff see all) |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | e09c2c6 | `TicketVisibilityApiTest` alone: 3 tests, 3 failures, 0 skipped; 200 instead of 403 (the gap), 405 for the missing list endpoint | `HD-13-api-red-output.txt` |
| GREEN | 64dd860 | `TicketVisibilityApiTest`: 3 tests pass; full run: 103 tests, 0 failures, 0 errors, 0 skipped | `HD-13-api-green-output.txt`, `docs/tdd/HD-13-full-test-output.txt` |

New in the API: `GET /api/tickets`. No new status code or error mapping was needed.

# Part 7 – Deadlines and overdue (HD-12)

- **Work item:** HD-12 – US-11 Deadlines and overdue
- **Member:** Onur Fidan
- **Date:** 2026-12-27

The rules were written test-first in the domain (`docs/tdd/HD-12-working-hours.md`,
`docs/tdd/HD-12-deadlines-overdue.md`). These tests show them over HTTP with the database. The application reads
the time from a `Clock` bean (SR-11). This test class replaces it with a clock that the test moves (`TestClock`,
a `@Primary` bean in a nested test configuration), so the test decides when the priority is set and when the
ticket is read. The other test classes keep the system clock.

| Test (`TicketDeadlineApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `settingThePriorityReturnsBothDeadlines` | Priority High set on Monday 10:00: `responseDeadline` is Monday 11:00 and `resolutionDeadline` Tuesday 10:00 (returned in UTC), `overdue` is false | SR-04, FS-2, US-11 criterion 2 |
| `ticketIsOverdueAfterTheResponseDeadlineUntilItIsAssigned` | At 11:01 a `GET` returns the stored deadline and `overdue` true; the answer to the assignment has `overdue` false | SR-12, US-11 criterion 4 |
| `ticketWithoutPriorityHasNoDeadlinesAndIsNotOverdue` | A ticket without priority: both deadlines are `null` and `overdue` is false, also months later | FS-2 (no priority, no deadline) |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| Integration test | 6ef6c23 | `TicketPersistenceTest.deadlinesSetWithThePriorityAreReadBack` passed on the first run (4 tests, 0 skipped); the columns of migration V3 already existed | – |
| RED | 1ccab5c | `TicketDeadlineApiTest` alone: 3 tests, 3 failures, 0 skipped; `No value at JSON path "$.responseDeadline"` in two tests and `"$.overdue"` in one, because the response did not have these fields | `HD-12-api-red-output.txt` |
| GREEN | 1b36b52 | Full run: 140 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-12-deadlines-green-output.txt` |

New in the API: every ticket in a response has `responseDeadline`, `resolutionDeadline` and `overdue`. `overdue`
is calculated by `Ticket.isOverdue` at the time of the request and is not stored. No new endpoint, status code or
error mapping was needed.

Not covered over HTTP: overdue by the resolution deadline and the statuses after Assigned (covered by
`TicketOverdueTest` in the domain), and the list endpoint, which uses the same response.

# Part 8 – Escalation (HD-36, change CHG-01)

- **Work item:** HD-36 – CHG-01 Priority-based escalation
- **Member:** Onur Fidan
- **Date:** 2026-12-27

The rule was written test-first in the domain (`docs/tdd/HD-36-escalation.md`). The test below shows it over
HTTP with the database. It was added to `TicketDeadlineApiTest`, because that class controls the clock of the
application (Part 7).

| Test (`TicketDeadlineApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `overdueTicketIsEscalatedAfterTheDelayOfItsPriority` | Priority High set on Monday 10:00 and the ticket stays New: at 11:01 `overdue` is true and `escalated` false; at 12:01 `escalated` is true; the answer to the assignment has `escalated` false | SR-17, US-11 criterion 6 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 760feff | `TicketDeadlineApiTest` alone: 4 tests, 1 failure, 0 skipped; `No value at JSON path "$.escalated"`, because the response did not have the field. The three tests of Part 7 passed | `HD-36-api-red-output.txt` |
| GREEN | 19b0c6a | Full run: 157 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-36-green-output.txt` |

New in the API: every ticket in a response has `escalated`, calculated by `Ticket.isEscalated` at the time of the
request and not stored. No new endpoint, status code or error mapping was needed.

# Part 9 – Reassignment (HD-37, change CHG-02)

- **Work item:** HD-37 – CHG-02 Manager can reassign an open ticket
- **Member:** Kaan Durusoy
- **Date:** 2026-12-28

The rule was written test-first in the domain (`docs/tdd/HD-37-reassignment.md`). The tests below show it over
HTTP with the database. One of them replaces a test that asserted the old rule.

| Test (`TicketWorkflowApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `managerReassignsAssignedTicketToAnotherTechnician` (replaces `assignedTicketCannotBeAssignedAgain`, which expected `409 INVALID_STATUS_TRANSITION`) | Ticket assigned to `tech1`, then to `tech2`: `200`, status `ASSIGNED`, assignee `tech2` | SR-05, US-05 criterion 4 |
| `ticketCannotBeReassignedToItsCurrentTechnician` | Ticket assigned to `tech1`, then to `tech1` again: `400 INVALID_ASSIGNEE` | SR-05, US-05 criterion 5 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| API tests | 6c4cf9c | `TicketWorkflowApiTest` alone: 15 tests, 0 failures, 0 skipped. No RED: the endpoint already calls `Ticket.assign`, which was changed test-first in the domain | `HD-37-api-output.txt` |
| Full run | see `docs/tdd/HD-37-reassignment.md` | 175 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-37-full-output.txt` |

No new endpoint, status code or error mapping was needed.

# Part 10 – Dashboard (HD-14)

- **Work item:** HD-14 – US-12 Dashboard
- **Member:** Kaan Durusoy
- **Date:** 2026-12-28

The counting rules and the manager check were written test-first in the domain (`docs/tdd/HD-14-dashboard.md`).
Other test classes share the database, so the first test compares the count before and after its own
assignment.

| Test (`TicketDashboardApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `managerSeesAnAssignmentInTheOpenTicketsOfTheTechnician` | After the manager assigns a new ticket to `tech2`, `openTicketsPerTechnician.tech2` is one higher | SR-15, US-12 criterion 1 |
| `dashboardHasTheOverdueEscalatedAndClosedCounts` | The answer has `overdueTickets`, `escalatedTickets` and `closedInLast7Days` | SR-15, US-12 criterion 2, CHG-01 |
| `technicianAndRequesterCannotOpenTheDashboard` | `tech1` and `requester1` get `403 FORBIDDEN` | US-12 criterion 3 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 2fca2a8 | `TicketDashboardApiTest` alone: 3 tests, 3 failures, 0 skipped; `Status expected:<200> but was:<400>` and `expected:<403> but was:<400>`, because `dashboard` was read as a ticket ID | `HD-14-api-red-output.txt` |
| GREEN | b175da4 | 3 tests, 0 failures, 0 skipped | `HD-14-api-green-output.txt` |
| Full run | see `docs/tdd/HD-14-dashboard.md` | 184 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-14-full-output.txt` |

New in the API: `GET /api/tickets/dashboard`. No new status code or error mapping was needed; the manager check
uses the existing `403 FORBIDDEN`.

# Part 11 – Status history (HD-17)

- **Work item:** HD-17 – US-14 History
- **Member:** Kaan Durusoy
- **Date:** 2026-12-29

The recording of the changes was written test-first in the domain (`docs/tdd/HD-17-history.md`).

| Test (`TicketHistoryApiTest`) | What it shows | Requirement |
| --- | --- | --- |
| `ownerSeesTheStatusHistoryInTimeOrder` | After create (`requester1`), assign (`manager1`) and start (`tech1`), the owner gets three entries in this order with `fromStatus`, `toStatus`, `changedBy` and `changedAt`; the first has no `fromStatus` | SR-16, US-14 criteria 1 and 2 |
| `otherRequesterCannotSeeTheHistory` | `requester2` gets `403 FORBIDDEN` for the ticket of `requester1` | SR-14, NFR-02 |

| Step | Commit | Result | Saved output |
| --- | --- | --- | --- |
| RED | 2d532dd | `TicketHistoryApiTest` alone: 2 tests, 2 failures, 0 skipped; `Status expected:<200> but was:<404>` and `expected:<403> but was:<404>`, because the endpoint did not exist | `HD-17-api-red-output.txt` |
| GREEN | 8e5764d | 2 tests, 0 failures, 0 skipped | `HD-17-api-green-output.txt` |
| Full run | see `docs/tdd/HD-17-history.md` | 201 tests, 0 failures, 0 errors, 0 skipped | `docs/tdd/HD-17-full-output.txt` |

New in the API: `GET /api/tickets/{id}/history`. No new status code or error mapping was needed.
