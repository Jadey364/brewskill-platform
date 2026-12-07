# UC-01 Authentication and Account Management enhancement

Date: 2026-12-04 (Asia/Saigon). Tasks: UC01-ENH-P IN_PROGRESS,
UC01-ENH-UX IN_PROGRESS; UC01-ENH-SESSION/EMAIL/RECOVERY BLOCKED pending coordination.
Approved UC: Authenticate User; [official allocation](../../docs/TEAM_ASSIGNMENTS.md).
Responsible member (complete vertical slice): Vo Nguyen Ngoc Bich.
Other-member PR reviewer and consumer representative: Tran Nguyen Minh Cuong.
Existing branch: `feature/uc01-authentication`; baseline `921c55fc6efcaaf4ce9518fd7ba498b9f5f2024e`.
No new branch/worktree, commit, push, PR or feature-to-main merge is authorized.

### Owner authorization received in this chat

The owner approved the shared paths/contracts/configuration in this plan, with
Cuong review required before merge, and explicitly directed using V12 now.
This supersedes the pending pre-coding shared-scope and reservation gates below.
V12 may be renumbered only while demonstrably unshared/unapplied; after application
it is immutable and any collision requires a reviewed forward-only resolution.
The current source has V1-V11; canonical history is V1-V10. Public unauthenticated
GitHub PR API returned 404 and gh is unavailable, so open-PR inspection remains
unverified rather than assumed empty. No other-member business edits are approved.
Baseline: Maven verify 224 tests (zero failures/errors/skips), frontend check 185
tests/15 files plus lint/build pass; npm ci reports six inherited advisories.
Canonical read-only health is UP; 18 accounts/4 emails, no email verification columns.

## Approved sources and scope

Authority: owner's attached **BrewSkill — UC01 Authentication & Account Management
Enhancement**, supplied 2026-12-04. It approves incremental implementation of Groups
A-H and six slices, preserving existing functionality. It expressly requires approval
before shared-contract/infrastructure changes and migration reservation. The dated
2026-11-24 waiver in older plans does not waive these new requirements.

Read root and `.agent/AGENTS.md`, official assignments, project context/tasks/design,
all five applicable rules, Git workflow, UI system, feature-plan template, existing
UC01 plans/reports, identity/auth module READMEs, actual implementation, API/trace
and design-source indices. Academic sources: FR-01 p5, NFR-01 p6, UC01 p8-9,
User p18; original PDF/UML stay unchanged. Full external Sequence/Class alignment
remains unavailable; the following is a proposed implementation design, not a claim
to reproduce inaccessible academic diagrams.

Approved product decisions supersede conflicting historical artifacts:

| Historical/current behavior | Superseding decision |
|---|---|
| Older multiple-role requirements | Preserve exactly one approved role and existing onboarding/Manager approval |
| V3 registration verification, removed by V4 | No mandatory registration email or verification; OTP belongs to optional account security |
| Current profile directly changes a login email | New trusted email requires ownership verification; keep old trusted email until success |
| Existing emails have no surviving verification provenance | Never mark all legacy emails verified; preserve access while requiring explicit verification for recovery |
| Access-only, memory-only sign-in; local Sign Out | Rotating HttpOnly refresh session, startup restoration and backend logout after coordination |
| Historical isolated demo on 18080 | Use existing canonical project `brewskill` on localhost:8080 only |
| Older cross-member waiver | Current explicit shared-contract and migration approval gates apply |

Exclusions: other UCs' business work, Google linking/unlinking/automatic merging,
Google-only local-password creation, device/session UI, activity history, role-policy
changes, academic report rewrite, dependency upgrades and repository-wide cleanup.

## Source audit and classification

These are source observations; existing historical passing reports are not new runtime
acceptance. Baseline and final results belong in the [verification report](../reports/uc01-account-enhancement-verification.md).

