# AI Usage Log

The course allows generative AI if its purpose and adopted outputs are recorded, verified and corrected.
Every member adds a row when AI output is adopted into requirements, tests, code or documents.

| Date | Member | Tool | Purpose | Output adopted | Verification and corrections |
| --- | --- | --- | --- | --- | --- |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Analyse the project guide; draft a task roadmap | 6-week task list (team tracker) | Reviewed by the team: _to fill_ |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Draft the project proposal | Proposal text (client profile, scope, risks, stack, candidate requirements) | Reviewed by the team: _to fill_ |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Draft project skeleton, CI pipeline and process documents | pom.xml, CI workflow, CONTRIBUTING, Kanban policies, DoD, interview plan | First build checked on: _to fill_ |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Document analysis of 4 public help desk sources (Elicitation 2) | Findings F1–F10 and 4 added interview questions | Sources to be checked by the team: _to fill_ |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Generate simulated client answers for the elicitation interview (instructor asked for an AI-simulated client) | Interview record, findings I1–I13 | Labeled as simulated in the record; answers checked against the client profile by: _to fill_ |
| 2026-12-15 | Ayberk Bayçın | Claude (Anthropic) | Draft prioritized stories, acceptance criteria and NFR candidates | backlog-v1.md | Reviewed by the team: _to fill_ |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-5: empty domain skeleton for the TDD cycle | TicketStatus, InvalidStatusTransitionException, Ticket (no behaviour) | Compiled with mvn compile; behaviour will be written test-first by the team |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-5: first RED test for US-13 acceptance criterion 2 (New cannot be closed directly) | TicketStatusTransitionTest.newTicketCannotBeClosedDirectly | Checked against backlog-v1 US-13 criterion 2, not against the implementation; failed as expected (nothing thrown) |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-18: RED test for US-13 acceptance criterion 3 (a Cancelled ticket cannot change status); also suggested review-comment examples for PR #3 | TicketStatusTransitionTest.cancelledTicketCannotChangeStatus; example review comments (reviewers were told to use their own words) | Test checked against backlog-v1 US-13 criterion 3, not against the implementation; failed as expected (nothing thrown) |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-19: draft SRS v1 from backlog-v1 and the elicitation records | docs/requirements/srs-v1.md; correction of finding I1 in the interview record (five → four mandatory fields, matching answer B1) | Team review: _to fill_ (check every requirement against backlog-v1, the interview record and the project guide) |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-20: draft UML models (use case, class, 2 sequence, state) from SRS v0.2 | docs/models/*.puml and README | Team review: _to fill_ (check state diagram against DT-1 and the class diagram against the domain code) |
| 2026-12-16 | Kaan Durusoy | Claude (Anthropic) | HD-20: suggested review-comment topics and example wording for the UML pull request (changeStatus signature, HTTP codes) | Example comments, reworded by the reviewers | Reviewers checked the diagrams themselves before commenting: _to fill_ |
| 2026-12-17 | Onur Fidan | Claude (Anthropic) | HD-4: skeleton, tests and production code for US-01 criterion 2 (mandatory fields, missing fields reported by name); three RED-GREEN cycles and one refactoring; draft of the TDD record | Category, MissingFieldsException, Ticket.create, TicketCreationTest (5 tests), docs/tdd/HD-4-title-required.md | Every RED and GREEN step run locally by the member (outputs in docs/tdd/HD-4-*.txt); tests compared with backlog-v1 US-01 criterion 2 and SR-03 by the member; no corrections were needed |
| 2026-12-17 | Ayberk Bayçın | Claude (Anthropic) | HD-6: skeleton (Priority, Role, User, UnauthorizedActionException), two RED tests for US-04 criteria 1 and 2, production code for two GREEN steps and one refactoring given line by line, draft of the TDD record | TicketPriorityTest (2 tests), Ticket.setPriority / getPriority / requireManager, docs/tdd/HD-6-set-priority.md | Skeleton and tests copied in; production code typed by the member; every RED and GREEN step run locally by the member (outputs in docs/tdd/HD-6-*.txt); tests compared with backlog-v1 US-04 by: _to fill_ |

## Rules we follow

- Client meetings, reviews, commits, TDD failures and pipeline runs are never generated or invented.
- AI-suggested tests are checked against the requirement, not against the implementation.
- Each member must be able to explain any adopted output in their own words.
