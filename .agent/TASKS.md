# BrewSkill actionable task register

## Cross-UC user identification — 2026-12-08

UC-ID / Bich / IN_REVIEW: owner exception permits existing UC08 branch and allocates
V17 only for missing Google usernames. Shared avatar/name/@username, existing
Identity/Training/Manager DTO/search and ID-based actions; no UC04–07 edits.
[Concise scope/trace/verification](plans/user-identification-plan.md). Review/CI/DoD remain.
Local verification:319 backend/258 frontend tests pass, lint/build/verify pass;
17 actual8080 API checks and real same-name Training selection/confirmation/save UI
pass. V17 backfills one Google username;27-table/353-row original data/history match
except that approved field. No protected-module/infrastructure edit or publication.

## Canonical8080 local deployment — 2026-12-07 (current)

Explicit owner request d749e3e4 authorizes only local deployment of main41b2dd9 plus
the unpublished integrated UC03 working tree. Canonical is now V15 after normal
V13→V14 Practice(-334316823)→V15 Training(438649592), using the original PostgreSQL
container/volume. All original25-table/324-row business data and V1–13 history were
verified; only normal auth-session/rate-limit tables changed during smoke. Verified
database/file/config/image backups and pinned-image/new-volume rollback are ignored
under work/uc03-canonical-deploy. No review fixtures imported.8080 is healthy;8094/
8096 business/history/containers/volumes remain intact. Existing8096 browser auto-
refresh-token rotation is recorded separately.85 canonical API checks/14 browser
observations passed;311+78 mutating checks passed on the same image's separate8098
rehearsal. No app source/config/SQL/dependency change was needed. UC03 and deployment
remain IN_REVIEW for human/CI/DoD gates; no staging/commit/push/PR/merge authorized.
[Current verification](reports/uc03-enhancements-verification.md). Earlier canonical
V13 statements below are historical pre-deployment snapshots.

## PR7 integration — 2026-12-07 (current)

Owner approves the integration from09ba50e into latest main
`41b2dd967bcbce61e5ce41ca787b843c69114c9e` (PR7 secure Practice media/Drafts/History
and Trainer media review). The feature branch was advanced by verified fast-forward
without a new commit, stash/reset or working-file overwrite; all unpublished UC03
EN01–EN09 work is preserved. No commit/push/PR/remote modification is authorized.

The owner supersedes the earlier reservation: V14 Practice stays byte-exact with
checksum-334316823; V15 Training is reserved after a fresh origin/all-ref check and
uses checksum438649592. The immutable applied Training14 (checksum786730326) is
archived outside Flyway locations. New isolated review8096 uses a verified V13 clone
and separate DB/avatar/Practice-media/Training-PDF volumes. Canonical8080 and old
review8094 remain intact. No repair/out-of-order/reset/schema-history edit.

Practice/Assessment integration retains upstream managed-media/Draft/History behavior
and all approved ACTIVE/self-enrollment/Skill/Trainer/reference checks. Drafts do not
count as submitted progress; final submit rechecks scope under the existing shared
locks. Legacy submitted evidence stays unassigned/assessable; valid scoped evidence
remains assessable after closure. No scoring/criteria/analytics/certification change,
automatic certificate or programme status change is introduced. Full UC06 is not in
this merged PR; its unmerged branch is not imported.

Local verification:306 backend tests,241 frontend tests,311 main API checks plus78
extended checks, real PDF browser upload/download byte match, managed JPEG→Draft→MP4
→Submit→Trainer Assessment→100% progress. Source/contracts/shared configuration and
migrations still require Cuong review; hosted CI/merge gates remain open. UC03 remains
IN_REVIEW. [Current plan](plans/uc03-manage-training-programs-plan.md) and
[verification](reports/uc03-enhancements-verification.md) contain the evidence and limits.
Earlier dated09ba50e/V14 Training records below are historical snapshots.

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

### UC01 account-security enhancement — 2026-12-04

Owner approves the [file plan](plans/uc01-account-enhancement-plan.md), shared paths,
session/email/recovery contracts, V12 allocation and local-only Mailpit in existing
brewskill. Latest-main baseline921c55f is fast-forwarded onto existing
feature/uc01-authentication; no new branch/worktree/commit/push/PR. Earlier session
deferrals and pre-coding gates are superseded for this explicitly approved scope.