| Sub-functions | Previous status | Evidence / required work |
|---|---|---|
| Username sign-in; email sign-in | Implemented, email trust requires improvement | AuthenticationServiceImpl canonical lookup + BCrypt; no verification provenance |
| Invalid/empty credentials; locked/inactive account rejection | Implemented | LoginRequest, PasswordPolicy, AuthenticationServiceImpl + converter |
| Continue with Google; Google registration | Implemented, live acceptance unverified | Spring OIDC, stable subject, verified provider email, state/nonce/PKCE, one-use handoff; no auto-merge |
| Role dashboard redirect | Implemented | LoginPage, authNavigation, ProtectedRoute, WorkspacePage |
| Login Show/Hide Password | Missing | LoginPage has fixed password input |
| Remember Me; persistence across reload/browser restart | Missing / coordination blocked | AuthProvider only has in-memory access/restricted state |
| Automatic access refresh; concurrent refresh; expiration notice | Missing / coordination blocked | Existing timer/401 clears state; no refresh service or server endpoint |
| Secure backend logout; current-session revocation; replay detection | Missing / coordination blocked | SharedUserMenu clears memory; auth_grants is historical, unused |
| Username validation; uniqueness | Implemented | RegistrationRequest, service precheck and DB unique constraint including races |
| Password validation; confirmation | Implemented | Same Unicode-aware 8-code-point/no-whitespace/72-UTF8-byte policy on both sides |
| Registration Show/Hide Password | Implemented | Existing toggle preserved |
| Password strength indicator | Missing | Add advisory feedback without changing acceptance policy |
| Registration field errors; loading/success; duplicate-submit prevention | Implemented, stale errors require improvement | Existing errors/loading/navigation; clear errors as fields change; verify pending submissions |
| Registration without email or verification | Implemented | Optional nullable email; ACTIVE role-free account; explicit login then onboarding |
| Link Email; send OTP; verify OTP; resend OTP | Missing / coordination blocked | No active email sender/OTP table/status; V3 verification implementation was removed |
| Change linked email; remove linked email; verification status | Missing / coordination blocked | Existing direct profile email update must be superseded coherently |
| Email availability/normalization/concurrent uniqueness | Partially implemented | Lowercase/strip in DTOs, unique users.email; Google normalization differs; no pending verification binding |
| Sensitive reauthentication; safe Google-only email management | Missing / coordination blocked | Require current password for local users; proposed fresh subject-bound Google handoff for Google-only users |
| Forgot Password; request/reset OTP; resend | Missing / coordination blocked | No recovery service/routes/UI/email integration |
| OTP invalid/expired/reused/mismatched-purpose handling | Missing / coordination blocked | Existing IdentityContexts provides opaque purpose/version contexts, not low-entropy OTP protection |
| Restricted reset authorization; expiry/single use; reset confirmation | Missing / coordination blocked | Separate restricted authorization, never business bearer or email-only reset |
| Reset password; revoke sessions; preserve lock/status | Missing / coordination blocked | Reuse BCrypt/password policy; no unlock or Google-only password creation |
| Access JWT and expiration | Implemented | External RSA keys, strict issuer/audience/type/version/singleton roles, configurable default 5m |
| Refresh token/cookie rotation and normal/remember lifetime | Missing / coordination blocked | Proposed configurable absolute 24h/30d, HttpOnly SameSite=Lax, /api/auth cookie, Secure outside HTTP loopback |
| Password/status/role revocation | Access revocation implemented; session extension missing | User @Version and per-request authoritative converter; session generation must also reject stale families |
| CSRF | Implemented, extension requires coordination | Exact credential CSRF chain separate from bearer resources |
| View/edit profile; avatar upload/remove; current role | Implemented | ProfileService/IdentityMapper, own-only protected APIs, private validated avatar lifecycle |
| Change password | Implemented, UX improvements needed | Current-password validation, BCrypt, version invalidation and re-login |
| Personal Information / Account Security layout | Partially implemented | Extend existing cards, preserve current shell; recovery UI waits for working provider |
| Initial role choice; Manager request/status/rejection/resubmission | Implemented | OnboardingServiceImpl, ManagerApprovalServiceImpl, existing radio UI and restricted contexts |
| Onboarding status errors | Implemented, wording improvement | Preserve policy; replace obsolete plural role guidance |
| Registration rate limiting | Implemented | Durable hashed auth_request_limits buckets, independent transaction, Retry-After |
| Login throttling | Missing | Reuse durable budget algorithm after peer/config contract approval |
| OTP request/attempt/reset/linking limits; enumeration defenses | Missing / coordination blocked | One cohesive purpose/recipient-bound OTP mechanism, generic public recovery responses |
| Authorization and safe errors | Implemented, regression required | Existing current state/version/role checks, envelopes; separate inherited consumer gaps below |

