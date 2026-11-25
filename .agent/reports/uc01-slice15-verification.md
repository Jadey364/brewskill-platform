# UC-01 Slice 1.5 - implementation and verification

Date:2026-11-24 (Asia/Saigon). Owner: Võ Nguyễn Ngọc Bích. Branch:feature/uc01-authentication.
Authority: explicit owner-approved public registration/email-verification extension;
Slice 1 Sign In was personally tested successfully by the owner. Cross-member
pre-coding coordination is waived. Personal review of this slice is pending.
Uncommitted working tree extending baseline7656258 and all existing Slice0/1 work.
No commit, push, PR, merge, hosted CI or external production deployment is claimed.

Sources: [focused plan](../plans/uc01-slice15-registration-plan.md),
[API/technical decisions](../../docs/api/uc01-registration.md),
[trace](../../docs/traceability/uc01-registration.md). This is an approved extension,
not a retroactive claim about the academic UC. Original PDF/UML unchanged.

## Implemented behavior

Public Sign Up accepts fullName/username/email/password, normalizes identity and
validates required fields/email/username/length. Passwords require15 Unicode characters
and max72 UTF-8 bytes, use existing BCrypt12 and are never transformed or returned.
Username/email prechecks plus DB uniqueness handle normal and concurrent duplicates;
safe409 does not disclose which field matched. Public DTOs reject role/status/claims.
Every public account is exactly BARISTA, AccountStatus ACTIVE and email PENDING.

Separate email state preserves TRUSTED existing/bootstrap accounts. PENDING users
cannot log in or use otherwise signed JWTs. Successful verification sets VERIFIED
and email_verified_at, increments authorization version and preserves account/role
state. LOCKED/INACTIVE are not unlocked/reactivated. No automatic login/token issuance.

SecureRandom32-byte opaque tokens are hashed with SHA-256; only hashes and timestamps
persist. Default TTL30m, single use, safe invalid/expired/replayed errors. One record
per user; resend replaces the hash and invalidates the earlier link. Verification and
resend share a user row lock and reload after locking, avoiding stale JPA state and races.

Real Spring Mail delivers the plain-text message through configurable SMTP with5s
timeouts and no protocol debug. Pending identity/token commit before mail, so SMTP
holds no DB locks. Actual transport failure yields503, leaves the account pending,
and resend can retry after cooldown. No false delivery success, raw-token outbox,
broker or automatic background retry. SMTP capture/acceptance is not external delivery.

PostgreSQL atomic request budgets commit independently of business/SMTP failures.
Unknown, trusted, verified and cooldown-suppressed resend requests receive the same202;
cooldown does not disclose a pending-account-only429. Uniform email/peer budgets can
return429/Retry-After. Nginx adds real remote-IP limits without trusting forwarded
headers in the backend. Synchronous SMTP timing/failure remains a documented enumeration
tradeoff, not a claim of constant timing or total indistinguishability.

React reuses PublicLayout and shared controls/tokens, with Sign Up validation,
confirmation/show-hide/loading/error/success, Sign In link and verification/resend
page. The token enters memory from a fragment, is removed from the address and never
stored/rendered. New links work even while already on that page. GET/page load does
not confirm; Verify email sends an explicit CSRF-protected POST, then returns to Sign
In with a success notice. The global no-referrer meta avoids referrer propagation.

## Files and database

New files cover focused registration DTO/controller/service, email-state/token domain
and persistence, SMTP port/adapter, validated registration settings, token utility,
DB request limiter/error, V3, two pages, focused tests and technical artifacts.
Existing User/repository/password policy, Sign In/JWT converter, SecurityConfig,
error handler, auth service/router, POM/config/Compose/Nginx/native env mapping and
relevant docs were extended. Full incremental inventory:
[file-level summary](uc01-slice15-change-summary.md).

V1 and V2 are unchanged and preserve their checksums (-1798850963 / -869936802).
V3__email_verification.sql adds users.email_verification_status default TRUSTED,
nullable email_verified_at, email_verification_tokens with FK/PK/unique hash/time
constraints, and auth_request_limits with a positive-count constraint/expiry index;
atomic UPSERT saturates counts at the configured limit plus one.
No account/password/role/grant reset or data deletion. The old brewskill database at
8080 remains V1. The existing review database at15440 migrated V2->V3 in place,
retaining ADMIN credentials. Testcontainers also verified fresh migrations and
legacy data preservation. Applied SQL is immutable; future fixes need new versions.

