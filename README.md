# Help Desk – IT Service Request Workflow

Software Engineering Fall 2026 – Manisa Celal Bayar University – **Team 11** (Kanban)

| Student ID | Name |
| --- | --- |
| 220315074 | Onur Fidan |
| 220315008 | Ayberk Bayçın |
| 220315043 | Kaan Durusoy |

Area leads: Onur Fidan (client contact and requirements), Ayberk Bayçın (CI and delivery),
Kaan Durusoy (board and flow metrics). Every member contributes requirements, tests, code and reviews.

A small web application for a university IT unit (simulated client): requesters open tickets,
the manager classifies and assigns them, technicians resolve them, and requesters confirm or reopen.
All data is synthetic.

## Requirements

- Java 21 (Temurin recommended)
- Maven 3.9+
- Docker Desktop or Docker Engine (integration tests start PostgreSQL in Docker; since process improvement 2 of 2026-12-28 a test run without Docker fails instead of skipping them)
- On Windows, Docker Desktop normally runs on WSL 2. If the installer or Docker Desktop reports that WSL or the "Virtual Machine Platform" feature is missing, run `wsl --install` in an administrator PowerShell and restart the computer.

## Build and test

```bash
mvn verify
```

This compiles the code, runs all tests (start Docker first for the integration tests) and writes:

- test results to `target/surefire-reports/`
- the coverage report to `target/site/jacoco/index.html`

## Configuration

The application reads its database connection from environment variables:

| Variable | Meaning | Default |
| --- | --- | --- |
| `DB_URL` | JDBC URL of the PostgreSQL database | `jdbc:postgresql://localhost:5432/helpdesk` |
| `DB_USER` | Database user | `helpdesk` |
| `DB_PASSWORD` | Database password | `helpdesk` |

The defaults are **only for a local development database**. In the test environment and in any shared
deployment, `DB_PASSWORD` (and usually `DB_USER` and `DB_URL`) **must be set** to values that are not in the
repository. Never commit real passwords; keep them in an `.env` file, which `.gitignore` excludes.

## Run with Docker (recommended)

Starts the application and its PostgreSQL database together:

1. Create your local settings file:
   - Windows (Command Prompt): `copy .env.example .env`
   - Git Bash, Mac, Linux: `cp .env.example .env`

   Open `.env` in a text editor and replace `change-me` after `DB_PASSWORD=` with a password of your own
   (letters and digits). Do this before the first start, because the database is created with this password.
2. Build and start:

   ```bash
   docker compose up -d --build
   ```

   The first build downloads the Java libraries and takes several minutes (about 4 minutes in the HD-32 check).

3. Check <http://localhost:8080/actuator/health> → `{"status":"UP"}`.

**Tests are not run inside the image build** (`Dockerfile` uses `-DskipTests`): in CI the `build-and-test` job runs
all tests before the `docker-image` job builds the image. Before you build an image on your own machine, run
`mvn verify` (with Docker running) so that you do not package untested code.

Stop with `docker compose down` (the data stays in the `db-data` volume; `docker compose down -v` deletes it).

## Run without Docker

The application needs a PostgreSQL database (see Configuration). Then:

```bash
mvn spring-boot:run
```

Health check: <http://localhost:8080/actuator/health> should return `{"status":"UP"}`.

## API

Every request names the acting user in the `X-User` header. Authentication is simulated with fixed synthetic
users: `manager1`, `tech1`, `tech2`, `tech3` (inactive), `requester1`, `requester2`, `requester3`.

| Method and path | What it does | Success | Errors |
| --- | --- | --- | --- |
| `POST /api/tickets` | Creates a ticket from `title`, `category`, `description` and `location` | `201` with the ticket and a `Location` header | `400 MISSING_FIELDS`, `400 UNKNOWN_CATEGORY`, `401 UNKNOWN_USER` |
| `GET /api/tickets` | Lists tickets: a requester gets only their own tickets, technicians and the manager get all | `200` with a list of tickets | `401 UNKNOWN_USER` |
| `GET /api/tickets/dashboard` | The manager's dashboard: `openTicketsPerTechnician` (Assigned, In Progress, Reopened per technician), `overdueTickets`, `escalatedTickets`, `closedInLast7Days` | `200` with the counts | `401 UNKNOWN_USER`, `403 FORBIDDEN` |
| `GET /api/tickets/{id}/history` | The status history of a ticket in time order: `fromStatus`, `toStatus`, `changedBy`, `changedAt` (the first entry is the creation, without `fromStatus`); visible to the same users as the ticket | `200` with a list | `401 UNKNOWN_USER`, `403 FORBIDDEN`, `404 TICKET_NOT_FOUND` |
| `GET /api/tickets/{id}` | Returns one ticket; a requester can open only their own tickets | `200` with the ticket | `401 UNKNOWN_USER`, `403 FORBIDDEN`, `404 TICKET_NOT_FOUND` |
| `PUT /api/tickets/{id}/priority` | The manager sets the priority: `{"priority": "HIGH"}` (`HIGH`, `MEDIUM`, `LOW`) | `200` with the ticket | `400 MISSING_FIELDS`, `400 UNKNOWN_PRIORITY`, `403 FORBIDDEN` |
| `POST /api/tickets/{id}/assign` | The manager assigns an active technician: `{"technician": "tech1"}` (New -> Assigned). Since CHG-02 an Assigned, In Progress or Reopened ticket can be reassigned to another technician (-> Assigned) | `200` with the ticket | `400 MISSING_FIELDS`, `400 INVALID_ASSIGNEE`, `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION` |
| `POST /api/tickets/{id}/start` | The assigned technician starts work (Assigned -> In Progress) | `200` with the ticket | `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION` |
| `POST /api/tickets/{id}/resolve` | The assigned technician resolves the ticket with a note: `{"note": "..."}` (In Progress -> Resolved) | `200` with the ticket | `400 MISSING_FIELDS`, `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION` |
| `POST /api/tickets/{id}/confirm` | The owner of the ticket or the manager confirms the resolution (Resolved -> Closed); only the manager can close a reopened ticket (Reopened -> Closed) | `200` with the ticket | `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION` |
| `POST /api/tickets/{id}/reopen` | The owner reopens a resolved ticket, at most twice (Resolved -> Reopened). The assignee is kept and can start work again | `200` with the ticket | `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION`, `409 REOPEN_LIMIT_REACHED` |
| `POST /api/tickets/{id}/cancel` | The owner cancels a ticket that is still New (New -> Cancelled) | `200` with the ticket | `403 FORBIDDEN`, `409 INVALID_STATUS_TRANSITION` |