| Task ID | Owner | Status | Actual evidence / remaining gate |
|---|---|---|---|
| UC01-ENH-P | Bich | IN_REVIEW | Source audit/classification, approved product/file plan and implementation design recorded; Cuong review remains |
| UC01-ENH-I | Bich | IN_REVIEW | Session/OTP/email/recovery/profile implementation deployed; full248 backend/195 frontend pass, final21 backend/26 frontend targeted checks pass; Cuong review pending |
| UC01-ENH-V | Bich | IN_PROGRESS | [Verification](reports/uc01-account-enhancement-verification.md);49 actual Mailpit/API checks pass; owner reports40/41 manual PASS including UI/live Google,1 restart NOT VERIFIED; external SMTP/review/CI/merge remain |
| UC01-REMEMBER | Bich | IN_REVIEW | [Scoped plan](plans/uc01-remembered-login-plan.md); frontend-only identifier preference deployed8080;212 frontend/248 backend tests, lint/build/verify pass; all245 rows/25tables unchanged; real restart/review/CI remain |

No UC is DONE and no existing other-UC status is changed by this enhancement.

## UC-02 — Manage Competency Models

### UC02 enhancement - 2026-12-05

| Task | Owner | Status | Evidence / next gate |
|---|---|---|---|
| UC02-ENH-P | Bich | IN_REVIEW | [Audit/file plan](plans/uc02-enhancement-plan.md); owner V13/read-only scope approved; Cuong review pending |
| UC02-ENH-I | Bich | IN_REVIEW | E01-E11 implemented on existing UC02 branch at main eb34ff7; owner-authorized V13/readers; [current verification](reports/uc02-enhancement-verification.md) |
| UC02-ENH-V | Bich | IN_PROGRESS | Backend261, frontend224 with15s runner timeout,114 actual gateway API/contract checks pass; actual Trainer responsive browser flows pass; Cuong review/hosted CI/authorized PR/merge remain |

No pre-existing UC status is promoted to DONE. Original historical rows follow.

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC02-P | UC-02 | Võ Nguyễn Ngọc Bích | P1 | FND-05, FND-06 | IN_REVIEW | Owner-authorized [implementation plan](plans/uc02-competency-models-plan.md); full external diagrams, numeric BR-03 policy and other-member review remain pending. |
| UC02-I | UC-02 | Võ Nguyễn Ngọc Bích | P1 | UC02-P, UC01-V | IN_REVIEW | Real frontend/backend/PostgreSQL CRUD, version/role validation, stable criteria, and transaction-mandatory assessment protection consumed by UC-05. [API](../docs/api/uc02-competency-models.md) and [trace](../docs/traceability/uc02-competency-models.md). No UC-03-08 consumer implementation. |
| UC02-V | UC-02 | Võ Nguyễn Ngọc Bích | P1 | UC02-I | IN_PROGRESS | [Local verification](reports/uc02-competency-models-verification.md); hosted CI, other-member approval, real future assessment integration and authorized merge remain pending. Whole UC is not DONE. |

## UC-03 — Manage Training Programs

### AI Learning Resources

IN_REVIEW. The approved extension covers PDF-grounded generation, version and usage approvals,
Barista online learning and dynamic practice quizzes. See the
[feature plan](plans/ai-learning-resources-plan.md), [design](../docs/design/ai-learning-resources.md),
and [traceability](../docs/traceability/ai-learning-resources.md). The
[verification report](reports/ai-learning-resources-verification.md) records the regression
suite and 13 live Gemini gateway checks, including rendered audio, captions and approval
boundaries. Cường review, hosted CI and an authorized merge remain open.

The [practical video follow-up](plans/practical-learning-video-plan.md) remains IN_REVIEW.
The [Espresso storyboard](../docs/demo/materials/espresso-practical-storyboard.md) covers six locally rendered simulations and optional approved footage. The Training registry now supports eleven cited technique templates, including milk preparation, microfoam inspection, beverage assembly and equipment hygiene. Trainer verification of the simulated techniques remains pending.

### EN01–EN09 enhancement — 2026-12-07

