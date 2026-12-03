# Database migrations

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
for UC-07 eligibility checks. UC-05 populates this table with real assessment
data.

## V11 practice and assessments (2026-12-02)
V11 adds practice_evidence, assessments, and criterion_scores tables for
UC-04/UC-05.
practice_evidence: Barista practice evidence with skill, file URL, notes, status.
assessments: Trainer assessments with total score, feedback, linked to evidence.
criterion_scores: Individual criterion scores within assessments.
Restrictive FKs to users, competency_skills, competency_criteria, and
practice_evidence.
Indexed on barista_id, status, and assessment_id for efficient queries.
