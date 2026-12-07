# Design boundary

## UC08 implementation design - 2026-12-07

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

## UC03 EN01–EN09 — 2026-12-07

The owner authorizes the full extension, narrow Practice/Assessment integration,
private storage/shared config and reserved V14. Existing aggregate/ORM version,
lock order, stable retirement/reactivation and protected history remain authoritative.
Training owns progress ports implemented by downstream adapters; it imports no
downstream persistence/implementation. Every new evidence submission requires an
ACTIVE self-assigned program and available linked Skill, checked transactionally;
legacy history stays unassigned and assessable. Valid prior evidence remains
assessable by the current authorized Trainer after program closure and updates
progress without changing lifecycle or issuing certificates. Date indicators use
UTC calendar days and inclusive3-day Due Soon. Materials are theory/reference only;
static PDFs use bounded parsing/private authenticated downloads and transaction-aware
file ownership. V13 is carried forward exactly; V14 is forward-only.
[Plan/authorization](plans/uc03-manage-training-programs-plan.md),
[contracts](../docs/api/uc03-manage-training-programs.md),
[trace/layer sequence](../docs/traceability/uc03-manage-training-programs.md).
External original diagrams, Cuong review, CI and official DoD remain separate gates.

UC02 owner-approved2026-12-05 E01-E11 extends existing competency aggregate with
effective parent/child lifecycle, batch safe usage, atomic definition duplication,
optional Criterion JSONB guides and stable ordering. Owner reserves V13 and authorizes
only read-only dependency readers in Training/Practice/Assessment. No consumer writer,
scoring or identity redesign. See [extension design](../docs/design/uc02-competency-workspace.md)
and [file plan](plans/uc02-enhancement-plan.md); Cuong review/academic alignment pending.

2026-12-04 owner-approved UC01 enhancement extends the existing identity architecture:
JWT adds session binding and authoritative family checks; hash-only rotation commits
replay revocation before failure. One keyed, purpose/account/recipient/version-bound
OTP mechanism serves optional verified email and restricted recovery. Current-state
locks, BCrypt, Single Role and facade/BIGINT contracts remain. Existing email login
compatibility is separate from verified recovery trust; Google subject is preserved.
See [current implementation design](../docs/design/uc01-account-security.md) and
[plan/authorization](plans/uc01-account-enhancement-plan.md). Original academic diagrams
are unchanged and full external Sequence alignment is still pending. No UC04-07
business changes or device/Google-linking/user-administration expansion.

## Earlier design checkpoints

Root package `edu.hcmute.brewskill`; modules identity, competency, training, practice,
assessment, analytics, recommendation, certification and technical common.
Business flow: Controller → Service interface/facade → ServiceImpl → Domain/DAO → DB.
Future module layers: controller, service, service/impl, dto, entity, dao, mapper, domain.
Create Java types only when an approved feature requires them.

React app/router and shared layout/API infrastructure are runnable. UC-01 Slice 1
adds real password authentication, protected role-aware workspace entry and a minimal
ADMIN shell. Existing business screens remain fixture previews, not implemented UCs.
Identity keeps recovered immutable V1 (BIGINT IDs, legacy grants) and forward V2
(ADMIN assignment and authorization_version). No academic diagram was changed.
V3 is immutable historical verification schema. V4 removes its email-only tables/
columns, retains budgets, migrates legacy roles/defaults to COMPLETED and introduces
role-free onboarding, hash-only purpose/version contexts and audited Manager requests.
User owns state transitions; shared completion service issues JWT only for completed
accounts. Restricted contexts and transient Google sessions never authorize business
APIs. See [current single-role design](plans/uc01-single-role-plan.md).
Read `docs/design/README.md` for inspected sources and unresolved role, lifecycle,
weight/threshold, assignment and sequence alignment. Keep conceptual diagrams separate
from approved physical DDL and observed implementation evidence.

## Frontend design system

Follow `docs/design/UI_DESIGN_SYSTEM.md` for all frontend work unless the owner approves
a design change. Tokens live in frontend/src/styles/tokens.css. Use the single
components/ui primitive library and app/layouts PublicLayout/DashboardLayout.
`/ui` and `/ui/dashboard` are not routes in the current foundation. `/login` is real;
`/workspace/:role` requires the backend-confirmed active role. Completed identities have exactly one assigned/active/default role. The header
shows username and a passive role label; no role-switching controls. V5/V6 evolve
only forward, preserving the applied V1-V4 checksums.

## UC-02 competency models (2026-11-26)

The owner authorizes UC-02 on feature/uc02-competency-models from fetched main408ba08.
The approved two-column layout replaces competency fixtures only. V8 adds the
Group/Skill/AssessmentCriterion aggregate; public DTOs, service facade, row locks
and explicit versions protect atomic edits and stable criterion IDs. Existing
UC-01 identity and UI primitives remain authoritative. Assessment protection is a
transaction-mandatory provider contract consumed by the UC-05 assessment service.
The consumer calls `protectForAssessment()` within the same transaction before
saving assessment scores, preserving historical competency integrity.
See [plan](plans/uc02-competency-models-plan.md) and
[API](../docs/api/uc02-competency-models.md). BR-03 numeric policy and full academic
sequence alignment remain pending. No other business module is changed.

