# UC-01 final single-role policy

Date:2026-11-24. UC01-P IN_REVIEW; UC01-I IN_PROGRESS. Owner:Bich; reviewer:Cuong pending.
Branch feature/uc01-authentication. Authority:owner attachment30560664 supersedes
all simultaneous-role/role-switch requirements. Prior shared-file/numbering waiver
remains. Academic UC01/User sources and missing full external Sequence unchanged;
original report/UML and other-member business modules excluded. No Git publication.

## Inspection and scope

Current review DB applied V1-V4 (-1798850963/-869936802/-1307840543/517140516).
Existing conflicting IDs10,14,15,16 are ACTIVE/COMPLETED with BARISTA+TRAINER.
Old brewskill DB has no conflicting roles and remains unmodified. No identity,
credential or personal details exported. Explicit owner resolution requested;
do not mutate these roles or apply a failing strict migration before an answer.

Exactly one approved assigned role after onboarding, zero only for explicit onboarding
states. Public selection BARISTA/TRAINER/MANAGER only, Manager approval unchanged.
Email is now optional for password registration; Google still requires verified provider
email. Password8 code points/no whitespace/72 UTF8 bytes unchanged. No verification.

## File-level plan and ownership

| Path | Owner | Change / authority |
|---|---|---|
| identity/domain/RolePolicy, dto/RoleSelection, security/AccessClaimsValidator and converter | Bich | Enforce singleton at domain, HTTP and JWT; no activation/switching |
| identity/entity/User, dto/RegistrationRequest | Bich | Nullable optional email; preserve completed/empty state invariants |
| db/migration/V5__optional_email_and_role_remediation.sql | Bich | Nullable email + audit preparation, no forced role resolution |
| db/migration/V6__single_role_policy.sql | Bich | Fail before constraint on conflict IDs; exact-one completed role constraint |
| scripts/Resolve-LegacyRoles.sql | Coordinated | Reviewable transaction with explicit IDs/expected versions/role or re-onboard, original-role audit and invalidation; execution requires owner resolution |
| frontend/auth onboarding/provider/registration/navigation and workspace layout | Bich | Radio choice, one-role guards, optional email, remove role links; username + passive role label |
| shared UI/CSS | Bich | Reuse native radios and existing control layout; responsive readable header label |
| identity tests/frontend tests | Bich | Exhaustive rejection sets, singleton identity/JWT/navigation, optional email, safe migration/remediation, Google/Manager regression |
| current API/setup/trace/plans/tasks/reports | Bich | Current policy, staged upgrade and observed evidence; historical reports preserved |

No new business endpoints or UC08 CRUD. Existing assignedRoles/activeRoles/defaultActiveRoles
array fields stay for wire compatibility with cardinality one, identical singleton.
Keep existing saved default table to avoid unnecessary schema churn; no selection or
switch behavior remains. Current identity uses assigned role, never URL as authority.

## Data and migration procedure

V1-V4 immutable. Separate V5 preparation from V6 enforcement permits audited remediation
without rewriting history. V6 preflight reports numeric conflicting IDs and aborts
without choosing roles. Do not start application auto-upgrade on unresolved review DB.
After explicit authorization, target V5, lock scoped accounts/recheck expected state
and version, record original/new roles/defaults/state/version and owner reference,
apply approved singleton or reset to NOT_SELECTED, increment version and delete stale
restricted contexts, commit atomically, recheck then apply V6. Preserve IDs, hashes,
AccountStatus and Manager audit. Resolutions remain pending until actual owner answer.

## Verification and stop

JDK17 Maven spotless/verify, frontend npm ci/check, real PostgreSQL fresh + V4 upgrade
and rollback/preflight/remediation tests. Existing ADMIN/password/Google/Manager and
CSRF regressions remain. Browser radio exclusivity, no role switches, username/role
header desktop/mobile, protected alternate-role route denials. Apply review upgrade
only after authorized remediation; otherwise finish independent implementation/test
work and clearly report pending IDs and unperformed review migration. No full UC DONE,
live Google, refresh/Remember Me/logout, commit/push/merge or academic edit claimed.

## Recovery checkpoint - 2026-11-25

Owner resume attachment e9056ecb confirms the current scope. Actual recovery found
only this single-role plan and an ignored before-file snapshot from the interrupted
attempt; no single-role runtime changes or V5/V6 yet. Prior revision code/tests remain
intact (historical70/49 counts, not new results). Docker daemon is initially stopped;
re-establish local Docker before new PostgreSQL/browser verification. Last observed
conflicting IDs10,14,15,16 remain unapproved for remediation until owner decides.

## Explicit legacy resolution - 2026-11-25

Owner answered the remediation question: delete exactly accounts10,14,15,16 and
register again later. This supersedes the earlier pending keep/reset choice for
these four IDs only. Read-only preflight rechecked all four ACTIVE/COMPLETED,
version1, BARISTA+TRAINER, zero Manager audit references and zero legacy grants.
Use a bounded transaction with row locks/state/version/role guards, return numeric
IDs only and record this authorization. Other accounts and all migration history
remain preserved. The generic audited keep/reset operator script remains a safe
path for other environments, not the selected live action here. Apply V5/V6 only
after authorized deletion and a zero-conflict preflight. No new review database
is necessary; build-only temporary image project can be reused as cache.

## Execution checkpoint

Owner-approved scoped deletion committed for exactly10,14,15,16; no multi-role
conflicts remain. Existing review database applied V5(2056508622)/V6(1136320066),
V1-V4 unchanged; old brewskill remains V1. Final local quality gates72backend and
52frontend tests passed. No additional database or review-stack volume was created.
