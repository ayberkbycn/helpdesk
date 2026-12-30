# Software Requirements Specification (SRS) – IT Help Desk and Service Request Workflow

- **Version:** 0.7, 2026-12-30 (first baseline candidate 0.1 of 2026-12-16; see section 13)
- **Team:** Team 11 – Onur Fidan, Ayberk Bayçın, Kaan Durusoy
- **Work item:** HD-19
- **Status:** Draft. Written with AI assistance (Claude), see `docs/process/ai-usage-log.md`.
  Reviewed by the team on: _to fill_. Independent review (T25): 2026-12-30 by Sinan Demir (outside the team), see
  `independent-review.md`.
- **Sources:** `backlog-v1.md` (US-01…US-14), client interview record (`elicitation/01-client-interview-record.md`,
  findings I1–I13), document analysis (`elicitation/02-document-analysis-plan.md`, findings F1–F10).
- **Note:** The client is simulated (see interview record). The independent requirement review was
  recorded in version 0.7 (`independent-review.md`).

This is an educational SRS adapted from the Chapter 4 structure. It does not claim compliance with ISO/IEC/IEEE 29148.

## 1 Introduction

### 1.1 Purpose
This document states what the help desk system shall do, so that the team, the simulated client and the
independent reviewer can check the requirements, and so that tests can be traced to them.

### 1.2 Scope and boundary
The system covers ticket handling at a university IT unit, from ticket creation to closure: creation,
classification (priority), assignment, status changes, deadlines with overdue flagging, and a small manager
dashboard. All data is synthetic.

- **Inside the boundary:** the help desk application and its database.
- **Outside the boundary:** email and phone intake, real user directories and single sign-on, notifications,
  attachments, satisfaction surveys, public-holiday calendars.
