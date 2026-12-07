# UC02 enhancement verification

Date: 2026-12-05 (Asia/Saigon). Owner: Vo Nguyen Ngoc Bich.
Required other-member reviewer: Tran Nguyen Minh Cuong, pending.
Status: local implementation IN_REVIEW; local verification complete with limitations
below. Other-member review/hosted CI/authorized publication/merge remain; no whole-UC DONE.
Source identity: uncommitted changes on feature/uc02-competency-models at
eb34ff7d04e3aee196446dbc9a1fad600083d93a. Main/origin-main baseline is the same.

## Authorization, Git and audit

Owner attachment 75668519 authorizes all E01-E11. Explicit follow-up reserves V13
and permits only new read-only batch dependency providers in Training, Practice and
Assessment with private-data exclusions. [File plan](../plans/uc02-enhancement-plan.md),
[current design](../../docs/design/uc02-competency-workspace.md),
[requirements](../../docs/requirements/use-cases/uc02-enhancement.md),
[rules](../../docs/requirements/business-rules/uc02-competency-workspace.md),
[trace](../../docs/traceability/uc02-enhancement.md).

Entry working tree was clean on uc01-authentication85fd474. Inspected remotes/local/
remote branches, fetched origin (filesystem escalation required), safely switched
main and fast-forwarded921c55f->eb34ff7. Read latest UC02/consumers, then switched the
existing UC02 branch and fast-forwarded8ade72b->eb34ff7. No conflict, new commit,
branch/worktree, reset/stash/discard/history rewrite, push, PR or merge into main.
Available fetched remote refs contain no V13+ before creation; authenticated open
PR contents were unavailable (gh absent). No direct Cuong approval is claimed.

Original UC02 had real protected CRUD, atomic criteria persistence, optional
descriptions, stable IDs, position ordering, versions/locks and assessed-Skill
protection. These were reused. Missing lifecycle/group delete/guides/copies/usage/
navigation/form safeguards were added. Current UC03/04/05/07 consumers exist despite
older foundation prose. Full external Class/Sequence sources remain unavailable;
embedded conceptual class page18 was rendered/inspected, original PDF unchanged.

## Enhancement disposition

| ID | Local implementation | Verification / practical boundary |
|---|---|---|
| E01 | Workspace snapshot; trimmed case-insensitive names; effective status/scale; name/date sorting/reset/selection | Pure and page tests; real UI search/filter/selection; unknown legacy dates last |
| E02 | Versioned Group/Skill Archive/Restore, parent-effective availability, blockers | Real PostgreSQL lifecycle/usage tests and actual Trainer/Manager APIs; historical reads remain |
| E03 | Empty-only Group delete, reference-protected Skill delete, confirmations | Real API tests and PostgreSQL FKs/locks; no cascade Group deletion |
| E04 | Batch real counts and reasons through own-module facades/DAOs | Distinct Assessment counts tested; no private fields; scoped program names intentionally omitted |
| E05 | Reused optional persisted descriptions in forms/details/copies | Roundtrip/copy tests and mobile UI after full reload; no duplicate column |
| E06 | Optional JSONB Criterion guides, both scales, complete coverage/validation | Domain/PostgreSQL/UI tests; actual1-5 API and0-100 mobile editor; descriptive only |
| E07 | Transactional same-Group independent Skill copy | Fresh IDs/no protection/usage; real API/UI; active destination required |
| E08 | Transactional active-only deep Group copy | Independence/archived exclusion/rollback tests; real Trainer/Manager API |
| E09 | Move Up/Down; stable IDs and contiguous persisted order | PostgreSQL and UI roundtrip; assessed-rubric reorder remains conservatively blocked |
| E10 | Authoritative validation, version/conflict/dependency messages, retry/pending, dirty close/reload/navigation | Direct role/revocation/invalid API tests; actual Keep Editing; navigation guard tests |
| E11 | Existing two columns/tokens/primitives, global totals, contextual details/actions | Lint/build/tests and actual1280/768/390/320 browser checks; no global redesign |

