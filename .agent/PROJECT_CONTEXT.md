# BrewSkill project context

## UC08 current enhancement - 2026-12-07

Owner a8382771 approves UC08.01-UC08.10, then explicitly reserves V16 and authorizes
shared identity/users/security/route contracts and read-only role-dependency
providers in Training/Practice/Assessment/Certification. Existing UC08 branch is
fast-forwarded to fetched main8f0217c. Reuse singleton roles, ordered NOWAIT identity
locks, aggregate authorization version and Manager onboarding. Reasoned mutations
and immutable safe audit commit together; actual nullable login telemetry does not
advance authorization. Historical business references conservatively block role
changes. No downstream writer or applied migration changes. See
[plan](plans/uc08-manage-users-plan.md), [API](../docs/api/uc08-manage-users.md),
[trace](../docs/traceability/uc08-manage-users.md) and current UC08 verification.
Implementation/verification IN_REVIEW:313 backend/249 frontend tests and real
clone/canonical API/UI/persistence checks pass. Canonical8080 is on V16 with original
data/history preserved. Cuong review, CI and authorized merge remain.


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

## UC03 EN01–EN09 enhancement — 2026-12-07

Owner-authorized implementation uses the existing UC03 branch, initially on
eb34ff7 and subsequently safely fast-forwarded to latest main09ba50e (UC02 PR9)
with verified backup/three-way preservation. UC02 dd9ac9a remains intact and its
full upstream implementation/V13 are retained. V14 is reserved after all-ref collision
inspection. Narrow Practice/Assessment participation/progress/navigation changes
and private PDF configuration are explicitly authorized. The owner subsequently
requires programId for every new UC04 submission, with no unscoped fallback;
persisted legacy evidence remains unassigned/assessable. Existing scoring/analytics/
certification logic remains unchanged. See the
[current plan](plans/uc03-manage-training-programs-plan.md) and
[contracts](../docs/api/uc03-manage-training-programs.md).
Implementation is IN_REVIEW with291 backend/237 frontend passes,315 actual
isolated-gateway API checks, post-format migration verify/gates, browser
evidence and retained V13→V14 migration proof in the
[verification report](reports/uc03-enhancements-verification.md). Final gates and
limitations are recorded there. Canonical8080 and all25tables/324rows remain unchanged.
No official DONE, Cuong approval, hosted CI, commit, push, PR or merge is claimed.

## UC02 competency enhancement - 2026-12-05

Owner approves E01-E11, reserves V13 and explicitly authorizes narrow batch read-only
Training/Practice/Assessment dependency providers. Existing UC02 branch fast-forwarded
to fetched main eb34ff7; clean entry, no new branch/worktree/publication. Scope,
module-owned file list, scoring discrepancy and review gates are in the
[plan](plans/uc02-enhancement-plan.md) and [design](../docs/design/uc02-competency-workspace.md).
Original descriptions/order/protection reused. Existing scoring/consumer workflows
are unchanged. Local verification passes261 backend,224 frontend (15s runner timeout)
and114 actual gateway API/contract checks, plus actual Trainer responsive/browser-history
checks. See [verification](reports/uc02-enhancement-verification.md). Implementation
is IN_REVIEW; Cuong review/CI/authorized publication/merge remain. No whole UC DONE.

## UC01 owner acceptance and Remember Me refinement — 2026-12-05

Owner reports40 PASS/1 NOT VERIFIED/0 FAIL across41 manual cases, including responsive,
keyboard, avatar, recovery UI and real Google/Google reauthentication. This is owner-
reported evidence, not independent Codex execution; it supersedes the corresponding
old browser-pending status. Complete browser restart remains unverified. The owner
authorizes only a frontend remembered successful username/email preference controlled
by the existing Remember Me checkbox; no credentials in localStorage. See the
[scoped plan](plans/uc01-remembered-login-plan.md) and
[current evidence](reports/uc01-account-enhancement-verification.md). No backend/V12/
Mailpit/other-UC changes. External SMTP, Cuong review, hosted CI and DoD remain open.

