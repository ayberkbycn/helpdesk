# Defect Log

Real defects and failed checks found during the project. Each entry records the symptom, the cause,
the fix, the verification and the process lesson.

| ID | Found on | Found by | Work item | Status |
| --- | --- | --- | --- | --- |
| D-01 | 2026-12-17 | Onur Fidan | HD-23 | Fixed in the HD-23 pull request |
| D-02 | 2026-12-17 | Onur Fidan (noted under D-01); fixed by Kaan Durusoy | HD-24 | Fixed in the HD-24 pull request |
| D-03 | 2026-12-21 | Kaan Durusoy | HD-26 | Fixed in the HD-26 pull request |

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

## D-02 - SRS review fix missing from `main`

- **Symptom:** `docs/requirements/srs-v1.md` on `main` was version 0.1. The review answers on PR #5 said the
  lunch-break question (A2) and open question A8 (scenario S3) had been added, but neither was on `main`.
- **How it was found:** Noted by Onur under D-01 on 2026-12-17. Confirmed on 2026-12-21: `git merge-base
  --is-ancestor b50141c origin/main` returned false, and the SRS on `main` had no A8 row.
- **Cause:** Same pattern as D-01. PR #5 was merged at 20:54:48 on 2026-12-16 (merge commit fcdecbf). The
  author committed the review fix b50141c at 20:55:33 and pushed it after the merge, so it stayed on the
  branch only. The author replied to the comments and the reviewer merged at about the same time.
- **Fix:** New branch from `main`, `git cherry-pick b50141c` (new commit 0760dc7). The cherry-pick had a
  conflict in `docs/process/ai-usage-log.md` because other rows had been added since; both sides were kept,
  in date order.
- **Verification:** The SRS on the fix branch contains A8 and the 0.2 change-history row; CI result: checks
  of the HD-24 pull request.
- **Process lesson:** The D-01 lesson was proposed but not yet adopted, and the defect happened again. To be
  decided at the 2026-12-22 improvement meeting: enable "Require conversation resolution before merging" on
  `main` and agree that only the author merges. Comparing merges before and after the rule gives the evidence
  for a process improvement.

## D-03 - AI log row for PR #16 missing from `main`

- **Symptom:** After PR #16 (HD-18, error messages) was merged, the AI usage log row for its review comments
  was not on `main`. `git push` of that commit re-created the deleted branch `HD-18-error-messages` on GitHub.
- **How it was found:** On 2026-12-21 the author's push printed "* [new branch] HD-18-error-messages" right after
  the merge; `git merge-base --is-ancestor 7b43767 origin/main` returned false.
- **Cause:** Same pattern as D-01 and D-02, this time by the author. PR #16 was merged at 20:00:28 (merge commit
  d5aa7ce); the log commit 7b43767 was made at 20:00:45 and pushed after the merge. The author merged without
  first checking `git status` for uncommitted work, which the step list asked for.
- **Fix:** New branch from `main`, `git cherry-pick 7b43767` (new commit 441c489), pull request for HD-26. The
  re-created remote branch was deleted.
- **Verification:** The row is on the fix branch; CI result: checks of the HD-26 pull request.
- **Process lesson:** Third occurrence in one week (D-01, D-02, D-03), now also by an author who knew the rule.
  An agreement alone did not prevent it. Input for the 2026-12-22 meeting: a tool rule ("Require conversation
  resolution before merging") plus a pre-merge checklist in the pull request template ("`git status` is clean and
  the last commit is pushed").
