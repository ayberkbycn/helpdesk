# Docker Image and Local Deployment (HD-28)

- **Work item:** HD-28 – Docker image and docker-compose (app + PostgreSQL); versioned image built in CI
- **Member:** Ayberk Bayçın
- **Date:** 2026-12-22

## What was added

| File | Purpose |
| --- | --- |
| `Dockerfile` | Two-stage build: Maven + JDK 21 builds the jar, the runtime image is `eclipse-temurin:21-jre` and runs as a non-root user (`helpdesk`, uid 1001). Tests are not run in the image build; CI runs them first |
| `.dockerignore` | Keeps `target/`, `.git/`, `docs/` and `.env` out of the build context |
| `docker-compose.yml` | `db` (PostgreSQL 16, named volume `db-data`, `pg_isready` health check) and `app` (starts only when `db` is healthy, port 8080). `DB_PASSWORD` is required from `.env`; compose stops with an error if it is missing |
| `.env.example` | Template for the git-ignored `.env` (DB user, password, image tag) |
| `.github/workflows/ci.yml` | New job `docker-image` after `build-and-test`: builds the image for every pull request; for commits on `main` pushes `ghcr.io/ayberkbycn/helpdesk:sha-<7-char commit>` and `:main` |
| `README.md` | "Run with Docker" steps |

## Local run (Ayberk, Windows 10, Docker Desktop, Docker Engine 29.10.2), 2026-12-22

```text
C:\Users\AYBERK\Desktop\helpdesk>docker compose ps
NAME             IMAGE                COMMAND                  SERVICE   CREATED          STATUS                    PORTS
helpdesk-app-1   helpdesk:local       "java -jar /app/app.…"   app       26 seconds ago   Up 19 seconds             0.0.0.0:8080->8080/tcp, [::]:8080->8080/tcp
helpdesk-db-1    postgres:16-alpine   "docker-entrypoint.s…"   db        27 seconds ago   Up 25 seconds (healthy)   5432/tcp

C:\Users\AYBERK\Desktop\helpdesk>curl http://localhost:8080/actuator/health
{"status":"UP"}

C:\Users\AYBERK\Desktop\helpdesk>docker compose logs app | findstr Flyway
app-1  | 2026-12-22T14:59:06.589Z  INFO 1 --- [helpdesk] [           main] org.flywaydb.core.FlywayExecutor         : Database: jdbc:postgresql://db:5432/helpdesk (PostgreSQL 16.16)

C:\Users\AYBERK\Desktop\helpdesk>docker compose logs app | findstr /I "migration"
app-1  | 2026-12-22T14:59:06.631Z  INFO 1 --- [helpdesk] [           main] o.f.core.internal.command.DbValidate     : Successfully validated 1 migration (execution time 00:00.018s)
app-1  | 2026-12-22T14:59:06.774Z  INFO 1 --- [helpdesk] [           main] o.f.core.internal.command.DbMigrate      : Successfully applied 1 migration to schema "public", now at version v1 (execution time 00:00.024s)
```

The application started in its container, connected to the PostgreSQL container by the service name `db`,
Flyway created the schema in that database (version v1), and the health endpoint answered `UP`.

## CI image

| Event | What CI does | Evidence |
| --- | --- | --- |
| Pull request #20 | Built the image (proves the Dockerfile works); not pushed | [run 51090015759](https://github.com/ayberkbycn/helpdesk/actions/runs/51090015759/job/157757268704) |
| Commit on `main` (merge of PR #20), attempt 1 | Push denied by the registry (defect D-04) | [run 51092264449, attempt 1](https://github.com/ayberkbycn/helpdesk/actions/runs/51092264449/job/157765766841) |
| Same run, attempt 2 (after the package access fix) | Built and pushed `sha-<commit>` and `main` tags to GitHub Container Registry | [run 51092264449, attempt 2](https://github.com/ayberkbycn/helpdesk/actions/runs/51092264449/job/157770786696); [package page](https://github.com/users/ayberkbycn/packages/container/package/helpdesk) |

## Registry setup (needed once)

The first push creates the package `helpdesk` under the account. In the package settings, under
"Manage Actions access", the repository `helpdesk` must have the role **Write**; otherwise the push from CI is
denied even though the workflow has `packages: write` (see D-04 in `docs/quality/defect-log.md`).

## Next steps (separate cards)

- Test deployment from a pushed image tag, health check record (T41).
- Rollback rehearsal: run an earlier `sha-` tag with `HELPDESK_IMAGE` in `.env`; Flyway migrations are forward-only, so a
  rollback across a schema change needs a compatibility note (T52).
- Independent installation by a member who did not write this setup (T53): done in HD-32, see `independent-setup.md`.
