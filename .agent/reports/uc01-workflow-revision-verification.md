# UC-01 workflow revision - implementation and verification

Date:2026-11-24 Asia/Saigon. Owner:Vo Nguyen Ngoc Bich. Reviewer:Tran Nguyen Minh
Cuong pending. Branch:feature/uc01-authentication, uncommitted on baseline7656258.
Authority: owner attachment55054012, Phases A-E, supersedes prior conflicting
registration/password/role/Google decisions. Prior coordination waiver remains.
No commit/push/PR/merge, full UC DONE or production/live-Google acceptance claimed.
Original academic PDF/UML and other-member business modules unchanged.

[Plan](../plans/uc01-workflow-revision-plan.md), [contracts](../../docs/api/uc01-authentication.md),
[traceability](../../docs/traceability/uc01-workflow-revision.md),
[manual guide](../../docs/testing/uc01-workflow-manual.md),
[incremental file manifest](uc01-workflow-revision-changes.md).
Historical [Slice1](uc01-slice1-verification.md) and [Slice1.5](uc01-slice15-verification.md)
are retained unchanged, with their actual dated behavior/test counts.

## Implemented workflow

A: removed custom email verification runtime, SMTP starter/configuration/Mailpit service,
verify/resend DTOs/entity/repository/mail adapter/page. Registration retains validation,
BCrypt12, strict DTOs, uniqueness/race handling, CSRF, independent durable registration
budget and Nginx IP throttling. Creates ACTIVE, zero assigned/default roles,
NOT_SELECTED, no token/automatic login, returns201 and UI redirects Sign In.
Email is unproven profile/contact/login information, never privileged linking proof.

Final creation password policy:8+ Unicode code points, <=72 UTF8 bytes, no Unicode
White_Space plus U+FEFF, no normalization/trimming/composition constraints. All explicit
whitespace code points, malformed surrogates and UTF8 boundaries tested in Java/JS.
Existing old whitespace hashes remain accepted on Sign In. New development ADMIN
provisioning uses the same creation policy; existing matching accounts stay unchanged.

B: shared completion checks authoritative AccountStatus, onboarding state and saved
roles. NOT_SELECTED produces five-minute32-byte restricted challenge, SHA256 only,
user/version/purpose bound, memory-only browser header. User lock/reload/recheck and
one-use consumption with transition/version flush are atomic. BARISTA, TRAINER or
both persist assigned/default roles and complete; public ADMIN and incompatible
MANAGER combinations rejected. Subsequent Sign In loads valid nonempty saved subset.
Both roles can be active; navigation opens either authorized area without granting
new permissions or introducing a role-switch API. Business-scope checks still belong
to future module owners.

C: MANAGER selection creates one persistent PENDING request, no role/JWT, restricted
pending page. ADMIN-only bounded pending list and approve/reject interface inside
existing ADMIN workspace; no generic UC08 CRUD. Requester row serializes decisions;
ADMIN identity reloaded/checked. Review audit FK/time/reason persists. Approval grants
only MANAGER/default and COMPLETED; rejection restores NOT_SELECTED with audit, no
BARISTA fallback. Both invalidate old contexts. Fresh identity authentication required
before any privileged completion; repeated pending login does not insert duplicates.

D: real Spring OAuth2 Client/OIDC configuration for Google, stable sub association,
verified email/sub/issuer validation, strict no matching-email auto-link. Dedicated
transient-session chain uses framework state/nonce/S256 PKCE; no general persisted
SecurityContext. Cookie handoff60s, SHA256-only/purpose/version/identity bound,
HttpOnly/SameSiteLax, fixed callback frontend redirect, POST+CSRF exchange and replay
protection. Provider clients/session cleared on callback. No access tokens in URLs or
localStorage. Query-redacted gateway callback access logging; callback error log
suppressed to avoid upstream request/code leakage. No real credentials committed.

E: reviewed role/default/database invariants, DTO boundaries, version invalidation,
restricted/privileged separation, legacy/fresh migration and shared UI regressions.
Java controllers depend only on service interfaces/DTOs. State transitions belong to
User, completion shared by both methods; SMTP/verification dead code removed. No
new frontend dependency/state library, custom cryptography or custom OAuth protocol.

## Database and data preservation

Read live histories before coding: review V1,V2,V3 successful with checksums
-1798850963/-869936802/-1307840543; old brewskill V1 only. All three SQL files unchanged.
V4 forward-only removes verification-only columns/table, keeps auth_request_limits,
legacy auth_grants and identity fields/status/hash/version/roles. Copies legacy valid
roles to user_default_roles and marks COMPLETED, including formerly PENDING email
accounts. Existing LOCKED/INACTIVE never unlocked/reactivated. Zero-role accounts
remain NOT_SELECTED. Adds manager_role_requests and identity_contexts with FKs,
partial pending uniqueness, per-user/purpose context uniqueness, expiry indexes and
deferred role/default/state constraints, including validation of migrated sets.

Fresh Testcontainers database and V3-upgrade schema tests preserve IDs/usernames/
emails/hashes/AccountStatus/roles/authorization versions/checksums, including ADMIN,
BARISTA, pending-email, locked/inactive and role-free legacy cases. Tests own only
disposable test schemas. No volume reset, Flyway repair/clean or old-stack upgrade.

Automatic approval review rejected an optional export of existing email/password hashes
and then a derived fingerprint. Neither command executed. Those optional live credential
comparisons were abandoned; no workaround/export performed. Preservation evidence
uses migration SQL, synthetic legacy upgrade tests and actual existing ADMIN login.
No credential/hash dump or new fingerprint artifact is claimed.

