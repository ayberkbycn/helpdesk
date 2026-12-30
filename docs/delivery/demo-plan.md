# Demo Plan (about 15 minutes)

> **No demonstration is held.** On 30 December the instructor told the team that there is no presentation for
> this project. The plan is kept because its commands show the main flow and the error cases of `v1.0.0` step
> by step, and anyone can run them against the released image.

- **Work item:** HD-41
- **Revision shown:** `v1.0.0` (image `ghcr.io/ayberkbycn/helpdesk:1.0.0`)
- **Presenters:** not needed (no demonstration); the suggested split below was never agreed

The project guide asks for: the client problem and scope, a normal flow, an invalid or boundary case, a
representative TDD cycle, a trace from a requirement to a test, a CI run, the delivered package, and the evidence
of a requirement change and of a process improvement. Each member must also be able to explain their own
contribution (`docs/final-report.md`, section 11).

## Preparation (before the demo)

1. Docker Desktop running; in the repository: `git checkout v1.0.0`.
2. `.env` with `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:1.0.0`, then `docker compose up -d --no-build`.
3. Wait until `curl.exe http://localhost:8080/actuator/health` answers `{"status":"UP"}` (the first call while
   the application starts may get no answer).
4. Open in the browser: the repository, the release page, the Jira board, the Actions page, and these files:
   `docs/requirements/srs-v1.md` (section 12), `docs/requirements/change-log.md` (CHG-02),
   `docs/tdd/HD-37-reassignment.md`, `docs/process/flow-metrics.md` (process improvement 2).
5. Keep the commands below in a text file to paste. They are written for Windows PowerShell 5.1: `curl.exe`
   (not the `curl` alias) and JSON in single quotes with `\"` inside.

## Running order

| Time | Part | Suggested presenter | What to show |
| --- | --- | --- | --- |
| 0:00–1:30 | Client problem and scope | Onur | The simulated IT unit, the problem (lost and late requests), the 14 stories, what is out of scope (proposal, backlog) |
| 1:30–5:00 | Normal flow | Onur | Commands 1–6 below: create, priority, assign, start, resolve, confirm; then the history (command 7) |
| 5:00–6:30 | Invalid and boundary cases | Ayberk | Commands 8–10: requester tries to set the priority (403), a closed ticket cannot be reopened (409), another requester cannot see the ticket (403) |
| 6:30–8:00 | Dashboard | Kaan | Command 11 as manager, then as a technician (403) |
| 8:00–10:00 | TDD cycle and trace | Kaan | SRS section 12: SR-05 → US-05 → `TicketAssignmentTest`; the TDD record of HD-37 with its RED tag, failure output and GREEN commit |
| 10:00–11:30 | Requirement change | Kaan | `change-log.md` CHG-02: old rule, approval in PR #39, the three tests replaced on purpose and the numstat with deleted lines |
| 11:30–12:30 | Process improvement | Kaan / Onur | `flow-metrics.md`: improvement 1 (3 → 0 lost commits) and improvement 2 (50 skipped with BUILD SUCCESS → BUILD FAILURE) |
| 12:30–14:00 | CI and delivery | Ayberk | Actions page: a green run and the real failure D-04 with its fix; the release page, the image digest, `docker compose ps` |
| 14:00–15:00 | Limits and questions | Everyone | `final-report.md` section 7 (what was not done) |

## Commands

Base: `http://localhost:8080`. Replace `1` by the ID that command 1 returns.

```text
1  curl.exe -s -X POST http://localhost:8080/api/tickets -H "X-User: requester1" -H "Content-Type: application/json" -d '{\"title\":\"Projector broken\",\"category\":\"HARDWARE\",\"description\":\"Does not turn on\",\"location\":\"B-204\"}'
2  curl.exe -s -X PUT  http://localhost:8080/api/tickets/1/priority -H "X-User: manager1" -H "Content-Type: application/json" -d '{\"priority\":\"HIGH\"}'
3  curl.exe -s -X POST http://localhost:8080/api/tickets/1/assign   -H "X-User: manager1" -H "Content-Type: application/json" -d '{\"technician\":\"tech1\"}'
4  curl.exe -s -X POST http://localhost:8080/api/tickets/1/start    -H "X-User: tech1"
5  curl.exe -s -X POST http://localhost:8080/api/tickets/1/resolve  -H "X-User: tech1" -H "Content-Type: application/json" -d '{\"note\":\"Replaced the lamp\"}'
6  curl.exe -s -X POST http://localhost:8080/api/tickets/1/confirm  -H "X-User: requester1"
7  curl.exe -s http://localhost:8080/api/tickets/1/history -H "X-User: requester1"
8  curl.exe -s -X PUT  http://localhost:8080/api/tickets/1/priority -H "X-User: requester1" -H "Content-Type: application/json" -d '{\"priority\":\"LOW\"}'
9  curl.exe -s -X POST http://localhost:8080/api/tickets/1/reopen   -H "X-User: requester1"
10 curl.exe -s http://localhost:8080/api/tickets/1 -H "X-User: requester2"
11 curl.exe -s http://localhost:8080/api/tickets/dashboard -H "X-User: manager1"
   curl.exe -s http://localhost:8080/api/tickets/dashboard -H "X-User: tech1"
```

Expected: commands 1–7 succeed (7 shows five entries: New, Assigned, In Progress, Resolved, Closed); 8 → `403 FORBIDDEN`;
9 → `409 INVALID_STATUS_TRANSITION` (the ticket is Closed); 10 → `403 FORBIDDEN`; 11 → the counts for the
manager and `403 FORBIDDEN` for the technician.

## Rehearsal

- [ ] Commands run once on the presenting laptop with the released image; results as expected
- [ ] Each member has explained their own part once to the others
- [ ] Fallback if Docker fails during the demo: the outputs in `docs/delivery/release-1.0.0.md` and the API test
      records (`docs/quality/api-tests.md`)
