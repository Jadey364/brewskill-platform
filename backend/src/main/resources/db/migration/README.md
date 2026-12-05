# Database migrations

## V13 competency workspace - owner allocation 2026-12-05

Owner explicitly reserves V13 and authorizes limited read-only usage readers in
Training/Practice/Assessment. Bich owns migration; Cuong review pending. V1-V12 stay
immutable. V13 adds Group/Skill Active/Archived and nullable unknown legacy dates,
and Criterion optional JSONB guides. Existing descriptions/order/IDs/FKs are reused.
[Plan](../../../../../../.agent/plans/uc02-enhancement-plan.md),
[design](../../../../../../docs/design/uc02-competency-workspace.md).

## V12 account security — owner allocation 2026-12-04

Owner explicitly allocated V12 and approved shared contracts in the current chat.
Latest main921c55f contains V1-V11; canonical pre-upgrade history is V1-V10.
V12 adds refresh families/hash history, uniform HMAC OTP challenges, hashed restricted
reset grants and nullable verified-email provenance; legacy emails retain existing
login access but are not automatically trusted for recovery. Contexts retain remember
preference and restricted Google reauthentication proof. No V1-V11 SQL is changed.
Fresh/retained upgrades and original-data/checksum evidence are in the
[current verification](../../../../../../.agent/reports/uc01-account-enhancement-verification.md).
After shared application, V12 is immutable; do not rename/repair/out-of-order/reset
to resolve future collisions. Older candidate-only V12 statements below are historical.
Canonical brewskill is now V12 with checksum -862319301; V11 checksum1160746351.
Original156 rows/18 tables, old Flyway history and PostgreSQL container/mounts match
the restore-verified pre-upgrade backup. V12 SHA256:
CC5CEC06B827F51072CA1B1F871DDCB2A603BD67889CC2E8DA4D51D0102DC614.

## Historical migration notes

V1 was recovered byte-for-byte from the existing deployed backend JAR on 2026-11-24.
Its Flyway checksum (-1798850963) matches the live database history. It creates users,
user_roles and legacy auth_grants. Never edit it after recovery.

V2 is the owner's authorized forward-only UC-01 Slice 1 migration: add ADMIN to the
assignment constraint and authorization_version for optimistic concurrency/revocation.
BIGINT IDs, existing accounts and auth_grants are preserved. The legacy grants are
not consumed by Slice 1 and do not implement the approved rotating-refresh design.

V3 is the owner-approved Slice 1.5 extension: separate email verification state,
single-use hash-only tokens and request budgets. Default TRUSTED preserves existing
accounts; the historical public registration factory explicitly set PENDING/BARISTA.
It is applied to the isolated review stack only; the original brewskill remains V1.
All three applied SQL files are immutable; append a new version for corrections.

Remote main matched baseline 7656258 during read-only verification. Other environments
must validate their own applied history before deployment. Never use Hibernate updates,
Flyway repair/clean or database deletion to hide a migration conflict.

V4 is the current owner-approved forward revision. It drops verification tokens and
email verification columns, keeps auth_request_limits and all existing identity,
password, AccountStatus, roles, grants and authorization versions. Legacy nonempty
roles become COMPLETED and are copied to user_default_roles. New role-free accounts
are NOT_SELECTED. Add manager_role_requests (partial pending uniqueness and reviewer
FK/audit) and hash-only identity_contexts (one per user/purpose, expiry/version bound).
Deferred constraint triggers validate completed/noncompleted role invariants, compatible
sets and defaults, including migrated legacy accounts. Never rewrite V1-V4 once applied.
Fresh/V3 upgrade and actual review application are recorded in the
[revision report](../../../../../../.agent/reports/uc01-workflow-revision-verification.md).

## Final single-role policy

