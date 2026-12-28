# Requirement Change Log

Changes to the requirements after the first baseline (backlog v1 of 2026-12-15 and SRS 0.2 of 2026-12-16).
Editorial corrections and new open questions are listed in the change history of the SRS (section 13), not here.

A change is recorded before it is implemented. It is approved when another team member has reviewed the pull
request that adds its entry (DR-01). The client is simulated; where a decision could not be confirmed by a
client, the entry says so.

| ID | Date | Requester | Reason | Affected requirements | Impact | Decision | Implementation status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| CHG-01 | 2026-12-27 | Course instructor (change challenge of Topic 4 in the project guide) | The manager sees that a ticket is late (SR-12) but not how late; long-overdue tickets should stand out, urgent ones first | New SR-17; changed SR-15 and US-12 criterion 2; new US-11 criteria 6 to 8; glossary, FS-2, assumption A11 | Small: two domain classes and the ticket response; no database change; no implemented rule changes; HD-14 (not started) shows one more number | Approved (see below) | Implemented on 2026-12-27 (HD-36, pull request of branch `HD-36-escalation`) |
| CHG-02 | 2026-12-28 | Team (Kaan Durusoy), from the use of CHG-01 | The manager sees that an assigned ticket is overdue or escalated but cannot hand it to another technician; a ticket stays with an absent or overloaded technician | Changed SR-05 and US-05; scenario S3 and assumption A8; new A12 | Medium: changes an implemented rule; three existing tests are replaced on purpose; no database change | Approved (see below) | Implemented on 2026-12-28 (HD-37, pull request of branch `HD-37-reassign`) |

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
| Still open | None. The number of escalated tickets on the dashboard (changed SR-15) was added with HD-14 on 2026-12-28 (`Dashboard.escalatedTickets`, `docs/tdd/HD-14-dashboard.md`) |

## CHG-02 Manager can reassign an open ticket

- **Request:** The manager must be able to give an open ticket to another technician, for example when the
  assigned technician is absent or the ticket is escalated (CHG-01).
- **Requester:** the team (Kaan Durusoy), from the use of CHG-01. The client is simulated and has not confirmed
  the change.
- **Work item:** HD-37
- **Entered by:** Kaan Durusoy, 2026-12-28

### Before the change

SR-05 and US-05: only the manager assigns, and only a **New** ticket. Assigning a ticket that is not New is
rejected with `INVALID_STATUS_TRANSITION` (409) and the ticket is unchanged. Once assigned, a ticket stays with
its technician until it is resolved or cancelled. Since CHG-01 the manager can see that such a ticket is
escalated, but cannot act on it.

### The change

The manager can **reassign** a ticket that is Assigned, In Progress or Reopened to another active technician.

- The new technician becomes the assignee and the status becomes **Assigned**, so the new technician starts
  work again (SR-06).
- The deadlines, the priority, the reopen count and the resolution data do not change. An overdue or escalated
  ticket stays overdue or escalated after the reassignment.
- Reassigning to the technician who is already assigned is rejected as an invalid assignee (400) and the ticket
  is unchanged.
- A ticket that is Resolved, Closed or Cancelled still cannot be assigned (409). The other rules of SR-05 stay:
  only the manager, only an active technician.
- Assigning a New ticket works as before.

### Requirements after the change

| Requirement | Before | After |
| --- | --- | --- |
| SR-05 | Only the manager assigns a New ticket to an active technician; assignment of a ticket that is not New is rejected | Only the manager assigns a New ticket or reassigns an Assigned, In Progress or Reopened ticket to another active technician; the status becomes Assigned; a Resolved, Closed or Cancelled ticket and the current assignee are rejected |
| US-05 | Criteria 1 to 3 | Criteria 4 to 6 added (reassign; same technician; Resolved, Closed or Cancelled ticket) |
| Scenario S3 | The second of two simultaneous assignments is rejected because the ticket is no longer New | Both are valid requests now; the database keeps only one of two simultaneous updates (known gap: the API does not yet turn this into a status code) |
| Assumption A8 | First assignment wins; the second is rejected | Superseded by CHG-02 for sequential assignments; concurrent ones as in S3 |
| Assumption A12 | – | New: deadlines are not recalculated on reassignment (choice of the team) |

### Impact analysis

| Area | Impact |
| --- | --- |
| Implemented rules | SR-05 is changed: the status check in `Ticket.assign` allows Assigned, In Progress and Reopened |
| Tests intentionally replaced | Three tests check the old rule and become invalid: `TicketAssignmentTest.ticketThatIsNotNewCannotBeAssignedAgain`, `TicketWorkflowApiTest.assignedTicketCannotBeAssignedAgain` (both expect the second assignment to be rejected) and `TicketStatusTransitionTest.rejectedAssignNamesBothStatuses` (uses an Assigned ticket). They are replaced, not deleted silently; every other test must pass unchanged |
| Code | `Ticket.assign` only. No new endpoint: `POST /api/tickets/{id}/assign` is used for reassignment. No new error code |
| Database | No change and no migration, so a rollback to the previous release is not affected |
| New tests | Domain: reassignment from Assigned, In Progress and Reopened; same technician rejected; Resolved, Closed and Cancelled rejected; deadlines unchanged. API: reassignment returns 200 with the new assignee |
| Other work items | HD-14 (dashboard): open tickets per technician move with the reassignment. No rework |
| Documents | SRS (SR-05, S3, A8, A12, traceability), backlog (US-05), README (assign row), TDD and API test records |
| Effort | One pull request after this one |

### Open points

- Not confirmed by a client (assumption A12 and the reason above).
- No history of former assignees is kept; the change history belongs to US-14 (HD-17).

### Decision

Proposed by Kaan Durusoy on 2026-12-28. Approved by Onur Fidan and Ayberk Bayçın in the review of pull request #39,
merged to `main` as db1a02c.

### Implementation

Implemented on 2026-12-28 in the pull request of branch `HD-37-reassign` (work item HD-37).

| Item | Evidence |
| --- | --- |
| Original criterion | SR-05: only a New ticket can be assigned; US-05 criteria 1 to 3 |
| Approved change | This entry, reviewed and merged to `main` as db1a02c before the implementation started |
| Changed tests | `TicketAssignmentTest.ticketThatIsNotNewCannotBeAssignedAgain` removed and replaced by three reassignment tests; `TicketStatusTransitionTest.rejectedAssignNamesBothStatuses` uses a Resolved instead of an Assigned ticket; `TicketWorkflowApiTest.assignedTicketCannotBeAssignedAgain` replaced by `managerReassignsAssignedTicketToAnotherTechnician` |
| New tests | `TicketAssignmentTest`: same technician rejected, Closed and Cancelled rejected, deadlines kept; `TicketWorkflowApiTest.ticketCannotBeReassignedToItsCurrentTechnician` |
| Test-first evidence | Two RED-GREEN cycles: `docs/tdd/HD-37-reassignment.md`, tag `tdd/HD-37-red`; API in `docs/quality/api-tests.md` Part 9 |
| Implementation | `Ticket.assign` with `canBeAssigned(status)` and the current-assignee check (commits bdd329a, 50b6432) |
| Tests intentionally replaced | `git diff main --numstat -- src/test` on the branch: three test files, 104 added and 8 deleted lines |
| Regression result | Full run with the database: 175 tests, 0 failures, 0 errors, 0 skipped (`docs/tdd/HD-37-full-output.txt`): the 168 tests before the change minus the two removed ones, plus nine new ones |
| Still open | The known gap of simultaneous updates (S3) is unchanged |
