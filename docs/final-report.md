# Final Report – IT Help Desk and Service Request Workflow

- **Course:** Software Engineering, Fall 2026, Manisa Celal Bayar University
- **Team 11:** Onur Fidan, Ayberk Bayçın, Kaan Durusoy
- **Topic:** 4 – IT Help Desk and Service Request Workflow
- **Method:** Kanban
- **Revision evaluated:** tag `v1.0.0`, commit `23e6870`; image `ghcr.io/ayberkbycn/helpdesk:1.0.0`
- **Evidence:** every statement below points to a record in the repository. The full list is
  [`docs/evidence-index.md`](evidence-index.md).

## 1. Summary

The team built a REST API for the IT help desk of a (simulated) university IT unit. Requesters report problems,
the manager sets the priority and assigns a technician, technicians work and resolve tickets, and requesters
confirm or reopen them. Deadlines are counted in working hours, late tickets are flagged and escalated, resolved
tickets close automatically after seven days, every status change is kept in a history, and the manager has a
dashboard. All 14 stories of the backlog were implemented and released as version 1.0.0 on 30 December 2026.
201 automated tests pass, the business rules were written test-first and are fully covered by tests, and the
measured response time is far below the requirement.

The team started active work on 15 December 2026, three weeks after the project window opened (risk R1 in the
proposal). The process and quality evidence therefore covers two and a half weeks.

## 2. Product scope

| Story | What it does | Work item |
| --- | --- | --- |
| US-01 Create ticket | Title, category, description and location are required | HD-4, HD-21, HD-30 |
| US-02 Own tickets | A requester sees only their own tickets | HD-13 |
| US-03 Cancel | The owner cancels a ticket that is still New | HD-16 |
| US-04 Set priority | Only the manager sets the priority; deadlines are calculated | HD-6, HD-12 |
| US-05 Assign | The manager assigns an active technician; since CHG-02 also reassigns an open ticket | HD-7, HD-37 |
| US-06 Start work | The assigned technician starts work | HD-8 |
| US-07 Resolve | Resolution needs a note | HD-9 |
| US-08 Confirm | The owner (or the manager) closes a resolved ticket; only the manager closes a reopened one | HD-10 |
| US-09 Reopen | At most twice | HD-11 |
| US-10 Auto-close | Resolved tickets close after 7 calendar days | HD-15 |
| US-11 Deadlines | Response and resolution deadlines in working hours; overdue; escalation (CHG-01) | HD-12, HD-36 |
| US-12 Dashboard | Open tickets per technician, overdue, escalated, closed in the last 7 days; manager only | HD-14 |
| US-13 Invalid transitions | Changes outside the state model and changes of Closed or Cancelled tickets are rejected | HD-5, HD-18, HD-22 |
| US-14 History | Every status change with old and new status, user and time | HD-17 |

The API, its users and its error codes are described in the README. Out of scope (proposal and backlog "Won't"):
user interface, login, e-mail notifications, attachments, satisfaction survey, pausing deadlines, priority from
impact × urgency.

## 3. Architecture and important decisions

| Decision | Reason | Trade-off |
| --- | --- | --- |
| Four packages: `domain` (rules), `application` (use cases), `api` (HTTP), `persistence` | Rules can be developed test-first without Spring or a database | More classes for a small product |
| All business rules in `Ticket`, `Dashboard`, `WorkingHours`, `Priority`; the service only loads, calls and saves | One place per rule; the unit tests check the rules directly | The entity class is large |
| JPA annotations on the domain class instead of a separate entity | Less code in the time available (HD-27) | The domain depends on `jakarta.persistence` |
| Time comes from an injected `Clock` | Deadlines, escalation, the 7-day rules and the history are testable at exact moments | Every changing method takes a clock (HD-14, HD-17) |
| Overdue and escalated are calculated, not stored | They change with time alone; nothing has to update them | Calculated on every request (measured in NFR-01) |
| Users are seven fixed accounts named in the `X-User` header | No login was required for the course scope | Not a security model (limitation) |
| Flyway migrations V1–V5 that only add tables or columns | The previous version keeps running on the new schema (rollback) | Columns cannot be renamed or removed |
| Optimistic locking (`@Version`) | Two simultaneous changes cannot both be stored (scenario S3) | The API does not yet map the conflict to its own status code |
| Testcontainers for database tests; since improvement 2 they fail instead of skipping without Docker | Tests run against real PostgreSQL; a run cannot pass silently | Docker is needed for a full local run |

## 4. Requirements and their changes

- **Elicitation:** an interview with the simulated client (15 December, findings I1–I13) and a document
  analysis of four public help desk sources (F1–F10). The client is simulated, as the course allows; the record
  says so.
- **Specification:** backlog v1 with acceptance criteria (US-01–US-14, MoSCoW) and the SRS (version 0.6), with
  user, system and non-functional requirements, a form-based specification, a decision table, three scenarios,
  assumptions and a traceability table from requirement to story, work item and test class.
- **CHG-01 Priority-based escalation** (27 December, HD-36): an addition. A ticket that stays overdue longer than
  the delay of its priority is escalated; the dashboard counts escalated tickets. No existing test changed.
