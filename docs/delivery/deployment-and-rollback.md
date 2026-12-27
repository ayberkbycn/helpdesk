# Deployment from a Registry Image and Rollback Rehearsal (HD-35)

- **Work item:** HD-35 – CI and delivery evidence: deploy from GHCR image and rollback rehearsal
- **Member:** Ayberk Bayçın
- **Date:** 2026-12-27
- **Environment:** Ayberk's laptop (Windows 10, Docker Desktop, Docker Engine 29.10.2) used as the test environment;
  `docker compose` with the files of the repository

## Images used

Both images were built and pushed by CI on `main`; nothing was built locally in this record (`--no-build`).

| Role | Tag | Commit | Digest |
| --- | --- | --- | --- |
| New version | `ghcr.io/ayberkbycn/helpdesk:sha-aa833c7` (also `:main`) | aa833c7, merge of PR #32 (HD-13, adds `GET /api/tickets`) | `sha256:cac981b3…c355` |
| Previous version | `ghcr.io/ayberkbycn/helpdesk:sha-3639370` | 3639370, merge of PR #31 (before HD-13) | `sha256:7b94d577…6b6b` |

The version is selected only by `HELPDESK_IMAGE` in the git-ignored `.env` file. `GET /api/tickets` exists only in
the new version, so its answer (200 or 405) shows which version is running.

## 1. Deployment of the new version (T41)

The containers built locally earlier were stopped with `docker compose down` (without `-v`, so the database volume
was kept). `.env`: `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:sha-aa833c7`.

```text
C:\Users\AYBERK\Desktop\helpdesk>git log --oneline -1
aa833c7 (HEAD -> main, origin/main, origin/HEAD) Merge pull request #32 from ayberkbycn/HD-13-own-tickets

C:\Users\AYBERK\Desktop\helpdesk>docker pull ghcr.io/ayberkbycn/helpdesk:sha-aa833c7
sha-aa833c7: Pulling from ayberkbycn/helpdesk
Digest: sha256:cac981b324fa135114546e4963b3dcbcbc47806dd64d620c3b540bcf9c22c355
Status: Downloaded newer image for ghcr.io/ayberkbycn/helpdesk:sha-aa833c7

C:\Users\AYBERK\Desktop\helpdesk>docker pull ghcr.io/ayberkbycn/helpdesk:sha-3639370
sha-3639370: Pulling from ayberkbycn/helpdesk
Digest: sha256:7b94d577f234e37a9fdfbd2f796f11225e74e8d51abaff73fd5b9ad334fe6c6b
Status: Downloaded newer image for ghcr.io/ayberkbycn/helpdesk:sha-3639370

C:\Users\AYBERK\Desktop\helpdesk>docker compose up -d --no-build
 ✔ Network helpdesk_default Created
 ✔ Container helpdesk-db-1  Healthy
 ✔ Container helpdesk-app-1 Started

C:\Users\AYBERK\Desktop\helpdesk>docker compose ps
NAME             IMAGE                                     ...   STATUS
helpdesk-app-1   ghcr.io/ayberkbycn/helpdesk:sha-aa833c7   ...   Up 3 seconds
helpdesk-db-1    postgres:16-alpine                        ...   Up 10 seconds (healthy)

C:\Users\AYBERK\Desktop\helpdesk>curl http://localhost:8080/actuator/health
{"status":"UP"}

C:\Users\AYBERK\Desktop\helpdesk>curl -X POST http://localhost:8080/api/tickets -H "X-User: requester1" ...
{"id":1,"title":"Projector broken","category":"HARDWARE",...,"status":"NEW","priority":null,"owner":"requester1",...,"reopenCount":0}

C:\Users\AYBERK\Desktop\helpdesk>curl -i -H "X-User: requester1" http://localhost:8080/api/tickets
HTTP/1.1 200
[{"id":1,"title":"Projector broken",...,"owner":"requester1",...}]

C:\Users\AYBERK\Desktop\helpdesk>docker compose logs app | findstr /I "migration"
... DbValidate : Successfully validated 2 migrations
... DbMigrate  : Successfully applied 1 migration to schema "public", now at version v2
```

