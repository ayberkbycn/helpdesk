# NFR-01 Response Time Measurement

- **Requirement:** NFR-01 – the dashboard and the ticket list respond quickly: 95th percentile of the response
  time ≤ 2 seconds, with 1,000 tickets in the database and 10 concurrent users (assumption A1), in the Docker
  test environment on a team laptop
- **Work item:** HD-39
- **Member:** Onur Fidan
- **Date:** 2026-12-29; the measurement started at 14:09:06 (+03:00), directly after the data was created
- **Result:** met. The highest 95th percentile was 0.084 s

## Environment

| Item | Value |
| --- | --- |
| Laptop | Lenovo 82K1, 11th Gen Intel Core i5-11320H, 16 GB memory, Windows 11 |
| Docker | Docker Desktop, engine 29.10.2; 8 CPUs and 7.65 GiB of memory available to Docker |
| System under test | `docker compose up -d --build`: the application image built from the working copy and PostgreSQL 16 |
| Code | Branch `HD-39-nfr01-and-closure` at 52b911d. Its only difference from `main` at 323d796 (190 tests pass) is the AI usage log, so the measured code is that of 323d796 |
| Database | Emptied before the run (`docker compose down -v`), then filled through the API |
| Load generator | `scripts/nfr01-load-test.sh` (bash and curl) in Git Bash on the same laptop |

## Method

1. **Data (`seed`):** 1,000 tickets created through `POST /api/tickets` by the three synthetic requesters and moved
   on through the workflow endpoints, 2,600 requests in 48 seconds. Result, read back from the API: 500 New
   (100 of them with a priority), 200 Assigned, 150 In Progress, 100 Resolved, 50 Closed.
2. **Scenario "ticket list":** ten sessions at the same time, in the mix of assumption A1: the manager, four
   technician sessions and five requester sessions. Each sends `GET /api/tickets` 30 times, one request directly
   after the other. The manager and the technicians receive all 1,000 tickets, a requester only their own (about
   a third).
3. **Scenario "dashboard":** ten sessions of the manager at the same time, each sending
   `GET /api/tickets/dashboard` 30 times. Only the manager may open the dashboard; ten manager sessions are
   stricter than A1, which has one manager.
4. **Measured value:** `time_total` of curl, from the start of the request to the last byte of the response.
   The 95th percentile is taken by the nearest-rank method over the 300 samples of a scenario.
5. Before the scenarios each endpoint was called three times without measuring (warm-up after the start).
6. The script fails if a 95th percentile is above the limit or if any response is not `200`.

## Result

Saved output: `docs/quality/HD-39-nfr01-output.txt`.

| Scenario | Samples | Not 200 | Median | 95th percentile | Maximum | Limit | Verdict |
| --- | --- | --- | --- | --- | --- | --- | --- |
| Ticket list, all 10 users | 300 | 0 | 0.040 s | 0.078 s | 0.117 s | 2 s | Pass |
| – manager and technicians (all 1,000 tickets) | 150 | 0 | 0.050 s | 0.084 s | 0.115 s | 2 s | Pass |
| – requesters (own tickets) | 150 | 0 | 0.032 s | 0.066 s | 0.117 s | 2 s | Pass |
| Dashboard, 10 manager sessions | 300 | 0 | 0.023 s | 0.045 s | 0.082 s | 2 s | Pass |

Every request was answered with `200`. The slowest single request took 0.117 s; the limit of 2 seconds applies to
the 95th percentile.

## Limits of this measurement

- One run on one laptop. The load generator ran on the same machine and shared its processor with the
  application.
- The sessions send their requests without a pause, which is more load than ten people reading a screen.
- The times are those of the API. The project has no user interface, so no rendering time is included.
- Overdue and escalated are calculated for every ticket on each dashboard request, but with the real clock no
  seeded ticket was overdue during the run; the counts themselves are not what is measured here.
- The list has no paging. With many more than 1,000 tickets the response would grow in proportion.
- The measurement was taken before HD-17 (history). It has to be repeated on the release revision.

## How to repeat

```bash
docker compose down -v            # deletes the local test database
docker compose up -d --build
bash scripts/nfr01-load-test.sh seed
bash scripts/nfr01-load-test.sh measure
```

`BASE_URL`, `TICKETS`, `REQUESTS` and `LIMIT` can be set as environment variables; see the head of the script.
