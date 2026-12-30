# Jira Board Export (2026-12-30)

Export of all work items of the Jira project "Helpdesk" (key HD), so that the board can be checked without a Jira
account.

- **Exported by:** Kaan Durusoy, 2026-12-30 around 18:00 (Istanbul time), Jira list view → Export → CSV (all
  fields).
- **Cleaned before committing:** the original export held student numbers in the display names and Atlassian
  account IDs. Only the columns below were kept; display names were replaced by the members' names. Descriptions
  (acceptance criteria) are not repeated here; they are the same as in `docs/requirements/backlog-v1.md`.
- **Times:** local time (Europe/Istanbul), as shown by Jira. "Resolved" is the time the card was moved to Done.
- **Data file:** [`jira-issues-2026-12-30.csv`](jira-issues-2026-12-30.csv)

## Summary

| Measure | Value |
| --- | --- |
| Work items | 41 (HD-1 to HD-41): 16 stories, 21 tasks, 4 bugs |
| Done at the time of the export | 40; HD-41 (this delivery) In Progress |
| Assignee | Onur Fidan 15, Kaan Durusoy 15, Ayberk Bayçın 10, no assignee 1 (HD-15) |

HD-15 has no assignee in Jira. The work was done by Kaan Durusoy (commits `HD-15: ...`, pull request #43,
`docs/tdd/HD-15-auto-close.md`).

The four bugs (HD-23, HD-24, HD-26, HD-29) are the defects D-01 to D-04 of `docs/quality/defect-log.md`.
Cycle times measured from git are in `docs/process/flow-metrics.md`; this export does not contain the
In Progress date of each card.

## Work items

