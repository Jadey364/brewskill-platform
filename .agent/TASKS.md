# BrewSkill actionable task register

Responsibility source: [official assignments](../docs/TEAM_ASSIGNMENTS.md).
Members: **Võ Nguyễn Ngọc Bích** (Bích) and **Trần Nguyễn Minh Cường** (Cường).
Each row has one accountable owner; the other member reviews. Assignment is forward
accountability, not a claim about historical scaffold authorship.

All UC-01–UC-08 tasks start **TODO**. Four existing foundation tasks alone have
verified implementation evidence and are DONE. Their evidence does not prove login,
business authorization, storage, scoring, certification, merged UC PRs or hosted CI.
The UI foundation, native/Docker startup and gateway port 8080 are preserved.

Statuses: `TODO`, `IN_PROGRESS`, `BLOCKED`, `IN_REVIEW`, `DONE`.
TODO = not started; IN_PROGRESS = authorized active work; BLOCKED = recorded dependency/
decision plus next action; IN_REVIEW = review pending; DONE = observed deliverables,
and for a UC all [DoD gates](../docs/TEAM_ASSIGNMENTS.md#definition-of-done-per-uc),
including other-member approval and merged PR. Update dependencies/evidence rather
than marking a placeholder directory as complete.

Priorities are proposed execution priorities: P0 = design/security/integration enabler,
P1 = core delivery/quality, P2 = subsequent outcome work. They do not renumber report priorities.
`UCxx-P` = plan/preparation; `UCxx-I` = vertical implementation; `UCxx-V` = verification,
review and merge. A UC is DONE only when its P/I/V work and full DoD are evidenced.
Only mocked preparation may proceed before real upstream features; dependent implementation
uses approved contracts and final acceptance requires actual integrations.

External gates are not completed tasks:

- EXT-DESIGN: full-resolution approved Class/Sequence sources and owner decisions accessible.
- EXT-GITHUB: member-confirmed GitHub identities and verified target-repository permissions.
- EXT-REMOTE: future repository/PR/push/CI execution explicitly authorized; no setup is performed here.

The [five-phase plan](../docs/TEAM_ASSIGNMENTS.md#planned-development-phases) guides order.
UC-01 Slice 0 was audited on 2026-11-24; its [draft plan](plans/uc01-authentication-plan.md)
records the owner's four-role/JWT/development-bootstrap decisions. The owner subsequently
waived pre-coding coordination gates and authorized Slice 1 implementation. See the
[audit evidence](reports/uc01-slice0-verification.md). Other use cases remain TODO;
do not implement UC-08 administration as part of UC-01 bootstrap.


## Foundation

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| FND-01 | Foundation / shared UI | Võ Nguyễn Ngọc Bích | P1 | None | DONE | Implemented design tokens/layouts/primitives and public previews; [18-test/browser evidence](reports/ui-design-system-verification.md). No business dashboard acceptance. |
| FND-02 | Foundation / technical security baseline | Võ Nguyễn Ngọc Bích | P0 | None | DONE | Runnable Java/React entry points, health and deny-by-default security extension points; [technical evidence](reports/foundation-verification.md). No login/role implementation. |
| FND-03 | Foundation / deployment | Trần Nguyễn Minh Cường | P1 | None | DONE | PostgreSQL/Flyway/Compose/Nginx baseline and health checks; [foundation evidence](reports/foundation-verification.md), [8080 gateway evidence](reports/gateway-port-change.md). No business schema/storage. |
| FND-04 | Foundation / test and CI configuration | Trần Nguyễn Minh Cường | P1 | None | DONE | JUnit/Mockito/ArchUnit/Vitest tooling and CI workflow configured; local gates recorded in foundation/UI reports. Hosted CI/CD execution is not claimed. |
| FND-05 | All UCs / design alignment | Võ Nguyễn Ngọc Bích | P0 | EXT-DESIGN | TODO | Coordinate full Class/Sequence access; resolve documented role/provisioning, drafts, assignment, scale/weight/target questions with Cường; record approved decisions. |
| FND-06 | UC-01/02/03/08 → UC-04/05/06/07 contracts | Võ Nguyễn Ngọc Bích | P0 | FND-05 | TODO | Both members agree identity/context, permissions, assignment/enrollment, program and competency/criteria/scales/weight contracts with compatibility/failure tests; no invented endpoints. |
| FND-07 | UC-04 / shared media foundation | Trần Nguyễn Minh Cường | P0 | FND-06 | IN_REVIEW | Delivered inside UC-04: private local media volume, random keys, magic-byte + size validation, streamed upload, rollback/commit cleanup, authenticated owner/reviewer reads, 52 m gateway and Spring/Tomcat limits. [Storage guide](../docs/development/PRACTICE_MEDIA_STORAGE.md). BR-01/BR-02 enrollment and Trainer-scope contracts with Bích remain open; automated suite observation pending. |
| FND-08 | UC-05/06/07 / scoring design | Trần Nguyễn Minh Cường | P0 | FND-05, FND-06 | TODO | Approve hierarchy, configured weights/scales, target/threshold ownership, historical consistency and scoring test examples with Bích; no invented formulas or numeric thresholds. |

## UC-01 — Authenticate User

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC01-P | UC-01 | Bich | P0 | FND-05, FND-06 | IN_REVIEW | [Shared Profile/ADMIN plan](plans/uc01-profile-admin-plan.md), preserves final single-role decisions. Academic/other-member review pending. |
| UC01-I | UC-01 | Bich | P1 | UC01-P, FND-06 | IN_PROGRESS | [Shared Profile/ADMIN evidence](reports/uc01-profile-admin-verification.md); real shared Profile/password/avatar and local ADMIN, preserves password/Google/Manager flows and historical reports. No role switching. [CI Flyway lifecycle diagnosis](reports/uc01-ci-flyway-verification.md) records owner-directed test isolation repair. Full UC acceptance and future session-management slice remain incomplete. |
| UC01-V | UC-01 | Võ Nguyễn Ngọc Bích | P1 | UC01-I | TODO | Success/alternate/exception/authorization and relevant real integration tests pass; API + sequence/class-to-code trace + evidence/screenshots updated; other-member approval and merged PR; full UC DoD. |

## UC-02 — Manage Competency Models

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC02-P | UC-02 | Võ Nguyễn Ngọc Bích | P1 | FND-05, FND-06 | IN_REVIEW | Owner-authorized [implementation plan](plans/uc02-competency-models-plan.md); full external diagrams, numeric BR-03 policy and other-member review remain pending. |
| UC02-I | UC-02 | Võ Nguyễn Ngọc Bích | P1 | UC02-P, UC01-V | IN_REVIEW | Real frontend/backend/PostgreSQL CRUD, version/role validation, stable criteria, and transaction-mandatory assessment protection consumed by UC-05. [API](../docs/api/uc02-competency-models.md) and [trace](../docs/traceability/uc02-competency-models.md). No UC-03-08 consumer implementation. |
| UC02-V | UC-02 | Võ Nguyễn Ngọc Bích | P1 | UC02-I | IN_PROGRESS | [Local verification](reports/uc02-competency-models-verification.md); hosted CI, other-member approval, real future assessment integration and authorized merge remain pending. Whole UC is not DONE. |

## UC-03 — Manage Training Programs

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC03-P | UC-03 | Võ Nguyễn Ngọc Bích | P1 | FND-05, FND-06 | TODO | Approved feature plan, complete flow inventory, diagrams/affected files, contracts/authorization and migration review. |
| UC03-I | UC-03 | Võ Nguyễn Ngọc Bích | P1 | UC03-P, UC01-V, UC02-V, UC08-V | TODO | Complete frontend `training` + backend `training` + required versioned data/tests/docs. Approved program/competency links, Barista enrollment and authoritative Trainer assignment scope. |
| UC03-V | UC-03 | Võ Nguyễn Ngọc Bích | P1 | UC03-I | TODO | Success/alternate/exception/authorization and relevant real integration tests pass; API + sequence/class-to-code trace + evidence/screenshots updated; other-member approval and merged PR; full UC DoD. |

## UC-04 — Submit Practice Evidence

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC04-P | UC-04 | Trần Nguyễn Minh Cường | P1 | FND-06 | IN_REVIEW | Owner-authorized [full implementation plan](plans/uc04-submit-practice-evidence-plan.md) records three scope decisions: skill-based submission (BR-01 deferred to UC-03), V12 forward migration, avatar-pattern private storage. Full external diagrams and other-member review pending. |
| UC04-I | UC-04 | Trần Nguyễn Minh Cường | P1 | UC04-P, FND-07, UC01-V, UC02-V | IN_REVIEW | Full frontend/backend/PostgreSQL implementation: multipart JPG/MP4 ≤50 MB upload, drafts (save/edit/replace/submit/delete), history, authenticated media, per-method security matchers, V12, 7 real-PostgreSQL tests, shared infra limits and CSP. [API](../docs/api/uc04-submit-practice-evidence.md), [trace](../docs/traceability/uc04-submit-practice-evidence.md). BR-01/BR-02 (UC-03), Range streaming and orphan cleanup not implemented. |
| UC04-V | UC-04 | Trần Nguyễn Minh Cường | P1 | UC04-I | IN_PROGRESS | [Local verification](reports/uc04-submit-practice-evidence-verification.md) records observed live upload/draft/history/review/assessment/privacy/persistence results and exact report exception messages. Not run: backend/frontend automated suites, notes-length check, API denial matrix, mobile/keyboard, screenshots. Open item: V12 constraint reconciliation. Hosted CI, other-member approval and authorized merge pending. Whole UC is not DONE. |

## UC-05 — Assess Performance

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC05-P | UC-05 | Trần Nguyễn Minh Cường | P1 | FND-06, FND-08 | IN_REVIEW | Owner-authorized [implementation plan](plans/uc05-assess-performance-plan.md); full implementation with criteria scoring, skill protection, and analytics recalculation. BR-02 Trainer scope (UC-03) and BR-03 weighted scoring remain pending. |
| UC05-I | UC-05 | Trần Nguyễn Minh Cường | P1 | UC05-P, FND-08, UC04-V, UC02-V, UC03-V | IN_REVIEW | Real frontend/backend/PostgreSQL assessment submission, skill protection via CompetencyAssessmentCatalog, criterion validation, evidence status update, analytics recalculation (completes UC-07). [API](../docs/api/uc05-assess-performance.md) and [trace](../docs/traceability/uc05-assess-performance.md). BR-02 and BR-03 not implemented. |
| UC05-V | UC-05 | Trần Nguyễn Minh Cường | P1 | UC05-I | IN_PROGRESS | [Local verification](reports/uc05-assess-performance-verification.md); hosted CI, other-member approval, BR-02 Trainer scope (UC-03), BR-03 weighted scoring, notification mechanism, and authorized merge remain pending. Whole UC is not DONE. |

## UC-06 — View Competency Analytics

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC06-P | UC-06 | Trần Nguyễn Minh Cường | P1 | FND-08, UC05-P | TODO | Approved feature plan, complete flow inventory, diagrams/affected files, contracts/authorization and migration review. |
| UC06-I | UC-06 | Trần Nguyễn Minh Cường | P1 | UC06-P, FND-08, UC05-V | TODO | Complete frontend `analytics, recommendation` + backend `analytics, recommendation` + required versioned data/tests/docs. Authorized competency analytics, gaps and training recommendations under UC-06; no-data and filter flows. |
| UC06-V | UC-06 | Trần Nguyễn Minh Cường | P1 | UC06-I | TODO | Success/alternate/exception/authorization and relevant real integration tests pass; API + sequence/class-to-code trace + evidence/screenshots updated; other-member approval and merged PR; full UC DoD. |

## UC-07 — Manage Certifications

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC07-P | UC-07 | Trần Nguyễn Minh Cường | P2 | FND-08, UC06-P | IN_REVIEW | Owner-authorized [implementation plan](plans/uc07-manage-certifications-plan.md); full external diagrams and other-member review remain pending. |
| UC07-I | UC-07 | Trần Nguyễn Minh Cường | P2 | UC07-P, FND-08, UC06-V | IN_REVIEW | Real frontend/backend/PostgreSQL CRUD, eligibility threshold, role validation, two-tab UI. [API](../docs/api/uc07-manage-certifications.md) and [trace](../docs/traceability/uc07-manage-certifications.md). Now uses real analytics data from UC-05 (placeholder analytics table populated). |
| UC07-V | UC-07 | Trần Nguyễn Minh Cường | P2 | UC07-I | IN_PROGRESS | [Local verification](reports/uc07-manage-certifications-verification.md); hosted CI, other-member approval, real UC-06 integration and authorized merge remain pending. Whole UC is not DONE. |

## UC-08 — Manage Users

Current owner request (2026-11-27) supersedes the historical Manager/create/edit/
temporary-password scope: ADMIN-only directory, statistics, search/filter,
read-only details and lock/unlock. Existing feature/uc08-manage-users equals fetched
origin/main1caa6cd and contains UC-01/UC-02 merges. S0 inspection and proposed
[plan](plans/uc08-manage-users-plan.md), [API](../docs/api/uc08-manage-users.md) and
[trace](../docs/traceability/uc08-manage-users.md) are prepared. Shared-contract/scope
agreement was explicitly waived by the project/UC-08 owner on2026-11-27, who approved
the plan/API/trace and shared-file scope (attachment1c6eb3b6). Implementation may proceed.
See [S0 evidence](reports/uc08-s0-verification.md) and
[implementation verification](reports/uc08-manage-users-verification.md).
S1-S5 local work is complete: Maven 119 and frontend 96 tests pass, with actual
localhost8080 UI/API/PostgreSQL evidence. Other-member review/CI/merge remain pending;
whole-UC DONE is not claimed.

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC08-P | UC-08 | Võ Nguyễn Ngọc Bích | P1 | FND-05, FND-06 | IN_REVIEW | Owner approved S0 and explicitly waived pre-coding coordination; other-member PR review and external diagram alignment remain pending. |
| UC08-I | UC-08 | Võ Nguyễn Ngọc Bích | P1 | UC08-P, UC01-V | IN_REVIEW | Implemented approved Admin-only frontend/users and backend/identity scope; no migration; 119 backend/96 frontend tests and actual localhost:8080 evidence pass. No creation/deletion/editing/role reassignment. Cuong PR review pending. |
| UC08-V | UC-08 | Võ Nguyễn Ngọc Bích | P1 | UC08-I | IN_PROGRESS | Local success/alternate/exception/security/concurrency/regression/API/UI/PostgreSQL checks and English documentation complete. Hosted CI, other-member PR approval, academic alignment and authorized merge remain pending. |

## Integration

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| INT-01 | UC-01/02/03/08 provider integration | Võ Nguyễn Ngọc Bích | P1 | UC01-V, UC02-V, UC03-V, UC08-V | TODO | Real identity/permissions/program/enrollment/criteria contracts verified together; compatibility and denied-scope evidence reviewed by Cường. |
| INT-02 | UC-04/05 evidence and assessment | Trần Nguyễn Minh Cường | P1 | INT-01, UC04-V, UC05-V | TODO | Real provider/storage/database integration, BR-01 enrollment and BR-02 Trainer scope; failure/transaction evidence reviewed by Bích. |
| INT-03 | UC-06/07 outcome integration | Trần Nguyễn Minh Cường | P1 | INT-02, UC06-V, UC07-V | TODO | Real assessment → weighted competency → gaps/recommendations → certification workflow; BR-03 and thresholds evidenced with Bích review. |

## Testing

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| TST-01 | All UCs / regression | Trần Nguyễn Minh Cường | P1 | INT-03 | TODO | Coordinate complete backend/frontend/integration regression runs; each UC owner fixes their own modules and supplies evidence. |
| TST-02 | All UCs / authorization | Võ Nguyễn Ngọc Bích | P0 | INT-03 | TODO | Cross-review role/account-state/privacy and assignment/enrollment denial across modules with Cường; record real access-control results. |
| TST-03 | Shared / hosted CI verification | Trần Nguyễn Minh Cường | P1 | DOC-04, EXT-REMOTE | TODO | Observe applicable backend/frontend/Compose GitHub CI on an authorized PR; keep local tests distinct from hosted CI and actual deployment/CD. |

## Documentation

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| DOC-01 | All UCs / requirements and design | Võ Nguyễn Ngọc Bích | P1 | FND-05 | TODO | Maintain approved requirements/UC catalogue and resolved Class/Sequence decisions; no scope renumbering or fabricated diagram details. |
| DOC-02 | All UCs / traceability and evidence | Võ Nguyễn Ngọc Bích | P1 | INT-03 | TODO | Assemble owner-produced API/traceability/evidence links for UC-01–UC-08; both members verify their own rows and PR references. |
| DOC-03 | Shared / deployment documentation | Trần Nguyễn Minh Cường | P1 | INT-03 | TODO | Update reproducible environment/deployment/setup/health and safe recovery documentation for the reviewed implementation; no destructive resets. |
| DOC-04 | Shared / verified GitHub identities | Võ Nguyễn Ngọc Bích | P0 | EXT-GITHUB | TODO | Obtain both verified usernames and repository write-access confirmation; coordinate reviewed CODEOWNERS/review-policy activation when authorized, with Cường. |

## Final verification

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| VFY-01 | All UCs / final technical gates | Trần Nguyễn Minh Cường | P1 | TST-01, TST-02, TST-03, DOC-02, DOC-03 | TODO | Coordinate reproducible final Maven/npm/Compose, health and end-to-end acceptance evidence; record actual versions/PR/commit and known gaps. |
| VFY-02 | All UCs / final team acceptance | Võ Nguyễn Ngọc Bích | P1 | VFY-01, DOC-01 | TODO | Both members review full UC DoD, merged PRs, diagrams/traceability and report evidence; unresolved blocking findings prevent completion. |
