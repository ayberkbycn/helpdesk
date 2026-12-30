# Independent Requirement Review (T25)

- **Document reviewed:** `docs/requirements/srs-v1.md`, version 0.6 (on `main` after PR #50)
- **Reviewer:** Sinan Demir, Mechanical Engineering, 3rd year. Not a member of Team 11 and not involved in the
  project. He agreed that his name is written here.
- **Date:** 2026-12-30
- **Time spent:** about 25 to 30 minutes, as stated by the reviewer
- **How:** Kaan Durusoy sent the reviewer a short description of the project (roles, ticket states, main rules,
  abbreviations) and nine questions (ambiguity, testability, contradictions, missing cases, scenarios,
  traceability, general comment), together with the link to the SRS on GitHub. The reviewer answered in writing.
  Sections 8 and 12 did not appear in the reviewer's view of the file, so their text was sent to him as a second
  message and he answered the two remaining questions from it.
- **Use of AI by the reviewer:** none, as stated by the reviewer ("I read and wrote all answers myself").
  The questions and the project description were prepared with Claude (see `docs/process/ai-usage-log.md`).
- **Recorded by:** Kaan Durusoy. The findings below are the reviewer's points in short English form; the team's
  response and the resulting change are added for each.

## Findings and responses

| No. | Finding (reviewer) | Requirement | Team response | Change |
| --- | --- | --- | --- | --- |
| F1 | It is not clear whether several missing fields are reported at once or only the first; a field with only spaces might pass; there is no length limit | SR-03 | Agreed for the wording. The code reports all missing fields together and treats a field with only spaces as missing (`Ticket.create`). A length limit is not specified; the database limits title and location to 200 characters, and the API does not answer a longer value with its own error | SR-03 now states both rules. The missing length rule is added to the limitations of the final report |
| F2 | It is not clear whether the deadlines are recalculated when the manager changes the priority | SR-04 | Already open as assumption A10 (deadlines are calculated again from the moment of the change); the code follows A10. Not confirmed by a client | No change; the finding confirms that A10 is a real open question |
| F3 | It is open whether a reopened ticket whose old resolution deadline has passed is overdue at once | SR-12, SR-09 | Already open as assumption A9 (yes, it is overdue); the code follows A9 | No change; same as F2 |
| F4 | "Closed in the last 7 days" does not say whether calendar or working days are meant | SR-15 | Agreed. The code uses 7 × 24 hours before the request (calendar days) | SR-15 now says so |
| F5 | SR-13 is testable with a controlled clock, but it does not say how often the automatic close runs, so the exact moment in a live system is unclear | SR-13 | Agreed. The job runs at the start of every hour (HD-15), so a ticket can stay Resolved up to one hour after it is due | SR-13 now says so |
| F6 | NFR-02 says "access denied" but not whether 403 or 404 is expected | NFR-02 | Agreed. The API answers `403 FORBIDDEN` (tests in SRS section 12) | NFR-02 now names 403 |
| F7 | No direct contradiction found. SR-11 (working hours) and SR-13 (calendar days) looked contradictory at first but are a deliberate difference | SR-11, SR-13 | Agreed: deadlines use working hours, the automatic close uses calendar days | None |
| F8 | The dashboard counts open tickets per technician but not the New tickets that no one has assigned yet; the manager does not see unassigned work there | SR-15 | Valid. Not part of US-12 or SR-15 as agreed; the ticket list shows New tickets | Recorded as a suggestion for a later version (final report) |
| F9 | Nothing says what happens to the open tickets of a technician who is deactivated or on leave; the manager should be warned | SR-05, A6 | Valid. A6 has the working answer (tickets return to New), but it was not implemented and technicians cannot be deactivated through the API. Since CHG-02 the manager can reassign such tickets by hand | Already listed as a limitation; the missing warning is added to the suggestions |
| F10 | When several people report the same problem, there is no way to merge them or close them as duplicates; at least the manager should be able to cancel | – | Valid. Out of the agreed scope; today only the owner can cancel, and only a New ticket (SR-10) | Recorded as a suggestion |
| F11 | A requester cannot correct a New ticket (wrong room, missing detail); only cancel and create again | – | Valid. Out of the agreed scope | Recorded as a suggestion |
| F12 | S3: the answer to the second manager in a concurrent update (for example `409 Conflict`) and its message must be specified | S3, R6 | Agreed; already a known gap in S3, the release notes and risk R6 | No change in this version |
| F13 | S1 says the history holds four records (Assigned, In Progress, Resolved, Closed); it is not clear whether the creation (New) is recorded too | S1, SR-16 | Correct finding: since HD-17 the creation is the first history entry, so S1 has five records. The scenario was not updated with HD-17 | S1 corrected |
| F14 | In section 12, the row of SR-14 names only US-02, although SR-14 also comes from US-12 (dashboard access) | SR-14 | Not a defect of the SRS: the row in the file reads "US-02 (dashboard access: US-12)". The text sent to the reviewer was shortened by the team and left this out | None; noted as a mistake in the excerpt sent to the reviewer |
| F15 | The row of SR-09 matches its tests; NFR-03 is honestly marked as not verified; the other rows are consistent | SR-09, NFR-03 | – | None |

General comment of the reviewer (short form): the document is clean, well ordered and easy to follow; the glossary
and the explicit list of what is out of scope help; the rules are sound, and the edge cases above (deadline of a
reopened ticket, priority change, open work of a deactivated technician) should be made clear.

## Result

Five clarifications (SR-03, SR-13, SR-15, NFR-02, S1) were made in SRS version 0.7 without changing any behaviour:
each new sentence describes what the code of `v1.0.0` already does. No requirement was added or removed. The
suggestions F8 to F11 and the open points F2, F3 and F12 are listed in the final report (section 7).