| Key | Type | Summary | Status | Assignee | Created | Resolved |
| --- | --- | --- | --- | --- | --- | --- |
| HD-1 | Task | Project skeleton, CI pipeline and process documents | Done | Ayberk Bayçın | 2026-12-15 16:37 | 2026-12-15 16:42 |
| HD-2 | Task | Client interview record and backlog v1 | Done | Ayberk Bayçın | 2026-12-15 16:38 | 2026-12-15 16:43 |
| HD-3 | Task | Team meeting record, approved DoD and Kanban policies | Done | Ayberk Bayçın | 2026-12-15 16:38 | 2026-12-15 16:43 |
| HD-4 | Story | US-01 Create ticket | Done | Onur Fidan | 2026-12-15 16:49 | 2026-12-17 12:49 |
| HD-5 | Story | US-13 Reject invalid transitions | Done | Kaan Durusoy | 2026-12-15 16:50 | 2026-12-16 14:16 |
| HD-6 | Story | US-04 Set priority | Done | Ayberk Bayçın | 2026-12-15 16:50 | 2026-12-17 21:01 |
| HD-7 | Story | US-05 Assign ticket | Done | Onur Fidan | 2026-12-15 16:50 | 2026-12-17 22:27 |
| HD-8 | Story | US-06 Start work | Done | Onur Fidan | 2026-12-15 16:51 | 2026-12-18 19:45 |
| HD-9 | Story | US-07 Resolve | Done | Onur Fidan | 2026-12-15 16:51 | 2026-12-20 19:31 |
| HD-10 | Story | US-08 Confirm resolution | Done | Onur Fidan | 2026-12-15 16:51 | 2026-12-22 21:51 |
| HD-11 | Story | US-09 Reopen (limit) | Done | Onur Fidan | 2026-12-15 16:52 | 2026-12-23 18:37 |
| HD-12 | Story | US-11 Deadlines and overdue | Done | Onur Fidan | 2026-12-15 16:52 | 2026-12-27 21:06 |
| HD-13 | Story | US-02 Own tickets | Done | Ayberk Bayçın | 2026-12-15 16:52 | 2026-12-27 13:43 |
| HD-14 | Story | US-12 Dashboard | Done | Kaan Durusoy | 2026-12-15 16:52 | 2026-12-28 22:01 |
| HD-15 | Story | US-10 Auto-close | Done | (unassigned) | 2026-12-15 16:52 | 2026-12-28 23:01 |
| HD-16 | Story | US-03 Cancel | Done | Kaan Durusoy | 2026-12-15 16:52 | 2026-12-24 10:41 |
| HD-17 | Story | US-14 History | Done | Kaan Durusoy | 2026-12-15 16:53 | 2026-12-29 23:51 |
| HD-18 | Task | US-13 remaining transitions | Done | Kaan Durusoy | 2026-12-16 15:47 | 2026-12-23 22:37 |
| HD-19 | Task | SRS v1 (requirements, models skeleton) | Done | Kaan Durusoy | 2026-12-16 20:42 | 2026-12-16 20:57 |
| HD-20 | Task | UML models v1 (use case, class, sequence, state) | Done | Kaan Durusoy | 2026-12-16 20:58 | 2026-12-16 21:10 |
| HD-21 | Story | US-01 remaining: owner, creation time, stored fields, no priority | Done | Onur Fidan | 2026-12-17 11:16 | 2026-12-19 15:22 |
| HD-22 | Task | HD-6 follow-up: reject null actor and null priority; add requester test | Done | Onur Fidan | 2026-12-17 20:58 | 2026-12-27 22:05 |
| HD-23 | Bug | Review commit af683a3 (valid-case test) missing from main | Done | Onur Fidan | 2026-12-17 21:27 | 2026-12-17 21:44 |
| HD-24 | Bug | SRS review fix (b50141c) pushed after PR #5 merge is missing from main | Done | Kaan Durusoy | 2026-12-21 19:27 | 2026-12-21 19:38 |
| HD-25 | Task | Flow metrics week 1 and improvement meeting 2026-12-22 | Done | Kaan Durusoy | 2026-12-21 19:37 | 2026-12-23 23:01 |
| HD-26 | Bug | AI log row for PR #16 review comments (7b43767) pushed after merge | Done | Kaan Durusoy | 2026-12-21 20:01 | 2026-12-21 20:05 |
| HD-27 | Task | Persistence: PostgreSQL, JPA, Flyway and Testcontainers integration tests | Done | Ayberk Bayçın | 2026-12-22 17:39 | 2026-12-22 17:51 |
| HD-28 | Task | Docker image and docker-compose (app + PostgreSQL); versioned image built in CI | Done | Ayberk Bayçın | 2026-12-22 17:53 | 2026-12-22 18:10 |
| HD-29 | Bug | CI docker-image push to GHCR denied on main (package role was not Write) | Done | Ayberk Bayçın | 2026-12-22 18:20 | 2026-12-22 18:27 |
| HD-30 | Task | REST API: create and read tickets | Done | Onur Fidan | 2026-12-22 19:45 | 2026-12-22 20:08 |
| HD-31 | Task | REST API: priority, assign, start work, resolve | Done | Onur Fidan | 2026-12-22 20:09 | 2026-12-22 20:35 |
| HD-32 | Task | Independent setup from README and smoke check of the API | Done | Onur Fidan | 2026-12-22 20:40 | 2026-12-22 21:12 |
| HD-33 | Task | Acceptance tests for the main ticket workflow (3 scenarios) | Done | Kaan Durusoy | 2026-12-24 10:13 | 2026-12-24 10:22 |
| HD-34 | Task | Coverage report and fault injection check | Done | Kaan Durusoy | 2026-12-25 12:22 | 2026-12-25 12:39 |
| HD-35 | Task | CI and delivery evidence: deploy from GHCR image and rollback rehearsal | Done | Ayberk Bayçın | 2026-12-27 13:46 | 2026-12-27 14:12 |
| HD-36 | Story | CHG-01: Priority-based escalation policy | Done | Onur Fidan | 2026-12-27 21:19 | 2026-12-27 21:48 |
| HD-37 | Task | CHG-02: Manager can reassign an open ticket | Done | Kaan Durusoy | 2026-12-28 20:14 | 2026-12-28 21:04 |
| HD-38 | Task | Week 2 flow metrics and process improvement 2 | Done | Kaan Durusoy | 2026-12-28 21:07 | 2026-12-28 21:32 |
| HD-39 | Task | NFR-01 response time measurement and requirements closure | Done | Onur Fidan | 2026-12-29 14:05 | 2026-12-30 00:49 |
| HD-40 | Task | Release v1.0.0 | Done | Ayberk Bayçın | 2026-12-30 16:24 | 2026-12-30 16:55 |
| HD-41 | Task | Final delivery: evidence index, final report, demo plan | In Progress | Kaan Durusoy | 2026-12-30 17:49 | – |
