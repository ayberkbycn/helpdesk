# Evidence Index – Team 11, IT Help Desk and Service Request Workflow

- **Team:** Onur Fidan, Ayberk Bayçın, Kaan Durusoy
- **Method:** Kanban
- **Revision to evaluate:** tag **`v1.0.0`**, commit **`23e6870`** (merge of PR #47, 2026-12-30)
  - Release page: https://github.com/ayberkbycn/helpdesk/releases/tag/v1.0.0
  - Image: `ghcr.io/ayberkbycn/helpdesk:1.0.0`, digest
    `sha256:c0a573a3525fc3e9ddc244bd73d28c5bf0ed67d09bf1ab55ab9aea8564dc7840`
  - The code of `v1.0.0` is the same as on `main` afterwards; later pull requests (#48 and up) changed documents
    only, including this index and the final report (`docs/final-report.md`).
- **Repository:** https://github.com/ayberkbycn/helpdesk
- **Kanban board:** Jira project "Helpdesk", key HD. An export of all 41 work items (type, status, assignee,
  created, resolved) is in the repository, so the board can be checked without a Jira account:
  [`docs/process/jira-export/`](process/jira-export/README.md)

All paths below are relative to the repository root. Every item says where the evidence is; nothing in this index
is evidence by itself.

## 1. Requirements

| Item | Evidence |
| --- | --- |
| Project proposal (client, scope, risks R1–R6, stack) | [`docs/proposal/project-proposal.md`](proposal/project-proposal.md) |
| Elicitation 1: interview with the simulated client (findings I1–I13) | [`docs/requirements/elicitation/01-client-interview-plan.md`](requirements/elicitation/01-client-interview-plan.md), [`01-client-interview-record.md`](requirements/elicitation/01-client-interview-record.md) |
| Elicitation 2: document analysis (findings F1–F10) | [`docs/requirements/elicitation/02-document-analysis-plan.md`](requirements/elicitation/02-document-analysis-plan.md) |
| Prioritized backlog with acceptance criteria (US-01–US-14, MoSCoW) | [`docs/requirements/backlog-v1.md`](requirements/backlog-v1.md) |
| SRS (user, system, non-functional requirements; form-based specification; decision table; scenarios S1–S3; assumptions) | [`docs/requirements/srs-v1.md`](requirements/srs-v1.md), version 0.6 |
| Traceability requirement → story → work item → test | SRS section 12 |
| Requirement changes (CHG-01 escalation, an addition; CHG-02 reassignment, changes an implemented rule) | [`docs/requirements/change-log.md`](requirements/change-log.md); approval PRs #36 and #39 |
| Tests intentionally replaced by CHG-02 | [`docs/tdd/HD-37-reassignment.md`](tdd/HD-37-reassignment.md), section "Regression" |
| Team review of the requirements | **Not recorded.** The SRS header still says "Reviewed by the team on: _to fill_" |
| Independent requirement review (outside the team), findings and team responses | [`docs/requirements/independent-review.md`](requirements/independent-review.md); clarifications in SRS 0.7 |

## 2. Models

| Item | Evidence |
| --- | --- |
| Use case, class, two sequence diagrams (one with a failure path), ticket state diagram (PlantUML), aligned with the code in HD-39 | [`docs/models/`](models/), overview in [`docs/models/README.md`](models/README.md) |

## 3. Process (Kanban)

| Item | Evidence |
| --- | --- |
| Board: all work items with status, assignee and dates (export of 2026-12-30) | [`docs/process/jira-export/README.md`](process/jira-export/README.md) |
| Kanban policies (columns, WIP limits, per-member limit since 22 Dec) and Definition of Done | [`docs/process/kanban-policies.md`](process/kanban-policies.md), [`docs/process/definition-of-done.md`](process/definition-of-done.md) |
| Meeting records | [`docs/process/meetings/2026-12-15-team-meeting.md`](process/meetings/2026-12-15-team-meeting.md), [`2026-12-22-improvement-meeting.md`](process/meetings/2026-12-22-improvement-meeting.md) |
| Flow metrics, week 1 and week 2 (WIP, throughput, cycle time, oldest item) and bottleneck analyses | [`docs/process/flow-metrics.md`](process/flow-metrics.md) |
| Process improvement 1 with before and after: review fixes lost after merge (3 → 0 commits pushed after the merge) | `flow-metrics.md`, bottleneck table and "Week 2"; meeting of 22 Dec |
| Process improvement 2 with before and after: database tests no longer skip silently without Docker (50 skipped, BUILD SUCCESS → 50 errors, BUILD FAILURE) | `flow-metrics.md`, "Process improvement 2"; outputs `docs/process/improvement-2-*.txt` |
| Risk register (R1–R9, owner, likelihood, impact, mitigation, status) | [`docs/process/risk-register.md`](process/risk-register.md) |
| Pull requests with review, approval and resolved conversations (49 merged) | https://github.com/ayberkbycn/helpdesk/pulls?q=is%3Apr+is%3Amerged |
| Pull request template with pre-merge checks | `.github/pull_request_template.md` |
| AI usage log | [`docs/process/ai-usage-log.md`](process/ai-usage-log.md) |

## 4. Test-driven development

At least five documented cycles with every member are required. 24 records exist in [`docs/tdd/`](tdd/); each
has a RED commit or tag with the saved failure output, the GREEN commit and the full run.

| Member | Example records |
| --- | --- |
| Onur Fidan | `HD-4-title-required.md`, `HD-7-assign-ticket.md`, `HD-11-reopen.md`, `HD-12-working-hours.md`, `HD-36-escalation.md` |
| Ayberk Bayçın | `HD-6-set-priority.md` (with a refactoring step and CI run), `HD-13-own-tickets.md` |
| Kaan Durusoy | `HD-5-new-cannot-be-closed.md`, `HD-18-*.md`, `HD-37-reassignment.md`, `HD-14-dashboard.md`, `HD-17-history.md` |

RED tags in the repository: `git tag -l "tdd/*"`.

## 5. Quality and testing

| Item | Evidence |
| --- | --- |
| Test result of the release code: 201 tests, 0 failures, 0 skipped | [`docs/quality/HD-39-verify-output.txt`](quality/HD-39-verify-output.txt) |
| Unit tests of the business rules (domain) | `src/test/java/edu/cbu/team11/helpdesk/domain/` |
| API tests (11 parts, one per story or change) | [`docs/quality/api-tests.md`](quality/api-tests.md) |
| Integration tests with PostgreSQL (Testcontainers) | [`docs/quality/integration-tests.md`](quality/integration-tests.md) |
| Acceptance tests (3 end-to-end scenarios) | [`docs/quality/acceptance-tests.md`](quality/acceptance-tests.md) |
| Client acceptance of release 1.0.0 (simulated client, story by story) | [`docs/quality/client-acceptance.md`](quality/client-acceptance.md) |
| Coverage (domain lines 100 %, branches 97.9 %; all lines 98.7 %) and fault injection | [`docs/quality/coverage-and-fault-injection.md`](quality/coverage-and-fault-injection.md), data `HD-39-jacoco.csv` |
| NFR-01 response time (95th percentile 0.087 s against 2 s) and its load script | [`docs/quality/nfr-01-response-time.md`](quality/nfr-01-response-time.md), `scripts/nfr01-load-test.sh` |
| NFR-02 (requesters see only their own tickets) and NFR-04 | Tests named in SRS section 12 |
| NFR-03 (usability) | **Not verified**: the product has no user interface |
| Defect log with causes and lessons (D-01 to D-04) | [`docs/quality/defect-log.md`](quality/defect-log.md) |

## 6. Continuous integration and delivery

| Item | Evidence |
| --- | --- |
| CI workflow (build, tests, coverage, image) | `.github/workflows/ci.yml`; history https://github.com/ayberkbycn/helpdesk/actions |
| A real failing pipeline run and its fix (D-04, image push denied) | [run 51092264449, attempt 1](https://github.com/ayberkbycn/helpdesk/actions/runs/51092264449/job/157765766841) (failed), [attempt 2](https://github.com/ayberkbycn/helpdesk/actions/runs/51092264449/job/157770786696) (fixed); `docs/delivery/docker.md` |
| CI with database tests on a pull request | [run 51085820805](https://github.com/ayberkbycn/helpdesk/actions/runs/51085820805/job/157742629869) (PR #19) |
| Container image and compose file | `Dockerfile`, `docker-compose.yml`, [`docs/delivery/docker.md`](delivery/docker.md) |
| Deployment to a test environment, rollback rehearsal, roll forward | [`docs/delivery/deployment-and-rollback.md`](delivery/deployment-and-rollback.md) |
| Independent setup from the README by a member who did not write it | [`docs/delivery/independent-setup.md`](delivery/independent-setup.md) |
| Release 1.0.0: notes, tag, image digest, verification of the released image | [`docs/delivery/release-1.0.0.md`](delivery/release-1.0.0.md) |
| Installation guide | `README.md` |
| External dependencies and licenses | [`docs/delivery/dependencies-and-licenses.md`](delivery/dependencies-and-licenses.md) |

## 7. Final report and demo

| Item | Evidence |
| --- | --- |
| Final report | [`docs/final-report.md`](final-report.md) |
| Demo plan (no demonstration is held, as the instructor told the team; the commands remain a walkthrough of `v1.0.0`) | [`docs/delivery/demo-plan.md`](delivery/demo-plan.md) |

## 8. Contribution records

| Source | Where |
| --- | --- |
| Commits per member | `git shortlog -sn --no-merges v1.0.0` |
| Work items per member | Jira export: [`docs/process/jira-export/README.md`](process/jira-export/README.md) (assignee of each card) |
| TDD records per member | Section 4 above |
| AI usage per member | `docs/process/ai-usage-log.md` |

## 9. Before submission (checklist)

- [ ] The instructor can open the repository and the release page (test with a logged-out browser); the board is
      in the repository as an export
- [ ] A downloadable archive of the evidence exists (GitHub: "Source code (zip)" of the release `v1.0.0`; this
      index and the report are on `main` after the tag)
- [ ] The open items of the final report (section 7) are still correct
