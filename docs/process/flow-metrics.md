# Flow Metrics

Recorded weekly from Jira. Cycle time = enters In Progress → enters Done (see kanban-policies.md).

| Week ending | WIP (avg) | Throughput | Cycle time (median, days) | Oldest open item (age, days) | WIP breaches | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| 2026-12-21 | 3 at 2026-12-21 19:37 (average not available, see note 1) | 14 pull requests merged (git); Jira Done column: 14 (board at 2026-12-21 19:52) | 23 minutes per pull request, first commit → merge (git proxy, see note 2) | HD-18: 5 days (since 2026-12-16) | 0 (In Progress at its limit of 3, all items owned by one member) | First week; measured on 2026-12-21 for the 22 Dec meeting |
| 2026-12-28 | 1 at 2026-12-28 21:10 (HD-38; Review empty; average not available, see note 1) | 26 pull requests merged (#15–#40, git); Jira Done column: 34 at 2026-12-28 21:10, that is 20 more than at the week-1 count | 14 minutes per pull request, first commit → merge (git proxy, 26 pull requests) | HD-14 (US-12 dashboard, Must): 13 days in Backlog (created 2026-12-15), unassigned; HD-15 and HD-17 the same age | 0 observed (counts only at the two measurement times) | Measured on 2026-12-28 for week 2 (22–28 Dec, including the four pull requests merged on 21 Dec after the week-1 count) |

## Bottleneck analyses

| Date | Observation | Evidence | Action taken | Effect (before → after) |
| --- | --- | --- | --- | --- |
| 2026-12-21 | Review is not acting as a stage: pull requests are merged a few minutes after they open, and review fixes arrive after the merge | Median 23 minutes from first commit to merge (14 pull requests); HD-19 and HD-20 merged 5 minutes after the first commit; D-01, D-02 and D-03 (commits pushed 15 minutes, 45 seconds and 17 seconds after the merge) | Decided at the 22 Dec meeting: "Require conversation resolution before merging" on `main`, a `git status` item in the PR template, only the author merges | Before (week 1, pull requests #1–#14): 3 commits pushed after the merge of their pull request (D-01, D-02, D-03). After (pull requests #29–#40, merged after the rule and the template change of 23 Dec): 0. Time from the last commit to the merge: median 8 minutes before, 7 minutes after, so review is still short; the defect type disappeared, the review stage did not get longer. See "Week 2" below |
| 2026-12-28 | The only Must story that has not started, HD-14 (dashboard), has been in Backlog without an owner for 13 days, while 20 other cards were finished in week 2 | Jira board at 2026-12-28 21:10: HD-14 unassigned in Backlog, created 2026-12-15; open items HD-14, HD-15, HD-17 | To be decided by the team (owner of HD-14 and the defer decision for HD-15 and HD-17, see the devir note of 2026-12-27) | – |
| 2026-12-28 | Pull requests opened at night wait for review until the next day | #32 and #33 opened at 01:40 and 02:12 on 27 Dec, merged at 13:42 and 14:12: about 12 hours between the last commit and the merge, against a median of 7 minutes for the other week-2 pull requests | None; recorded as an observation (no more night work planned before the release) | – |
| 2026-12-28 | A full test run without Docker reports success although the database tests did not run | 25 Dec (HD-34): `Tests run: 99, Skipped: 41` and `BUILD SUCCESS`; the integration tests use `@Testcontainers(disabledWithoutDocker = true)` and are skipped silently. Found only because the output was read | Process improvement 2 (2026-12-28, see below): the database tests no longer skip without Docker | Before: without Docker 175 tests, 50 skipped, BUILD SUCCESS. After: without Docker 175 tests, 50 errors, 0 skipped, BUILD FAILURE |

## How the week-1 numbers were measured

1. **WIP:** counted on the Jira board at 2026-12-21 19:37 (In Progress: HD-18, HD-24, HD-25; Ready and Review empty).
   Jira does not keep a daily WIP history on this plan, so no average could be computed for week 1.
2. **Cycle time (git proxy):** for each merged pull request, time from the first commit on its branch to the merge
   commit, from `git log` on 2026-12-21. This is not the policy definition (Jira In Progress → Done): cards that
   span several pull requests (HD-18) or have no code (HD-1) are not covered. The 22 Dec meeting decided to keep
   the git proxy from week 2 on.

| PR | Item | First commit | Merged | Duration |
| --- | --- | --- | --- | --- |
| #1 | HD-2 | 12-15 02:53 | 12-15 16:01 | 13 h 8 min |
| #2 | HD-3 | 12-15 16:15 | 12-15 16:21 | 5 min |
| #3 | HD-5 | 12-16 13:49 | 12-16 14:09 | 20 min |
| #4 | HD-18 | 12-16 15:51 | 12-16 16:12 | 21 min |
| #5 | HD-19 | 12-16 20:49 | 12-16 20:54 | 5 min |
| #6 | HD-20 | 12-16 21:05 | 12-16 21:09 | 5 min |
| #7 | HD-4 | 12-17 10:44 | 12-17 12:45 | 2 h 1 min |
| #8 | HD-6 | 12-17 20:32 | 12-17 21:01 | 29 min |
| #9 | HD-23 | 12-17 21:28 | 12-17 21:42 | 14 min |
| #10 | HD-7 | 12-17 22:01 | 12-17 22:26 | 25 min |
| #11 | HD-8 | 12-18 18:01 | 12-18 19:43 | 1 h 42 min |
| #12 | HD-21 | 12-18 22:04 | 12-19 15:05 | 17 h 1 min |
| #13 | HD-9 | 12-19 23:55 | 12-20 19:28 | 19 h 33 min |
| #14 | HD-24 | 12-21 19:28 | 12-21 19:35 | 7 min |

Median of the 14 durations: 23 minutes (7th and 8th values: 21 and 25 minutes).

## Week 2 (2026-12-22 to 2026-12-28)

### How the week-2 numbers were measured

1. **WIP and Done:** counted on the Jira board at 2026-12-28 21:10 by Kaan Durusoy (In Progress: HD-38; Review
   empty; Done: 34). Age of the oldest open item from the "created 13 days ago" field of HD-14.
2. **Cycle time (git proxy, as decided on 22 Dec):** for each pull request merged after the week-1 measurement,
   time from the first commit on its branch to the merge commit, and from the last commit to the merge, from
   `git log` on 2026-12-28.
3. **Commits pushed after the merge (improvement 1):** a commit pushed to a branch after its pull request was
   merged re-creates the branch on GitHub and is not on `main` (D-03). `git branch -r --no-merged origin/main` on
   2026-12-28 lists only `origin/HD-19-srs-v1` and `origin/HD-4-create-ticket`, the branches of D-01 and D-02
   from week 1. No defect of this kind was recorded in week 2 (`docs/quality/defect-log.md`: D-04 is a CI
   failure). Limitation: a branch that was deleted again by hand after such a push would not be visible.

| PR | Item | First commit | Merged | First commit → merge | Last commit → merge |
| --- | --- | --- | --- | --- | --- |
| #15 | HD-18 | 12-21 19:41 | 12-21 19:51 | 10 min | 1 min |
| #16 | HD-18 | 12-21 19:55 | 12-21 20:00 | 5 min | 3 min |
| #17 | HD-26 | 12-21 20:02 | 12-21 20:05 | 3 min | 2 min |
| #18 | HD-18 | 12-21 20:13 | 12-21 20:20 | 7 min | 3 min |
| #19 | HD-27 | 12-22 17:41 | 12-22 17:50 | 9 min | 1 min |
| #20 | HD-28 | 12-22 18:01 | 12-22 18:12 | 11 min | 3 min |
| #21 | HD-29 | 12-22 18:23 | 12-22 18:27 | 4 min | 4 min |
| #22 | HD-30 | 12-22 19:49 | 12-22 20:06 | 17 min | 11 min |
| #23 | HD-31 | 12-22 20:12 | 12-22 20:33 | 21 min | 13 min |
| #24 | HD-32 | 12-22 21:02 | 12-22 21:09 | 8 min | 6 min |
| #25 | HD-10 | 12-22 21:34 | 12-22 21:50 | 16 min | 5 min |
| #26 | HD-11 | 12-23 14:16 | 12-23 18:35 | 4 h 20 min | 48 min |
| #27 | HD-18 | 12-23 21:59 | 12-23 22:36 | 37 min | 18 min |
| #28 | HD-25 | 12-21 19:39 | 12-23 23:00 | 51 h 22 min | 14 min |
| #29 | HD-33 | 12-24 10:16 | 12-24 10:22 | 6 min | 5 min |
| #30 | HD-16 | 12-24 10:26 | 12-24 10:40 | 14 min | 4 min |
| #31 | HD-34 | 12-25 12:33 | 12-25 12:38 | 6 min | 6 min |
| #32 | HD-13 | 12-27 01:40 | 12-27 13:42 | 12 h 2 min | 11 h 53 min |
| #33 | HD-35 | 12-27 02:12 | 12-27 14:12 | 12 h 0 min | 12 h 0 min |
| #34 | HD-12 | 12-27 19:56 | 12-27 20:27 | 31 min | 16 min |
| #35 | HD-12 | 12-27 20:38 | 12-27 21:06 | 28 min | 5 min |
| #36 | HD-36 | 12-27 21:21 | 12-27 21:30 | 9 min | 9 min |
| #37 | HD-36 | 12-27 21:35 | 12-27 21:48 | 13 min | 4 min |
| #38 | HD-22 | 12-27 21:55 | 12-27 22:05 | 11 min | 4 min |
| #39 | HD-37 | 12-28 20:17 | 12-28 20:41 | 25 min | 25 min |
| #40 | HD-37 | 12-28 20:44 | 12-28 21:03 | 19 min | 9 min |

Median of the 26 durations (first commit → merge): 14 minutes (13th and 14th values: 13 and 14 minutes, rounded).
Median last commit → merge: 6 minutes for all 26; 7 minutes for #29–#40; 8 minutes for week 1 (#1–#14).

### Comparison with week 1

| Measure | Week 1 | Week 2 |
| --- | --- | --- |
| Pull requests merged | 14 | 26 |
| Jira cards moved to Done | 14 | 20 |
| Median first commit → merge | 23 minutes | 14 minutes |
| Commits pushed after the merge | 3 (D-01, D-02, D-03) | 0 (after the improvement of 23 Dec) |
| WIP at the measurement | 3 (one member) | 1 |

Throughput rose and pull requests became shorter. The improvement of 22 Dec removed the defect type it targeted.
The main risk at the end of week 2 is not flow speed but the unstarted Must story HD-14.

## Process improvement 2: no silent skip of the database tests (2026-12-28)

- **Work item:** HD-38
- **Problem:** the ten test classes that need PostgreSQL were marked `@Testcontainers(disabledWithoutDocker = true)`.
  Without Docker they were skipped and Maven still reported `BUILD SUCCESS`. On 2026-12-25 (HD-34) a full run
  showed `Skipped: 41` and was only discarded because the output was read. The pull request template asks for
  `mvn verify` to pass, which such a run did, so the check did not protect us.
- **Proposed by:** Kaan Durusoy. **Agreed by:** Onur Fidan and Ayberk Bayçın in the team's WhatsApp group on
  2026-12-28. The review of the pull request that contains this section is the formal approval.
- **Change:** the ten classes use `@Testcontainers`. Without Docker their tests now end with an error
  ("Could not find a valid Docker environment") and the build fails. CI is not affected: it runs on
  `ubuntu-latest`, which has Docker. README and `docs/quality/integration-tests.md` were updated.
- **Measure:** result of `mvn test` on the same commit content with Docker Desktop stopped, before and after the
  change.

| | Command and condition | Result | Saved output |
| --- | --- | --- | --- |
| Before | `mvn test`, Docker stopped, 2026-12-28 21:14, branch `HD-38-flow-metrics-week2` before the change | `Tests run: 175, Failures: 0, Errors: 0, Skipped: 50`, `BUILD SUCCESS` | `improvement-2-before-output.txt` |
| After | `mvn test`, Docker stopped, 2026-12-28 21:15, after the change | `Tests run: 175, Failures: 0, Errors: 50, Skipped: 0`, `BUILD FAILURE` | `improvement-2-after-excerpt.txt` (the full output of 1.6 MB was not committed) |
| After, with Docker | `mvn verify`, Docker running, 2026-12-28 21:17 | `Tests run: 175, Failures: 0, Errors: 0, Skipped: 0`, `BUILD SUCCESS` | `improvement-2-docker-output.txt` |

- **Effect:** a local run can no longer pass while 50 of 175 tests did not run. The cost is that a member without
  Docker cannot get a green full local build; single domain test classes still run with
  `mvn test -Dtest=<Class>`, as in the TDD cycles, and CI runs everything.