- **CHG-02 Reassignment of an open ticket** (28 December, HD-37): changes the implemented rule SR-05 ("only a New
  ticket can be assigned"). The change was recorded and approved in PR #39 before the code changed. Three tests
  that asserted the old rule were replaced on purpose (`git diff --numstat`: 104 added, 8 deleted lines); the
  other 168 tests passed unchanged.

Both changes are described with request, impact analysis, decision and implementation evidence in
`docs/requirements/change-log.md`.

## 5. Process

- **Board and policies:** Backlog → Ready → In Progress → Review → Done, WIP limits 5/3/2 and, since 22 December,
  at most two items In Progress per member. Every change went through a pull request with a review by another
  member, green CI and resolved conversations; 49 pull requests were merged.
- **Flow metrics** (`docs/process/flow-metrics.md`):

| Measure | Week 1 (to 21 Dec) | Week 2 (22–28 Dec) |
| --- | --- | --- |
| Pull requests merged | 14 | 26 |
| Jira cards finished | 14 | 20 |
| Median time first commit → merge | 23 minutes | 14 minutes |
| Commits pushed after their pull request was merged | 3 | 0 |

- **Process improvement 1** (meeting of 22 December): review fixes were pushed after the merge and never reached
  `main` (defects D-01 to D-03). Actions: "Require conversation resolution before merging" on `main`, a
  `git status` item in the pull request template, only the author merges. After: no such commit in the twelve
  pull requests that followed. Review time did not get longer (median 8 → 7 minutes), so review remained short.
- **Process improvement 2** (28 December): without Docker, 50 of 175 tests were skipped and the build still
  reported success. Action: database tests no longer skip. Before: `Skipped: 50, BUILD SUCCESS`; after:
  `Errors: 50, BUILD FAILURE`; with Docker 175 tests pass.
- **Bottlenecks observed in week 2:** the only unstarted Must story (dashboard) waited 13 days without an owner;
  pull requests opened at night waited about 12 hours for review.
- **Risks:** nine risks with owner and status in `docs/process/risk-register.md`.

## 6. Testing and quality results

| Check | Result | Record |
| --- | --- | --- |
| Automated tests on the release code | 201 tests, 0 failures, 0 errors, 0 skipped | `docs/quality/HD-39-verify-output.txt` |
| Test-driven development | 24 documented cycles, every member has records | `docs/tdd/` |
| Coverage of the business rules (`domain`) | 100 % of lines, 97.9 % of branches (target: 80 % of lines) | `docs/quality/coverage-and-fault-injection.md` |
| Coverage of the whole project | 98.7 % of lines, 93.2 % of branches | same |
| Fault injection | The reopen-limit check was weakened (`>= 2` to `> 2`); `TicketReopenTest` failed as expected; restored | same, section 2 |
| Acceptance tests | 3 end-to-end scenarios through the API | `docs/quality/acceptance-tests.md` |
| Client acceptance (simulated client) | All 14 stories accepted for the course scope; requests: user interface, unassigned tickets on the dashboard, login | `docs/quality/client-acceptance.md` |
| NFR-01 response time (1000 tickets, 10 concurrent users) | 95th percentile at most 0.087 s against a limit of 2 s | `docs/quality/nfr-01-response-time.md` |
| NFR-02 requesters see only their own tickets | Covered by domain and API tests | SRS section 12 |
| Real CI failure and fix | Image push denied, fixed by the registry package setting (D-04) | `docs/quality/defect-log.md` |
| Deployment, rollback rehearsal, independent setup | Done (HD-35, HD-32); release image verified | `docs/delivery/` |

## 7. Deviations from the plan and open items

**Deviations from the proposal**

- No browser interface and no login; the product is a REST API with fixed users.
- One recorded session with the simulated client instead of weekly sessions.
- AI assistance was used for tests, production code and records, not only for documents and test ideas
  (section 10).
- Work started on 15 December instead of 23 November.

**Not done or not verified (honest list)**

- **Independent requirement review:** done on 30 December by a student outside the team
  (`docs/requirements/independent-review.md`), late in the project, after the release. Its clarifications went
  into SRS 0.7; no behaviour changed.
- **Team review dates** of the SRS, backlog, interview record and models: the fields are still "_to fill_"; no
  date is written that the team cannot confirm.
- **NFR-03 usability:** not verified; there is no user interface.
- **Rollback across the new migrations:** the rehearsal (HD-35) was between two versions with the same schema;
  a rollback from 1.0.0 to an image before V3–V5 was not tried.
- **Fault injection** was not repeated on the release code; three branches of the domain have no test
  (one real gap: a ticket created without a requester is accepted and recorded as `unknown`; not reachable
  through the API).
- **Deadline and demonstration** (risk R9): the instructor told the team that there is no presentation or
  demonstration for this project (reported by Kaan Durusoy on 30 December). The delivery date was not confirmed
  in writing; the team delivered by 1 January, the earlier of the two dates.

**Known limitations of the product**

- A concurrent update of the same ticket is rejected by the database but returned as a generic error, not as its
  own status code (scenario S3).
- No paging of the ticket list; public holidays are not counted for deadlines (assumption A3); technicians
  cannot be deactivated through the API.
- A re-resolved ticket overwrites the first resolution note and time (the history keeps the status changes).
- Users are identified only by a header; this is not authentication.
- Text fields have no specified length limit; a value longer than the database column is not answered with the
  API's own error (independent review, F1).

**Suggestions from the independent review for a later version:** show unassigned New tickets on the dashboard
(F8), warn the manager about open tickets of a deactivated technician (F9), merge or close duplicate tickets
(F10), let the requester correct a New ticket (F11), and a status code for concurrent updates (F12).

## 8. Lessons learned

1. **A pull request is not finished when it is merged.** Three times a review fix was pushed after the merge
   and was lost. A branch protection setting and one checklist item removed the problem completely.
2. **"BUILD SUCCESS" can hide skipped tests.** The first coverage run without Docker skipped 41 tests and looked
   green. Making the missing environment fail the build turned a silent risk into a visible one.
3. **A requirement change that touches implemented behaviour must be traceable down to the tests.** Recording
   CHG-02 before the code, and listing which tests became invalid and why, made the review of the implementation
   short and the regression check meaningful.
4. **Time is an input.** Injecting the clock from the start made deadlines, escalation, the 7-day rules and the
   history testable at exact moments; methods that did not take a clock had to be changed later (111 test calls
   in HD-17).
5. **Flow metrics showed what the board alone did not:** throughput was good, but the only unstarted Must story
   waited without an owner for 13 days. Ownership of the last items should be decided earlier.
6. **Tools fail in small ways:** Docker Engine 29 needed a newer Testcontainers, the image registry needed a
   package permission, and copied files with old timestamps made Maven skip compilation. Each was found because
   outputs were read, not only the final line.

## 9. Quick start

Requirements: Docker Desktop (or Docker Engine with Compose). The commands are for the Windows command prompt
(cmd); the README has the same steps.

```text
git clone https://github.com/ayberkbycn/helpdesk.git
cd helpdesk
git checkout v1.0.0
copy .env.example .env        (Linux/macOS: cp .env.example .env; set DB_PASSWORD)
docker compose up -d
curl http://localhost:8080/actuator/health
curl -X POST http://localhost:8080/api/tickets -H "X-User: requester1" -H "Content-Type: application/json" -d "{\"title\":\"Projector broken\",\"category\":\"HARDWARE\",\"description\":\"Does not turn on\",\"location\":\"B-204\"}"
```

To use the released image instead of building: set `HELPDESK_IMAGE=ghcr.io/ayberkbycn/helpdesk:1.0.0` in `.env`
and run `docker compose up -d --no-build`. Tests: `mvn verify` with Docker running. Users, endpoints and error
codes: README.

## 10. Use of AI

Generative AI (Claude, Anthropic) was used throughout and is recorded row by row in
`docs/process/ai-usage-log.md`: the simulated client's answers (labelled as simulated), drafts of the SRS and
models, test and production code, migrations, records, and review questions. The members ran every step on their
own computers, compared the outputs with the expected ones, made every commit and are able to explain the
adopted output. Client meetings, reviews, commits, test failures and pipeline runs were never generated; where
something was not done, the records say so.

## 11. Contributions

Main work items per member (from the commit history and the TDD records; the assignee of every card is in the
Jira export, `docs/process/jira-export/README.md`):

| Member | Main contributions |
| --- | --- |
| Onur Fidan | Create ticket (HD-4, HD-21), assign, start work, resolve, confirm, reopen (HD-7 to HD-11), deadlines and working hours (HD-12), CHG-01 escalation (HD-36), missing-argument checks (HD-22), REST API for create, read and workflow (HD-30, HD-31), independent setup (HD-32), defect D-01 (HD-23), NFR-01 measurement and requirements closure: traceability, models, risk register in the repository (HD-39) |
| Ayberk Bayçın | Project proposal, project skeleton and CI (HD-1), client interview record and backlog (HD-2), team meeting, Definition of Done and Kanban policies (HD-3), set priority with refactoring (HD-6), own tickets (HD-13), persistence with PostgreSQL and Testcontainers (HD-27), Docker image and compose (HD-28), registry failure D-04 (HD-29), deployment and rollback rehearsal (HD-35), release 1.0.0 (HD-40) |
| Kaan Durusoy | Invalid transitions (HD-5, HD-18), cancel (HD-16), SRS draft and models v1 (HD-19, HD-20), fixes of D-02 and D-03 (HD-24, HD-26), week-1 flow metrics and improvement meeting (HD-25), acceptance tests (HD-33), coverage and fault injection (HD-34), CHG-02 reassignment (HD-37), week-2 metrics and process improvement 2 (HD-38), dashboard (HD-14), auto-close (HD-15), history (HD-17), evidence index, final report and demo plan (HD-41) |

Every member wrote requirements or process records, automated tests and implementation, and reviewed the pull
requests of the others.
