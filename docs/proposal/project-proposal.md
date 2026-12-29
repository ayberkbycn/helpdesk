# Team 11 – Project Proposal: IT Help Desk and Service Request Workflow

> **Repository copy (HD-39, 2026-12-30).** This is the proposal that the team approved on 15 December 2026
> (`docs/process/meetings/2026-12-15-team-meeting.md`), provided by Ayberk Bayçın. The text is unchanged, except
> that the student numbers are left out of the team table. The requirements in the SRS and the backlog replace
> the candidate capabilities and requirements below; the risks are maintained in `docs/process/risk-register.md`.
>
> Where the project later differed from this proposal, the final report explains it. Known differences:
>
> - No browser interface was built. The product is a REST API (README, section "API").
> - There is no login. A request names one of seven synthetic users in the `X-User` header.
> - AI assistance was also used to draft tests, production code and records, not only documents and test ideas.
>   The members ran every step and made the commits; `docs/process/ai-usage-log.md` has the details.
> - One session with the simulated client is recorded (15 December), not weekly sessions.
> - The independent review of the requirements has not been done yet (risk R5).

Dec 15, 2026 @ayberk

## Team and method

Team 11 will build a small IT help desk ticket workflow (Topic 4) using **Kanban** as its primary method.

| Name |
| --- |
| Onur Fidan |
| Ayberk Bayçın |
| Kaan Durusoy |

**Why Kanban.** Service requests arrive continuously and differ in size, which suits a flow-based method better than fixed iterations. With three members, the team fits the course range for Kanban (3–5). Flow measures such as cycle time and work item age make bottlenecks visible, which the guide names as a strength of this topic.

**Initial workflow.** Backlog → Ready → In Progress → Review → Done, with a Blocked marker. Starting WIP limits are 3 for In Progress and 2 for Review; the team will inspect breaches and adjust the limits with evidence.

**Practices borrowed from XP.** Pairing on selected TDD sessions, continuous integration on every pull request, and collective code ownership. No member owns a permanently isolated module.

**Responsibilities.** Kanban prescribes no roles. Each member still contributes requirements work, automated tests, implementation and code review. Area leads agreed on 15 December 2026: Onur Fidan for client contact and requirements, Ayberk Bayçın for CI and delivery, Kaan Durusoy for the board and flow metrics. Leads track their area; they do not own it alone.

## Client and stakeholders

The client is a **simulated** university IT unit manager; no real organization is represented, and all records will be synthetic.

**Client profile.** The IT unit of a mid-sized university faculty serves about 2,000 students and 200 staff with 4 technicians. Requests now arrive by email and phone, so ownership, status and deadlines are hard to track. The manager wants one place where every request has a clear status, an assignee and a deadline.

**Client responses.** Client responses are prepared from this profile with AI assistance, as the instructor requested; Onur Fidan coordinates client communication and records every session. At least one requirements review will be done by the instructor or another team, as the guide requires.

| Stakeholder | Uses the system? | Main goals | Possible conflicts | Decision authority |
| --- | --- | --- | --- | --- |
| IT unit manager (client) | Yes, dashboard and escalations | Visible workload, deadlines met, fair assignment | Wants strict deadlines; technicians want realistic ones | Approves scope, priorities and requirement changes |
| IT technician (operator) | Yes, daily | Clear queue, no duplicate or vague tickets | Prefers few mandatory fields vs. manager's need for data | Changes ticket status within allowed transitions |
| Requester (student or staff) | Yes, creates and follows tickets | Quick response, simple form, visible progress | Wants to set own priority; manager wants staff to set it | Can create, comment, confirm or reopen own tickets |
| Department secretary | No, affected only | Classroom and office equipment fixed before lectures | Urgent requests may bypass the queue by phone | None in the system; input through the client |

## Problem, value and boundary

Requests reach the IT unit through scattered channels, so no one can tell which are open, who owns them, or which are late.

**Expected value.** Every request gets one record with a status, an assignee and a deadline. Invalid status changes and unauthorized actions are blocked by rules. The manager sees open, overdue and closed work in one view.

**System boundary.** The system is a web application with a REST API and a simple browser interface. Inside the boundary: ticket records, classification, assignment, status lifecycle, deadline tracking and a dashboard. Outside: email servers, the university identity system and physical device diagnosis.

**Interfaces.** Users reach the system through the browser interface; tests and the dashboard use the REST API. Login uses locally seeded synthetic accounts with three roles (requester, technician, manager) in place of university single sign-on. Time is read through an injectable clock so deadline rules can be tested.

**Explicitly out of scope.** Real email notifications, single sign-on, file attachments, automatic machine diagnosis, mobile apps and any real personal data.

## Core capabilities and deferred features

The MVP is one complete workflow: a requester opens a ticket, a manager assigns it, a technician resolves it, and the requester confirms or reopens it.

| # | Capability | Key rules |
| --- | --- | --- |
| C1 | Ticket creation | Title, category and description are required; requesters cannot set priority |
| C2 | Classification and assignment | Only the manager sets priority and assigns; a ticket goes only to an active technician |
| C3 | Status lifecycle | New → Assigned → In Progress → Resolved → Closed, plus Reopened; other transitions are rejected |
| C4 | Response and resolution deadlines | Deadlines depend on priority; overdue state is computed against a controlled clock |
| C5 | Service dashboard | Counts of open, overdue and recently closed tickets per technician and priority |

The ticket is the stateful entity: its lifecycle will be the state diagram and the main source of TDD cases.

