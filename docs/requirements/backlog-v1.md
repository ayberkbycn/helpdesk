# Initial Prioritized Requirements and Acceptance Criteria (Backlog v1)

- **Date:** 2026-12-15
- **Sources:** simulated client interview (`elicitation/01-client-interview-record.md`, findings I1–I13),
  document analysis (`elicitation/02-document-analysis-plan.md`, findings F1–F10), project proposal
- **Status:** first baseline candidate. Becomes the input for the SRS (week 2).
- **Drafted with AI assistance (Claude); reviewed by the team on:** _to fill_
- **Changes after the baseline:** recorded in `change-log.md` and marked here with the change ID (CHG-01, CHG-02).

Priority uses MoSCoW: **Must** (MVP cannot work without it), **Should** (planned for MVP, can slip),
**Could** (only if time remains), **Won't** (deferred). The order of the table is the order of the
Kanban Backlog. Each story becomes one Jira work item (`HD-n`).

## Roles

- **Requester:** student or staff member who reports a problem
- **Technician:** IT staff member who works on tickets
- **Manager:** IT unit manager (the client) who classifies, assigns and monitors

## Stories

| Order | ID | Story | Priority | Sources |
| --- | --- | --- | --- | --- |
| 1 | US-01 | As a requester, I want to create a ticket so that my problem is recorded. | Must | I1, I2, CR-1 |
| 2 | US-13 | As the manager, I want invalid status changes to be rejected so that every ticket follows the agreed lifecycle. | Must | I4, F2, CR-2 |
| 3 | US-04 | As the manager, I want to set a ticket's priority so that deadlines reflect urgency. | Must | I3, I8 |
| 4 | US-05 | As the manager, I want to assign a ticket to an active technician so that it has a clear owner. | Must | I3, F1 |
| 5 | US-06 | As a technician, I want to start work on my assigned ticket so that others see it is in progress. | Must | I4, I5 |
| 6 | US-07 | As a technician, I want to mark my ticket resolved so that the requester can confirm the fix. | Must | I5, F7 |
| 7 | US-08 | As a requester, I want to confirm a resolution so that the ticket is closed. | Must | I5, F1 |
| 8 | US-09 | As a requester, I want to reopen a resolved ticket when the fix does not work, at most twice. | Must | I6, F7 |
| 9 | US-11 | As the manager, I want deadlines counted in working hours and overdue tickets flagged so that I see late work. | Must | I8, I9, F6 |
| 10 | US-02 | As a requester, I want to see only my own tickets and their status so that I can follow progress. | Must | I12 |
| 11 | US-12 | As the manager, I want a dashboard of open, overdue and recently closed tickets so that I can manage workload. | Must | I10, F10 |
| 12 | US-10 | As the manager, I want resolved tickets to close automatically after 7 days so that the queue stays clean. | Should | I7, F5 |
| 13 | US-03 | As a requester, I want to cancel my ticket while it is still New so that unneeded work is not done. | Should | I4, F3 |
| 14 | US-14 | As the manager, I want every status change recorded with who and when so that I can audit a ticket's history. | Should | F2, F7 |
| — | — | Pause deadlines while waiting for the requester | Won't (deferred) | I13, F4 |
| — | — | Priority derived from impact × urgency | Won't (deferred) | I13, F9 |
| — | — | Email notifications, attachments, satisfaction survey | Won't (deferred) | Proposal |

## Acceptance criteria

### US-01 Create ticket
1. Given a logged-in requester, when they submit title, category, description and location, then a ticket is created with status **New**, the requester as owner and the creation time.
2. Given any of the four mandatory fields is empty, when the requester submits, then the ticket is not created and the missing fields are reported.
3. Given a category outside Hardware, Network, Account and Access, Software, Classroom Equipment, when submitted, then the request is rejected.
4. A requester cannot set priority when creating a ticket; a new ticket has no priority until the manager sets one.

### US-13 Reject invalid transitions
1. Only these transitions are allowed: New → Assigned, New → Cancelled, Assigned → In Progress, In Progress → Resolved, Resolved → Closed, Resolved → Reopened, Reopened → In Progress, Reopened → Closed.
2. Given a ticket in New, when anyone tries to set it to Closed, then the change is rejected and the ticket stays New.
3. Given a ticket in Closed or Cancelled, when anyone tries any status change, then it is rejected (final states).
4. Given a Reopened ticket, when the manager closes it (for example, the requester no longer needs help), then it becomes **Closed**.
5. Given a Reopened ticket, when a requester or technician tries to close or cancel it, then the change is rejected and the ticket stays Reopened.

### US-04 Set priority
1. Given the manager and a ticket without priority, when the manager sets High, Medium or Low, then the priority is stored and response and resolution deadlines are calculated.
2. Given a requester or technician, when they try to set priority, then the request is rejected and the priority is unchanged.

