# Defect Log

Real defects and failed checks found during the project. Each entry records the symptom, the cause,
the fix, the verification and the process lesson.

| ID | Found on | Found by | Work item | Status |
| --- | --- | --- | --- | --- |
| D-01 | 2026-12-17 | Onur Fidan | HD-23 | Fixed in the HD-23 pull request |

## D-01 - Review-fix commit missing from `main`

- **Symptom:** After PR #7 (HD-4) was merged, `main` ran 5 tests in `TicketCreationTest` instead of 6.
  The valid-case test `ticketWithAllMandatoryFieldsIsCreated`, added in answer to a review comment, was not
  on `main`, although the author reply on the pull request said it had been added in af683a3.
- **How it was found:** On 2026-12-17 at 21:25, `mvn test` on `main` after `git pull` reported `Tests run: 5`
  for `TicketCreationTest`, and `git branch -d HD-4-create-ticket` warned "not yet merged to HEAD".
- **Cause:** PR #7 was merged at 12:45 (merge commit cac5793). The author answered the review comments after
  that and pushed the fix af683a3 to the branch at 13:00, 15 minutes after the merge. A commit pushed to a
  branch after its pull request is merged does not reach `main`, and GitHub shows no error. The author did
  not check that the pull request was still open before pushing.
- **Fix:** New branch from `main`, `git cherry-pick af683a3` (new commit a1e2c73), pull request for HD-23.
- **Verification:** Local `mvn test` on the fix branch: `Tests run: 11, Failures: 0, Errors: 0`
  (`TicketCreationTest`: 6 tests). CI result: checks of the HD-23 pull request.
- **Process lesson (proposal, to be agreed by the team):**
  1. A pull request is merged only after every review conversation is answered and resolved.
  2. The author merges their own pull request; a reviewer only approves.
  3. Before pushing a review fix, the author checks that the pull request is still open.
  Tool support: the branch rule "Require conversation resolution before merging".
- **Related:** The same pattern affected b50141c (SRS review feedback, PR #5). That commit is still missing
  from `main` and is tracked separately.