## Git synchronization and existing compatibility

Initial main was clean and equaled origin/main. Fetch completed successfully.
`feature/uc01-authentication` existed at 7656258 and was an ancestor of main;
`feature/uc01` tracked origin/feature/uc01-authentication at e2e22ce. The latter
history is already in main. Safely fast-forwarded the requested existing branch
to 921c55f; HEAD equals origin/main with a clean tree before this plan.
No competing UC01 history is discarded and no merge commit was created.

Provider identity IDs remain BIGINT. Public CurrentIdentityFacade/CurrentIdentity
and TrainingIdentityCatalog are consumed by competency/training/practice/assessment/
certification and user management. Preserve their signatures and singleton role arrays.
Analytics/recommendation remain largely foundation consumers. Frontend modules share
AuthProvider.request; its refresh behavior therefore needs consumer coordination.
Training's return-path handling is currently specific to Training; do not refactor
another feature to implement session restoration.

The existing merge-verification report records seven independent UC04/05 integration
failures (enrollment, Trainer scope, stable references and locking). Actual source
still lacks TrainingParticipationFacade calls in those consumers. Passing auth
regression cannot certify those business boundaries; do not edit them in this task.

## Ownership and affected files

`backend/...` expands to `backend/src/main/java/edu/hcmute/brewskill`.
`auth/` expands to `frontend/src/features/auth`.

