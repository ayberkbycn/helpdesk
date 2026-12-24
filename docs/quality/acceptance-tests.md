# Acceptance Tests – Main ticket workflow (HD-33)

- **Work item:** HD-33 – Acceptance tests for the main ticket workflow
- **Member:** Kaan Durusoy
- **Date:** 2026-12-24
- **Test class:** `src/test/java/edu/cbu/team11/helpdesk/acceptance/TicketAcceptanceTest.java`

## What an acceptance test is here

Each test follows one user scenario from start to end through the HTTP API, as the users of the system would
(synthetic users `requester1`, `manager1`, `tech1` from `UserDirectory`, header `X-User`). Requests go through
`TicketController`, `TicketService`, `Ticket` and `TicketRepository` into a real PostgreSQL 16 database started by
Testcontainers; nothing is mocked. Every step checks the answer the user receives, and the final state is read back
from the database. The project guide allows API-level acceptance tests for an API-only product.

These tests check behaviour that was already built test-first in the domain and API work items (HD-4 … HD-11,
HD-18, HD-30, HD-31). They are not TDD cycles, so they were expected to pass on the first run.

## Scenarios

| Test | Scenario | Steps and expected result | Requirements |
| --- | --- | --- | --- |
| `ticketGoesFromReportToClosed` | S1 (SRS §8) normal ticket life | requester1 creates (201, New) → manager1 sets High → assigns tech1 (Assigned) → tech1 starts (In Progress) → resolves with a note (Resolved) → requester1 confirms (Closed). Read back: Closed, High, assignee tech1, note kept | UR-01…UR-05; SR-03…SR-08 |
| `reopenLimitIsReachedAndTheManagerClosesTheTicket` | S2 (SRS §8) reopen limit reached | Resolved ticket reopened twice (reopenCount 1, 2), each time worked on and resolved again. Third reopen: 409 `REOPEN_LIMIT_REACHED`; read back: still Resolved, reopenCount 2. manager1 then confirms: Closed | UR-05; SR-09, SR-08 |
| `onlyTheManagerClosesAReopenedTicket` | Reopened ticket no longer needed | requester1 reopens. requester1 confirms: 403; tech1 confirms: 403; read back: still Reopened. manager1 confirms: Closed (read back) | US-13 criteria 4 and 5; DT-1 row 8; SR-01 |

## Results

| Run | Command | Result | Saved output |
| --- | --- | --- | --- |
| 2026-12-24 10:15, Kaan's laptop, Docker Desktop | `mvn test -Dtest=TicketAcceptanceTest` | `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0` | `docs/quality/HD-33-acceptance-test-output.txt` |
| 2026-12-24 10:17, same laptop, full suite | `mvn test` | `Tests run: 93, Failures: 0, Errors: 0, Skipped: 0` | `docs/quality/HD-33-full-test-output.txt`; CI: checks of the HD-33 pull request |

## Not covered

- Deadlines and overdue tickets (HD-12), own-ticket listing and access (HD-13) and the dashboard (HD-14) are not
  built yet; their acceptance tests follow with those work items.
- Scenario S3 (two managers assign at the same time) is not automated: the API does not yet turn the database's
  rejection of the second update into a status code (known gap in the 23 Dec handover note).

## AI assistance

The test class and this record were written by Claude directly in the member's working copy; the member ran the
tests, checked the output and made the commits. See `docs/process/ai-usage-log.md`.
