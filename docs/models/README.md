# Models (UML, PlantUML)

Work item: HD-20 (T23). Drafted with AI assistance (Claude), see `docs/process/ai-usage-log.md`.
Reviewed by the team on: _to fill_.
Brought in line with the code and with SRS 0.6 on 2026-12-30 (HD-39).

| File | Diagram | Explains | Requirements |
| --- | --- | --- | --- |
| `use-case.puml` | Use case | System boundary, actors and what each actor can do | UR-01…UR-06 |
| `class.puml` | Class | Core domain (package `domain`): Ticket, User, status history, working hours, dashboard | SR-01…SR-17 |
| `sequence-assign.puml` | Sequence (normal path) | Manager sets the priority (deadlines calculated in working hours with the injected clock) and assigns | SR-04, SR-05, SR-11, SR-16 |
| `sequence-reopen-rejected.puml` | Sequence (alternative and failure paths) | Reopen by a non-owner, a successful reopen, and a reopen rejected at the limit | SR-09, SR-01, SR-14, SR-16, scenario S2 |
| `state-ticket.puml` | State | Ticket lifecycle with guards; must match decision table DT-1 | SR-01, SR-02, SR-05, SR-09, SR-13 |

## How to view

- VS Code: install the "PlantUML" extension and press Alt+D in a `.puml` file.
- IntelliJ: install the "PlantUML Integration" plugin.
- Online: paste the file into https://www.plantuml.com/plantuml (synthetic content only).

## Design decisions shown in the models

1. **Rules live in `Ticket`, not in the controller.** Transition checks (DT-1) are in the domain class,
   so they can be developed test-first without a web server or database. `TicketService` finds the user and
   the ticket, calls the domain method and saves; it holds no rule.
2. **Time comes from an injected `Clock`.** Every method that depends on the time takes the clock as a
   parameter, so deadline, overdue, escalation and auto-close tests control the time exactly (SR-11),
   for example the Friday 17:00 → Monday 09:00 boundary.
3. **The history belongs to the ticket.** A status change is recorded by the same method that changes the
   status (SR-16), so no caller can change a status without a history entry.

## Consistency rules

- The state diagram and DT-1 in the SRS must list the same transitions. A change to one is a change to both,
  recorded in the SRS change history.
- The class diagram shows the public members of the `domain` package as they are in the code. Getters are left
  out, except `getHistory`.
- The sequence diagrams use the HTTP paths, error codes and method names of the code.

## What was corrected on 2026-12-30 (HD-39)

The diagrams were drawn on 16 December from the first design and were not updated while the code was written.
A comparison with the code after HD-17 found these differences, which are now removed:

| Diagram | Was | Is now |
| --- | --- | --- |
| Class | `DeadlineCalculator` and `WorkingCalendar`, `prioritySetAt`, `User.id`, `changeStatus(target, actor)`, history entries linked to a `User` | `WorkingHours` and the times of `Priority`, the two stored deadlines, `closedAt`, the clock parameter, `Dashboard`, history entries with the name of the user |
| State | No reassignment | Reassignment of an Assigned, In Progress or Reopened ticket (CHG-02, DT-1 row 9) |
| Sequences | Planned paths (`/tickets/...`), `AccessDeniedException`, `changeStatus(REOPENED, requester)` | Paths under `/api/tickets`, the `X-User` header, `UserDirectory`, `UnauthorizedActionException`, `ReopenLimitReachedException`, `Ticket.reopen` |
| Use case | No reassignment, no history, no ticket list for technicians and the manager, a daily scheduler | Added; the scheduler runs every hour |
