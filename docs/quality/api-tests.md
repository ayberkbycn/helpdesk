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
- Setting the priority, assigning, starting work and resolving have no endpoints yet (next API work item).

## Results

| Where | Result | Evidence |
| --- | --- | --- |
| Local (Onur, Windows 11, Docker Engine 29.10.2), 2026-12-22 19:51 | `Tests run: 48, Failures: 0, Errors: 0, Skipped: 0` | `HD-30-api-green-output.txt` |
| CI (GitHub Actions, `ubuntu-latest`) | Checks of the HD-30 pull request | Pull request page |