The seven operations on an existing ticket also return `401 UNKNOWN_USER` and `404 TICKET_NOT_FOUND`.

Every ticket in a response also carries `responseDeadline`, `resolutionDeadline`, `overdue` and `escalated`. The deadlines are
calculated in working hours (Monday–Friday, 08:30–17:30, Europe/Istanbul) when the manager sets the priority and
are `null` before that; times are returned in UTC. `overdue` is `true` when the ticket is still New after its
response deadline, or Assigned, In Progress or Reopened after its resolution deadline.
`escalated` is `true` when the ticket has stayed overdue for longer than the escalation delay of its priority: 1 working
hour for High, 4 working hours for Medium, 1 working day for Low (change CHG-01).

A Resolved ticket is closed automatically 7 calendar days after its resolution if the requester neither confirms
nor reopens it; the job runs at the start of every hour (US-10, SR-13).

Categories: `HARDWARE`, `NETWORK`, `ACCOUNT_AND_ACCESS`, `SOFTWARE`, `CLASSROOM_EQUIPMENT`.

Example with the application running on port 8080:

```bash
curl -i -X POST http://localhost:8080/api/tickets -H "X-User: requester1" -H "Content-Type: application/json" -d '{"title":"Projector broken","category":"HARDWARE","description":"Projector does not turn on","location":"Building B, Room 204"}'
curl -H "X-User: requester1" http://localhost:8080/api/tickets/1
curl -H "X-User: requester1" http://localhost:8080/api/tickets

# The same ticket through the workflow: set priority, assign, start work, resolve, confirm
curl -X PUT http://localhost:8080/api/tickets/1/priority -H "X-User: manager1" -H "Content-Type: application/json" -d '{"priority":"HIGH"}'
curl -X POST http://localhost:8080/api/tickets/1/assign -H "X-User: manager1" -H "Content-Type: application/json" -d '{"technician":"tech1"}'
curl -X POST http://localhost:8080/api/tickets/1/start -H "X-User: tech1"
curl -X POST http://localhost:8080/api/tickets/1/resolve -H "X-User: tech1" -H "Content-Type: application/json" -d '{"note":"Replaced the projector lamp"}'
curl -X POST http://localhost:8080/api/tickets/1/confirm -H "X-User: requester1"
```

## Project documents

| Document | Location |
| --- | --- |
| Contribution and review rules | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Kanban workflow and policies | [docs/process/kanban-policies.md](docs/process/kanban-policies.md) |
| Definition of Done | [docs/process/definition-of-done.md](docs/process/definition-of-done.md) |
| Meeting records | [docs/process/meetings/](docs/process/meetings/) |
| Project proposal | [docs/proposal/project-proposal.md](docs/proposal/project-proposal.md) |
| Risk register | [docs/process/risk-register.md](docs/process/risk-register.md) |
| AI usage log | [docs/process/ai-usage-log.md](docs/process/ai-usage-log.md) |
| Elicitation records | [docs/requirements/elicitation/](docs/requirements/elicitation/) |
| Backlog and acceptance criteria | [docs/requirements/backlog-v1.md](docs/requirements/backlog-v1.md) |
| Requirements (SRS) with the traceability matrix | [docs/requirements/srs-v1.md](docs/requirements/srs-v1.md) |
| UML models | [docs/models/](docs/models/) |
| Requirement change log | [docs/requirements/change-log.md](docs/requirements/change-log.md) |
| Integration tests | [docs/quality/integration-tests.md](docs/quality/integration-tests.md) |
| API tests | [docs/quality/api-tests.md](docs/quality/api-tests.md) |
| Acceptance tests | [docs/quality/acceptance-tests.md](docs/quality/acceptance-tests.md) |
| Coverage and fault injection | [docs/quality/coverage-and-fault-injection.md](docs/quality/coverage-and-fault-injection.md) |
| NFR-01 response time measurement | [docs/quality/nfr-01-response-time.md](docs/quality/nfr-01-response-time.md), script `scripts/nfr01-load-test.sh` |
| Independent setup check | [docs/delivery/independent-setup.md](docs/delivery/independent-setup.md) |
| Deployment from a registry image and rollback | [docs/delivery/deployment-and-rollback.md](docs/delivery/deployment-and-rollback.md) |
| Release notes 1.0.0 | [docs/delivery/release-1.0.0.md](docs/delivery/release-1.0.0.md) |