## APIs and security

POST /api/auth/register ->201; POST /api/auth/email/verify ->200;
POST /api/auth/email/resend-verification ->202. All use the original CSRF token/cookie
exchange and response envelopes. Exact credentials-chain allowlist; no blanket
permitAll or CSRF bypass. Authentication/current-identity facade and role authorization
remain intact. ADMIN remains isolated; public requests cannot create privileged roles.

Codes:400 VALIDATION_ERROR/PASSWORD_POLICY/INVALID_VERIFICATION_TOKEN,
409 IDENTITY_UNAVAILABLE,403 EMAIL_NOT_VERIFIED/FORBIDDEN,429 RATE_LIMITED with
Retry-After,503 VERIFICATION_DELIVERY_FAILED. Detailed sanitized contracts/config
are in the API document. No endpoint returns raw tokens/passwords/hash/user entities.

Default backend budgets:register30/minute/peer, verify30/minute/peer, resend10/minute/
peer and3/hour/email; resend cooldown60s. Counter UPSERT and saturation prevent lost
concurrent increments; noRollbackFor rate failures preserves budget. Hash bucket keys,
expire stale counters. Nginx register5/minute burst5 and resend1/minute burst2 returns
the standard429 envelope; query variants do not bypass normalized URI matching.
The backend peer budget is aggregate behind a proxy; deployments may tune it.

## Actual verification

Environment: Windows/PowerShell7, JDK17.0.12, Boot3.5.14, PostgreSQL17.11,
Docker Desktop/Compose, Mailpit1.34.0, headless Edge. Raw logs and private runtime
settings remain in ignored work/uc015-audit and work/uc01-audit; no secrets in this report.

| Command / check | Actual outcome | Scope / limitation |
|---|---|---|
| Git status/branch + read-only remote heads | Reused feature/uc01-authentication; origin only main at7656258 | Existing work preserved; no fetch/pull/push |
| Review Flyway precheck | V1/V2 successful; V3 free locally | Old database read only |
| `./mvnw.cmd --batch-mode spotless:apply verify` with JDK17 | BUILD SUCCESS;61 tests, zero failures/errors/skips; Spotless/ArchUnit/JaCoCo | Actual PostgreSQL and Mailpit containers |
| RegistrationIntegrationTest |19 passed | Valid/input/privilege/duplicate race, hash/state, pending login, expiry/replay, concurrent verify/resend, committed quotas, whitespace and SMTP-failure persistence/retry |
| VerificationMailTest |3 passed | Actual SMTP capture, safe failure mapping, configured origin/token constraints |
| Existing Slice1 backend tests | Original39 passed within the same61 | Password/ADMIN/role/JWT/CSRF/bootstrap/persistence regressions remain enabled |
| `npm ci` | Success from existing lockfile;3 moderate advisories | Same inherited dev-tool chain, no frontend dependency changes |
| `npm run lint`, `npm run test:run`, `npm run build`; final `npm run check` | Zero lint warnings;5 files/45 tests passed; production build succeeded | Includes existing30 plus new15 tests |
| Profile-aware Compose config/build/up | Success on isolated review project | Mailpit explicitly dev-mail; old project not rebuilt |
| Actual desktop browser flow through gateway | Sign Up -> captured SMTP -> pending Sign In403 -> open GET still pending -> explicit verify -> BARISTA Sign In; replay400 | No fake identity/mail success |
| Actual mobile/resend flow | No horizontal overflow; cooldown suppresses extra message, real wait then new mail; old link400/new link valid; same-page hash replacement works | No DB timestamp manipulation in this browser test |
| Actual unavailable SMTP | Temporary review-backend port65000 -> registration503, pending Sign In403; restore -> duplicate409; real cooldown then resend/verify/login succeed | Mailpit messages/volume and existing users not reset; original configuration restored |
| Actual resend abuse |429 envelope observed through gateway | Backend atomic concurrent recipient budget also tested separately |
| Browser storage/page errors | No credential/token localStorage/sessionStorage; no page errors | Existing access JWT stays in memory |
| Final build and ADMIN browser regression | Real ADMIN username/email Sign In, me, JWT/CSRF and business-denial checks passed | Same existing credentials; historical evidence images preserved |
| Final Sign Up smoke and images | Updated desktop/mobile screenshots; pending403, actual SMTP capture, verification200, BARISTA Sign In200 | Latest application artifact; no passwords/tokens in output |
| Nginx syntax and final Flyway | Nginx test successful; review V1/V2/V3 checksums match, V3=-1307840543; old DB still V1 | Forward-only review upgrade, no old-stack write |
| Final handoff checks | All five review services healthy; six final screenshots generated; desktop/mobile spacing visually checked | 68 incremental files and 153 local Markdown links checked; previous evidence preserved; git diff --check passed |

