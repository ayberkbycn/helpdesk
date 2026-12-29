# Coverage Report and Fault Injection (HD-34)

- **Work item:** HD-34 – Coverage report and fault injection check
- **Member:** Kaan Durusoy
- **Date:** 2026-12-25
- **Source revision:** `main` at fea948b (PR #30), on branch `HD-34-coverage-fault-injection`

## 1. Coverage

Measured with JaCoCo 0.8.13 during `mvn verify` on Kaan's laptop with Docker Desktop running
(`Tests run: 99, Failures: 0, Errors: 0, Skipped: 0`, `docs/quality/HD-34-verify-output.txt`). Raw data:
`docs/quality/HD-34-jacoco.csv`; HTML report: `target/site/jacoco/index.html` after `mvn verify`.

| Package | Lines covered | Branches covered |
| --- | --- | --- |
| **`domain` (core business rules)** | **130 / 130 = 100 %** | **64 / 64 = 100 %** |
| `api` | 58 / 58 = 100 % | 4 / 6 = 66.7 % |
| `application` | 63 / 66 = 95.5 % | 8 / 14 = 57.1 % |
| `helpdesk` (application start class) | 1 / 3 = 33.3 % | – |
| **All** | **252 / 257 = 98.1 %** | **76 / 84 = 90.5 %** |

- **Scope of the target:** the project guide asks for at least 80 % line coverage of the core business logic. The
  core is the `domain` package (DR-02 in the SRS). It is at 100 % lines and 100 % branches.
- **Exclusions:** none. No class or method is excluded from measurement.
- **What is not covered** (outside the core): the `main` method of the start class (run by `mvn spring-boot:run`,
  not by tests) and a few branches in `application` and `api`, for example the fallback message in
  `ApiExceptionHandler` that can no longer be reached since HD-18.
- **A first run without Docker** reported `Tests run: 99, Skipped: 41` and still "BUILD SUCCESS". It was discarded;
  the numbers above come from the second run with `Skipped: 0`. This is the trap described in the 23 Dec handover
  note: a full run counts only with `Skipped: 0`.

## 2. Fault injection

**Rule chosen:** the reopen limit (US-09 criterion 2, SR-09): a ticket can be reopened at most twice. A boundary
rule is a typical place for an off-by-one mistake.

**Fault:** in `Ticket.reopen`, line 206, the condition `reopenCount >= 2` was changed to `reopenCount > 2`, so a
third reopen would be allowed. The change was made in the working copy only and never committed.

| Step | Command | Result | Saved output |
| --- | --- | --- | --- |
| 1. Fault in place | `mvn test -Dtest=TicketReopenTest` | `Tests run: 8, Failures: 1`; failing test `ticketCannotBeReopenedThirdTime` (expects `ReopenLimitReachedException` on the third reopen) | `docs/quality/HD-34-fault-injection-output.txt` |
| 2. Fault removed | `git checkout -- .../Ticket.java`, then `git status` shows `Ticket.java` unchanged | – | – |
| 3. Restored code | `mvn test -Dtest=TicketReopenTest` | `Tests run: 8, Failures: 0`, BUILD SUCCESS | `docs/quality/HD-34-fault-restored-output.txt` |

**Conclusion:** the test for the limit fails when the boundary moves by one, so it checks the behaviour and does not
merely repeat the implementation. The test also asserts that the ticket stays Resolved and the count stays 2,
so a fault that changed the state before rejecting would be caught as well.

## 3. Coverage before the release (HD-39)

Measured again by Onur Fidan on 2026-12-30 at 00:05 with `mvn clean verify` on `main` at 6c7e333 (after HD-17, the
last story), with Docker Desktop running: `Tests run: 201, Failures: 0, Errors: 0, Skipped: 0`
(`docs/quality/HD-39-verify-output.txt`). Raw data: `docs/quality/HD-39-jacoco.csv`.

| Package | Lines covered | Branches covered | On 2026-12-25 (lines; branches) |
| --- | --- | --- | --- |
| **`domain` (core business rules)** | **230 / 230 = 100 %** | **137 / 140 = 97.9 %** | 130 / 130; 64 / 64 |
| `api` | 72 / 72 = 100 % | 4 / 6 = 66.7 % | 58 / 58; 4 / 6 |
| `application` | 86 / 89 = 96.6 % | 10 / 16 = 62.5 % | 63 / 66; 8 / 14 |
| `helpdesk` (application start class) | 1 / 3 = 33.3 % | – | 1 / 3; – |
| **All** | **389 / 394 = 98.7 %** | **151 / 162 = 93.2 %** | 252 / 257; 76 / 84 |

- **Target:** at least 80 % line coverage of the core (DR-02). The `domain` package is at 100 % of its lines. It
  grew from 130 to 230 lines since 25 December (deadlines, escalation, reassignment, dashboard, auto-close,
  history).
- **Exclusions:** none, as before.
- **Branch coverage of the core fell from 100 % to 97.9 %.** Three branches are taken by no test (read from
  `target/site/jacoco/jacoco.xml` of the same run):
  - `Ticket.autoClose`: a Resolved ticket without a resolution time. `resolve` always stores the time, so the
    public methods cannot produce this case.
  - `Ticket.create`: a ticket created without a requester. The domain accepts it and writes `unknown` into the
    history; no test and no requirement covers this. The API always names a user, so it cannot be reached from
    outside.
  - `Dashboard.of`: a ticket whose closing time is later than the time of the request.

  They are not closed in this work item, which changes no code and no test. They belong in the list of open
  points of the final report.
- **Not covered outside the core:** the `main` method of the start class; in `TicketService` the branches for an
  empty technician, category or priority value (three lines); the fallback message in `ApiExceptionHandler`; a
  ticket without an owner in `TicketResponse`.
- **The fault injection of section 2 was not repeated.** The reopen rule and the eight tests of `TicketReopenTest`
  are the same; HD-17 only added the clock parameter to the calls.

The JaCoCo data was read and this section was written by Claude from the output files of the member; see
`docs/process/ai-usage-log.md`.

## AI assistance

The choice of the rule, the injected change, the reading of the JaCoCo data and this record were done by Claude
(the fault was applied directly in the member's working copy). The member ran every command, checked the outputs,
removed the fault with git and made the commits. See `docs/process/ai-usage-log.md`.
