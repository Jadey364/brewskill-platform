# BrewSkill Git and Pull Request Workflow

Responsibility source: [official team assignments](../TEAM_ASSIGNMENTS.md).
Bích owns UC-01/02/03/08; Cường owns UC-04/05/06/07. Each owns the full vertical slice.
No direct feature development on `main`. Use one feature branch per UC, with focused
commits and PRs. This document gives future commands; no branch/PR/push is executed
by the documentation task. Existing staged scaffold and no-remote state are preserved.

## Branch names

| UC | Recommended feature branch | Primary owner |
|---|---|---|
| UC-01 | `feature/uc01-authentication` | Võ Nguyễn Ngọc Bích |
| UC-02 | `feature/uc02-competency-models` | Võ Nguyễn Ngọc Bích |
| UC-03 | `feature/uc03-training-programs` | Võ Nguyễn Ngọc Bích |
| UC-04 | `feature/uc04-practice-evidence` | Trần Nguyễn Minh Cường |
| UC-05 | `feature/uc05-performance-assessment` | Trần Nguyễn Minh Cường |
| UC-06 | `feature/uc06-competency-analytics` | Trần Nguyễn Minh Cường |
| UC-07 | `feature/uc07-certifications` | Trần Nguyễn Minh Cường |
| UC-08 | `feature/uc08-user-management` | Võ Nguyễn Ngọc Bích |

Recommendations stay within UC-06. Small docs/foundation maintenance may use a focused
`docs/...`, `chore/...` or `fix/...` branch with its own declared scope and review;
do not mix unrelated UC work into it. Reuse the UC branch for its approved slice,
and retain UC acceptance evidence across any focused follow-up PRs.

## Development and review sequence

1. Read AGENTS, current tasks, official assignments, approved UC and relevant
   Class/Sequence sources. Copy the [feature plan](../../.agent/templates/feature-plan.md).
2. Record UC owner, other-member reviewer, acceptance flows, paths, shared-file changes,
   provider/consumer contracts, migration impact and evidence. Obtain explicit authorization
   before editing another member's business module. Ownership is not approval for breakage.
3. Agree cross-module APIs/DTOs before dependent implementation. Prefer an owner-authored
   provider change, then consumers. Mocks support preparation but not final integration acceptance.
4. After repository/remote setup is authorized, start from updated main. Example only:

   ```powershell
   git switch main
   git pull --ff-only
   git switch -c feature/uc01-authentication
   ```

   Never switch away with unrelated work at risk. Do not reset/discard another member's
   changes. The initial local project currently has no remote configured; these commands
   depend on future setup and are not instructions to push/configure one automatically.
5. Implement only the UC scope across frontend/backend/database/tests/docs. Follow the
   modular architecture and [UI Design System](../design/UI_DESIGN_SYSTEM.md).
6. Run applicable checks, with actual results recorded:

   ```powershell
   cd backend
   .\mvnw.cmd --batch-mode verify
   cd ..\frontend
   npm ci
   npm run lint
   npm run test:run
   npm run build
   cd ..
   docker compose config --quiet
   ```

   Integrated changes also need the affected real API/UI flow and health evidence at
   http://localhost:8080. For documentation-only work, validate links, catalogue/owner
   consistency, diff scope and evidence; do not claim a runtime acceptance result or
   rerun unrelated suites. Existing CI jobs are backend, frontend and compose.
7. Open a PR using the template when authorized, name the responsible member and explicitly
   request the **other member**: Cường reviews Bích; Bích reviews Cường. A draft or local
   plan is not approval. Author ownership/CODEOWNERS does not permit self-review.
8. Resolve merge conflicts **on the feature branch**, preserving approved contracts,
   migrations, evidence and the other member's work. For example, merge updated main
   into the feature branch, resolve files and rerun affected checks. Request renewed
   review for changed behavior/contracts. Never edit applied migrations to fix a conflict.
9. Before merge: applicable CI green, explicit other-member approval, resolved blocking
   findings, reviewed shared changes and complete traceability. No unrelated module edits.
10. Merge via PR, record the actual PR/commit/evidence, and only then evaluate the UC
    Definition of Done. `IN_REVIEW` and mock-only integration do not qualify as `DONE`.

## Shared files and migrations

Shared POM/package/lock/application config, router, global CSS, API transport,
Compose and migration edits require coordinated scope and other-member review.
The [ownership matrix](../TEAM_ASSIGNMENTS.md#shared-infrastructure-and-files) names maintainers.
Reserve migration numbering together before implementation; never rewrite applied/shared
Flyway history. Do not use destructive resets or force pushes to hide integration problems.

## Conventional commit examples

Examples describe future approved changes, not work completed by this task:

```text
feat(identity): implement approved UC-01 authentication flow
feat(training): add UC-03 enrollment workflow
test(assessment): cover UC-05 trainer-scope denial
fix(practice): enforce UC-04 evidence validation boundary
docs(traceability): map UC-06 sequence steps to tests
chore(ci): update approved integration verification gate
```

Keep commits focused and reference the UC/task in the body when useful. Do not combine
another UC, unrelated refactors, dependency upgrades or deployment changes in one feature PR.

## PR description example

```markdown
## UC and responsibility
- UC-04 Submit Practice Evidence
- Owner: Trần Nguyễn Minh Cường; reviewer: Võ Nguyễn Ngọc Bích
- Sources: approved report pages 12–13 and the reviewed UC-04 Class/Sequence artifacts
- Plan/task/traceability: link the actual documents and task IDs

## Result and changed scope
- Describe the exact trigger and resulting approved behavior.
- List frontend/backend/module paths and relevant alternate/exception flows.
- Shared files, API/DTO impacts and owner authorization: list actual changes or None.
- Migration: version and reservation/review evidence, or justified None.

## Verification and integration
- Record commands, actual pass/fail results and real provider/consumer evidence.
- Link BR-01/BR-02 tests where relevant; identify any mock-only evidence.
- Link updated traceability, screenshots and known gaps.
- Reviewer approval and merged PR remain pending until actually observed.
```

## Hosted enforcement — pending configuration

GitHub usernames/write access have not been verified, so CODEOWNERS is comment-only.
Once authorized repository setup exists, verify identities, activate valid mappings
and configure protected main/rulesets as supported: PRs, at least one approval by the
other member, applicable required status checks, conversation resolution and re-review
after changes. Review bypass and code-owner rules explicitly with both members.
Do not enable a sole-author-only code-owner approval requirement that cannot be met
by the other member; agree a feasible reviewer-eligibility mapping or required-review
policy first, without changing primary module responsibility.
No branch protection, hosted CI or remote/push is configured by this task.
See [CODEOWNERS](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-code-owners)
and [protected branches](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches).
