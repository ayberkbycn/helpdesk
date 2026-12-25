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

## AI assistance

The choice of the rule, the injected change, the reading of the JaCoCo data and this record were done by Claude
(the fault was applied directly in the member's working copy). The member ran every command, checked the outputs,
removed the fault with git and made the commits. See `docs/process/ai-usage-log.md`.