The first browser smoke used a partial Email label matching multiple labeled Cards;
the locator was corrected to the Email textbox. App behavior and protections were
not weakened. Additional self-review tests proved whitespace preservation, concurrent
recipient budget enforcement and newly opened links on the same page. Email eligibility
uses an explicit TRUSTED/VERIFIED allowlist. No tests were disabled or successes invented.

## UI evidence

- [Sign Up desktop](evidence/uc015-signup-desktop.png)
- [Sign Up mobile](evidence/uc015-signup-mobile.png)
- [Check-email success](evidence/uc015-check-email-desktop.png)
- [Explicit confirmation desktop](evidence/uc015-verify-desktop.png)
- [Explicit confirmation mobile](evidence/uc015-verify-mobile.png)
- [Verified Sign In notice](evidence/uc015-verified-signin-desktop.png)

Only synthetic review data appears; tokens/passwords are not rendered or captured.
Existing Slice1 evidence files were preserved. No new design system/colors/primitives.

## Clean Code and limits

Controllers remain HTTP/DTO/facade only; registration is separate from credential
authentication. Domain state/policy and repositories are module-internal; SMTP has
one testable port/adapter. DB transactions/locks exclude SMTP and share a consistent
ordering. No new state-management library, custom cryptography, queue or unrelated
module implementation. Protected/current-user contracts remain compatible.

External SMTP credentials, real external inbox/deliverability and HTTPS deployment
are unverified. Production needs authenticated TLS/provider/domain configuration;
Mailpit is a local capture UI only, never a public production inbox. Pending account
may persist after mail failure/crash; user-initiated resend is the retry mechanism.
Cooldown-suppressed202 is an acknowledgment, not a promise a fresh email was sent.
No background cleanup/worker for pending accounts is introduced; one token row per
user is retained/replaced. Future email changes must invalidate old verification
state/tokens as part of their own controlled UC-08 workflow.

No compromised-password screening, new login throttling, per-session logout,
multi-role selection/switching, refresh/Remember Me or Google is implemented. Prior
short-JWT/key-operation limits still apply. Three moderate existing npm dev-tool
advisories remain. No hosted CI, personal approval, merged PR or full UC completion.
Original report/UML and other-member business modules are unchanged.

## Required personal verification and stop

1. Open http://127.0.0.1:18080/register and use a fresh username/email/password.
2. Open local Mailpit at http://127.0.0.1:18025; find the message for that address.
3. Open its link. Confirm that merely opening does not sign in; choose Verify email.
4. At Sign In, use the account; BARISTA workspace should open. ADMIN login remains
   available with the same existing private review configuration.
5. Reuse a link to see the safe invalid/expired notice. For resend, wait60s for a
   fresh message; exceeding quotas yields429. Do not publish mailbox contents/tokens.

For an external provider, configure private native/Compose SMTP host/port, credentials,
authentication and required TLS, set the real HTTPS APP_PUBLIC_URL and test inbox
delivery separately. This manual provider work is not a blocker for the verified local
slice and is not falsely claimed complete.

UC01-P IN_REVIEW; UC01-I IN_PROGRESS (Slices1/1.5 implemented); UC01-V full acceptance
TODO. STOP for personal owner review. Do not start Slice2 or commit/push/merge.