### US-05 Assign ticket
1. Given a New ticket and an active technician, when the manager assigns it, then the ticket becomes **Assigned** with that technician as assignee.
2. Given an inactive technician, when the manager assigns the ticket, then the assignment is rejected and the ticket stays New.
3. Given a requester or technician, when they try to assign, then the request is rejected.
4. *(CHG-02)* Given an Assigned, In Progress or Reopened ticket, when the manager assigns it to another active technician, then that technician becomes the assignee and the ticket becomes **Assigned**; the deadlines do not change.
5. *(CHG-02)* Given an assigned ticket, when the manager assigns it to its current technician, then the request is rejected and the ticket is unchanged.
6. *(CHG-02)* Given a Resolved, Closed or Cancelled ticket, when the manager assigns it, then the request is rejected and the ticket is unchanged.

### US-06 Start work
1. Given an Assigned ticket, when its assigned technician starts work, then it becomes **In Progress**.
2. Given another technician, when they try to start work on it, then the request is rejected.

### US-07 Resolve
1. Given an In Progress ticket, when its assigned technician marks it resolved with a resolution note, then it becomes **Resolved** and the resolution time is recorded.
2. Given an empty resolution note, when the technician resolves, then the request is rejected.

### US-08 Confirm resolution
1. Given a Resolved ticket, when its requester confirms, then it becomes **Closed**.
2. Given a Resolved ticket, when the manager closes it, then it becomes **Closed**.
3. Given another requester, when they try to confirm it, then the request is rejected.

### US-09 Reopen (limit)
1. Given a Resolved ticket reopened 0 or 1 times, when its requester reopens it, then it becomes **Reopened**, the reopen count increases by 1 and the assignee is kept.
2. Given a Resolved ticket already reopened 2 times, when its requester reopens it, then the request is rejected, the status stays Resolved and the count stays 2.
3. Given a Closed ticket, when its requester tries to reopen it, then the request is rejected.

### US-11 Deadlines and overdue
1. Deadlines count working hours only: Monday–Friday, 08:30–17:30, Europe/Istanbul.
2. Response deadline = time from priority being set until the ticket leaves New; resolution deadline = until it reaches Resolved.
3. Given a High ticket with priority set on Friday at 17:00, then its response deadline is Monday at 09:00 (30 minutes on Friday + 30 minutes on Monday).
4. Given the current time is after a deadline and the ticket has not reached the target status, then the ticket is flagged **overdue**; one minute before the deadline it is not.
5. Time is read from an injectable clock so that tests control it.
6. (CHG-01) Given an overdue ticket, when it has stayed overdue for longer than the escalation delay of its priority, counted in working hours from the missed deadline, then it is flagged **escalated**. The delay is 1 working hour for High, 4 working hours for Medium and 1 working day for Low.
7. (CHG-01) Given a High ticket that is still New and whose response deadline is Friday at 17:00, then it is escalated after Monday at 09:00; at Monday 09:00 it is not.
8. (CHG-01) A ticket that is not overdue is not escalated.

### US-02 Own tickets
1. Given a requester with 3 tickets and other requesters' tickets in the system, when they list tickets, then exactly their 3 tickets are returned.
2. Given a requester, when they open another requester's ticket by ID, then access is denied.

### US-12 Dashboard
1. Shows, per technician, the number of open tickets (Assigned, In Progress, Reopened).
2. Shows the number of overdue tickets, the number of escalated tickets (changed by CHG-01) and the number closed in the last 7 days.
3. Only the manager can open the dashboard.

### US-10 Auto-close
1. Given a ticket Resolved 7 calendar days ago or earlier with no requester action, when the auto-close job runs, then it becomes **Closed**.
2. Given a ticket Resolved 6 days and 23 hours ago, then it stays Resolved.

### US-03 Cancel
1. Given a New ticket, when its requester cancels it, then it becomes **Cancelled**.
2. Given an Assigned ticket, when its requester tries to cancel it, then the request is rejected.

### US-14 History
1. Every status change stores the old status, new status, the user and the time.
2. The history of a ticket is shown in time order.

## Non-functional candidates

| ID | Statement | Measure and conditions | Priority |
| --- | --- | --- | --- |
| NFR-01 | The dashboard and the ticket list shall respond within 2 seconds. | 95th percentile ≤ 2 s; 1,000 tickets, 10 concurrent users *(assumption, see note A1)*; Docker test environment on a team laptop | Must |
| NFR-02 | Requesters shall access only their own tickets. | 100% of authorization tests for other users' tickets return "access denied" | Must |
| NFR-03 | A first-time requester shall be able to create a ticket quickly. | 4 of 5 test participants create a valid ticket within 2 minutes without help | Should |
| NFR-04 | The application shall report its health. | `/actuator/health` returns `UP` within 30 s of start in the test environment | Must |

**Assumptions**

- **A1 (NFR-01):** "10 concurrent users" is a team assumption, not a client statement: 4 technicians, the manager and a few requesters may use the system at the same time. It is logged as an open question in the interview record and will be confirmed with the client.

## Development (organizational) requirements

- Every change is merged through a reviewed pull request with a green CI run.
- Core rules (package `domain`) are developed test-first; line coverage of that package ≥ 80%.