No scoring implementation, authentication/security configuration, enrollment flow,
assessment workflow, analytics, certification or dependency is changed. Owner-locked
equal Criterion weights/latest-completed/normalization policy is recorded without
inventing formulas. Existing UC05 client-supplied totalScore/all-assessment average
does not implement that whole policy. Its correction needs separate owner scope.
UC04 direct-ID submission scope is also pre-existing and is not repaired by usage readers.

## Database and original-data evidence

V13__competency_workspace.sql: Group/Skill status checks; nullable unknown legacy
created/updated dates; optional Criterion JSONB guide default[] and indexes.
Existing description/order/ID/FK representation retained. V1-V12 remain immutable.
New timestamps use actual UTC microseconds; no invented historical creation date.
Real PostgreSQL17.11 tests exercise fresh schema and retained V12->V13 rows/checksums.

Canonical backup:84,061bytes, SHA256
f9904677f73e8cd8f7c46313f6534a6057eb8cfcba41553241d241467eec65e9.
Restored into an isolated no-network temporary PostgreSQL17 container and compared
all 25 tables / 232 original rows/column projections/hashes successfully. Temporary
verifier removed only after verifying its exact identity/label; primary DB unchanged.

Immediately after schema deployment, observed232/232 original row hashes retained.
After authenticated API/browser workflows,177/177 original rows outside three auth
metadata tables remain identical;224/232 full original hashes still match. Eight
old auth metadata rows changed/expired:2 auth_request_limits,3 refresh sessions,
3 refresh tokens. Normal login/logout/rotation/expiry exercises these mechanisms;
no all-row immutability claim is made after real authentication activity.
Original PostgreSQL container/mounts retained; FlywayV1-V13 successful. No volume,
original business record or historical score was deleted by deployment.

## Commands and observed outcomes

Executed in backend/frontend/repository directories as appropriate. Java17.0.12,
Maven wrapper, Node/Vitest and Docker Desktop with PostgreSQL17.11 Testcontainers.
No H2 substitution. Full logs stay ignored under work/uc02-enhancement.

| Command / check | Observed outcome |
|---|---|
| git status/remote/branch; git fetch origin; git switch main; git merge --ff-only origin/main; switch UC02; git merge main | Both branches fast-forwarded to baseline; no merge commit |
| npm ci | Passed after sandbox EPERM retry with normal filesystem access; lockfile unchanged |
| npm ci audit output |Pre-existing lockfile reports 6 findings (4 moderate/1 high/1 critical). No dependency fix/security clearance is claimed; unrelated upgrades remain excluded |
| Initial backend test phase |248 pass; baseline verify formatting phase invalidated by concurrent implementation edits, so no clean baseline verify claim |
| Initial frontend baseline |207 pass/5 fail under resource contention; later complete sequential suite passes including unchanged Training tests |
| PostgreSQL competency targeted test |25 pass before final extra rollback/domain coverage |
| First full backend verify |261 run;4 latest-version assertions and92 errors from newly introduced fixture contamination; both causes fixed without weakening tests |
| mvnw.cmd --batch-mode spotless:apply; mvnw.cmd --batch-mode verify (JAVA_HOME D:/Java/jdk-17) |Final: 261 pass,0 failures/errors/skips; architecture, Spotless, JaCoCo and packaged JAR pass |
| npm run lint; npm run test:run -- --maxWorkers=1; npm run build |Lint/build pass; full221 then223 pass before final navigation test; newest default5s run223 pass/1 Profile timeout |
| npm run test:run -- src/features/auth/profile.test.jsx --maxWorkers=1 |Unchanged Profile suite16/16 passes with default timeout in isolation |
| npm run test:run -- src/features/competency --maxWorkers=1 |Final25/25 competency tests pass, including selection and router/history guards |
| npm run test:run -- --maxWorkers=1 --testTimeout=15000 --hookTimeout=15000 |Final: 224/224 across18 files pass; only runner time budgets extended for loaded machine, no test/assertion or shared config weakened |
| Latest scoped frontend before final navigation correction |22 pass, lint/build pass |
| docker compose config --quiet |Pass, no Compose configuration modification |
| docker compose build backend frontend |Initial Maven Central TLS handshake failure; unchanged retry succeeds |
| Backup/restore; docker compose up -d --no-deps backend frontend; docker compose restart gateway |Pass, retained primary PostgreSQL and volumes; V13 applied forward |
| Actual localhost8080 API |109 checks pass/0 fail (85 main +15 lifecycle/Training integration +9 existing-reference protections); actual Trainer/approved Manager/Barista accounts and existing ADMIN approval, no auth bypass |
| Actual UC03 archived selection |Archived Skill and Active Skill under Archived Group each fail new Program creation with400 catalog validation; program count unchanged; rubric IDs/descriptions/guide/order retained |
| Actual existing protected references |Existing Skill/Group with active Training links reject Archive/Delete with409; original definitions/versions unchanged |
| Final DTO image read smoke |5/5 checks pass: actual Trainer login, workspace, real contiguous Criterion positions and existing Practice/Training reads. Legacy3-argument Criterion constructors report unknown position=null; no consumer writer changed |
| mvnw.cmd --batch-mode verify after final legacy DTO clarification |261/261 pass again,0 failures/errors/skips; packaged/Spotless/architecture pass; latest backend image redeployed healthy with no schema change |
| Existing gateway contracts |Training list, pending Practice and Certificate reads return200 for authorized Trainer |
| Browser |Actual Trainer workflows and responsive widths described below; Manager API evidence is separate |