- **Deferred (Won't, first version):** pausing deadlines while waiting for the requester (I13, F4);
  priority derived from impact × urgency (I13, F9).
- **Change challenge of the course:** priority-based escalation. Not part of the baseline; added by change CHG-01 (SR-17, see `change-log.md`).

### 1.3 Glossary

| Term | Meaning |
| --- | --- |
| Ticket | A recorded request for IT help |
| Requester | Student or staff member who reports a problem |
| Technician | IT staff member who works on tickets |
| Manager | IT unit manager (the client role) who classifies, assigns and monitors |
| Owner | The requester who created the ticket |
| Assignee | The technician a ticket is assigned to |
| Final state | A status after which no change is allowed (Closed, Cancelled) |
| Working hours | Monday–Friday, 08:30–17:30, Europe/Istanbul |
| Response deadline | Time until a ticket leaves status New, counted from the moment priority is set |
| Resolution deadline | Time until a ticket reaches status Resolved, counted from the moment priority is set |
| Overdue | A ticket whose current time is after its deadline and which has not reached the target status |
| Escalated | An overdue ticket that has stayed overdue for longer than the escalation delay of its priority (CHG-01) |
| Reopen count | Number of times a ticket was moved from Resolved to Reopened |

### 1.4 Stakeholders

| Role | Relation | Goal | Decision authority |
| --- | --- | --- | --- |
| Requester | Creates and follows tickets | Visible, quick handling | None over rules |
| Technician | Works on tickets daily | Clear queue, workable deadlines | None over rules |
| Manager (client) | Classifies, assigns, monitors | No forgotten or late tickets | Approves rules, priorities and scope |
| Department head | Affected by outages, does not use the system | Services restored | None |

## 2 User requirements

Priority uses MoSCoW. Status values: Draft (not yet reviewed), Reviewed, Approved. Every requirement below is version 1.

| ID | Statement | Type | Source | Rationale | Priority | Depends on | Status | Verification |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| UR-01 | A requester shall be able to report a problem by creating a ticket with title, category, description and location. | User, functional | US-01, I1, I2, B1 | Forgotten and unowned requests are the main problem (A2). | Must | – | Draft | Acceptance test |
| UR-02 | A requester shall be able to see only their own tickets and follow their status. | User, functional | US-02, I12, E3 | Privacy and clarity for requesters. | Must | UR-01 | Draft | Acceptance test |
| UR-03 | The manager shall be able to set a ticket's priority and assign it to an active technician. | User, functional | US-04, US-05, I3, A3, B3 | One owner per ticket; deadlines reflect urgency. | Must | UR-01 | Draft | Acceptance test |
| UR-04 | An assigned technician shall be able to start work on a ticket and mark it resolved with a resolution note. | User, functional | US-06, US-07, I5 | Others can see progress; requester can check the fix. | Must | UR-03 | Draft | Acceptance test |
| UR-05 | A requester shall be able to confirm a resolution, reopen a resolved ticket (at most twice) and cancel a ticket that is still New. | User, functional | US-08, US-09, US-03, I5, I6, F1 | The requester decides whether the problem is fixed. | Must (cancel: Should) | UR-04 | Draft | Acceptance test |
| UR-06 | The manager shall be able to see overdue tickets and a dashboard of open, overdue and recently closed tickets. | User, functional | US-11, US-12, I9, I10, E1 | Manager cannot see late work today (A2). | Must | UR-03 | Draft | Acceptance test |

## 3 System requirements

| ID | Statement | Type | Source | Rationale | Priority | Depends on | Status | Verification |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| SR-01 | The system shall reject any status change that is not listed in the transition table (DT-1), leave the ticket unchanged and return an error naming the current and the requested status. | System, functional | US-13, I4, I5 | Every ticket follows the agreed lifecycle. | Must | – | Draft | Unit tests (TDD), acceptance test |
| SR-02 | The system shall treat Closed and Cancelled as final states and reject every status change of a ticket in these states. | System, functional | US-13 (criterion 3), F5 | Closed and cancelled work cannot be revived silently. | Must | SR-01 | Draft | Unit tests (TDD) |
| SR-03 | The system shall create a ticket only when title, category, description and location are present and the category is one of Hardware, Network, Account and Access, Software, Classroom Equipment. A created ticket shall have status New, the requester as owner, a creation time and no priority. Missing fields shall be reported, all of them together; a field that contains only spaces counts as missing. | System, functional | US-01, I1, I2 | Complete, classified requests. | Must | UR-01 | Draft | Unit tests, acceptance test |
| SR-04 | The system shall allow only the manager to set the priority (High, Medium, Low) and shall calculate the response and resolution deadlines when priority is set (FS-2). Requests by other roles shall be rejected and the priority unchanged. | System, functional | US-04, I3, I8 | Requesters mark everything urgent; client wants sole control (B3). | Must | SR-11 | Draft | Unit tests, acceptance test |
| SR-05 | The system shall allow only the manager to assign a New ticket, or reassign an Assigned, In Progress or Reopened ticket (CHG-02), to an active technician, which sets status Assigned and stores the assignee. Assignment to an inactive technician or to the current assignee, assignment by another role, and assignment of a Resolved, Closed or Cancelled ticket shall be rejected and the ticket unchanged. Deadlines are not recalculated (A12). | System, functional | US-05, I3 | A clear owner for each ticket. | Must | SR-01 | Draft | Unit tests, acceptance test |
| SR-06 | The system shall allow only the assigned technician to move an Assigned ticket to In Progress. | System, functional | US-06 | Others see that work has started. | Must | SR-05 | Draft | Unit tests |
| SR-07 | The system shall allow only the assigned technician to move an In Progress ticket to Resolved, shall require a non-empty resolution note and shall record the resolution time. | System, functional | US-07, I5, F7 | The requester can judge the fix from the note. | Must | SR-06 | Draft | Unit tests |
| SR-08 | The system shall move a Resolved ticket to Closed when its owner or the manager confirms. Confirmation by another requester shall be rejected. | System, functional | US-08, I5, C2 | Resolved and Closed are different states (F1). | Must | SR-07 | Draft | Unit tests, acceptance test |
| SR-09 | The system shall let the owner reopen a Resolved ticket whose reopen count is 0 or 1: status Reopened, reopen count increased by 1, assignee kept. At reopen count 2, or for a Closed ticket, the request shall be rejected and the ticket unchanged. | System, functional | US-09, I6, C3 | Limit repeated reopening; after two times a new ticket is opened. | Must | SR-07 | Draft | Unit tests (TDD), acceptance test |
| SR-10 | The system shall let the owner cancel a ticket only while it is New. Cancelling a ticket in any other status shall be rejected. | System, functional | US-03, I4, F1 | Avoid unneeded work. | Should | SR-01 | Draft | Unit tests |
| SR-11 | The system shall count deadlines in working hours (Monday–Friday, 08:30–17:30, Europe/Istanbul) and shall read the time from an injectable clock. | System, functional | US-11, I8, D1, D2 | Deadlines must match the unit's working time; tests need a controlled clock. | Must | – | Draft | Unit tests with a controlled clock |
| SR-12 | The system shall flag a ticket as overdue when the current time is after its response deadline and the ticket is still New, or after its resolution deadline and the ticket has not reached Resolved. At the deadline instant and before it the ticket is not overdue. | System, functional | US-11, I9, D3, F6 | The manager must see late work. | Must | SR-11 | Draft | Unit tests (boundary), acceptance test |
| SR-13 | The system shall close a Resolved ticket automatically when 7 calendar days have passed since resolution without requester action. A ticket resolved 6 days and 23 hours ago shall stay Resolved. The automatic close runs at the start of every hour, so a ticket can stay Resolved up to one hour after it is due. | System, functional | US-10, I7, C4, F5 | Keeps the queue clean. | Should | SR-07, SR-11 | Draft | Unit tests (boundary) |
| SR-14 | The system shall return to a requester exactly their own tickets, shall deny access to another requester's ticket, and shall allow only the manager to open the dashboard. | System, functional | US-02, US-12, I12, E3 | Privacy. | Must | UR-02 | Draft | Authorization tests |
| SR-15 | The system shall show on the dashboard, per technician, the number of open tickets (Assigned, In Progress, Reopened), the number of overdue tickets, the number of escalated tickets (CHG-01), and the number of tickets closed in the last 7 days (7 × 24 hours before the request, calendar days). | System, functional | US-12, I10, E1 | The manager's morning overview. | Must | SR-12 | Draft | Acceptance test |
| SR-16 | The system shall record every status change with old status, new status, user and time, and shall show a ticket's history in time order. | System, functional | US-14, F2, F7 | Audit of a ticket's history. | Should | SR-01 | Draft | Unit tests, acceptance test |
| SR-17 | The system shall flag an overdue ticket as escalated when the current time is after its escalation time. The escalation time is the missed deadline (the response deadline while the ticket is New, otherwise the resolution deadline) plus the escalation delay of the priority, counted in working hours: High 1 working hour, Medium 4 working hours, Low 1 working day. At the escalation time and before it the ticket is not escalated. A ticket that is not overdue is not escalated. | System, functional | CHG-01 (change challenge of the project guide), US-11 criteria 6–8 | Long-overdue tickets must stand out, urgent ones first. | Must | SR-11, SR-12 | Draft | Unit tests with a controlled clock (boundary), API test |

## 4 Non-functional requirements

| ID | Statement | Measure and threshold | Measurement conditions | Priority | Source | Status | Verification |
| --- | --- | --- | --- | --- | --- | --- | --- |
| NFR-01 | The dashboard and the ticket list shall respond quickly. | 95th percentile of response time ≤ 2 seconds | 1,000 tickets in the database; 10 concurrent users (assumption A1); Docker test environment on a team laptop | Must | E2, I11 | Draft | Load measurement script, results in the repository |
| NFR-02 | Requesters shall access only their own tickets. | 100% of authorization tests for other users' tickets return "access denied" (`403 FORBIDDEN`) | All ticket endpoints, three synthetic requesters | Must | E3, I12 | Draft | Automated authorization tests in CI |
| NFR-03 | A first-time requester shall be able to create a ticket without help. | 4 of 5 test participants create a valid ticket within 2 minutes | 5 participants outside the team, no training, synthetic data | Should | Proposal | Draft | Usability test record |
| NFR-04 | The application shall report its health. | `/actuator/health` returns `UP` within 30 seconds of start | Docker test environment | Must | Proposal | Draft | Smoke test in CI |

## 5 Organizational (development) requirements

These are not product features.

| ID | Statement | Source | Verification |
| --- | --- | --- | --- |
| DR-01 | Every change shall be merged through a pull request with a green CI run and approval of another member. | Project guide, CONTRIBUTING.md | Pull request history |
| DR-02 | Core rules in the `domain` package shall be developed test-first, with line coverage of that package of at least 80%. | Project guide | TDD records in `docs/tdd/`, JaCoCo report |

## 6 Form-based specifications

### FS-1 Change ticket status

| Field | Content |
| --- | --- |
| Function | Change the status of a ticket |
| Description | Moves a ticket from its current status to a requested status if the transition and the actor are allowed |
| Inputs | Ticket, requested status, acting user (with role); resolution note (when resolving) |
| Preconditions | The ticket exists; the actor is authenticated |
| Action | Look up (current status, requested status) in DT-1; check actor role, ownership or assignment and the extra condition; if all hold, set the new status and apply the side effects |
| Outputs | Updated ticket, or an error naming the current and the requested status |
| Side effects | Resolve: store the resolution note and time. Reopen: reopen count + 1. Every change: history record (SR-16) |
| Postcondition (success) | The ticket has the requested status |
| Exceptions | Transition not in DT-1; ticket in a final state; actor not allowed; reopen count already 2; empty resolution note. In all cases the ticket stays unchanged |

### FS-2 Calculate a deadline

| Field | Content |
| --- | --- |
| Function | Calculate the response or resolution deadline of a ticket |
| Description | Adds the allowed working time for the priority to the moment priority was set, counting working hours only |
| Inputs | Moment priority was set, priority, kind (response or resolution) |
| Rules | Working hours: Monday–Friday, 08:30–17:30, Europe/Istanbul. Counting starts at the moment priority is set, or at the next 08:30 working time if that moment is outside working hours. One working day = 9 working hours (assumption A2). Public holidays are ignored (assumption A3) |
| Allowed time | High: response 1 working hour, resolution 1 working day. Medium: response 4 working hours, resolution 3 working days. Low: response 1 working day, resolution 5 working days |
| Escalation delay (CHG-01) | Counted in working hours from the missed deadline. High: 1 working hour. Medium: 4 working hours. Low: 1 working day |
| Outputs | The deadline as a timestamp |
| Examples | High, priority set Friday 17:00, response: 30 minutes on Friday + 30 minutes on Monday = Monday 09:00. Medium, priority set Monday 10:00, response: Monday 14:00 |
| Exceptions | No priority set: no deadline is calculated |

## 7 Decision table

### DT-1 Allowed status transitions

| # | From | To | Allowed actor | Extra condition | If not met |
| --- | --- | --- | --- | --- | --- |
| 1 | New | Assigned | Manager | Assignee is an active technician | Rejected, stays New |
| 2 | New | Cancelled | Owner | – | Rejected |
| 3 | Assigned | In Progress | Assigned technician | – | Rejected |
| 4 | In Progress | Resolved | Assigned technician | Resolution note not empty | Rejected |
| 5 | Resolved | Closed | Owner or manager | – | Rejected |
| 6 | Resolved | Reopened | Owner | Reopen count < 2 | Rejected, stays Resolved |
| 7 | Reopened | In Progress | Assigned technician (assumption A4) | – | Rejected |
| 8 | Reopened | Closed | Manager | – | Rejected, stays Reopened |
| 9 | Assigned, In Progress or Reopened | Assigned | Manager | Assignee is an active technician other than the current assignee (reassignment, CHG-02) | Rejected, ticket unchanged |
| – | Any other pair, or any change from Closed or Cancelled | – | – | – | Rejected, ticket unchanged |

## 8 Scenarios

### S1 Normal ticket life
- **Initial state:** A requester, a manager and an active technician exist; no tickets.
- **Normal flow:** The requester creates a ticket with all mandatory fields (status New, no priority). The manager sets priority High and assigns the technician (Assigned). The technician starts work (In Progress) and resolves with a note (Resolved). The requester confirms.
- **Exceptions:** None.
- **Final state:** Closed; the history holds five records: the creation (New) and the changes to Assigned, In Progress, Resolved and Closed; response and resolution deadlines were calculated when priority was set.

### S2 Reopen limit reached
- **Initial state:** A Resolved ticket that has already been reopened twice.
- **Normal flow:** The owner tries to reopen it again.
- **Exceptions:** The request is rejected with the error REOPEN_LIMIT_REACHED; the status stays Resolved and the reopen count stays 2. The requester is told to open a new ticket (C3). A requester other than the owner who tries to reopen is also rejected.
- **Final state:** Resolved, reopen count 2, unchanged. After 7 days without action it closes automatically (SR-13).

### S3 Two managers assign the same ticket at the same time
- **Initial state:** One New ticket; two active technicians; two manager sessions open.
- **Normal flow:** Both managers assign the ticket at almost the same moment, to different technicians.
- **Exceptions (concurrent activity):** Since CHG-02 both requests are valid (an Assigned ticket can be reassigned). The database keeps only one of the two simultaneous updates; the API does not yet turn the rejected update into a status code (known gap). One after the other, the second request is a reassignment.
- **Final state:** Assigned to exactly one technician, with one history record for the assignment.
- **Note:** The concurrency behaviour follows from SR-05; it is to be confirmed with the client.

## 9 Interfaces

- **Application interface:** HTTP with JSON (Spring Boot). A minimal web page is optional and decided in the architecture description.
- **Users and roles:** Authentication is simulated with fixed synthetic users in the roles Requester, Technician and Manager. No real directory is connected.
- **Database:** PostgreSQL (Docker Compose for tests and delivery).
- **Operations:** `/actuator/health` for the health check (NFR-04).

## 10 Assumptions and open questions

| ID | Assumption or question | Working assumption | Follow-up |
| --- | --- | --- | --- |
| A1 | Number of concurrent users at peak | 10 (4 technicians, the manager, about 5 requesters), used in NFR-01 | Client |
| A2 | How long is one working day? Is a lunch break (for example 12:30–13:30) excluded? | 9 working hours (08:30–17:30, no lunch break excluded) | Client (raised in PR review) |
| A3 | Do public holidays count as working days? | Ignored in the MVP; Monday–Friday only | Client |
| A4 | Who moves a Reopened ticket to In Progress? | The assigned technician | Client |
| A5 | Is a ticket overdue exactly at the deadline? | No; overdue only after the deadline | Client |
| A6 | What happens to tickets of a technician who is deactivated? | Open tickets return to New and must be reassigned | Client |
| A7 | Can the manager also act as a technician? | No; roles are separate in the MVP | Client |
| A8 | When two managers assign the same New ticket at the same time, is the first one kept (scenario S3)? | First assignment wins; the second is rejected. Superseded by CHG-02: a later assignment is a reassignment | Client (raised in PR review) |
| A9 | Is a Reopened ticket overdue when its resolution deadline has passed? SR-12 says "has not reached Resolved" and does not name Reopened | Yes; it is open work again and is checked against its unchanged resolution deadline. Resolved, Closed and Cancelled tickets are never overdue | Client (raised in HD-12) |
| A10 | From which moment are the deadlines counted when the manager changes the priority of a ticket? | Both deadlines are calculated again from the moment of the change | Client (raised in HD-12) |
| A11 | After which delay is an overdue ticket escalated (CHG-01)? | High 1 working hour, Medium 4 working hours, Low 1 working day after the missed deadline | Client (the delays are a choice of the team) |
| A12 | Are the deadlines recalculated when a ticket is reassigned (CHG-02)? | No; they stay as set by the priority | Client (choice of the team) |

## 11 Models

The models are kept in `docs/models/` (PlantUML) and are produced under work item T23: use case diagram,
class diagram of the core domain, two sequence diagrams (one with a failure path), and the Ticket state diagram.
They must stay consistent with DT-1 and with the requirements above.

## 12 Traceability

One row per requirement: the user requirement and the story it comes from, the work items that built it and the
automated tests that check it. The test classes are under `src/test/java/edu/cbu/team11/helpdesk/`: package
`domain` holds the unit tests of the rules (no database); `api`, `application`, `persistence` and `acceptance`
run with PostgreSQL in Testcontainers. All 32 test classes of the run of 2026-12-30 (201 tests,
`docs/quality/HD-39-verify-output.txt`) appear in at least one row.

| Requirement | User requirement | Backlog story | Jira | Automated tests |
| --- | --- | --- | --- | --- |
| SR-01, SR-02 | (all) | US-13 | HD-5, HD-18 | `TicketStatusTransitionTest`; `TicketAcceptanceTest.onlyTheManagerClosesAReopenedTicket` |
| SR-03 | UR-01 | US-01 | HD-4, HD-21, HD-30 | `TicketCreationTest`; `TicketApiTest`; `TicketAcceptanceTest.ticketGoesFromReportToClosed` |
| SR-04 | UR-03 | US-04 | HD-6, HD-12, HD-31 | `TicketPriorityTest`, `TicketDeadlineTest`, `PriorityTest`; `TicketWorkflowApiTest`, `TicketDeadlineApiTest` |
| SR-05 | UR-03 | US-05 (criteria 4–6: CHG-02) | HD-7, HD-31, HD-37 | `TicketAssignmentTest`; `TicketWorkflowApiTest` |
| SR-06 | UR-04 | US-06 | HD-8, HD-31 | `TicketStartWorkTest`; `TicketWorkflowApiTest` |
| SR-07 | UR-04 | US-07 | HD-9, HD-31 | `TicketResolveTest`; `TicketWorkflowApiTest` |
| SR-08 | UR-05 | US-08 | HD-10 | `TicketConfirmTest`; `TicketConfirmApiTest` |
| SR-09 | UR-05 | US-09 | HD-11 | `TicketReopenTest`; `TicketReopenApiTest`; `TicketAcceptanceTest.reopenLimitIsReachedAndTheManagerClosesTheTicket` |
| SR-10 | UR-05 | US-03 | HD-16 | `TicketCancelTest`; `TicketCancelApiTest` |
| SR-11 | UR-06 | US-11 | HD-12 | `WorkingHoursTest`, `PriorityTest`; the controlled clock of `TicketDeadlineApiTest` |
| SR-12 | UR-06 | US-11 | HD-12 | `TicketOverdueTest`; `TicketDeadlineApiTest` |
| SR-13 | UR-05 | US-10 | HD-15 | `TicketAutoCloseTest`; `AutoCloseJobTest` |
| SR-14 | UR-02 | US-02 (dashboard access: US-12) | HD-13, HD-14 | `TicketVisibilityTest`, `DashboardTest`; `TicketVisibilityApiTest`, `TicketDashboardApiTest`, `TicketHistoryApiTest` |
| SR-15 | UR-06 | US-12 | HD-14 | `DashboardTest`; `TicketDashboardApiTest` |
| SR-16 | (all) | US-14 | HD-17 | `TicketHistoryTest`; `TicketHistoryApiTest`; `TicketPersistenceTest.statusHistoryIsReadBackInOrder` |
| SR-17 | UR-06 | US-11 (criteria 6–8: CHG-01) | HD-36 | `TicketEscalationTest`, `PriorityTest`; `TicketDeadlineApiTest` |
| SR-04 to SR-10 and SR-14, when no acting user is given | (all) | – | HD-22 | `TicketMissingArgumentTest` |
| Storage of tickets (SR-03, SR-04, SR-05, SR-16) and scenario S3 | (all) | – | HD-27 | `TicketPersistenceTest` |
| NFR-01 | – | – | HD-39 | Not a test in the build: `scripts/nfr01-load-test.sh`, record `docs/quality/nfr-01-response-time.md` |
| NFR-02 | UR-02 | US-02 | HD-13 | `TicketVisibilityTest`, `TicketVisibilityApiTest`, `TicketHistoryApiTest`, and the "other requester" tests of `TicketCancelTest`, `TicketConfirmTest` and `TicketReopenTest` |
| NFR-03 | – | – | – | **Not verified.** No usability test was held; the product has no user interface (API only) |
| NFR-04 | – | – | – | `HealthEndpointSmokeTest` |
| DR-01 | – | – | – | Pull request history and the branch protection of `main` |
| DR-02 | – | – | HD-34, HD-39 | TDD records in `docs/tdd/`; coverage in `docs/quality/coverage-and-fault-injection.md` |

Requirement changes after the first baseline are traced in `change-log.md`, with the tests that each change
replaced: CHG-01 (SR-17, SR-15) and CHG-02 (SR-05).

## 13 Change history

| Version | Date | Change | Author |
| --- | --- | --- | --- |
| 0.1 | 2026-12-16 | First draft from backlog v1 and the elicitation records | Draft by Claude, to be reviewed by the team |
| 0.2 | 2026-12-16 | Review feedback: lunch-break question added to A2; S3 concurrency added as open question A8 | Kaan Durusoy |
| 0.3 | 2026-12-27 | Open questions A9 (overdue of a Reopened ticket) and A10 (deadlines after a priority change) added from HD-12 | Onur Fidan |
| 0.4 | 2026-12-27 | Change CHG-01 (priority-based escalation): SR-17 added, SR-15 changed, glossary, FS-2, A11 and traceability updated; details in `change-log.md` | Onur Fidan |
| 0.5 | 2026-12-28 | Change CHG-02 (reassignment of an open ticket): SR-05, S3 and A8 changed, A12 added, traceability updated; details in `change-log.md` | Kaan Durusoy |
| 0.6 | 2026-12-30 | Brought in line with the code before the release (HD-39); no requirement changed. DT-1 row 9 added for the reassignment that SR-05 allows since CHG-02 (missed in 0.5); S2 names the reopen-limit error; section 12 rewritten as one matrix from requirement to story, work item and test, with rows for the NFR and DR requirements | Onur Fidan |
| 0.7 | 2026-12-30 | Independent review (T25) recorded in `independent-review.md`; clarifications from its findings, no behaviour changed: SR-03 (all missing fields, blank values), SR-13 (hourly run), SR-15 (7 calendar days), NFR-02 (403), S1 (creation is the first history record) | Kaan Durusoy |
