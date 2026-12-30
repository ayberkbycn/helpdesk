# Risk Register

Risks of the project with owner, likelihood, impact and mitigation. R1 to R6 come from the project proposal
(`docs/proposal/project-proposal.md`); their owners were assigned at the team meeting of 15 December 2026.
R7 to R9 were not foreseen in the proposal. They are added here from the records of the project.

- **Work item:** HD-39
- **Last review:** 2026-12-30, by Onur Fidan when the register was moved into the repository. The other members
  review it with the pull request.
- **Scale:** Low, Medium, High. The likelihood and impact of R1 to R6 are those of the proposal.

| ID | Risk | Likelihood | Impact | Mitigation | Owner | Status on 2026-12-30 |
| --- | --- | --- | --- | --- | --- | --- |
| R1 | Late start leaves too little time for all checkpoints | High | High | Narrow MVP; CI and TDD from day one; weekly flow review | Kaan Durusoy | **Occurred, contained.** All 14 stories are merged; release, report and demonstration fall into the last two days |
| R2 | Unfamiliar tools (Spring Boot, Docker, Testcontainers) slow early work | Medium | Medium | Project skeleton first; pair on the first setup tasks | Ayberk Bayçın | **Occurred, handled.** Four tool problems, each recorded and fixed |
| R3 | Uneven contribution across three members | Medium | High | Each member owns at least one TDD cycle and reviews others' PRs | Onur Fidan | **Mitigation in place, not measured.** The contribution records are still to be compiled |
| R4 | Deadline rules are hard to test with real time | Medium | Medium | Inject a controllable clock into the domain layer | Kaan Durusoy | **Did not occur.** Every time rule is tested with a fixed clock |
| R5 | Simulated client feedback becomes invented answers | Medium | Medium | Log unresolved questions and assumptions; get one independent review | Onur Fidan | **Mitigated.** Assumptions are logged; the independent review was done on 2026-12-30 (`docs/requirements/independent-review.md`) |
| R6 | Concurrent updates to the same ticket overwrite each other | Low | Medium | Optimistic locking with a version field and an integration test | Ayberk Bayçın | **Mitigated in the database.** One limitation remains in the API |
| R7 | Work pushed to a branch after its pull request was merged never reaches `main` | High | Medium | Conversations must be resolved before merging; only the author merges; `git status` check in the pull request template | Kaan Durusoy (ran the improvement) | **Occurred three times, closed.** None in week 2 |
| R8 | A full test run reports success although the database tests did not run | Medium | High | The build fails when Docker is not running | Kaan Durusoy (ran the improvement) | **Occurred twice, closed** on 28 December |
| R9 | The final delivery date and the form of the demonstration are not confirmed by the instructor | Medium | Medium | Plan for the earlier date, 1 January; ask the instructor in writing | Not assigned | **Partly closed.** The instructor told the team that there is no demonstration (reported by Kaan Durusoy, 2026-12-30). The date was not confirmed in writing; the team delivered by 1 January |

## What happened

**R1 Late start.** The project window began on 23 November; active work started on 15 December. Everything in
the repository was done between 15 and 30 December. The mitigations were applied: CI ran from the first pull
requests, core rules were developed test-first (`docs/tdd/`), and the flow was reviewed on 22 December
(`meetings/2026-12-22-improvement-meeting.md`) and measured for both weeks (`flow-metrics.md`). The scope was kept
narrow: the deferred features of the proposal were not built, and neither was the browser interface. What remains
of the risk: the release, the evidence index, the final report and the demonstration are left for 30 and
31 December.

**R2 Unfamiliar tools.** Four problems came from the tools:
- Docker Desktop could not be installed at the first attempt on one laptop (WSL was missing), found during the
  independent setup check on 22 December (`docs/delivery/independent-setup.md`).
- The image push to the GitHub Container Registry was denied on `main` (defect D-04, 22 December).
- Database tests were skipped without an error when Docker was not running (see R8).
- Docker Engine 29 rejects the older client API that earlier Testcontainers 1.x versions use, so Testcontainers
  had to be pinned to 1.21.4 in `pom.xml` (HD-27, 22 December, `docs/quality/integration-tests.md`).

No record shows whether the first setup tasks were done in pairs, as the mitigation planned.

**R3 Uneven contribution.** Each member has TDD records of his own in `docs/tdd/`, and every pull request needs
the approval of another member (branch protection, DR-01). The meeting of 22 December noted that all three items
in progress belonged to one member, and a limit of two items per member was added. How the work is split in
total has not been measured; the contribution records for the evidence index will show it.

**R4 Time-dependent rules.** The domain takes the time from an injected `Clock` (SR-11). Deadlines, overdue,
escalation, auto-close, the dashboard and the history are tested with fixed clocks; the API tests that depend on
time replace the clock of the application (`TicketDeadlineApiTest`).

**R5 Simulated client.** The client is simulated with AI assistance. Questions that the client profile cannot
answer are logged as assumptions A1 to A12 in the SRS (section 10) with their working assumption; several of them
are marked as a choice of the team. The second mitigation was done late: an independent review of the SRS by a student outside the team on
2026-12-30 (`docs/requirements/independent-review.md`). It confirmed that A9 and A10 are real open questions.

**R6 Concurrent updates.** `Ticket` has a version field; the integration test
`TicketPersistenceTest.saveBasedOnAnOutdatedCopyIsRejected` shows that the database rejects a save based on an
outdated copy (`docs/quality/integration-tests.md`). Limitation: the API does not translate this rejection into a
status code of its own.

**R7 Work lost after a merge.** Defects D-01, D-02 and D-03 (17 to 21 December, `docs/quality/defect-log.md`).
Process improvement 1 was decided on 22 December. Measured in `flow-metrics.md`: three such commits in week 1,
none in week 2.

**R8 Silent skip of the database tests.** It happened on 23 December (HD-11, recorded as a deviation in
`docs/tdd/HD-11-reopen.md`) and on 25 December (HD-34, first run discarded,
`docs/quality/coverage-and-fault-injection.md`). Process improvement 2 of 28 December makes the build fail
without Docker; before and after are in `flow-metrics.md`.

**R9 Final date and demonstration.** The questions for the instructor were listed at the meeting of 22 December
(final date 1 or 3 January, form of the demonstration and defence, written confirmation of the AI-simulated
client). On 30 December the instructor told the team that there is no demonstration (reported by Kaan
Durusoy). The final date was not confirmed in writing; the team delivered by 1 January.

## Review history

| Date | What was reviewed | Record |
| --- | --- | --- |
| 2026-12-15 | Proposal with R1 to R6 approved; owners assigned | `meetings/2026-12-15-team-meeting.md` |
| 2026-12-22 | D-01 to D-03 (R7) analysed; improvement 1 decided; questions for the instructor listed (R9) | `meetings/2026-12-22-improvement-meeting.md` |
| 2026-12-28 | Silent skip of the database tests (R8) analysed; improvement 2 applied | `flow-metrics.md` |
| 2026-12-30 | Every risk checked against the records; R7 to R9 added; register moved into the repository | This file |
| 2026-12-30 | R2 and R6 checked by their owner, Ayberk Bayçın: R2 completed with the Testcontainers problem; R6 confirmed | This file |
| 2026-12-30 | R5 mitigated by the independent review of the SRS | `docs/requirements/independent-review.md` |
| 2026-12-30 | R9 partly closed: no demonstration, as the instructor told the team | This file |

The guide asks for a review of the highest risks at each checkpoint. Between 15 and 30 December the register
itself was not reviewed as a document; the entries above show where single risks were handled. The final report
names this as a deviation.