## UC01 account-security enhancement — 2026-12-04

Current owner attachment and explicit shared-scope/V12/Mailpit replies supersede
older session deferrals and pre-coding gates for this task. Existing branch
feature/uc01-authentication is fast-forwarded to latest main921c55f; no new
branch/worktree/publication. [Plan](plans/uc01-account-enhancement-plan.md),
[contract](../docs/api/uc01-account-security.md), [evidence](reports/uc01-account-enhancement-verification.md).
Session-bound JWT/rotating HttpOnly refresh, Remember Me/internal revocation/server
logout, optional verified email and restricted OTP recovery are implemented while
preserving Single Role/Google/Manager/Profile. Full248 backend and195 frontend tests
pass; final refinements/runtime checks are recorded separately. V12 preserves old
email access without inventing recovery verification. Local Mailpit is owner-approved
only inside existing brewskill, inbox loopback8025/internal SMTP; canonical stays8080.
No other-member business module/test is changed and full UC DONE is not claimed.
Cuong review/hosted CI/merge/external SMTP/live Google remain separate acceptance gates.

## UC-06 implementation — 2026-12-07
Cường's analytics/recommendation slice implemented on feature/uc06-competency-analytics
with UC-04 merged in. Post-merge gates: backend 285/0/0/0, frontend 224/224+lint+build
(after shared setup.js storage repair), fresh V1–V14 following an owner-executed
destructive dev reset. Manual light pass reproduced 76.3→82.5 / history 79.0 /
program 81.7 / scope+denials / draft exclusion. Open: invalid-range repeat, Manager
browser, UC-05 stale-notice fix, V12→V14 doc drift, merge conclusion, Bích review/CI/merge.

## Earlier project context (historical checkpoints)

Current UC-02 implementation: the owner request dated 2026-11-26 authorizes the
vertical slice on feature/uc02-competency-models, starting from fetched main408ba08.
Competency models now have real protected CRUD, PostgreSQL V8, ordered criteria and
the approved two-column UI. See [evidence](reports/uc02-competency-models-verification.md).
Local implementation includes the UC-05 consumer integration for assessment
protection. It does not establish human review, hosted CI or merge.
Historical foundation/UC-02 TODO statements below are superseded
for this implemented scope; unrelated UCs remain unchanged.

Current UC-04 full implementation: the owner request dated 2026-12-04 authorizes the complete
practice-evidence slice with skill-based submission, a V12 forward migration and avatar-pattern
private storage. Practice evidence now has real JPG/MP4 upload up to 50 MB, drafts
(save/edit/replace/submit/delete), submission history and authenticated media for the owning
Barista and Trainer/Manager, on PostgreSQL V11+V12 with a persistent media volume. Trainer
review renders the media inline inside the UC-05 assessment dialog, completing the
upload → assess → analytics → certification chain. BR-01 enrollment and BR-02 Trainer scope
remain UC-03 gaps; Range streaming, transcoding and orphan cleanup are out of scope.
Live manual verification passed; automated suites, notes-length check, API/mobile evidence,
screenshots and a V12 constraint reconciliation are pending.
See [evidence](reports/uc04-submit-practice-evidence-verification.md).

Current UC-05 implementation: the owner request dated 2026-12-02 authorizes the
vertical slice on feature/uc05-assess-performance.
Assessments now have real criteria scoring, skill protection via CompetencyAssessmentCatalog,
PostgreSQL V11, analytics recalculation (completes UC-07), and Trainer-only access.
BR-02 Trainer scope validation and BR-03 weighted scoring remain pending.
See [evidence](reports/uc05-assess-performance-verification.md).

