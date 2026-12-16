# Models (UML, PlantUML)

Work item: HD-20 (T23). Drafted with AI assistance (Claude), see `docs/process/ai-usage-log.md`.
Reviewed by the team on: _to fill_.

| File | Diagram | Explains | Requirements |
| --- | --- | --- | --- |
| `use-case.puml` | Use case | System boundary, actors and what each actor can do | UR-01…UR-06 |
| `class.puml` | Class | Core domain: Ticket, User, history, deadline calculation | SR-01…SR-16 |
| `sequence-assign.puml` | Sequence (normal path) | Manager sets priority (deadlines calculated with the injectable clock) and assigns | SR-04, SR-05, SR-11, SR-16 |
| `sequence-reopen-rejected.puml` | Sequence (alternative and failure paths) | Reopen by a non-owner, a successful reopen, and a reopen rejected at the limit | SR-09, SR-01, SR-14, scenario S2 |
| `state-ticket.puml` | State | Ticket lifecycle with guards; must match decision table DT-1 | SR-01, SR-02, SR-09, SR-13 |

## How to view

- VS Code: install the "PlantUML" extension and press Alt+D in a `.puml` file.
- IntelliJ: install the "PlantUML Integration" plugin.
- Online: paste the file into https://www.plantuml.com/plantuml (synthetic content only).

## Design decisions shown in the models

1. **Rules live in `Ticket`, not in the controller.** Transition checks (DT-1) are in the domain class,
   so they can be developed test-first without a web server or database.
2. **Time comes from an injected `Clock`.** Deadline and overdue tests control the time exactly (SR-11),
   for example the Friday 17:00 → Monday 09:00 boundary.

## Consistency rules

- The state diagram and DT-1 in the SRS must list the same transitions. A change to one is a change to both,
  recorded in the SRS change history.
- HTTP paths and status codes in the sequence diagrams are a first design, not yet implemented.
- The class diagram shows the planned signatures. In the current code `Ticket.changeStatus` takes only the target
  status; the `actor` parameter is added when the role checks of DT-1 are implemented (raised in PR review).