V5 makes password-registration email optional/nullable and adds operator remediation
audit. V6 preflights unresolved multi-role numeric IDs before enforcing unique user
role/default rows and deferred exact-one-completed/zero-incomplete state. V1-V4 remain
immutable. Existing conflicts require explicit owner resolution; do not guess roles.
See docs/development/SINGLE_ROLE_REMEDIATION.md and current single-role report for
actual approved deletion and application; never reset volumes/repair history.

## V7 shared Profile (2026-11-26)

V7 adds created_at (NULL for existing users, DB default for new accounts), nullable
google_picture_url and avatar_key. No historical date is fabricated, no user/role/hash
is deleted or reset. New files use a separate persistent avatar volume. V1-V6 unchanged.
Local brewskill8080 now applied V1-V7 successfully; V7 checksum -338196088. The old
review-only/current-V1 statements above describe historical runs. Fresh/upgrade and
legacy-date assertions pass in SingleRoleMigrationTest; see current Profile report.

## V8 competency models (2026-11-26)

V8 adds competency_groups, competency_skills and competency_criteria for UC-02.
Restrictive parent FKs, field/scale checks, criterion ordering, mutation versions
and persistent assessment protection support real CRUD and future historical integrity.
No competency fixture/assessment data is inserted. V1-V7 are unchanged.
See docs/api/uc02-competency-models.md and the UC-02 verification report for
the transaction-mandatory future assessment integration and its current limits.

## V9 certifications (2026-11-28)
V9 adds `certificates` table for UC-07 with `barista_id`, `issued_by_id`,
`issue_date`, and `comments`. Restrictive FKs to `users` table; indexed on
`barista_id` for efficient listing.
Also creates a placeholder `analytics` table (`user_id` PK, `competency_score`)
for UC-07 eligibility checks. V9 initially creates placeholder data; the incoming
UC-05 implementation writes assessment-derived averages into this table. Training
scope/reference integration must be independently verified.

## V10 training foundation (2026-12-01)

Reserved in docs/TEAM_ASSIGNMENTS.md before SQL creation, author Vo Nguyen Ngoc Bich.
Team coordination confirmed by the project owner on 2026-12-01.
V10 adds training_programs, training_program_skills, training_program_enrollments and
training_assignment_notices with stable IDs, restrictive provider FKs, retirement,
activation/version/audit fields and uniqueness. No TrainingTask, data duplication,
seed business records or lifecycle transitions. V1-V9 are unchanged. Verification
uses disposable PostgreSQL; existing live V1-V8 is deliberately not upgraded by S1.
See the UC-03 API/plan/S1 verification for exact migration and concurrency evidence.


## V11 practice and assessments (2026-12-02)
V11 adds practice_evidence, assessments, and criterion_scores tables for
UC-04/UC-05.
practice_evidence: Barista practice evidence with skill, file URL, notes, status.
assessments: Trainer assessments with total score, feedback, linked to evidence.
criterion_scores: Individual criterion scores within assessments.
Restrictive FKs to users, competency_skills, competency_criteria, and
practice_evidence.
Indexed on barista_id, status, and assessment_id for efficient queries.

### S3 coordination recheck (2026-12-03)

UC03 S3 does not add or change SQL. V1-V10 remain immutable. The isolated UC03
runtime has V10 training checksum -1714113546; primary live remains V1-V8.
Fetched origin/feature/uc05-assess-performance (bf8d327) separately contains
V10__practice_and_assessments.sql, colliding with reserved UC03 V10. Integration is
blocked until owner/two-member coordination checks applied histories and open PRs
and agrees a safe allocation. Do not repair/clean/reset/rename applied history or
merge the competing branch automatically. See the dated TEAM_ASSIGNMENTS recheck
and .agent/reports/uc03-s3-verification.md. Authenticated PR inspection remains open.


Final S3 fetch recheck: origin/feature/uc05-assess-performance now da4630e
(2026-12-03), main remains cd67229. The competing V10 SQL is unchanged; the new
commit changes an exception handler, upstream tests and frontend moduleRegistry.
No integration performed. The migration/shared-contract pre-merge gate above remains.


