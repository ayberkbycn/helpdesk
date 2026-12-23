# Meeting – 2026-12-22 – improvement and replenishment

Agenda prepared on 2026-12-21 by Kaan Durusoy. Record written on 2026-12-23 by Kaan Durusoy from the members'
account of the meeting.

- **Participants:** Onur Fidan, Ayberk Bayçın, Kaan Durusoy
- **Time and duration:** 2026-12-22, about 20:00, 20–25 minutes
- **Place / channel:** Google Meet

## Agenda

1. **Flow measures, week 1** (`docs/process/flow-metrics.md`): 14 pull requests merged; median 23 minutes from first
   commit to merge; WIP 3 at the limit, all owned by Kaan; oldest open item HD-18 (5 days).
2. **Bottleneck: review is not a real stage.** D-01, D-02 and D-03 (`docs/quality/defect-log.md`): commits were pushed
   after the merge and never reached `main`; D-03 happened even though the author knew the rule, so an agreement
   alone is not enough. Proposal:
   - enable "Require conversation resolution before merging" on `main`,
   - the author merges their own pull request; reviewers only approve.
   - add to the pull request template: "`git status` is clean and the last commit is pushed".
   Decide, and agree how to measure the effect in week 2 (number of commits pushed after a merge).
3. **HD-18 open for 5 days.** Why did it stay in In Progress, and should it be split (Closed final state;
   Reopened rules; error messages)?
4. **WIP limit:** In Progress reached 3 with one member's items. Keep the limit per board, or add "at most 2 per member"?
5. **Cycle-time measurement:** keep the git proxy or read Jira's control chart from week 2 (policy definition)?
6. **Replenishment:** move the next cards to Ready (HD-10, HD-11, HD-12) and open cards for the missing work
   (REST API, database and Docker, requirement change 1, progress report, acceptance tests).
7. **Questions for the instructor:** final delivery date (1 or 3 January), progress report, independent requirement
   review, form of the demonstration and defence, written confirmation of the AI-simulated client.

## Findings

- Week 1: 14 pull requests merged; median 23 minutes from first commit to merge (git proxy); WIP reached the limit
  of 3 with one member's items; oldest open item HD-18.
- The same defect happened three times in one week (D-01, D-02, D-03): a commit pushed after its pull request was
  merged never reached `main`. D-03 happened although the rule was known, so an agreement alone was not enough.

## Decisions

| Decision | Owner | Related item |
| --- | --- | --- |
| Enable "Require conversation resolution before merging" on `main`; add "`git status` is clean and the last commit is pushed" to the pull request template; only the author merges. Effect measured as commits pushed after a merge (before: 3 in week 1) | Ayberk (branch rule), Kaan (template) | D-01, D-02, D-03 |
| HD-18 is not split; Kaan finishes the remaining US-13 criteria and SR-01 messages in the same card | Kaan | HD-18 |
| WIP: at most 2 items In Progress per member, in addition to the column limits | All | kanban-policies.md |
| Cycle time is measured from git (first commit → merge) from week 2 on too, because Jira keeps no history on this plan | Kaan | flow-metrics.md |
| Next cards: Onur HD-12 (deadlines), Ayberk HD-13 (own tickets); other cards are taken in turn by whoever is free | All | HD-12, HD-13 |

## Open questions and assumptions

| Question | Working assumption | To ask whom |
| --- | --- | --- |
| Final delivery date | 1 January | Not asked; the team works to 1 January |

## Follow-up

- 2026-12-23: HD-18 finished (PR "HD-18: remaining US-13 rules and SR-01 messages"); all five US-13 criteria and
  SR-01 are implemented.
- 2026-12-23: pull request template and Kanban policies updated (this pull request). The branch rule on GitHub is
  set by the repository owner.
