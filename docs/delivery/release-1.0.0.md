# Release Notes – Help Desk 1.0.0 (HD-40)

- **Version:** 1.0.0 (`pom.xml`)
- **Release manager:** Ayberk Bayçın
- **Date:** 2026-12-30
- **Git tag:** `v1.0.0` on commit `23e6870` (merge of PR #47)
- **Image:** `ghcr.io/ayberkbycn/helpdesk:1.0.0`, digest
  `sha256:c0a573a3525fc3e9ddc244bd73d28c5bf0ed67d09bf1ab55ab9aea8564dc7840` (the same image as `sha-23e6870`,
  which CI built and pushed for the merge commit)

## What is in this release

A REST API (Spring Boot, PostgreSQL) for IT help desk tickets at a university. Users are identified by the
`X-User` header; the users are fixed (see README).

All 14 stories of the backlog are implemented and merged:

| Story | Jira | What it does |
| --- | --- | --- |
| US-01 Create ticket | HD-4 | Title, category, description and location are required |
| US-02 Own tickets | HD-13 | A requester sees only their own tickets (403 for others) |
| US-03 Cancel | HD-16 | The owner cancels a ticket that is still New |
| US-04 Set priority | HD-6 | Only the manager sets the priority |
| US-05 Assign ticket | HD-7 | The manager assigns an active technician; reassignment since CHG-02 |
| US-06 Start work | HD-8 | The assigned technician starts work |
| US-07 Resolve | HD-9 | Resolution needs a note |
| US-08 Confirm resolution | HD-10 | The owner or the manager closes a resolved ticket |
| US-09 Reopen (limit) | HD-11 | The owner reopens a resolved ticket at most twice |
| US-10 Auto-close | HD-15 | Resolved tickets close automatically after 7 days |
| US-11 Deadlines and overdue | HD-12 | Deadlines by priority; overdue and (since CHG-01) escalation |
| US-12 Dashboard | HD-14 | Manager's counts per technician, overdue, escalated, closed in 7 days |
| US-13 Reject invalid transitions | HD-5, HD-18 | Status changes outside the state model are rejected |
| US-14 History | HD-17 | Status history of a ticket |

The endpoints and their error codes are listed in the README ("API").

## Requirement changes in this release

- **CHG-01 Priority-based escalation** (2026-12-27, HD-36): long-overdue tickets are escalated, urgent ones first.
- **CHG-02 Manager can reassign an open ticket** (2026-12-28, HD-37): replaces the "first assignment wins" rule for
  sequential assignments; three tests were replaced on purpose.

Details and impact analysis: `docs/requirements/change-log.md`.

## Quality at release

Copied from the HD-39 records on the code of this release (the code is the same as commit `6c7e333`, PR #45; later
pull requests changed documents only). Not measured again for this release.

- 201 tests, 0 failures, 0 skipped (`docs/quality/HD-39-verify-output.txt`).
- Coverage: domain lines 100 %, branches 97.9 %; whole project lines 98.7 %, branches 93.2 %
  (`docs/quality/coverage-and-fault-injection.md`).
- NFR-01: highest 95th percentile 0.087 s against a limit of 2 s (`docs/quality/nfr-01-response-time.md`).
- Traceability from requirement to test: SRS section 12.

## How to run this release

```text
copy .env.example .env
(set DB_PASSWORD, and HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:1.0.0)
docker compose up -d --no-build
curl http://localhost:8080/actuator/health
```

`--no-build` uses the released image from the registry instead of building from the source.

## Database

Flyway migrations V1 to V5. All of them only add tables or columns. They run automatically on start.

## Rollback

The rollback procedure was rehearsed in HD-35 (`docs/delivery/deployment-and-rollback.md`), but between two
versions with the same schema. Since then migrations V3, V4 and V5 were added. **A rollback from 1.0.0 to an image
older than these migrations was not tried.** The migrations only add, so an older image should still start, but
this is not verified. Take a database backup before upgrading (`docker compose exec db pg_dump`).

## Known limitations

- No user interface and no login: users are fixed and identified by a header.
- NFR-03 (usability) was not verified: there is no interface to test.
- Concurrent updates of the same ticket are rejected by optimistic locking, but the API does not map this to its
  own status code (SRS S3, risk R6).
- The ticket list has no paging. Public holidays are not counted for deadlines (assumption A3). Technicians cannot
  be deactivated through the API (assumption A6 not implemented).
- Three branches in the domain have no test; one is a real gap: `Ticket.create` without a requester writes
  `unknown` to the history instead of rejecting it (not reachable through the API).
- Fault injection was last done on 2026-12-25 and was not repeated on this release.

## Verification of the released image

Done on 2026-12-30 on Ayberk's laptop (Docker Desktop), with the database volume kept from the HD-35 run
(schema v2).

1. The image built by CI for the merge commit was given the release name and pushed. All layers already existed,
   so no new image was made; both names have the same digest:

```text
C:\Users\AYBERK\Desktop\helpdesk>docker pull ghcr.io/ayberkbycn/helpdesk:sha-23e6870
C:\Users\AYBERK\Desktop\helpdesk>docker tag ghcr.io/ayberkbycn/helpdesk:sha-23e6870 ghcr.io/ayberkbycn/helpdesk:1.0.0
C:\Users\AYBERK\Desktop\helpdesk>docker push ghcr.io/ayberkbycn/helpdesk:1.0.0
...
1.0.0: digest: sha256:c0a573a3525fc3e9ddc244bd73d28c5bf0ed67d09bf1ab55ab9aea8564dc7840 size: 856

C:\Users\AYBERK\Desktop\helpdesk>docker inspect --format "{{json .RepoDigests}}" ghcr.io/ayberkbycn/helpdesk:sha-23e6870
["ghcr.io/ayberkbycn/helpdesk@sha256:c0a573a3525fc3e9ddc244bd73d28c5bf0ed67d09bf1ab55ab9aea8564dc7840"]
```

2. `.env`: `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:1.0.0`, then `docker compose up -d --no-build`:

```text
C:\Users\AYBERK\Desktop\helpdesk>curl http://localhost:8080/actuator/health
curl: (52) Empty reply from server

C:\Users\AYBERK\Desktop\helpdesk>curl -X POST http://localhost:8080/api/tickets -H "X-User: requester1" ...
{"id":2,"title":"Release check",...,"status":"NEW",...,"owner":"requester1",...,"responseDeadline":null,"resolutionDeadline":null,"overdue":false,"escalated":false}

C:\Users\AYBERK\Desktop\helpdesk>curl http://localhost:8080/actuator/health
{"status":"UP"}

C:\Users\AYBERK\Desktop\helpdesk>curl -H "X-User: requester1" http://localhost:8080/api/tickets/2/history
[{"fromStatus":null,"toStatus":"NEW","changedBy":"requester1","changedAt":"2026-12-30T02:49:00.337887Z"}]

C:\Users\AYBERK\Desktop\helpdesk>docker compose ps
NAME             IMAGE                               ...   CREATED          STATUS
helpdesk-app-1   ghcr.io/ayberkbycn/helpdesk:1.0.0   ...   52 seconds ago   Up 45 seconds
helpdesk-db-1    postgres:16-alpine                  ...   3 days ago       Up 52 seconds (healthy)

C:\Users\AYBERK\Desktop\helpdesk>docker compose logs app | findstr /I "migration"
... DbValidate : Successfully validated 5 migrations
... DbMigrate  : Successfully applied 3 migrations to schema "public", now at version v5
```

Result: the released image runs from the registry, the health check answers `UP`, a ticket is created with the
fields added since HD-35 (deadlines, overdue, escalated) and its history is read. Flyway applied V3 to V5 on the
existing database, so this was also an upgrade from schema v2 with the data of 27 December kept.

Notes:

- The first health check was made while the application was still starting and got no answer; the second one,
  a few seconds later, answered `UP`.
- Times in the container outputs (02:49 UTC) come from the Docker Desktop virtual machine, whose clock was behind;
  the commands were run on 2026-12-30 around 16:45 local time (13:45 UTC), as in HD-35.
- Long outputs are shortened with `...`; the lines shown are copied from the member's terminal.
