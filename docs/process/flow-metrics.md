# Flow Metrics

Recorded weekly from Jira. Cycle time = enters In Progress → enters Done (see kanban-policies.md).

| Week ending | WIP (avg) | Throughput | Cycle time (median, days) | Oldest open item (age, days) | WIP breaches | Notes |
| --- | --- | --- | --- | --- | --- | --- |
| 2026-12-21 | 3 at 2026-12-21 19:37 (average not available, see note 1) | 14 pull requests merged (git); Jira Done column: 14 (board at 2026-12-21 19:52) | 23 minutes per pull request, first commit → merge (git proxy, see note 2) | HD-18: 5 days (since 2026-12-16) | 0 (In Progress at its limit of 3, all items owned by one member) | First week; measured on 2026-12-21 for the 22 Dec meeting |

## Bottleneck analyses

| Date | Observation | Evidence | Action taken | Effect (before → after) |
| --- | --- | --- | --- | --- |
| 2026-12-21 | Review is not acting as a stage: pull requests are merged a few minutes after they open, and review fixes arrive after the merge | Median 23 minutes from first commit to merge (14 pull requests); HD-19 and HD-20 merged 5 minutes after the first commit; D-01, D-02 and D-03 (commits pushed 15 minutes, 45 seconds and 17 seconds after the merge) | Decided at the 22 Dec meeting: "Require conversation resolution before merging" on `main`, a `git status` item in the PR template, only the author merges | Before: 3 defects of this kind in one week (D-03 found on 2026-12-21 at 20:00, after the measurement). After: to be measured in week 2 |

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