**Deferred features.** Email notifications, file attachments on tickets, and customer satisfaction surveys after closure. They will be added only if the core is complete and tested.

**Expected change challenge.** A priority-based escalation policy, as the guide suggests: for example, a High priority ticket not assigned within 2 hours is escalated to the manager. The instructor may set a different change.

## Feasibility

The project is feasible within the course window if the scope stays at the five capabilities above; time is the tightest constraint.

| Dimension | Assessment |
| --- | --- |
| Technology | Java and Spring Boot are mature and well documented for REST services with persistence |
| Team capability | All three members have Java experience; Spring Boot, Testcontainers and Docker will be learned while building |
| Data | Synthetic users and tickets only, loaded from seed scripts; no personal data |
| Infrastructure | Free GitHub repository and GitHub Actions; Docker on members' laptops as the test environment; no cloud spending |
| Time | The team started late (see the schedule note), so optional features are deferred and CI is set up first |
| External systems | Email and university login are replaced by simulated equivalents |

## Initial risks

The highest risk is the shortened schedule; it is reviewed at every checkpoint together with the others below. Owners were assigned at the team meeting on 15 December 2026.

| ID | Risk | Likelihood | Impact | Mitigation | Owner |
| --- | --- | --- | --- | --- | --- |
| R1 | Late start leaves too little time for all checkpoints | High | High | Narrow MVP; CI and TDD from day one; weekly flow review | Kaan Durusoy |
| R2 | Unfamiliar tools (Spring Boot, Docker, Testcontainers) slow early work | Medium | Medium | Project skeleton first; pair on the first setup tasks | Ayberk Bayçın |
| R3 | Uneven contribution across three members | Medium | High | Each member owns at least one TDD cycle and reviews others' PRs | Onur Fidan |
| R4 | Deadline rules are hard to test with real time | Medium | Medium | Inject a controllable clock into the domain layer | Kaan Durusoy |
| R5 | Simulated client feedback becomes invented answers | Medium | Medium | Log unresolved questions and assumptions; get one independent review | Onur Fidan |
| R6 | Concurrent updates to the same ticket overwrite each other | Low | Medium | Optimistic locking with a version field and an integration test | Ayberk Bayçın |

## Stack and toolchain

The product is a Java 21 Spring Boot application with PostgreSQL, built with Maven and tested with JUnit 5.

| Capability | Choice | Purpose |
| --- | --- | --- |
| Language and framework | Java 21, Spring Boot 3 | REST API, business rules, simple Thymeleaf interface |
| Database | PostgreSQL | Persistent tickets, users and history |
| Build and unit tests | Maven, JUnit 5, AssertJ | Repeatable `mvn verify` build and test command |
| Integration tests | Testcontainers | Persistence tests against a real PostgreSQL container |
| Coverage | JaCoCo | Line and branch coverage of the core domain package |
| Version control | Git, GitHub | Short-lived branches, pull requests, required review |
| Continuous integration | GitHub Actions | Pipeline as code: build, test, publish reports, package image |
| Packaging and test deployment | Docker, Docker Compose | Application and database started together from a versioned image |
| Work management | Jira (Kanban board) | Workflow, WIP limits, policies, flow reports |
| Documentation | Markdown in the repository | SRS, decisions, TDD evidence, setup guide |

GitHub Actions is used in place of Jenkins because the repository is already on GitHub and no course Jenkins server is needed; the guide accepts an equivalent CI service.

## Candidate requirements, scenario and testable rule

These are candidates for the first elicitation session, not approved requirements.

| ID | Candidate requirement | Type |
| --- | --- | --- |
| CR-1 | A requester shall be able to create a ticket with a title, a category and a description. | User, functional |
| CR-2 | The system shall reject any status change that is not in the allowed transition table and shall leave the ticket unchanged. | System, functional |
| CR-3 | The dashboard shall load in under 2 seconds for 95% of requests with 1,000 tickets in the database, on the Docker test environment. | System, non-functional |

**Preliminary scenario: a ticket is reopened.**

1. Initial state: ticket T-17 is Resolved; it has been reopened 0 times; the requester is Ali (synthetic user).
2. Ali reports that the projector still fails and reopens T-17.
3. The system sets T-17 to Reopened, increases its reopen count to 1, and keeps the same technician assigned.
4. Exception: if T-17 is Closed instead of Resolved, the reopen is rejected and the status stays Closed.
5. Final state: T-17 is Reopened with its history showing who reopened it and when.

**Testable rule: reopening is limited.**

Given a Resolved ticket that has already been reopened twice, when the requester reopens it again, then the system rejects the request, the status stays Resolved and the reopen count stays 2.

The limit of 2 is an assumption to be confirmed with the client.

## Feedback, review and schedule

Client feedback will be collected in short sessions at least weekly, and every session will be recorded with its date, participants, findings and decisions.

**Feedback.** The role-player answers from the client profile only. Questions the profile cannot answer are logged as open questions with a working assumption, not invented answers.

**Independent review.** The team will ask the instructor, or another team, to review the first requirements baseline and will record the issues raised and the decisions taken.

**Schedule note.** The project window began on 23 November 2026, but the team started active work on 15 December 2026. All evidence (board history, commits, meetings, pipeline runs) carries its real dates. The plan compresses the remaining checkpoints, and the final report will explain this deviation.

**Use of AI assistance.** The team uses Claude (Anthropic) to draft documents such as this proposal and to suggest test ideas. Every adopted output is reviewed by the team and recorded in an AI usage log in the repository. Tests, code commits and TDD cycles are written and run by team members.
