# Independent Setup Check (HD-32)

- **Work item:** HD-32 – Independent setup from README and smoke check of the API
- **Member:** Onur Fidan. He did not write the Docker setup (HD-28, Ayberk Bayçın).
- **Date:** 2026-12-22, 20:41 to 20:56 (about 15 minutes, including a 4-minute first image build)
- **Machine:** Windows 11, Git Bash, Docker Desktop 4.103.0 (Docker Engine 29.10.2, WSL 2), installed the same day
- **Code:** `main` at `4ec1a5f` (after HD-31)

## How the check was done

The member followed the README section "Run with Docker (recommended)" and then the README section "API".
An AI assistant (Claude) gave him the README steps one at a time, with the expected output of each. Two things
were not in the README and came from the assistant: the commands to set the password in `.env`, and the curl
commands for the four workflow endpoints. Both are listed as findings below and are now in the README.

## Before the check: installing Docker Desktop on Windows

Docker was not installed on this machine. The installation needed three attempts:

1. "Per-user installation" failed: the Windows feature "Virtual Machine Platform" was not enabled and a
   per-user installation cannot enable it.
2. "All-users installation" completed, but Docker Desktop then reported "WSL not installed".
3. After `wsl --install` in an administrator PowerShell and a restart, Docker Desktop started.

The README did not mention WSL 2.

## Steps and results

| Step | Command | Result |
| --- | --- | --- |
| 1 | `cp .env.example .env` | File created. The README gave `copy` for Windows, which does not exist in Git Bash |
| 2 | Set `DB_PASSWORD` in `.env` (with `sed`) | Done before the first start. `git status --short` showed nothing: `.env` is ignored |
| 3 | `docker compose up -d --build` | Image built in 235.3 s (182.5 s of it downloading dependencies); `helpdesk-db-1` Healthy, `helpdesk-app-1` Started |
| 4 | `docker compose ps` | Both containers Up; `db` healthy |
| 5 | `curl -s http://localhost:8080/actuator/health` | `{"status":"UP"}` |
| 6 | README example: `POST /api/tickets` as `requester1` | Ticket 1 created (its output was not saved; the responses below show the ticket) |
| 7 | Workflow: priority, assign, start, resolve; then a priority change by the requester | See output below |
| 8 | `docker compose down` | Both containers and the network removed |

```text
$ docker compose ps
NAME             IMAGE                COMMAND                  SERVICE   CREATED         STATUS                   PORTS
helpdesk-app-1   helpdesk:local       "java -jar /app/app.…"   app       2 minutes ago   Up 2 minutes             0.0.0.0:8080->8080/tcp, [::]:8080->8080/tcp
helpdesk-db-1    postgres:16-alpine   "docker-entrypoint.s…"   db        2 minutes ago   Up 2 minutes (healthy)   5432/tcp
$ curl -s http://localhost:8080/actuator/health
{"status":"UP"}
```

Workflow on ticket 1 (set priority and assign as `manager1`, start and resolve as `tech1`, last request as `requester1`):

```text
{"id":1,"title":"Projector broken","category":"HARDWARE","description":"Projector does not turn on","location":"Building B, Room 204","status":"NEW","priority":"HIGH","owner":"requester1","assignee":null,"createdAt":"2026-12-22T17:55:25.948116Z","resolutionNote":null,"resolvedAt":null}
{"id":1,"title":"Projector broken","category":"HARDWARE","description":"Projector does not turn on","location":"Building B, Room 204","status":"ASSIGNED","priority":"HIGH","owner":"requester1","assignee":"tech1","createdAt":"2026-12-22T17:55:25.948116Z","resolutionNote":null,"resolvedAt":null}
{"id":1,"title":"Projector broken","category":"HARDWARE","description":"Projector does not turn on","location":"Building B, Room 204","status":"IN_PROGRESS","priority":"HIGH","owner":"requester1","assignee":"tech1","createdAt":"2026-12-22T17:55:25.948116Z","resolutionNote":null,"resolvedAt":null}
{"id":1,"title":"Projector broken","category":"HARDWARE","description":"Projector does not turn on","location":"Building B, Room 204","status":"RESOLVED","priority":"HIGH","owner":"requester1","assignee":"tech1","createdAt":"2026-12-22T17:55:25.948116Z","resolutionNote":"Replaced the projector lamp","resolvedAt":"2026-12-22T17:55:48.116169129Z"}
{"error":"FORBIDDEN","message":"This user is not allowed to perform this action"}
```

One mistake during the check: the five workflow requests were first sent before the ticket had been created.
All five returned `{"error":"TICKET_NOT_FOUND","message":"Ticket 1 not found"}`. After the ticket was created,
the same requests gave the output above.

## Result

The application and its database started from the README steps, the health check answered `UP`, and a ticket
went from New to Resolved over HTTP in the running container. A request that is not allowed was rejected.

## Findings and changes to the README

| # | Finding | Change in this pull request |
| --- | --- | --- |
| 1 | Docker Desktop on Windows normally runs on WSL 2, which was missing on this machine; the README did not mention it, and the installation failed twice | Note added under "Requirements" |
| 2 | Step 1 gave only `copy` for Windows; in Git Bash the command is `cp` | Step 1 names Command Prompt and Git Bash |
| 3 | The README said to set `DB_PASSWORD` but not how, or that it must happen before the first start | Sentence added to step 1 |
| 4 | The first build took about 4 minutes with no visible progress for 3 of them | Sentence added to step 2 |
| 5 | The API section had examples for create and read only; the workflow had a table but no examples | Four curl examples added |

Not checked here: running the image from GitHub Container Registry (T41) and the rollback rehearsal (T52).
