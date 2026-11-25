# UC-01 final single-role implementation - recovery and verification

Date:2026-11-25 Asia/Saigon. Owner:Bich; other-member reviewer:Cuong pending.
Branch feature/uc01-authentication; existing uncommitted work preserved. Authority:
owner single-role attachment30560664, resume e9056ecb and explicit later deletion
answer for IDs10,14,15,16. No commits/PR/push/merge/full UC acceptance claimed.
Original academic PDF/UML and other-member business modules unchanged.

[Plan](../plans/uc01-single-role-plan.md), [current contract](../../docs/api/uc01-authentication.md),
[remediation guide](../../docs/development/SINGLE_ROLE_REMEDIATION.md),
[file changes](uc01-single-role-changes.md), [trace](../../docs/traceability/uc01-single-role.md).
Historical Slice1/1.5 and workflow-revision reports/images are retained unchanged.

## Recovery findings

Recovered actual repository at D:/HocTap/POSE/brewskill-platform on expected branch,
with staged index empty and earlier authentication changes unstaged/untracked.
The interrupted single-role attempt had written only a focused plan and ignored
before-file snapshot. Runtime still accepted BARISTA+TRAINER, checkbox onboarding,
combined navigation and mandatory email. V1-V4 existed; no V5/V6 yet. Historical
70backend/49frontend report was not treated as current proof. Docker initially stopped;
started Docker Desktop hidden to restore local test infrastructure.

Preserved password/JWT/CSRF/registration budgets, no-email-verification behavior,
shared onboarding completion, Google OIDC state/nonce/PKCE/handoff and Manager approval.

## Implemented changes

RolePolicy and HTTP DTO now require a singleton. Empty assigned/default sets remain
legitimate only in NOT_SELECTED/PENDING_APPROVAL. COMPLETED requires exactly one
assigned role, identical active/default singleton. JWT claims accept exactly one
role; converter checks authoritative status/onboarding/version and matching singleton
assigned/default roles. Old multi-role claims fail, no arbitrary role chosen.
Manager only granted by existing ADMIN decision; ADMIN exclusive/non-public.
No new switching endpoint, user-management feature or security bypass.

Native radio onboarding allows exactly one of Barista/Trainer/Manager. No multi-select
checkbox, workspace role buttons or role dropdown. Global header shows username and
noninteractive role label (Google name fallback); role stays visible on mobile while
long username can ellipsize. Existing sidebar/dashboard/route guards use the confirmed
single-role identity. Foundation business APIs remain denied until their UCs exist.

Optional email accepts omitted/null/blank as SQL NULL, validates a supplied nonblank
value and preserves non-null uniqueness. Explicit JPQL uniqueness query avoids
Spring derived null-email IS NULL matching every username-only account. No fabricated
address, SMTP or verification. Minimum8 Unicode/no-whitespace/72-byte password policy
and old stored-hash sign-in behavior retained. Manager request views also include
username so ADMIN can distinguish requesters with no email.

## Migrations and controlled remediation

V1-V4 unchanged checksums:-1798850963/-869936802/-1307840543/517140516.
V5 optional email and role_policy_remediations audit prepares a safe operator path,
without choosing an existing role. V6 preflight aborts on unresolved multi-role IDs;
then adds one-row-per-user uniqueness and replaces deferred role validation with
exact-one completed / zero incomplete invariants. No historic migration rewritten.

Operator Resolve-LegacyRoles.sql supports explicit keep-Barista/keep-Trainer or
reset-to-onboarding mappings, locks users, requires expected version and eligible old
state, audits before/after roles/defaults/state/version/authorization, invalidates
contexts and rolls back entire batch on conflict. It cannot grant Manager/Admin.
This generic procedure was exercised only on synthetic disposable data; the owner
chose deletion for the four live review conflicts instead.

Live read-only preflight identified IDs10,14,15,16, ACTIVE/COMPLETED version1,
BARISTA+TRAINER, zero Manager audit references and zero legacy grants. Owner explicitly
requested deleting all four and signing up anew later. A scoped guarded transaction
was prepared to recheck all those properties, delete exactly those IDs and check the
account count difference. No emails/hashes/tokens exported. No other account is
included in this authorization. Actual execution/upgrade evidence is appended below.

## Test evidence

Local JDK17, PostgreSQL17.11 Testcontainers, Docker Desktop, npm/Vitest and headless
Edge. Logs/scripts remain ignored under work/uc01-single-role. No hosted CI claim.

- npm ci:245packages from existing lockfile;3 inherited moderate dev-tool advisories.
- Initial frontend check:52 tests/6files passed, lint and production build passed.
- First full Maven run:72tests, one test-fixture error (manual legacy IDs did not
  advance its disposable sequence). Corrected fixture sequence setup; no production
  data/schema fix or test disabling. Final rerun recorded below.
- SingleRoleMigrationTest verifies blocked V4->V6 upgrade leaves roles intact,
  explicit keep/reset remediation with version/audit preservation, wrong-version
  batch rollback, optional-null-email persistence and strict constraints.
- Registration tests cover missing/null/blank optional email, repeated username-only
  accounts, supplied-email validation/uniqueness, hashing/password/CSRF/budgets/races.
- Exhaustive domain role subsets, HTTP multi-role/Admin rejection, single-role JWT/me,
  stale version and protected/API denials; Google signed-provider and Manager review
  suites retained and adapted to singleton policy.

