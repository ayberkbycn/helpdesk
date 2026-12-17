# Elicitation 1 – Client Interview Record

- **Date:** 2026-12-15
- **Technique:** semi-structured interview (questions: `01-client-interview-plan.md`)
- **Client:** University IT Unit Manager (simulated client role, as permitted by Section 2 of the project guide; responses prepared from the client profile with AI assistance, see `docs/process/ai-usage-log.md`)
- **Team:** Onur Fidan, Ayberk Bayçın, Kaan Durusoy
- **Reviewed by the team on:** _to fill_

## Answers

### A. Current process and problems

| # | Question | Client answer |
| --- | --- | --- |
| A1 | How do requests arrive, and how many per week? | By email and phone; about 60–80 per week, up to twice that in the first two weeks of a semester. |
| A2 | What goes wrong most often? | Requests get forgotten, nobody knows who owns a request, and I cannot see which ones are late. |
| A3 | Who decides which technician handles a request? | I do, usually each morning. Urgent ones come by phone and whoever answers takes them. |

### B. Tickets and classification

| # | Question | Client answer |
| --- | --- | --- |
| B1 | Which information is mandatory? | Title, category, description and location (building and room). Device tag and phone number are optional. |
| B2 | Which categories do you use? | Hardware, Network, Account and Access, Software, Classroom Equipment. |
| B3 | Who may set or change priority? | Only me. Requesters mark everything as urgent, so they should not choose priority. |

### C. Status lifecycle

| # | Question | Client answer |
| --- | --- | --- |
| C1 | Which statuses does a request pass through? | New, Assigned, In Progress, Resolved, Closed. If the fix does not work, it is Reopened. |
| C2 | Who may resolve and who may close? | The assigned technician marks it Resolved. The requester confirms and it becomes Closed. I can also close a ticket. |
| C3 | Can a requester reopen? How many times? | Yes, while it is Resolved. At most two times; after that they must open a new ticket. |
| C4 | Should resolved tickets close automatically? | Yes, after 7 calendar days without an answer from the requester. |

### D. Deadlines and escalation

| # | Question | Client answer |
| --- | --- | --- |
| D1 | Expected response and resolution times? | High: response 1 working hour, resolution 1 working day. Medium: 4 working hours, 3 working days. Low: 1 working day, 5 working days. |
| D2 | Working hours or calendar hours? Time zone? | Working hours, Monday–Friday 08:30–17:30, Turkey time. Public holidays: **unknown** – not decided yet. |
| D3 | What happens when a deadline passes? | The ticket must show as overdue and appear on my dashboard. No automatic action for now. |

### E. Dashboard and quality

| # | Question | Client answer |
| --- | --- | --- |
| E1 | Which numbers do you need every morning? | Open tickets per technician, how many are overdue, and how many were closed in the last 7 days. |
| E2 | How fast must screens respond? | I do not want to wait; about two seconds is fine. |
| E3 | Who must not see whose tickets? | Requesters see only their own tickets. Technicians and I see all tickets. |

### F. Questions added after document analysis

| # | Question | Client answer |
| --- | --- | --- |
| F1 | Can a requester cancel a ticket? | Yes, but only while it is still New. |
| F2 | Should waiting for the requester pause deadlines? | Good idea, but not in the first version. |
| F3 | After how many days should Resolved close automatically? | 7 calendar days (same as C4). |
| F4 | Direct priority or impact × urgency? | I choose priority directly for now. Impact and urgency maybe later. |

## Findings

| # | Finding | Source | Requirement candidate | Status |
| --- | --- | --- | --- | --- |
| I1 | Four mandatory fields (title, category, description, location); device tag and phone optional | B1 | Ticket creation form and validation | Agreed |
| I2 | Five fixed categories | B2 | Category list | Agreed |
| I3 | Only the manager sets priority and assigns | A3, B3 | Authorization for classification and assignment | Agreed |
| I4 | Lifecycle New → Assigned → In Progress → Resolved → Closed, plus Reopened and Cancelled | C1, F1 | Transition table | Agreed |
| I5 | Technician resolves; requester or manager closes | C2 | Transition permissions | Agreed |
| I6 | Reopen only from Resolved, at most 2 times | C3 | Reopen limit rule | Agreed (confirms proposal assumption) |
| I7 | Resolved auto-closes after 7 calendar days | C4, F3 | Auto-close rule | Agreed |
| I8 | Deadlines per priority, counted in working hours (Mon–Fri 08:30–17:30, Europe/Istanbul) | D1, D2 | Deadline calculation | Agreed, holidays open |
| I9 | Overdue tickets are flagged and shown on the dashboard; no automatic escalation yet | D3 | Overdue flag; escalation reserved for the change challenge | Agreed |
| I10 | Dashboard: open per technician, overdue count, closed in last 7 days | E1 | Dashboard content | Agreed |
| I11 | "Fast" means about 2 seconds | E2 | Performance NFR | Agreed (made measurable, see below) |
| I12 | Requesters see only their own tickets | E3 | Access control | Agreed |
| I13 | Pausing deadlines and impact × urgency are wanted later | F2, F4 | Deferred features | Deferred |

## Ambiguity resolved

**"Fast" (E2).** The client's "I do not want to wait" is not testable. It was restated as: the
dashboard and the ticket list respond within 2 seconds for 95% of requests, with 1,000 tickets in
the database, on the Docker test environment.

## Conflict resolved

**Who sets priority (B3).** The requester stakeholder wants to mark their own requests as urgent;
the client wants sole control. Decision: only the manager sets priority (client has decision
authority); requesters can explain urgency in the description.

## Open questions and assumptions

| Question | Working assumption | Follow-up with |
| --- | --- | --- |
| Do public holidays count as working days? | MVP ignores public holidays; deadlines count Mon–Fri only | Client, next feedback session |
| What happens to a technician's tickets when the technician is deactivated? | Their open tickets return to New and must be reassigned | Client |
| Can the manager also act as a technician? | No; the three roles are separate in the MVP | Client |
| How many people use the system at the same time at peak? | 10 concurrent users (4 technicians, the manager, about 5 requesters); used in NFR-01 | Client |
| Can the manager change a ticket's priority after it is set (for example HIGH to LOW)? Are the deadlines recalculated? (raised in PR #8 review, 2026-12-17) | Yes; the new priority replaces the old one and the deadlines are recalculated from the time of the change | Client, before HD-12 (US-11) |