Current UC-07 implementation: the owner request dated 2026-11-28 authorizes the
vertical slice on feature/uc07-certifications.
Certifications now have real eligibility checks based on UC-05 assessment data,
PostgreSQL V9, and Trainer/Manager access. The analytics table is now populated
by UC-05, completing the assessment-to-certification workflow.
See [evidence](reports/uc07-manage-certifications-verification.md).

Web-Based Barista Training & Competency Assessment Platform. Current owner-approved
identity roles: BARISTA, TRAINER, MANAGER, ADMIN. Historical report actors remain
unchanged pending academic reconciliation. Catalogue: UC-01 through UC-08 in `docs/requirements/use-cases`.
Training recommendations are part of UC-06 support, not a new catalogue item.

Competency Group → Skill → Assessment Criteria; training links competencies and
assigned Baristas; authorized practice evidence is assessed by Trainers; weighted
results drive gaps, recommendations and certification eligibility.

Status: owner-tested Slice1 password Sign In is preserved. The current owner
workflow revision supersedes Slice1.5 email verification: role-free ACTIVE registration,
NOT_SELECTED/PENDING_APPROVAL/COMPLETED onboarding, one-time hash-only challenges,
exactly one assigned/active/default role after onboarding, optional registration
email, ADMIN-only Manager approval and Spring Google OIDC. No role switching.
V4 is immutable historical onboarding. V5/V6 prepare optional email/remediation
and enforce single-role persistence; explicit owner-approved deletion resolves four
legacy review conflicts. Request budgets and other accounts remain preserved. Historical Slice1/1.5 reports remain evidence for those dated builds.
See [single-role plan](plans/uc01-single-role-plan.md) and
[current evidence](reports/uc01-single-role-verification.md). Live Google,
HTTPS, hosted CI, human review/merge and refresh/Remember Me/server logout remain
unverified or deferred; no whole UC is DONE. Other business UCs remain unimplemented.

Source report included at `docs/requirements/sources/POSE Report_Group 06.pdf`.
It was inspected; the embedded Class Diagram is available, while linked full
Class/Sequence sources need access and alignment. See `docs/design/README.md`.
Core stack: Java 17 / Boot 3.5.14, React 19 / Vite 8 / JS/JSX, PostgreSQL 17 / Flyway,
Docker Compose / Nginx. Modular monolith. No product AI infrastructure.

## Official two-member allocation

Responsibility source: [TEAM_ASSIGNMENTS](../docs/TEAM_ASSIGNMENTS.md).
Võ Nguyễn Ngọc Bích owns UC-01/02/03/08 end to end; Trần Nguyễn Minh Cường owns
UC-04/05/06/07 end to end, including both recommendation modules under UC-06.
The owner explicitly waived pre-coding cross-member approval/shared-contract and
migration coordination for this UC-01 task on 2026-11-24. All other boundaries and
Git/security/data safeguards remain mandatory; do not ask for that coordination again.
See [UC-01 plan](plans/uc01-authentication-plan.md). No commit/push/PR/merge is authorized.
UC-01 remains in progress; other UCs remain TODO. Foundation evidence is separate.
GitHub identity mapping and full Class/Sequence alignment remain pending.

## Current shared Profile and local ADMIN (2026-11-26)

Owner attachment0552e11f authorizes shared /profile for all four completed roles,
profile/password/avatar self-service and persistent dev-only ADMIN provisioning.
Existing identity/JWT/version/CSRF/onboarding architecture is extended, not replaced.
V7 adds nullable legacy created_at plus new-account DB timestamp, Google picture and
private avatar key. Existing V1-V6 remain immutable. Local target is now brewskill
at http://localhost:8080; old review-stack observations above are historical.
See [plan](plans/uc01-profile-admin-plan.md), [API](../docs/api/uc01-profile.md),
[local guide](../docs/development/LOCAL_ADMIN_PROFILE.md) and
[verification](reports/uc01-profile-admin-verification.md). UC-01 stays IN_PROGRESS;
other-member review, hosted CI, academic alignment and merge remain pending.