| Task | Owner | Status | Evidence / next gate |
|---|---|---|---|
| UC03-DEPLOY8080 | Bich | IN_REVIEW | Owner-authorized canonical deployment complete: verified backup/restore/rehearsal, original DB volume, V14/V15,85 canonical API/14 browser and311+78 isolated checks; [evidence](reports/uc03-enhancements-verification.md). No publication; Cuong/CI/DoD open |
| UC03-UPSTREAM | Bich | IN_REVIEW | Main41b2dd9/PR7 integrated with EN01–EN09; verified153-file backup, exact V14 Practice + adapted V15 Training, isolated8096;306 backend/241 frontend/311+78 API/21 browser observations. [Current evidence](reports/uc03-enhancements-verification.md); Cuong review/hosted CI/authorized publication open |
| UC03-ENH-P | Bich | IN_REVIEW | [Plan](plans/uc03-manage-training-programs-plan.md) records approved EN01–EN09 file/reuse/contracts/current V15 allocation/private storage and final mandatory-program decision; Cuong review remains |
| UC03-ENH-I | Bich | IN_REVIEW | Existing Training extended through all nine enhancements and scoped Practice/Assessment integration; [implementation/evidence](reports/uc03-enhancements-verification.md) and exact changed-file inventory; no official DONE |
| UC03-ENH-V | Bich | IN_REVIEW | Integrated main41b2dd9:306 backend/241 frontend pass; full verify/lint/build/Spotless/architecture/JaCoCo/Compose pass;311+78 actual API checks; PDF browser upload/download and real media assessment workflow passed; fresh and retained V13→V14 Practice→V15 verified. Dependency findings, Cuong review/hosted CI/merge remain; historical09ba50e results retained in report |

No prior UC status is promoted to DONE; no Git publication is authorized.

Existing branch `feature/uc03-manage-training-programs`, fetched baseline cd67229.
Team coordination confirmed by the project owner on 2026-12-01.
Owner attachment96700883 confirms D01-D06/C01-C06/A-E and permits S1 using merged
UC-01/02/08 while their formal verification tasks remain open. V10 was reserved
before SQL creation after available-ref/live-history checks; authenticated open PR
contents remain unavailable and must be rechecked before merge.

[Plan](plans/uc03-manage-training-programs-plan.md),
[API/contracts](../docs/api/uc03-manage-training-programs.md),
[trace](../docs/traceability/uc03-manage-training-programs.md), preserved
[S0 evidence](reports/uc03-s0-verification.md) and
[S1 verification](reports/uc03-s1-verification.md) record exact boundaries/history.
S1/S2 baseline remains preserved (72 paths;163 backend/114 frontend cases).
Owner attachment4024b7a7 authorizes S3 only and extends scoped real merged provider
use. The project owner manually tested S2 and confirmed satisfactory functionality.
S3 implements scoped management List/Details, dedicated own-only Barista reads,
recipient notices/UI and official Create-to-Details/legacy navigation. Local gates:
174 backend tests,141 frontend tests/lint/build, Compose;20 real API/UI check groups,
20 screenshots and supplemental route/security checks. See
[S3 evidence](reports/uc03-s3-verification.md) for actual limits and commands.
Existing isolated V10 and original S2/owner training rows are preserved; primary
live remainsV8. Actual remote UC05 da4630e also contains a different V10: integration
requires owner/two-member applied-history/PR coordination before merge. No unilateral
migration change. Cuong PR review, hosted CI, actual UC04/05 consumers and full UC
verification remain open; no upstream V task or whole UC is DONE. S4/S5 and any
commit/push/PR/merge remain unauthorized. Stop for explicit S4 approval.

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC03-P | UC-03 | Võ Nguyễn Ngọc Bích | P1 | FND-05, FND-06 | IN_REVIEW | Owner-approved design and owner-confirmed team agreement; working adaptation/reservation recorded; required other-member PR review remains. |
| UC03-I | UC-03 | Võ Nguyễn Ngọc Bích | P1 | UC03-P, UC01-V, UC02-V, UC08-V | IN_REVIEW | S1-S4 fully implemented and manually accepted by owner b081280a. Upstream V tasks remain open under scoped authorization; Cuong review and integrated consumer evidence remain pending. |
| UC03-V | UC-03 | Võ Nguyễn Ngọc Bích | P1 | UC03-I | IN_PROGRESS | S5 standalone verification and manual PR package complete locally:222 backend/185 frontend and actual8080 acceptance. Main now contains UC05 V11; combined integration/security disposition/hosted CI/Cuong approval/reviewed merge remain pending. [S5 evidence](reports/uc03-s5-verification.md). |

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
| UC06-P | UC-06 | Trần Nguyễn Minh Cường | P1 | FND-08, UC05-P | IN_REVIEW | [Feature plan](plans/uc06-view-competency-analytics-plan.md); locked scoring policy applied read-side; academic alignment/Bích review pending. |
| UC06-I | UC-06 | Trần Nguyễn Minh Cường | P1 | UC06-P, FND-08, UC05-V | IN_REVIEW | Full analytics+recommendation vertical slice; no migration (read-only model); 17 backend tests; [API](../docs/api/uc06-view-competency-analytics.md), [trace](../docs/traceability/uc06-view-competency-analytics.md). UC-05 write path untouched (divergence documented). |
| UC06-V | UC-06 | Trần Nguyễn Minh Cường | P1 | UC06-I | IN_PROGRESS | [Verification](reports/uc06-view-competency-analytics-verification.md): post-merge 285 backend / 224 frontend green; manual light pass reproduced locked policy. Open: invalid-range repeat, Manager browser, UC-05 notice fix (O-3), frontend tests, screenshots; Bích review/CI/merge pending. |