## Clean Code/security assessment and limits

One role policy remains authoritative across domain/authentication/onboarding/Google.
Controllers still use service interfaces and DTOs; no entity leakage. Wire-compatible
role arrays remain solely as singleton fields, not a multi-role activation mechanism.
Existing default-role table retained to avoid unnecessary schema churn; strict DB
invariants prevent drift. Native radios reuse existing controls/styles/tokens.
No dependencies or generic role-grant API introduced. Migration audit/operator script
is maintenance-only and requires explicit authorization, not an application endpoint.

Live Google remains unverified; signed simulated provider regression is separate.
No refresh/Remember Me/server logout, production HTTPS/key-operation checks, hosted
CI, human review/merge or academic reconciliation. Login throttling and compromised-
password screening are not added; registration rate budgets remain. Other business
screens are fixture previews, not implemented modules. UC remains IN_PROGRESS.

## Manual review

Use current review http://127.0.0.1:18080 after confirmed deployment below; old8080
stack is preserved. Register with no email,8+ Unicode/no-whitespace password; Sign In
using username; choose one radio ->workspace. Repeat Sign In must skip role selection.
Try supplied email and invalid/duplicate email. BARISTA+TRAINER HTTP request must400.
Direct other-role workspace must deny. Header must show username and passive role,
without switch controls. MANAGER ->pending; separate existing ADMIN login can
approve/reject; candidate signs in afresh after decision. Google setup remains in
its existing guide. The four approved deleted accounts can be replaced via Sign Up.

## Observed final quality gates and live deletion/upgrade

Final `./mvnw.cmd --batch-mode spotless:apply verify`:72 tests,0failures/errors/skips,
Spotless/ArchUnit/JaCoCo/package success. Final `npm run check`:52 tests/6files, lint
zero warnings and production build passed. Compose config/build succeeded.

Owner-approved deletion transaction returned exactly IDs10,14,15,16, DELETE4 and
COMMIT. Zero such IDs remain; zero multi-role accounts remained before upgrade.
The first guard attempt aborted before deletion on a PostgreSQL array-type comparison;
casting role values to TEXT corrected the guard and the same authorized transaction
then committed. No partial deletion, password export, reset, volume removal or broad
cleanup. No Manager audit/grant record referenced these four accounts at preflight.

Review database successfully upgraded V4->V5->V6 in place, preserving original volume
and existing ADMIN. New checksums V5=2056508622, V6=1136320066; V1-V4 unchanged.
Old brewskill database still V1=-1798850963. Browser/workspace runtime bundle was
rediscovered after desktop runtime update; no frontend dependency added for automation.

## Real gateway/browser regression

Actual desktop/mobile Edge run passed role-free no-email Sign Up ->Sign In ->radio
onboarding ->BARISTA, explicit multi-role/Admin payload400, singleton signed JWT,
subsequent saved-role Sign In and direct other-role route/API denial. MANAGER pending
has no business token; existing ADMIN UI approves/rejects, fresh candidate Sign In
gets only approved role or rejection feedback. Rejected candidate completes TRAINER;
non-ADMIN actual approval API403. Real backend restart preserves pending request ID;
existing ADMIN credentials still work. No browser credential storage or page errors.

Visual review found mobile header clipping when account label wrapped above the
Clear sign-in button. Scoped responsive styling keeps the passive role label visible,
ellipsizes only the username and hides redundant mobile breadcrumb text. Final
frontend check and fresh320/390 header screenshots rerun after the fix; no backend
change or broader test repetition needed.

Synthetic evidence, no passwords/tokens rendered:

- [Sign Up desktop](evidence/uc01-single-role-signup-desktop.png)
- [Sign Up mobile](evidence/uc01-single-role-signup-mobile.png)
- [Radio role selection desktop](evidence/uc01-single-role-roles-desktop.png)
- [Radio role selection mobile](evidence/uc01-single-role-roles-mobile.png)
- [Single Barista workspace](evidence/uc01-single-role-barista-desktop.png)
- [Manager pending mobile](evidence/uc01-single-role-pending-mobile.png)
- [ADMIN decisions](evidence/uc01-single-role-admin-requests-desktop.png)
- [Rejection feedback](evidence/uc01-single-role-rejected-desktop.png)
- [Manager mobile](evidence/uc01-single-role-manager-mobile.png)
- [Trainer mobile](evidence/uc01-single-role-trainer-mobile.png)
- [Administrator mobile](evidence/uc01-single-role-admin-mobile.png)

Final UI rerun passed optional email supplied as well as prior omitted-email flow,
and Administrator/Trainer/Manager passive headers at320/390px without clipping or
switching controls. Final visual inspection confirmed the corrected labels. All four
review services healthy; Nginx syntax passed; actual query found0 completed accounts
with an assigned-role count other than one. Flyway V1-V6 all successful.

Final scope audit:21 files created,43 modified,0 removed relative to interrupted-task
snapshot;157 local Markdown links valid,30 historical artifacts/migrations protected
byte-for-byte. Git diff --check passed, staged index untouched, expected feature branch
preserved. No unrelated business module edits or new dependency changes.

STOP for owner review. UC01-P IN_REVIEW; UC01-I IN_PROGRESS; full UC01-V acceptance
TODO. Later refresh/Remember Me/server logout remains deferred.