## Actual commands and results

Environment:Windows PowerShell, JDK17.0.12, Boot3.5.14, PostgreSQL17.11 Testcontainers,
Docker Desktop/Linux containers, Node/npm, headless Edge. Local logs/scripts remain
ignored under work/uc01-revision; no hosted CI result inferred.

| Check | Observed result |
|---|---|
| Focused core Maven tests |33 passed,0 failures/errors/skips |
| Focused ManagerApprovalIntegrationTest |6 passed,0 failures/errors/skips |
| Final `./mvnw.cmd --batch-mode spotless:apply verify` |70 passed,0 failures/errors/skips; Spotless/ArchUnit/JaCoCo/package passed |
| GoogleOAuthIntegrationTest |7 passed using real RSA-signed local provider/JWKS/token/UserInfo; state/nonce/PKCE/callback/handoff/shared outcomes |
| OnboardingMigrationTest | Fresh context plus V3 upgrade/preservation/constraints passed |
| `npm ci` | Existing lock installed; inherited moderate dev-tool advisories remain |
| Final `npm run check` | Lint0 warnings,6files/49tests passed, production build succeeded |
| Compose config/build | Configuration validated; backend/frontend builds succeeded; final review upgrade/browser checks recorded below |
| Final file/document/launcher checks |52 created,58 modified,10 obsolete files removed;222 local Markdown links valid;16 historical artifacts protected; native launcher syntax and git diff --check passed; index untouched |

Initial focused runs exposed test import ambiguity, malformed-subject provider
handling before Spring authorized-client storage, a JSX replacement typo, React lint
async-effect pattern and a responsive test locator after navigation-label changes.
They were corrected; no test disabled, negative case weakened or success fabricated.
The password boundary source is explicit instead of lint-suppressed control regex.

## Live review environment and UI evidence

Final review config/build/up succeeded with existing volume. Nginx syntax passed.
Review Flyway V1/V2/V3 unchanged, V4 checksum517140516 successful. Old brewskill
history still V1 checksum-1798850963; no old-stack write. Review backend/frontend/
gateway/postgres healthy; obsolete Mailpit container stopped, no volume deleted.

Real Edge/Playwright through gateway18080 passed:

- UI Sign Up ->Sign In notice without automatic login ->restricted role selection.
- BARISTA+TRAINER persists; both workspace links work; subsequent username/email
  Sign In enters directly using saved defaults.
- Mobile exclusive MANAGER selection ->pending, no business token/me access.
- Existing ADMIN username/email credentials work; ADMIN UI lists and approves;
  stale pending status cannot promote, new Sign In gets MANAGER.
- ADMIN rejection reason appears after fresh candidate Sign In; stale context401;
  new TRAINER selection succeeds. Actual non-ADMIN approval API403.
- Real review-backend restart retains exact pending request ID; no duplicate;
  original ADMIN still signs in and can approve, next Manager login succeeds.
- No password/token browser storage, page errors or desktop/mobile overflow.

Synthetic test data only, no raw passwords/tokens in images:

- [Sign Up desktop](evidence/uc01-revision-signup-desktop.png)
- [Sign Up mobile](evidence/uc01-revision-signup-mobile.png)
- [Sign In desktop](evidence/uc01-revision-signin-desktop.png)
- [Choose Role desktop](evidence/uc01-revision-roles-desktop.png)
- [Choose Role mobile](evidence/uc01-revision-roles-mobile.png)
- [Combined workspace desktop](evidence/uc01-revision-combined-desktop.png)
- [Combined workspace mobile](evidence/uc01-revision-combined-mobile.png)
- [Pending mobile](evidence/uc01-revision-pending-mobile.png)
- [Manager mobile after new login](evidence/uc01-revision-manager-mobile.png)
- [ADMIN request review](evidence/uc01-revision-admin-requests-desktop.png)
- [Rejected request feedback](evidence/uc01-revision-rejected-desktop.png)

Visual inspection confirmed shared controls, spacing, readable pending/rejection
feedback, Manager decision actions and compatible-role navigation. Historical
screenshots/report files were preserved byte-for-byte. Final visual review moved
combined-role links from the crowded mobile account bar to an accessible navigation
row at the start of the content; final frontend check/build and desktop/mobile
images were rerun for that layout correction.

## Remaining limitations and stop

Live Google consent/account login is unverified without configured real credentials.
Provider-simulated signed integration is not production OAuth readiness. Deployment
HTTPS/Secure cookies, real origin/Google allowlist, APM callback redaction and signing-key
operations require separate operational verification. Google disabled by default with
clear UI notice; enabled missing client credentials fails configuration safely.

Short-lived JWT only, memory-only sign-in; reload/expiry requires authentication.
Clear sign-in is client memory cleanup, not server logout/revocation. Refresh rotation,
Remember Me/server logout deferred. Existing login brute-force/credential-stuffing
and compromised-password screening limitations remain; registration throttling retained.
Restricted contexts support one outstanding context per user/purpose (new login
supersedes older). No role-management/linking/recovery/switching workflow added.
Manager pending list is50/page, no generic user-management expansion. Business
workspace data remains foundation samples and business APIs remain denied until UCs.
Inherited moderate frontend dev-tool advisories were not force-upgraded.

UC01-P IN_REVIEW, UC01-I IN_PROGRESS, UC01-V full acceptance TODO. Human review,
academic reconciliation, hosted CI and merge gates remain. Stop after Phases A-E;
no later session-management slice or unrelated UC started.
