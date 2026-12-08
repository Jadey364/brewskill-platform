# Professional local demo dataset

Status: IN_REVIEW / 2026-12-08. Branch: `chore/demo-data`, base main144c180.
Owner authorization: current repository-wide dataset request and explicit approval
to preserve all immutable audit records as system-history exceptions.

## Scope and ownership

Use `scripts/Prepare-DemoData.ps1`, `scripts/demo/`, `docs/demo/` and narrow dashboard
read bindings. DashboardPage/service reuse existing authorized APIs in the approved
layout; adapt its route assertion and add read-composition tests. No new contracts,
backend logic, route, schema, migration, security or automated fixture changes.
Bich owns Identity/Competency/Training/shared UI; Cuong owns Practice/Assessment/
Analytics/Recommendation/Certification/storage. The owner authorizes scoped data
preparation across these modules; other-member source review remains pending.
Requirements, current UC API/design contracts and implemented services govern the
dataset; no new UC, academic diagram or acceptance claim is introduced.

## Safety and contracts

Canonical Compose project `brewskill` only, localhost8080, existing PostgreSQL17
database `brewskill` and existing named media volumes. Resolve exact protected
accounts (IDs2/3/13 observed, never hardcode as deletion authority). Verify the only
ADMIN is admin123. Preserve protected profile/security values, OAuth and roles;
normal administrator login telemetry may advance through its existing workflow.
Audit has no FK to users: actor/target snapshots survive account deletion. Keep all
audit rows byte-exact, all triggers/FKs and sequence high-water marks.
Before deletes: custom-format DB dump, media tar backups, hashes and a complete
archive read/decompression with pg_restore. No other database is touched. No volume or
schema reset. Atomic DELETE cleanup in FK order; never TRUNCATE/disable triggers.
Delete only recorded obsolete media keys after commit, preserving retained avatars
and unrelated files. API writes use authenticated roles, existing password encoder,
onboarding/manager approvals, file storage and score/certification services.

## Research, coverage and limits

Original rubrics use verified SCA/WCR/manufacturer sources with source IDs recorded
in the manifest and source register. Internal 0-100 rubric bands/80 threshold are
BrewSkill policies, not SCA/WCC certification. Licensed photos are unchanged,
attributed in evidence notes, and explicitly illustrative rather than actual named
performance. No fake video or undocumented brewing parameter. Existing workflows
do not expose historical event dates; use genuine same-day coaching rounds rather
than backdating immutable events. Dashboard metrics use available real read models;
missing total-user/task contracts are reported without inventing values.

## Verification

Preview by default; Apply requires exact destructive confirmation. Rerun verifies
an existing complete manifest or requires explicit replacement, never duplicates.
Validate protected identity fingerprints/audit/Flyway, FK integrity, unique ADMIN,
new-account login, role-scoped APIs/media, real derived scores/progress/eligibility,
restoration, lint/build and relevant tests. Record counts, sources, credentials and
restoration in the local demo guide. Leave every source change unstaged/uncommitted.
