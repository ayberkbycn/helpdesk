# Elicitation 1 – Client Interview (direct stakeholder interaction)

- **Technique:** semi-structured interview
- **Client:** simulated IT unit manager, played by: _to fill_ (answers only from the client profile in the proposal)
- **Interviewers / note-taker:** _to fill_
- **Date:** _to fill on the day it actually happens_

Rule: if the profile does not answer a question, the role-player says "unknown", and the team logs
an open question with a working assumption. Answers are never invented after the meeting.

## Questions

Each question lists the candidate requirement or rule it is meant to clarify.

### A. Current process and problems

| # | Question | Informs |
| --- | --- | --- |
| A1 | How do requests reach the IT unit today, and roughly how many per week? | NFR workload, scope |
| A2 | What goes wrong most often: lost requests, unclear owner, missed deadlines? | Problem statement, priorities |
| A3 | Who decides which technician handles a request? | C2 assignment authority |

### B. Tickets and classification

| # | Question | Informs |
| --- | --- | --- |
| B1 | Which information must a requester always give? Which is optional? | CR-1, form specification |
| B2 | Which request categories do you use (hardware, network, account, software…)? | C1, data model |
| B3 | Who may set or change priority? Should requesters suggest one? | C2, stakeholder conflict |

### C. Status lifecycle

| # | Question | Informs |
| --- | --- | --- |
| C1 | Which statuses does a request pass through from opening to closing? | State diagram, CR-2 |
| C2 | Who may move a ticket to Resolved? To Closed? | Decision table, authorization |
| C3 | Can a requester reopen a resolved ticket? How many times? Until when? | Reopen rule (limit 2 is an assumption) |
| C4 | Does a resolved ticket close automatically if the requester does not respond? After how long? | Possible rule, scope |

### D. Deadlines and escalation

| # | Question | Informs |
| --- | --- | --- |
| D1 | What response and resolution times do you expect for each priority? | C4 deadline rules |
| D2 | Do deadlines count working hours or calendar hours? Which time zone? | Boundary conditions, controlled clock |
| D3 | What should happen when a deadline passes? | Overdue state, future escalation change |

### E. Dashboard and quality

| # | Question | Informs |
| --- | --- | --- |
| E1 | Which numbers do you need to see every morning? | C5 dashboard |
| E2 | How fast must the dashboard and ticket list respond to be acceptable? | CR-3 performance NFR |
| E3 | Who must never see whose tickets? | Authorization, privacy NFR |

### F. Added after document analysis (see 02-document-analysis-plan.md)

| # | Question | Informs |
| --- | --- | --- |
| F1 | Can a requester cancel a ticket? Until which status? | Possible Cancelled state |
| F2 | Should waiting for the requester pause the deadline? | Possible On Hold state, deadline rules |
| F3 | After how many days should a Resolved ticket close automatically? | Auto-close rule |
| F4 | Should priority be chosen directly, or derived from impact and urgency? | C2 classification |

## Findings (fill during / right after the interview)

| # | Finding | Source question | Requirement candidate | Status (candidate / agreed / open) |
| --- | --- | --- | --- | --- |
| | | | | |

## Open questions and assumptions

| Question | Working assumption | Follow-up with |
| --- | --- | --- |
| | | |
