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
- Docker (needed later for integration tests and packaging)

## Build and test

```bash
mvn verify
```

This compiles the code, runs all tests and writes:

- test results to `target/surefire-reports/`
- the coverage report to `target/site/jacoco/index.html`

## Run

```bash
mvn spring-boot:run
```

Health check: <http://localhost:8080/actuator/health> should return `{"status":"UP"}`.

## Project documents

| Document | Location |
| --- | --- |
| Contribution and review rules | [CONTRIBUTING.md](CONTRIBUTING.md) |
| Kanban workflow and policies | [docs/process/kanban-policies.md](docs/process/kanban-policies.md) |
| Definition of Done | [docs/process/definition-of-done.md](docs/process/definition-of-done.md) |
| Meeting records | [docs/process/meetings/](docs/process/meetings/) |
| AI usage log | [docs/process/ai-usage-log.md](docs/process/ai-usage-log.md) |
| Elicitation records | [docs/requirements/elicitation/](docs/requirements/elicitation/) |
