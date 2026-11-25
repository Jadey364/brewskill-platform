# UC-01 single-role upgrade and explicit legacy remediation

Authority:owner single-role decision30560664 and resume e9056ecb. Current role-free
registration, Manager approval and Google are preserved. No automatic role selection
for an existing multi-role account is authorized by those prompts.

## Preflight and exact blocker

Read only IDs/status/version/role arrays; do not export email/password hashes/tokens:

```sql
SELECT u.id,u.status,u.authorization_version,array_agg(r.role ORDER BY r.role) AS roles
FROM users u JOIN user_roles r ON r.user_id=u.id
GROUP BY u.id HAVING count(*)>1 ORDER BY u.id;
```

On recovery2026-11-25, the existing brewskill-uc01-verification review database contains
IDs10,14,15,16, all ACTIVE/COMPLETED, version1, assigned BARISTA+TRAINER. These are
numeric IDs only, not an invitation to assume the same values in another environment.
Old brewskill database has not been upgraded or altered. Re-read preflight at execution.

Get explicit owner resolution per ID: keep BARISTA, keep TRAINER, or return to
NOT_SELECTED for the user to choose one role again. Never guess, delete the account,
change AccountStatus/password, or silently discard role history. The owner subsequently explicitly authorized deletion of exactly these four
review accounts, with fresh Sign Up later. Before execution, all four were rechecked
at version1 with zero Manager audit references and zero legacy grants. A guarded,
scoped transaction deletes only those approved IDs; no other account or historical
migration changes. Actual deletion/upgrade outcomes are recorded in the report.
The keep/reset script below is an alternative for future environments that need
to preserve conflicting accounts, not an implicit authorization to run it elsewhere.

## Staged forward migration

V1-V4 immutable. V5 makes email nullable and adds role_policy_remediations audit only;
it does not choose a role or enforce the stricter constraint. V6 refuses unresolved
multi-role IDs before changing constraints; after remediation it enforces at most
one assigned/default row per user and exactly one matching singleton for COMPLETED.
Zero roles are valid only in NOT_SELECTED/PENDING_APPROVAL.

Plan a maintenance window and stop application writers for the intended environment.
Use the reviewed migration tooling with Flyway target5 first (for the Spring backend,
SPRING_FLYWAY_TARGET=5 via a temporary private Compose override). Do not point an
unreviewed upgrade at the old/shared database. Never use repair/clean, edit an applied
migration or delete a volume to bypass a failed preflight.

After explicit authorization and V5, use the operator-only
[transaction script](../../scripts/Resolve-LegacyRoles.sql) via psql, with ON_ERROR_STOP=1,
resolution_json and authorization_reference variables supplied privately. The JSON
shape is [{"userId":123,"expectedVersion":7,"role":"BARISTA"}]; null role means an
explicit reset to first-time onboarding. This sample is not an approved live mapping.
Record the actual owner decision/reference in authorization_reference (max500 chars).
Do not include credentials or unnecessary personal data in this reference.

The script locks rows in ID order, requires the exact current version, COMPLETED
state and legacy BARISTA+TRAINER set, audits original/default/resolved roles and
states/version/reference/timestamp, then applies only that decision. Version increases
by one and restricted contexts are deleted. IDs/usernames/email/password/status and
Manager review audit remain intact. Any invalid entry rolls back the entire batch.
ADMIN/MANAGER grants are explicitly forbidden by this remediation tool. It is not a
public API or UC08 implementation. Do not run without the owner-approved ID mapping.

Re-read role preflight and audit records. With zero conflicts, remove target5 and
run normal V6 migration, validate checksums and login regression. Existing singleton
accounts require no change. Restrictive app policy rejects unresolved multi-role
identities and old multi-role JWTs; it never maps them to an arbitrary singleton.
After a reset, users sign in afresh and complete onboarding. A retained-role account
signs in directly; all old version-bound credentials are stale.

## Verification evidence

SingleRoleMigrationTest provisions a disposable V4 PostgreSQL schema with genuine
legacy multi-role states. It proves V6 preflight failure preserves assignments,
wrong-version batch rollback, explicit retain-role/reset decisions, audit preservation,
status/hash/ID preservation and new constraints. These are synthetic tests, not
permission to mutate existing review accounts. Current results and any live upgrade
remain separately recorded in the single-role verification report.