## UC-04 practice evidence (full, 2026-12-04)
The owner authorizes the full UC-04 vertical slice with three recorded decisions:
skill-based submission (BR-01 deferred to UC-03), a **V12** forward migration over the
immutable V11, and the existing **avatar-pattern** private storage.

`PracticeController` accepts multipart uploads and draft operations; `PracticeServiceImpl`
enforces Barista/reviewer/owner scope, validates the skill and notes, and coordinates the
file lifecycle through `TransactionSynchronization`. `PracticeMediaStorage` streams bytes
to a temporary file, caps at 50 MB, validates JPEG/MP4 magic bytes, moves to a random UUID
key atomically, refuses symlink reads and removes files best-effort. Media is served only
through the authenticated `GET /practice/evidence/{id}/media` with `no-store`; client
filenames are never trusted or stored.

Drafts are owner-scoped and return 404 for foreign IDs. Replacing a draft's file removes the
old file after commit; a notes-only edit registers no cleanup. Rollback removes the new file.
History exposes own PENDING/ASSESSED rows. `PracticeService` keeps the three methods UC-05
consumes, so the assessment and certification chain required no change.

V12 adds media columns, `updated_date`, DRAFT support, checks and a composite index; legacy
URL rows remain reviewable. Teammate V10 (training) is applied first. Security uses
per-method matchers plus service checks; the practice exception advice is global with
`@Order(-1)` so 413/400 are not swallowed by the catch-all.

Frontend adds an upload form with New Submission / Drafts / History tabs and a shared
`EvidenceMedia` blob component reused by the assessment dialog; CSP allows
`media-src 'self' blob:`. Limits are aligned across UI, gateway (52 m on `/api/practice/`),
Tomcat, Spring, storage and the database.

See [plan](plans/uc04-submit-practice-evidence-plan.md),
[API](../docs/api/uc04-submit-practice-evidence.md) and
[storage operations](../docs/development/PRACTICE_MEDIA_STORAGE.md).
BR-01/BR-02 (UC-03), Range streaming, transcoding and orphan cleanup remain out of scope.
No other business module is changed.

## UC-05 assess performance (2026-12-02)

The owner authorizes UC-05 on feature/uc05-assess-performance.
V11 adds assessments and criterion_scores tables; public DTOs, service facade,
skill protection via CompetencyAssessmentCatalog, and role checks protect atomic
assessment creation. Existing UC-01 identity and UI primitives remain authoritative.
Assessment service calls protectForAssessment() within the same transaction
(MANDATORY propagation), validates all criteria are scored, marks evidence as ASSESSED,
and recalculates barista's average competency score in analytics table (completes UC-07).
See [plan](plans/uc05-assess-performance-plan.md) and
[API](../docs/api/uc05-assess-performance.md).
BR-02 Trainer scope validation and BR-03 weighted scoring remain pending.
No other business module is changed.

## UC-06 analytics & recommendations (2026-12-07)
Read-only computed model applying the owner-locked 2026-12-05 scoring policy
(latest completed assessment per skill, equal weights, normalized 0–100, threshold
80). Module-owned SQL projections + public identity facade; recommendation consumes
the analytics facade. No migration; UC-05 analytics.competency_score and UC-07
eligibility intentionally unchanged (divergence documented for separate reconciliation).

## UC-07 certifications (2026-11-28)

The owner authorizes UC-07 on feature/uc07-certifications.
V9 adds the certificates aggregate and placeholder analytics table; public
DTOs, service facade and role checks protect atomic issuance. Existing UC-01
identity and UI primitives remain authoritative. UC-05 now populates the analytics
table with real assessment data, completing the UC-07 eligibility loop.
See [plan](plans/uc07-manage-certifications-plan.md) and
[API](../docs/api/uc07-manage-certifications.md).
BR-03 numeric policy and full academic sequence alignment remain pending.
No other business module is changed.

## Shared Profile implementation

One protected /profile uses GET /api/auth/me and one IdentityMapper for actual profile
data/sign-in methods. ProfileService resolves the authenticated owner, locks and checks
the authorization version, accepts only fullName/email, validates credentials and
coordinates local avatar lifecycle. Profile/avatar changes return a replacement JWT;
password change requires sign-in again. No arbitrary target ID or business permissions.
LocalAvatarStorage bounds actual image decode, reencodes PNG, uses random private keys
and a persistent Compose volume. Transaction rollback removes new files; commit
removes replaced files. Crash-orphan cleanup is deferred. Google provider picture
is allowlisted HTTPS without server fetch. V7 leaves historical join dates unknown.
Username-first dev bootstrap preserves existing ADMIN personal data/password and
rejects unrelated conflicts. See [profile API](../docs/api/uc01-profile.md).
