# Definition of Done

Version 1 – approved by all members at the team meeting on 2026-12-15.

A work item is **Done** only when all of the following are true:

1. Its acceptance criteria are met and checked against the requirement it serves.
2. Core business rules were written test-first, and the RED/GREEN evidence is recorded.
3. All automated tests pass locally and in CI on the merge commit.
4. Another member reviewed and approved the pull request.
5. Affected documentation is updated (SRS, traceability matrix, README or setup guide).
6. No unresolved critical defect prevents the intended use.
7. No secrets or real personal data were added.

## Code complete vs. release ready

"Done" means the change is merged and verified. A **release** additionally requires:

- the Docker image builds in CI from a tagged commit,
- the health check passes in the test environment,
- the release notes list completed and unfinished items.

Unfinished work is never moved to Done because a deadline arrived; it is recorded with its remaining risk.

## Change history

| Date | Change | Reason |
| --- | --- | --- |
| 2026-12-15 | Version 1 approved | Team meeting (meetings/2026-12-15-team-meeting.md) |