## UC-07 — Manage Certifications

| Task ID | Use case / scope | Assigned member | Priority | Dependencies | Status | Expected deliverables |
|---|---|---|---|---|---|---|
| UC07-P | UC-07 | Trần Nguyễn Minh Cường | P2 | FND-08, UC06-P | IN_REVIEW | Owner-authorized [implementation plan](plans/uc07-manage-certifications-plan.md); full external diagrams and other-member review remain pending. |
| UC07-I | UC-07 | Trần Nguyễn Minh Cường | P2 | UC07-P, FND-08, UC06-V | IN_REVIEW | Real frontend/backend/PostgreSQL CRUD, eligibility threshold, role validation, two-tab UI. [API](../docs/api/uc07-manage-certifications.md) and [trace](../docs/traceability/uc07-manage-certifications.md). Now uses real analytics data from UC-05 (placeholder analytics table populated). |
| UC07-V | UC-07 | Trần Nguyễn Minh Cường | P2 | UC07-I | IN_PROGRESS | [Local verification](reports/uc07-manage-certifications-verification.md); hosted CI, other-member approval, real UC-06 integration and authorized merge remain pending. Whole UC is not DONE. |

## UC-08 — Manage Users

### Current enhancement - 2026-12-07

UC08.01-UC08.10 IN_REVIEW: owner approves the complete enhancement scope, V16 and
narrow shared contracts/read-only dependency providers. Existing UC08 branch is
safely fast-forwarded to main8f0217c. New scope supersedes the historical no-role/
no-migration wording below. Local implementation and verification complete:313 backend/249 frontend tests,
91 clone API+17 race/restart+89 canonical smoke checks and real UI pass. V16 is
applied on canonical8080 with all original business data/history preserved. No DONE/CI/human
review/publication claim. See the current plan, API/trace and verification report.


### Historical 2026-11-27 delivery (prior scope)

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


## Foundation refactoring and owner direction - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
The owner identified excessive foundation duplication and authorized refactoring
without S4/S5 or Git publication. See the [refactoring verification](reports/uc03-refactoring-verification.md) for the
source audit, actual changes, regression results and complete-tree measurements.

UC03 retains the exact V10__training_programs.sql (checksum -1714113546). This owner
decision supersedes earlier proposals to move UC03 to V11. Cuong is responsible
for moving UC05 to V11__practice_and_assessments.sql. Fetched UC05 2e060be still
contains V10__practice_and_assessments.sql and is not merged into main cd67229.
The collision remains an integration blocker; no migration is edited or renumbered.
Authenticated open-PR inspection and mandatory other-member review remain pending.

## Current UC03 standard runtime - 2026-12-03