## Actual browser evidence and remaining limits

[Structured observations](evidence/uc02-enhancement-browser.json). CUA in-app browser
initial visible-webview attach timed out; hidden retry attached normally. Actual
registration/login/onboarding -> Competency Models -> create Group/Skill -> meaningful
0-100 guide/descriptions -> reorder -> save/full reload -> persisted values ->
search/filter/usage -> duplicate -> archive/filter/restore -> blocked nonempty delete.
Cancel dirty form -> Keep Editing preserves input. Initial focus uses existing
Dialogs. Screenshots genuinely inspected inline; no screenshot files are claimed.
1280 desktop has two columns;768/390/320 stack without observed horizontal overflow.
Browser console error list empty. Temporary viewport override reset afterward.

Total actual gateway API/contract checks:114/114 (109 primary/integration/reference
checks plus5 final image read checks). No mock API result is included in that count.

Final source correction retains an implicitly selected visible fallback Group when
resetting filters, backed by a page test and actual deployed aria-pressed=true check.
Delete wording corrected. A router-aware dirty-form blocker additionally protects
browser-history navigation: actual browser Back opens confirmation, Keep Editing
retains the draft and explicit Discard closes it. Group Actions keyboard Enter
activation also observed; final console has no errors. Final frontend asset is
index-BMZ4MkfH.js. No full assistive-technology/WCAG,
complete keyboard traversal, separate Manager browser run or all-consumer scoring
acceptance is claimed. Legacy assessment/certificate rows absent in the local dataset
are covered by disposable PostgreSQL protection tests, not invented live history.

## Review status and run instructions

Use existing ignored environment/signing keys; do not reset volumes.
From repository root: docker compose config --quiet; docker compose up -d --build;
then open http://localhost:8080 and sign in using an existing Trainer or approved
Manager. Choose Competency Models. Synthetic review definitions remain under UC02
Trainer Review / Manager Review / Browser Framework for inspection.
[Manual checklist](../../docs/testing/uc02-enhancement-manual.md).

Shared changes: V13, allocation/migration/API/design/requirements/trace/task evidence;
TrainingMigrationTest count12->13 is necessary migration verification. Existing
consumer writers and global config/router/CSS/dependencies remain unchanged. New
Practice/Assessment readers are explicitly owner-authorized and still require Cuong
review. Hosted CI, other-member approval and owner-authorized PR/merge remain open.
No Git publication was performed. Source review finds71 authorized files, no unexpected
paths, no broken relative Markdown links, all12 V1-V12 source hashes unchanged.
git diff --check passes. Identity/auth, existing consumer writers, dependency manifests/
lockfile, security/router/global styles and Compose diffs are empty. Exact final
file inventory follows. Raw source-review/preservation/API logs remain ignored.

## Exact changed-file inventory

71 files:33 backend (including module README),14 frontend,4 test,2 migration/schema-documentation,18 documentation/evidence.

