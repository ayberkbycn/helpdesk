# Requirement Change Log

Changes to the requirements after the first baseline (backlog v1 of 2026-12-15 and SRS 0.2 of 2026-12-16).
Editorial corrections and new open questions are listed in the change history of the SRS (section 13), not here.

A change is recorded before it is implemented. It is approved when another team member has reviewed the pull
request that adds its entry (DR-01). The client is simulated; where a decision could not be confirmed by a
client, the entry says so.

| ID | Date | Requester | Reason | Affected requirements | Impact | Decision | Implementation status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CHG-01 | 2026-12-27 | Course instructor (change challenge of Topic 4 in the project guide) | The manager sees that a ticket is late (SR-12) but not how late; long-overdue tickets should stand out, urgent ones first | New SR-17; changed SR-15 and US-12 criterion 2; new US-11 criteria 6 to 8; glossary, FS-2, assumption A11 | Small: two domain classes and the ticket response; no database change; no implemented rule changes; HD-14 (not started) shows one more number | Approved (see below) | Implemented on 2026-12-27 (HD-36, pull request of branch `HD-36-escalation`) |

## CHG-01 Priority-based escalation

- **Request:** "Change challenge: add a priority-based escalation policy" (project guide, Topic 4, IT Help Desk
  and Service Request Workflow). The SRS has reserved it since version 0.1 (section 1.2).
- **Requester:** course instructor, through the project guide. The guide names the change, not its content.
- **Work item:** HD-36
- **Entered by:** Onur Fidan, 2026-12-27

### Before the change

A ticket is flagged overdue when it has missed its response or resolution deadline (SR-12, US-11 criterion 4).
Nothing distinguishes a ticket that is one minute late from one that is days late, and the priority plays no
role once the deadline has passed.

### The change

An overdue ticket becomes **escalated** when it stays overdue for longer than the escalation delay of its
priority:

| Priority | Escalation delay after the missed deadline |
| --- | --- |
| High | 1 working hour |
| Medium | 4 working hours |
| Low | 1 working day (9 working hours) |

- The missed deadline is the response deadline while the ticket is New, and the resolution deadline while it is
  Assigned, In Progress or Reopened.
- The delay is counted in working hours (SR-11). At the escalation time itself the ticket is not escalated yet,
  in line with assumption A5.
- A ticket that is not overdue is not escalated: no priority, no longer New (for the response deadline),
  Resolved, Closed or Cancelled.
- Escalated is calculated from the stored deadlines, the status and the clock, like overdue. It is not a status
  and it is not stored.
- Every ticket in an API response shows `escalated`. The dashboard shows the number of escalated tickets.

### Requirements after the change

| Requirement | Before | After |
| --- | --- | --- |
| SR-17 | – | New: escalation rule as above |
| SR-15 | Dashboard: open tickets per technician, overdue tickets, tickets closed in the last 7 days | The number of escalated tickets is added |
| US-12 criterion 2 | "Shows the number of overdue tickets and the number closed in the last 7 days." | "Shows the number of overdue tickets, the number of escalated tickets and the number closed in the last 7 days." |
| US-11 | Criteria 1 to 5 | Criteria 6 to 8 added (delay per priority; Friday 17:00 example; not overdue, not escalated) |
| SRS glossary, FS-2, section 1.2 | – | Term "Escalated"; escalation delays; the change challenge is no longer only reserved |
| Assumption A11 | – | New: the delays are a choice of the team |

### Impact analysis

| Area | Impact |
| --- | --- |
| Implemented rules | None is changed. SR-12 (overdue) is used, not modified |
| Tests intentionally replaced | None. Every test that exists before the change (140 on 2026-12-27) must pass unchanged; this is the regression check of the change |
| Code | `Priority` gets the escalation delay, `Ticket` gets `isEscalated(clock)`, `TicketResponse` gets `escalated`. No new endpoint, status code or error |
| Database | No change and no migration, so a rollback to the previous release is not affected |
| New tests | Domain tests with a controlled clock: at the escalation time and one minute after it, the three priorities, working hours across a weekend, tickets that are not overdue. API test for the new field |
| Other work items | HD-14 (dashboard, not started) shows one more number. No rework |
| Documents | SRS, backlog, README (API fields), TDD and API test records |
| Effort | One pull request after this one |

### Open points

- The delays are a choice of the team and have not been confirmed by a client (assumption A11).
- The readings A9 and A10 apply: a Reopened ticket can be escalated, and a changed priority moves both deadlines
  and with them the escalation time.

### Decision

Approved. The three team members agreed to the policy on 2026-12-27, before this entry was written. The formal
approval is the review of the pull request that adds this entry.

### Implementation

Implemented on 2026-12-27 in the pull request of branch `HD-36-escalation` (work item HD-36).

| Item | Evidence |
| --- | --- |
| Original criterion | SR-12 and US-11 criterion 4 (overdue). Unchanged |
| Approved change | This entry, reviewed and merged to `main` as 106ef27 before the implementation started |
| New tests | `TicketEscalationTest` (15 tests), `PriorityTest.eachPriorityHasItsEscalationDelay`, `TicketDeadlineApiTest.overdueTicketIsEscalatedAfterTheDelayOfItsPriority` |
| Test-first evidence | Three RED-GREEN cycles in the domain and one for the API: `docs/tdd/HD-36-escalation.md`, tag `tdd/HD-36-red`, `docs/quality/api-tests.md` Part 8 |
| Implementation | `Priority.escalationDelay()`, `Ticket.isEscalated(clock)` and the field `escalated` in `TicketResponse` (commits 56f68d3, 6597f01, a0da0ec, 19b0c6a) |
| Tests intentionally replaced | None. `git diff main --numstat -- src/test` on the branch shows three test files with 177 added and 0 deleted lines |
| Regression result | Full run with the database: 157 tests, 0 failures, 0 errors, 0 skipped (`docs/tdd/HD-36-green-output.txt`): the 140 tests that existed before the change and 17 new ones |
| Still open | The number of escalated tickets on the dashboard (changed SR-15) belongs to HD-14 |
