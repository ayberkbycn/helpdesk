# Kanban Workflow and Policies

Version 1 – approved at the team meeting on 2026-12-15.
The Jira board must match this document. Changes go in the change log at the end.

## Work item

A work item is one user story, technical task or defect that one member (or one pair)
can finish in **at most 2 working days**. Larger items are split before they enter Ready,
and the split keeps a link to the original goal.

Types: `Story`, `Task`, `Bug`. Every item has an ID (`HD-n`), an owner while in progress,
and a link to the requirement it serves (if any).

## Workflow

The workflow starts when an item enters **Backlog** and ends when it reaches **Done**.

| Column | Meaning | Entry policy (may enter when…) | Exit policy (may leave when…) | WIP limit |
| --- | --- | --- | --- | --- |
| Backlog | Accepted idea, not yet prepared | Anyone adds it with a short description | Ready's entry policy is met | none |
| Ready | Prepared and ordered | Acceptance criteria written; size ≤ 2 days; requirement linked | A member pulls it and assigns themself | 5 |
| In Progress | Being built test-first on a branch | A member has capacity under the WIP limit | A pull request is open and CI is green | 3 |
| Review | Waiting for or in code review | PR open, CI green | Approved by another member and merged | 2 |
| Done | Meets the Definition of Done | All Definition of Done items checked | — | none |

**Pull, don't push:** a member finishes or helps finish items in Review before pulling new work.

## Blocked work

- Mark the card with the Jira flag and write the reason and the date in a comment.
- The blocked item still counts against its column's WIP limit.
- Blocked items are discussed first in the next team check-in.
- An item blocked for more than 2 days is raised with the client or the instructor.

## WIP limit breaches

In addition, each member has at most 2 items In Progress at a time (agreed 2026-12-22).

A breach is allowed only to fix a broken `main` or a critical defect. The member writes
the reason on the card; the breach is inspected at the next improvement meeting.

## Flow measures

| Measure | Definition | Source |
| --- | --- | --- |
| WIP | Items in Ready + In Progress + Review at a moment | Jira board / cumulative flow diagram |
| Throughput | Items that reached Done per week | Jira control chart |
| Cycle time | From the moment an item **enters In Progress** to the moment it **enters Done** (calendar days) | Jira control chart |
| Work item age | Days since an unfinished item entered In Progress | Jira board (card age) |

Measures are recorded weekly in `docs/process/flow-metrics.md`.

## Cadences

| Meeting | When | Purpose |
| --- | --- | --- |
| Check-in | Each day the team works together (short, can be online) | Blocked items, items nearing WIP limits, oldest items |
| Replenishment | Every Tuesday | Order Backlog, move prepared items to Ready |
| Improvement meeting | Every Tuesday (facilitated by Kaan Durusoy) | Review flow measures, find a bottleneck, agree one action |

Each meeting is recorded in `docs/process/meetings/` with date, participants, findings and decisions.

## Policy change log

| Date | Change | Reason | Evidence |
| --- | --- | --- | --- |
| 2026-12-15 | Version 1 approved | Team meeting | meetings/2026-12-15-team-meeting.md |
| 2026-12-22 | At most 2 items In Progress per member; author merges; conversations resolved before merge | Improvement meeting: WIP at the limit with one member's items; D-01, D-02, D-03 | meetings/2026-12-22-improvement-meeting.md |