| Path/layer | Primary owner | Planned change | Authorization / evidence | Reviewer |
|---|---|---|---|---|
| auth/LoginPage.jsx | Bich | Show/hide; field-feedback UX; remove token jargon | Current prompt, no shared contract | Cuong |
| auth/RegistrationPage.jsx, passwordPolicy.js, PasswordStrength.jsx | Bich | Advisory strength + corrected-field feedback, preserve existing policy/optional email | Current prompt, independent scope | Cuong |
| auth/ProfilePage.jsx | Bich | Password visibility/strength/validation | Current prompt, independent scope | Cuong |
| auth/OnboardingPage.jsx | Bich | Singular-role guidance only | Current prompt; no policy change | Cuong |
| auth/* tests | Bich | Visibility, strength, Unicode/byte limits, duplicate-submit and existing role/profile regression | Current prompt | Cuong |
| identity/session service/DAO/entity/security/controller/DTO + identity tests | Bich | Server sessions, rotation/replay/logout, session-bound JWT validation | Proposed; dependent on shared contract/schema gate | Cuong |
| identity/OTP/email/recovery services, domain/DAO/DTO/controllers/tests | Bich | Reusable protected OTP, delivery, optional verified email, restricted recovery | Proposed; dependent on shared contract/schema gate | Cuong |
| identity User/ProfileService/mapper, CurrentIdentity DTO | Bich, public compatibility | Verification provenance; safe replacement/removal; optional additive security fields | Shared-contract approval pending | Cuong |
| identity AuthenticationService/completion/onboarding/Google handoff | Bich, public compatibility | Session issuance on completed outcomes, remember policy, login budgets | Shared-contract approval pending | Cuong |
| auth/AuthProvider.jsx, service.js, ProtectedRoute.jsx, new recovery/email UI | Bich | Bootstrap/refresh single-flight, retry once, secure logout; real recovery controls | Shared auth/transport contract approval pending | Cuong |
| common/config/SecurityConfig.java | Shared, Bich | Exact refresh/logout/recovery allowlist with real CSRF | Approval pending; bearer business authorization unchanged | Cuong |
| frontend/src/app/routes.jsx; shared/api/httpClient.js if necessary | Shared, Bich | Recovery routes; bounded retry integration if needed | Approval pending | Cuong |
| backend/pom.xml, application.yml, .env.example, scripts/Start-Backend.ps1 | Coordinated | Boot-managed mail starter/config, configurable lifetimes/limits, private OTP protection key | Approval pending; no platform upgrades | Cuong |
| docker-compose.yml and deployment/nginx/default.conf, only if required | Cuong infrastructure | Pass scoped mail/session environment; edge endpoint limits | Explicit path/scope approval pending | Cuong |
| backend/src/main/resources/db/migration/new forward SQL | Bich; numbering shared | Refresh families/tokens; verified-email provenance; OTP/reset state | NO version reserved, NO SQL authorized yet | Cuong |
| UC01 plan/API/design/trace/testing/report/AI log and UC01 task entries | Bich | Record current decisions and actual evidence | Current prompt | Cuong |

No edits planned to UC02/03/08 business code or Cuong's business modules/tests/docs.
Necessary migration-test integration discovered during full verification: the
Bich-owned `backend/src/test/.../training/TrainingMigrationTest.java` hardcodes the
old global V11 migration count and accidentally includes V12 in its V11-first
historical fixture. Update the current count to V12 and keep that fixture limited
to V1-V11, preserving every checksum/data/fail-closed assertion. This is a technical
dependency of approved V12, not UC03 business implementation. No Cuong test changes.
The historical UC01 V3 removal test is pinned to its V7 design checkpoint; the new
UC01 upgrade test independently verifies V11-to-V12 ownership provenance/preservation.
No shared CSS, UI primitive, package/lockfile or Dockerfile change is needed for the
independent UX work. Future shared changes are proposals only, not approvals.

## Proposed cross-module agreement and security/data design

Approve the exact following scope before dependent implementation:

1. Preserve existing envelopes, identity facade, BIGINT IDs, singleton arrays and
   business-role checks. Add optional rememberMe to login and carry it safely through
   onboarding/Google completion. Add CSRF-protected POST `/auth/refresh` and `/auth/logout`.
   Bind new JWTs to a random session ID; backend checks active session and current
   user authorization version on every bearer request. Define explicit treatment of
   already-issued legacy JWTs at rollout rather than allowing logout bypass.
2. Store only hashes of cryptographically random refresh values, retain consumed
   rotation history, lock family during rotation. Replay revokes family in a committed
   transaction before returning failure. Absolute normal lifetime 24h; remember 30d;
   access TTL remains current configurable 5m initially (within approved short limit).
   Normal cookie has no Max-Age; remember cookie has bounded Max-Age; deletion uses
   identical scope. HttpOnly, SameSite=Lax, `/api/auth`, Secure for HTTPS; no JS refresh
   access or localStorage tokens. Frontend bootstrap waits before route redirect,
   single-flight refresh and at most one authorized retry; multi-tab race policy
   requires explicit design/testing. No device/session UI.
3. Forward schema separates legacy contact/login email from verified recovery trust.
   Existing emails remain unverified for recovery. Preserve existing login access and
   stable Google subject; migrate no legacy contact into trusted recovery implicitly.
   Block unverified new email becoming login/recovery; only verification atomically
   swaps trusted address under uniqueness protection. Google provider email/subject
   are not destroyed by recovery-email changes/removal. Audit aggregate legacy data
   before finalizing additive columns and rollout behavior.
4. Proposed self-service POST `/auth/me/email/challenges`, `/auth/me/email/verify`,
   `/auth/me/email/resend`, DELETE `/auth/me/email`; exact request/response DTOs must
   be reviewed before coding. Require current-password reauthentication locally;
   Google-only requires fresh subject-bound provider reauthentication, never a new
   local password. Keep existing trusted email until verification succeeds.
5. Proposed public POST `/auth/recovery/request`, `/auth/recovery/verify`,
   `/auth/recovery/reset`, protected by CSRF. Uniform request responses for unknown,
   unverified, locked/inactive and Google-only accounts; no existence signal or
   account-specific throttle in response. Verify yields only restricted short-lived
   single-use reset authorization, never general JWT. Reset atomically consumes it,
   applies existing PasswordPolicy/BCrypt, increments version/revokes sessions and
   preserves account lock/status. Recovery remains local-password-only.
6. One OTP implementation: SecureRandom decimal 6-digit OTP; configurable proposed
   5-minute expiry, 60-second resend cooldown, five attempts, superseded challenge
   invalidation. Protect low-entropy OTP with keyed HMAC using an external secret,
   binding challenge/account/recipient/purpose/version; constant-time comparison.
   Commit attempt/consumption/revocation state on failure where required. Hash reset
   authorization with existing high-entropy opaque utility. Durable per-peer and
   hashed recipient/account budgets; never trust arbitrary forwarding headers.
7. Add actual SMTP adapter behind one identity mail interface; no secrets/OTP in logs,
   API, UI evidence or Git. Bounded delivery timeouts and honest failure/retry policy;
   do not hold account locks during delivery. No second app stack or mailcatcher
   deployment without explicit infrastructure authorization. Confirm actual local
   SMTP configuration before claiming delivery/complete demo.

### Proposed sequence/class responsibilities

Login/Google completion -> AuthenticationCompletion -> session service -> locked
User + refresh family -> AccessTokenService -> HttpOnly cookie + existing LoginResult.
Refresh controller -> session service -> locked family/token -> current User policy
-> consume/rotate -> replacement access JWT/cookie. Replay -> committed revocation.
Protected API -> JwtDecoder/converter -> current User + session -> existing identity facade.
Email controller -> reauthentication -> purpose-bound OTP service -> committed challenge
-> mail adapter; verification -> locked challenge/User -> trusted-email update.
Recovery controller -> uniform request -> same OTP service; verification -> restricted
reset grant; reset -> locked grant/User -> BCrypt change/version/session invalidation.
These are proposed responsibility sequences, not previously approved academic UML.

### Migration reservation gate

Source currently contains V1-V11. V12 is a candidate only, NOT reserved. Inspect latest
main, remote branches, open PRs and actual applied histories; both members/owner must
confirm reservation before SQL exists. Never alter V1-V11, repair/out-of-order/reset
or renumber another member's migration. Validate fresh initialization, relevant
retained-data upgrades, row/checksum preservation, and restore-verified canonical
backup before any database-changing rollout. Existing business data/volumes stay.

## Verification, traceability and completion

Run baseline before source changes: Maven verify (real PostgreSQL Testcontainers),
npm ci/lint/test/build, Compose config and canonical read-only health/history.
Record sandbox failures separately from authorized reruns and final outcomes.
Independent UX tests use real components and mocked transport; they do not prove
backend/email/session behavior. Then run full frontend regression/lint/build.

After coordination: security cases include rotation/replay/concurrency/revocation,
normal and remembered browser refresh/restart, real cookie/CSRF/logout and stale
business access; OTP invalid/expiry/reuse/purpose/recipient/attempt/cooldown races;
email atomic uniqueness/change/removal/legacy/Google cases; recovery enumeration,
single-use grant/expiry/locked account and old/new-password behavior. Run actual
existing other-UC tests without modifying them; known business failures remain
explicit. Complete API/class/sequence/test/trace evidence as each slice lands.

Canonical demo: existing project `brewskill`, localhost:8080, required service rebuilds
only; preserve DB/volumes and do not auto-upgrade the backend while schema/shared
scope remains unapproved. Verify browser desktop/mobile/keyboard plus backend health.
Live Google requires actual valid provider configuration; SMTP requires actual delivery.
Never substitute historical/mock evidence for current real acceptance.

No UC DONE: other-member review, actual consumer agreement, hosted CI, approved PR
and merge remain separate gates. No automatic commit/push/PR/merge. Cleanup only
verified obsolete UC01 private code after full dependent implementation; no deletion
is justified at the independent UX checkpoint.