- .agent/DESIGN.md
- .agent/PROJECT_CONTEXT.md
- .agent/TASKS.md
- .agent/plans/uc02-enhancement-plan.md
- .agent/reports/evidence/uc02-enhancement-browser.json
- .agent/reports/uc02-enhancement-ai-assistance.md
- .agent/reports/uc02-enhancement-verification.md
- backend/src/main/java/edu/hcmute/brewskill/assessment/dao/CompetencyAssessmentQueries.java
- backend/src/main/java/edu/hcmute/brewskill/assessment/service/CompetencyAssessmentUsage.java
- backend/src/main/java/edu/hcmute/brewskill/assessment/service/impl/CompetencyAssessmentUsageImpl.java
- backend/src/main/java/edu/hcmute/brewskill/competency/README.md
- backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyController.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dao/CompetencyGroupRepository.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java
- backend/src/main/java/edu/hcmute/brewskill/competency/domain/CompetencyStatus.java
- backend/src/main/java/edu/hcmute/brewskill/competency/domain/CompetencyValidation.java
- backend/src/main/java/edu/hcmute/brewskill/competency/domain/RubricValidation.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/CompetencyWorkspace.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionInput.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionView.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/DefinitionAction.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/GroupView.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/LifecycleInput.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/RubricBand.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillUsage.java
- backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillView.java
- backend/src/main/java/edu/hcmute/brewskill/competency/entity/AssessmentCriterion.java
- backend/src/main/java/edu/hcmute/brewskill/competency/entity/CompetencyGroup.java
- backend/src/main/java/edu/hcmute/brewskill/competency/entity/Skill.java
- backend/src/main/java/edu/hcmute/brewskill/competency/mapper/CompetencyMapper.java
- backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyService.java
- backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/CompetencyServiceImpl.java
- backend/src/main/java/edu/hcmute/brewskill/practice/dao/CompetencyEvidenceQueries.java
- backend/src/main/java/edu/hcmute/brewskill/practice/dto/EvidenceUsage.java
- backend/src/main/java/edu/hcmute/brewskill/practice/service/CompetencyEvidenceUsage.java
- backend/src/main/java/edu/hcmute/brewskill/practice/service/impl/CompetencyEvidenceUsageImpl.java
- backend/src/main/java/edu/hcmute/brewskill/training/dao/CompetencyUsageQueries.java
- backend/src/main/java/edu/hcmute/brewskill/training/dto/CompetencyUsage.java
- backend/src/main/java/edu/hcmute/brewskill/training/service/CompetencyUsageCatalog.java
- backend/src/main/java/edu/hcmute/brewskill/training/service/impl/CompetencyUsageCatalogImpl.java
- backend/src/main/resources/db/migration/README.md
- backend/src/main/resources/db/migration/V13__competency_workspace.sql
- backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java
- backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyWorkspaceIntegrationTest.java
- backend/src/test/java/edu/hcmute/brewskill/competency/RubricValidationTest.java
- backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java
- docs/TEAM_ASSIGNMENTS.md
- docs/api/uc02-competency-models.md
- docs/design/README.md
- docs/design/uc02-competency-workspace.md
- docs/requirements/business-rules/README.md
- docs/requirements/business-rules/uc02-competency-workspace.md
- docs/requirements/use-cases/README.md
- docs/requirements/use-cases/uc02-enhancement.md
- docs/testing/uc02-enhancement-manual.md
- docs/traceability/uc02-competency-models.md
- docs/traceability/uc02-enhancement.md
- frontend/src/features/competency/CompetencyModelsPage.jsx
- frontend/src/features/competency/DefinitionActionDialog.jsx
- frontend/src/features/competency/DeleteSkillDialog.jsx
- frontend/src/features/competency/DiscardChanges.jsx
- frontend/src/features/competency/GroupDialog.jsx
- frontend/src/features/competency/README.md
- frontend/src/features/competency/RubricEditor.jsx
- frontend/src/features/competency/SkillDialog.jsx
- frontend/src/features/competency/competency.css
- frontend/src/features/competency/competency.test.jsx
- frontend/src/features/competency/enhancement.test.jsx
- frontend/src/features/competency/library.js
- frontend/src/features/competency/service.js
- frontend/src/features/competency/useUnsavedForm.js