## Foundation refactoring and owner direction - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
The owner identified excessive foundation duplication and authorized refactoring
without S4/S5 or Git publication. See the [refactoring verification](../../../../../../.agent/reports/uc03-refactoring-verification.md) for the
source audit, actual changes, regression results and complete-tree measurements.

UC03 retains the exact V10__training_programs.sql (checksum -1714113546). This owner
decision supersedes earlier proposals to move UC03 to V11. Cuong is responsible
for moving UC05 to V11__practice_and_assessments.sql. Fetched UC05 2e060be still
contains V10__practice_and_assessments.sql and is not merged into main cd67229.
The collision remains an integration blocker; no migration is edited or renumbered.
Authenticated open-PR inspection and mandatory other-member review remain pending.


### Standard runtime observation - 2026-12-03

Owner attachment888a6297 authorizes canonical localhost:8080 deployment. Verified
backup/restore precedes normal Flyway V8->V9->UC03V10; V10 SQL/checksum-1714113546
unchanged, original data/volume preserved. Actual remote UC05 b27c229 now contains
V11__practice_and_assessments.sql (unchanged SQL rename), not V10; not merged into
main cd67229. Source numbering collision is resolved. Cuong applied-history safety,
actual consumer contracts/integrated verification and mandatory review remain open.
No UC05 code integrated. Current local runtime is8080; isolated apps stopped, DB and
backup preserved. This supersedes earlier dated runtime/collision observations only.


### Owner follow-up and S4 ordering - 2026-12-03

Owner confirms Cuong moved UC05 V10 to V11 and requests compatible merge ordering.
The observed source order is V1-V9, UC03 V10__training_programs.sql, then remote UC05
V11__practice_and_assessments.sql. UC03 V10 stays byte-identical with applied checksum
-1714113546. S4 Edit needs no migration. Main still lacks both feature migrations;
canonical DB contains V1-V10 only. Source numbering compatibility does not mean UC05
has been merged/applied or reviewed. Preserve Cuong's applied-history safety check.

Auth's next candidate is V12 only after actual reservation/required coordination;
it is not reserved by this note. Do not deploy auth ahead of V11 or fabricate/copy
V11 into this branch. No applied history, Flyway settings or Cuong SQL is changed.


### S5 latest remote observation - 2026-12-03

Fresh origin/main e40983063b6c8e1ab12b32174a08e2a139f1628b merges UC05
b27c229c66d9b77f2b6494a44bac4f3dd80b4643 via PR5. Actual UC05 migration is
V11__practice_and_assessments.sql, and main still lacks UC03 V10. Local UC03
HEAD/main cd67229 and canonical DB V1-V10 are unchanged; no UC05 integration is
performed here. Preserve exact UC03 V10 checksum-1714113546 and V1-V10 source bytes.
Future combined order is V10 -> V11 -> separately coordinated auth migration.
Any environment already atV11 needs its real applied-history plan reviewed before
UC03 rollout; no automatic out-of-order/repair/reset or applied SQL rename is allowed.
Owner accepted UC03 S1-S4 and authorized S5 manual-publication preparation. Actual
consumer integration, hosted CI, Cuong review/security disposition and merge remain.


### Current authorized feature-branch merge

Owner authorizes continuing the existing UC03/main merge, preserving both V10 and
V11 exactly. Source order is V1-V9 -> V10 training -> V11 practice/assessments.
Earlier no-integration observations above are historical. Canonical database history
must be inspected, backed up and restore-verified before any V11 upgrade. Validate
fresh V1-V11 and V10->V11 on retained data; V11-first environments require a reviewed
plan and must fail closed without out-of-order/repair/reset/applied SQL edits.
Resolving documentation conflicts does not establish consumer authorization or
transaction/reference integration; actual checks are recorded in the merge report.
