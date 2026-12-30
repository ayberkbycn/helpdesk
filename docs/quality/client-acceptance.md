# Client Acceptance of Release 1.0.0 (simulated)

- **Date:** 2026-12-30
- **Release reviewed:** `v1.0.0` (commit `23e6870`, image `ghcr.io/ayberkbycn/helpdesk:1.0.0`)
- **Client:** University IT Unit Manager, **simulated** in the same way as the elicitation interview
  (`docs/requirements/elicitation/01-client-interview-record.md`). The client's answers below were generated with
  AI assistance (Claude) from the client profile and the interview findings I1–I13. They are not the decision of a
  real person, and no meeting was held.
- **Recorded by:** Kaan Durusoy
- **Method:** written acceptance review. The client was shown, for each story of backlog v1, the acceptance
  criteria and the evidence that the release meets them: the automated acceptance scenarios
  (`docs/quality/acceptance-tests.md`), the API tests (`docs/quality/api-tests.md`), the test run of the release
  code (201 tests, 0 failures, 0 skipped, `docs/quality/HD-39-verify-output.txt`) and the verification of the
  released image (`docs/delivery/release-1.0.0.md`). The limitations of `docs/final-report.md` section 7 were
  shown as well.

## Story by story

| Story | Evidence shown | Client decision (simulated) | Client comment (simulated) |
| --- | --- | --- | --- |
| US-01 Create ticket | `TicketAcceptanceTest.ticketGoesFromReportToClosed`, `TicketCreationTest`, API tests (create and read, first part) | Accepted | The four mandatory fields match what I asked for (I1) |
| US-02 Own tickets | `TicketVisibilityApiTest`, NFR-02 tests | Accepted | – |
| US-03 Cancel | `TicketCancelApiTest`, API Part 5 | Accepted | – |
| US-04 Set priority | `TicketWorkflowApiTest`, API Part 2 | Accepted | Only I set the priority, as required (B3) |
| US-05 Assign, reassign | `TicketWorkflowApiTest`, CHG-02 | Accepted | Reassignment solves the case of an absent technician |
| US-06 Start work, US-07 Resolve | `TicketWorkflowApiTest`, acceptance scenario S1 | Accepted | – |
| US-08 Confirm | `TicketConfirmApiTest`, acceptance scenario "only the manager closes a reopened ticket" | Accepted | – |
| US-09 Reopen limit | Acceptance scenario S2 | Accepted | – |
| US-10 Auto-close | `AutoCloseJobTest` | Accepted | Up to one hour after the 7 days is acceptable |
| US-11 Deadlines, escalation | `TicketDeadlineApiTest`, CHG-01 | Accepted | Holidays are not counted (A3); acceptable for now |
| US-12 Dashboard | `TicketDashboardApiTest` | Accepted with a request | I would also like the number of unassigned New tickets on the dashboard (same as review finding F8) |
| US-13 Invalid transitions | `TicketStatusTransitionTest`, acceptance scenarios | Accepted | – |
| US-14 History | `TicketHistoryApiTest` | Accepted | – |

## Overall decision (simulated)

**Accepted for the scope agreed for this course.** The client's main problems from the interview (A2: forgotten
requests, unclear owner, late requests not visible) are addressed by assignment, overdue and escalation flags and
the dashboard.

Conditions for real use, stated by the simulated client:

1. Staff need a user interface; the API alone is not usable by requesters (NFR-03 was not verified).
2. Unassigned New tickets on the dashboard (US-12 request above).
3. Login instead of the `X-User` header.

These are not part of release 1.0.0. They are listed with the other open points in `docs/final-report.md`
section 7.

## Limits of this record

- A simulated client cannot discover a need that the team did not already know. This acceptance shows that the
  release matches the agreed criteria; it is not evidence that real users find the product usable.
- The decisions were written by AI from the profile; the team did not change them, and did not ask the AI to
  accept the release.