Result: the application ran from the registry image, the health check answered `UP`, a ticket was created and the
new list endpoint answered 200. The kept database was at schema v1 (from the HD-28 run on 2026-12-22); the new
image applied V2 on start, so this was also an upgrade with existing data.

## 2. Rollback to the previous version (T52)

`.env`: `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:sha-3639370`, then `docker compose up -d --no-build` (only the
`app` container is recreated; the database keeps running).

```text
C:\Users\AYBERK\Desktop\helpdesk>curl -i -H "X-User: requester1" http://localhost:8080/api/tickets
{"timestamp":"2026-12-26T23:09:36.600+00:00","status":405,"error":"Method Not Allowed","path":"/api/tickets"}

C:\Users\AYBERK\Desktop\helpdesk>curl -H "X-User: requester1" http://localhost:8080/api/tickets/1
{"id":1,"title":"Projector broken",...,"status":"NEW",...,"owner":"requester1",...}

C:\Users\AYBERK\Desktop\helpdesk>docker compose logs app | findstr /I "migration"
... DbValidate : Successfully validated 2 migrations
... DbMigrate  : Schema "public" is up to date. No migration necessary.
```

Result: the previous version was running (the list endpoint does not exist there: 405), ticket 1 created by the
new version was still readable (200), and Flyway needed no migration. The `docker compose ps` and health check
outputs of this step were not copied into this record; the 405 answer and the Flyway lines come from the
previous image.

## 3. Roll forward to the new version

`.env`: `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:sha-aa833c7`, then `docker compose up -d --no-build`.

```text
C:\Users\AYBERK\Desktop\helpdesk>docker compose ps
NAME             IMAGE                                     ...   CREATED         STATUS
helpdesk-app-1   ghcr.io/ayberkbycn/helpdesk:sha-aa833c7   ...   4 seconds ago   Up 3 seconds
helpdesk-db-1    postgres:16-alpine                        ...   3 minutes ago   Up 3 minutes (healthy)

C:\Users\AYBERK\Desktop\helpdesk>curl -i -H "X-User: requester1" http://localhost:8080/api/tickets
HTTP/1.1 200
[{"id":1,"title":"Projector broken",...,"owner":"requester1",...}]
```

Result: back on the new version, the list endpoint answered 200 with the same ticket. The database container was
not restarted during the three switches ("3 minutes ago").

## Why the rollback was safe, and when it would not be

- Both versions use the same schema (migrations V1 and V2). The rollback crossed no schema change.
- Flyway migrations are forward-only. If a new version adds a migration (for example the planned V3 for the
  dashboard, HD-14), the previous image would start against a newer schema. Flyway does not fail on that by default
  (the extra migration is unknown to the old version), but the old code may break if a column it uses changed.
  Rule for the team: a migration must stay compatible with the previous release (add columns, do not rename or
  drop them in the same release); otherwise a rollback needs a database backup taken before the upgrade
  (`docker compose exec db pg_dump`).
- Rollback steps: change `HELPDESK_IMAGE` in `.env` to the previous `sha-` tag, `docker compose up -d --no-build`,
  check the health endpoint.

## Notes

- Times in the container outputs (2026-12-26 23:08–23:10 UTC) come from the Docker Desktop virtual machine, whose
  clock was behind; the commands were run on 2026-12-27 around 13:50 local time (10:50 UTC). The Docker VM clock
  is known to fall behind after the laptop sleeps. The order of the outputs is unaffected.
- Long outputs are shortened with `...`; the lines shown are copied from the member's terminal.
- The steps were given by Claude; the member ran every command and copied the outputs. See
  `docs/process/ai-usage-log.md`.
