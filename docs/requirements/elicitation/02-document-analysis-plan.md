# Elicitation 2 – Document Analysis

- **Technique:** analysis of existing public documents about IT help desk work
- **Why it complements the interview:** the interview gives the client's goals; these documents show
  how comparable help desks structure ticket statuses, priority and deadlines, and reveal cases the
  client may not mention (waiting states, cancellation, reopening limits, auto-close).
- **Date carried out:** 2026-12-15
- **Analysis:** drafted with AI assistance (Claude), see `docs/process/ai-usage-log.md`
- **Reviewed and accepted by:** _to fill (team member names and date)_

## Sources (public pages, accessed 2026-12-15)

| ID | Source | Type |
| --- | --- | --- |
| D1 | [GLPI documentation – Ticket life cycle](https://help.glpi-project.org/documentation/modules/assistance/tickets/ticketlifecycle.md) | Open-source help desk tool |
| D2 | [Ohio University OIT – Getting Started: Ticketing Statuses](https://help.ohio.edu/TDClient/30/Portal/KB/ArticleDet?ID=1477) | Real university IT support knowledge base |
| D3 | [University of Alaska – Enterprise Service Management Priority Matrix](https://service.alaska.edu/TDClient/36/Portal/KB/Article/564/Enterprise-Service-Management-Priority-Matrix) | Real university IT priority policy |
| D4 | [SolarWinds Web Help Desk – Ticket status types](https://documentation.solarwinds.com/en/success_center/whd/content/helpdeskdefinestatustypes.htm) | Commercial help desk documentation |

## Observation focus

1. Mandatory and optional ticket fields
2. Status names and allowed transitions
3. Who may assign, resolve, close and reopen
4. How priority is decided and how deadlines are measured
5. Exceptions: waiting states, cancellation, duplicates

## Findings

| # | Source | Finding | Requirement candidate | Conflict or gap vs. our proposal |
| --- | --- | --- | --- | --- |
| F1 | D1 | A new ticket starts as New and moves to an assigned/processing status when a technician or group is assigned; Solved needs the requester's validation before Closed. | Assignment changes New → Assigned; only the requester's confirmation (or a timeout) moves Resolved → Closed. | Matches our lifecycle. Confirms Resolved and Closed are different states. |
| F2 | D1 | Status lifecycle permissions are defined per profile (role), not globally. | A transition table lists, for each transition, which role may perform it. | Supports our planned decision table (transition × role). |
| F3 | D1 | A requester may delete a ticket only while it is New and no action has been taken. | Requester may cancel own ticket only while it is New. | New idea: we have no Cancelled state. Ask the client (interview question C1). |
| F4 | D2 | "Waiting for Customer" and "Waiting for Vendor" pause the resolution timer; any update returns the ticket to its previous status. | Optional On Hold state that pauses deadline counting. | Gap: our deadlines never pause. Candidate for deferral; ask client. |
| F5 | D2 | Resolved tickets close automatically after a configured number of days without customer response; further issues become a new ticket. | Resolved tickets close automatically after N days; Closed tickets cannot be reopened. | Supports interview question C4. N is unknown – needs a client decision. |
| F6 | D2 | Response metric is met when the ticket leaves New; resolution metric when it reaches Resolved. | Response deadline = time until the ticket leaves New; resolution deadline = time until Resolved. | Gives exact start and end points for our deadline rules (C4). |
| F7 | D4 | When a technician sets Resolved, the client is asked to confirm; "No" sends the ticket back to an open/reopened status. | Requester's rejection of a resolution moves the ticket to Reopened. | Matches our reopen scenario. |
| F8 | D4 | Time spent in some statuses can be excluded from the ticket's open time, extending the due date. | (Same as F4) | Confirms F4 is a common practice, not a one-off. |
| F9 | D3 | Priority is the intersection of impact (4 levels) and urgency (4 levels); targets per priority are set by each organisation with stakeholders. | Priority is derived from impact and urgency set by the manager; response/resolution targets per priority are configurable. | Our proposal has the manager set priority directly. Ask client whether impact × urgency is wanted. |
| F10 | D3 | Requests are worked in priority order, then in order received. | Technician queue is sorted by priority, then creation time. | New rule for the dashboard/queue (C5). |

## Questions added to the client interview

| From | Question |
| --- | --- |
| F3 | Can a requester cancel a ticket? Until which status? |
| F4, F8 | Should waiting for the requester pause the deadline? |
| F5 | After how many days should a Resolved ticket close automatically? |
| F9 | Should priority be chosen directly, or derived from impact and urgency? |
