# Integration Tests – Persistence (HD-27)

- **Work item:** HD-27 – Persistence: PostgreSQL, JPA, Flyway and Testcontainers integration tests
- **Member:** Ayberk Bayçın
- **Date:** 2026-12-22

## What is tested

The tests run against a real PostgreSQL 16 database that Testcontainers starts in Docker for the test run and
removes afterwards. The schema is created by the Flyway migrations (`V1` to `V3` since HD-12), the same ones the
application uses.

| Test (`TicketPersistenceTest`) | What it shows | Requirement / risk |
| --- | --- | --- |
| `savedTicketIsReadBackWithAllFields` | A new ticket is stored and read back with title, category, description, location, owner, creation time and status New, without priority or assignee | SR-03, US-01 |
| `assignedTicketKeepsStatusPriorityAndAssignee` | After the manager sets priority and assigns a technician, the stored ticket keeps status Assigned, priority High and the assignee | SR-04, SR-05 |
| `saveBasedOnAnOutdatedCopyIsRejected` | Two copies of the same ticket are loaded; the first save wins, the save based on the outdated copy fails with `ObjectOptimisticLockingFailureException` and the stored priority stays High | SRS scenario S3, risk R6 |
| `deadlinesSetWithThePriorityAreReadBack` (added in HD-12) | After the manager sets priority High, the response and the resolution deadline are stored in the two columns added by `V3__add_deadlines.sql` and read back unchanged | SR-04, FS-2 |
| `statusHistoryIsReadBackInOrder` (added in HD-17) | A ticket created, assigned and started is stored; its three status changes are read back from the table of `V5__create_ticket_status_change.sql` in the same order with status, user and time | SR-16, US-14 |

`HealthEndpointSmokeTest` now also starts the application with its database, so a broken mapping or migration
fails the build.

| Test (`AutoCloseJobTest`, added in HD-15) | What it shows | Requirement |
| --- | --- | --- |
| `jobClosesTicketsResolvedSevenDaysAgoAndKeepsYoungerOnes` | Two tickets resolved through the API on 21 and 22 Dec; the auto-close job run on 28 Dec 10:00 (test clock) stores the first as `CLOSED` and leaves the second `RESOLVED` | SR-13, US-10 criteria 1 and 2 |

## How to run

1. Start Docker Desktop (Windows/Mac) or the Docker service (Linux).
2. Run `mvn test` (or `mvn verify` for the coverage report).

Until 2026-12-28 the database tests were **skipped** without Docker (`@Testcontainers(disabledWithoutDocker = true)`)
and the build still reported success. Since process improvement 2 (HD-38, `docs/process/flow-metrics.md`) they use
`@Testcontainers`: without Docker they fail with an error and the build fails, so a local run cannot pass by
skipping them. CI (GitHub Actions, `ubuntu-latest`) has Docker, so all tests always run there.

Testcontainers is pinned to 1.21.4 in `pom.xml`, because Docker Engine 29 rejects the older client API that
earlier 1.x versions use.

## Results

| Where | Result | Evidence |
| --- | --- | --- |
| Local (Ayberk, Windows 10, Docker Engine 29.10.2), 2026-12-22 17:40 | `Tests run: 40, Failures: 0, Errors: 0, Skipped: 0` | `HD-27-integration-test-output.txt` |
| CI on pull request #19 (GitHub Actions, `ubuntu-latest`), 2026-12-22 | Green; integration tests ran against PostgreSQL in Docker | [run 51085820805](https://github.com/ayberkbycn/helpdesk/actions/runs/51085820805/job/157742629869) |

## Design decision (input for the architecture section)

JPA annotations are placed directly on the domain class `Ticket` instead of a separate persistence entity and
mapper. Reason: less code to write and review in the remaining time; the domain tests do not start Spring, so the
business rules stay testable without a database. Trade-off: the domain package now depends on `jakarta.persistence`
annotations, and `Ticket` keeps a public no-argument constructor that JPA needs. Users are stored as columns of the
ticket table (`owner_*`, `assignee_*`) because there is no separate user store yet.
