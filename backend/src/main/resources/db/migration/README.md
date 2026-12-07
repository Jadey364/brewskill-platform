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
V9 adds `certificates` (`barista_id`, `issued_by_id`, `issue_date`, `comments`) with
restrictive FKs to `users` and an index on `barista_id`, plus the `analytics` table
(`user_id` PK, `competency_score`). UC-05 populates `analytics` with real assessment
averages; UC-07 reads it for eligibility.

## V10 training programs (2026-12-04, UC-03 / Bích)
Teammate migration adding `training_programs`, `training_program_skills`,
`training_program_enrollments` and `training_assignment_notices`, with restrictive FKs to
`users` and `competency_skills`. Applied **before** V11/V12. Neither migration references
the other's tables, so there is no ordering hazard beyond the version sequence.

## V11 practice and assessments (2026-12-02, UC-04/UC-05 / Cường)
Creates `practice_evidence`, `assessments` and `criterion_scores` with restrictive FKs to
`users`, `competency_skills`, `competency_criteria` and `practice_evidence`, and indexes on
`barista_id`, `status`, `assessment_id`. Renumbered from an earlier unshared draft V10 with
both members' agreement; **applied and immutable**.

## V12 practice evidence media (2026-12-04, UC-04 full / Cường)
Forward extension of V11: `file_url` and `submission_date` become nullable; adds
`media_key VARCHAR(48)`, `media_type VARCHAR(20)`, `media_size BIGINT`,
`original_filename VARCHAR(255)`, `updated_date TIMESTAMPTZ` (backfilled from
`submission_date`); adds `practice_evidence_barista_status_idx (barista_id, status)`.
