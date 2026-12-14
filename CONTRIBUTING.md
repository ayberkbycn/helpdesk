# Contributing

Rules every team member follows. Changes to these rules are agreed in a team meeting
and recorded in the policy change log in `docs/process/kanban-policies.md`.

## Work item IDs

Every change belongs to a Jira work item, for example `HD-12`.
(`HD` is the assumed Jira project key; update this file if the key differs.)

## Branches

- `main` is always buildable and passing. Nobody pushes to `main` directly.
- One short-lived branch per work item: `HD-12-reopen-limit`
- Branches are deleted after merge.

## Commits

- Start every message with the work item ID: `HD-12: reject reopen after second reopen`
- TDD commits state their step:
  - `HD-12 RED: test reopen limit`
  - `HD-12 GREEN: enforce reopen limit`
  - `HD-12 REFACTOR: extract ReopenPolicy`

## TDD evidence

Core business rules (package `edu.cbu.team11.helpdesk.domain`) are written test-first.

1. Write one failing test for the missing behaviour, run it, and save the failure output.
2. Commit with `RED` in the message. Tag it: `git tag tdd/HD-12-red` and push the tag.
3. Write the smallest code that passes, run all tests, commit with `GREEN`.
4. Refactor if useful, keep tests green, commit with `REFACTOR` (or write why no refactor was needed).
5. Record the cycle in `docs/tdd/` using the template there.

Tags keep RED commits reachable even if the branch is squash-merged. Never rewrite commit dates.

## Pull requests

- Open a pull request into `main` for every change, using the template.
- At least **one approval from another member** before merge. For paired work, the third member reviews.
- CI must be green before merge.
- Review comments should be about behaviour, requirements, tests or maintainability, not only "LGTM".
- Emergency merges without review are written in the PR and reviewed afterwards.

## Never commit

- Passwords, tokens, API keys or `.env` files
- Real personal data. Use synthetic records only.