Owner-authorized8080 Compose deployment and backed-up V8->V9->V10 upgrade verified;
174 backend/143 frontend tests plus real API/UI foundation regression pass. Existing
primary data/volume preserved, isolated apps stopped with DB/backups retained.
UC05 b27c229 now uses V11 in remote source; no automatic integration or applied-history
acceptance. See [current runtime evidence](reports/uc03-refactoring-verification.md#standard-runtime-integration-2026-12-03).
Owner manual test, mandatory review/CI/actual consumers and S4/S5 remain; UC03 is not DONE.

## UC03 owner-feedback disposition - 2026-12-03

Owner59a04ae7 confirms satisfactory business behavior. All-route Back and Barista
card deduplication verified/deployed on8080:174 backend/169 frontend tests,20 role-route
and22 additional state checks at4 widths; notice API/persistence/history preserved.
[Current findings](reports/uc03-refactoring-verification.md#owner-feedback-ui-corrections-and-authentication-review-2026-12-03):
UI FIXES VERIFIED — AUTHENTICATION APPROVAL REQUIRED. Standard refresh loses memory-
only credentials; shared non-Training return routes also need the proposed UC01
contract. No new auth infrastructure/migration implemented. Existing UC status stays;
owner UI retest, separate auth approval/coordination, S4/S5/review/CI remain open.


## UC01 Slice3 and UC03 S4 disposition - 2026-12-03

The project owner completed the manual acceptance checklist for the corrected UC03 UI and confirmed satisfactory functionality. Authentication refresh remains unresolved before UC01 Slice3 implementation.

| Slice | Owner | Current status | Actual evidence / next gate |
|---|---|---|---|
| UC01 Slice3 session restoration | Bich | BLOCKED | Product policy approved; actual auth migration reservation/coordination and separate authorized UC01 branch procedure remain. No session source/schema/deployment. [Current UC03 limitation and archived proposal](reports/uc03-s5-verification.md#authentication-boundary) |
| UC03 S4 Edit | Bich | IN_REVIEW | Real versioned PUT/shared Edit form,222 backend/185 frontend tests and13 actual8080 acceptance groups pass. [S4 report](reports/uc03-s4-verification.md); owner manual acceptance/Cuong review pending |

Owner confirms Cuong's UC05 V11. Intended migration order is unchanged UC03V10 ->
UC05V11 -> actually coordinated auth migration (candidateV12, not reserved here).
Canonical DB remains V1-V10 and every original business/history row is preserved.
S4 requires no SQL. [Merge preview/resolution preparation](reports/uc03-s4-merge-preparation.md)
records three conflicting shared files after LF normalization; no merge was performed.
The entry140-path working tree was snapshotted/recoverable; source/evidence inventories
attribute Task A/B/C separately. No new branch/commit/push/PR, S5 or UC DoD completion.


## Owner acceptance and S5 publication preparation - 2026-12-03

Owner b081280a confirms satisfactory manual acceptance of Create, List/Details,
Barista assigned programs, foundation alignment, UI deduplication, standard8080,
Edit and S4 validation/concurrent editing. S5 local verification passes222 backend,
185 frontend and14 actual UI/API/notice acceptance groups. UC03 is not DONE.
[Current verification](reports/uc03-s5-verification.md) and
[exact publication allowlist/exclusions](reports/uc03-publication-inventory.md).
Five unrelated UC01 Task A documents are safely archived with a checked patch under
ignored work/uc03-s5; four tracked files restored to HEAD, untracked report excluded.
Refresh/server logout/general route restoration remain a separate blocked UC01 task.
Fresh main e409830 has merged UC05 b27c229/V11 via PR5. Local branch/HEAD remain
cd67229 and0 ahead/9 behind; no merge/staging/commit/push/PR/new branch performed.
Canonical DB/volume/original row hashes and V1-V10 remain unchanged. Full npm audit
still has6 findings (4 moderate/1 high/1 critical); production audit2 (1 moderate/1 high).
No dependency fix or security clearance is claimed. Combined consumer integration,
security review, hosted CI, Cuong approval and reviewed merge remain official gates.

## In-progress UC03/main merge verification

Owner authorizes resolving the existing feature-branch merge (HEAD15ba7d1,
MERGE_HEADe409830), not a second merge or publication. Three conflicts are resolved;
224 backend/185 frontend tests pass, including fresh V1-V11, retained V10->V11 and
fail-closed V11-first validation. UC03 passes14 actual acceptance groups on a cloned
combined app. Consumer positive routes work, but7 real enrollment/scope/reference/
locking failures prevent integrated security acceptance. See
[merge verification](reports/uc03-merge-verification.md).
Canonical8080 remains healthy on unchanged V10, with original data/volume preserved;
unsafe combined endpoints are not deployed. Cuong-owned consumer wiring must be
coordinated before secure integration. No commit/push/PR/main merge/new branch or
UC01 session implementation is performed; owner retains the pending merge commit.
