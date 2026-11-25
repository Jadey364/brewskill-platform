# UC-01 Slice 1.5 - public registration and email verification

Date: 2026-11-24. Tasks: UC01-P IN_REVIEW; UC01-I IN_PROGRESS; UC01-V full acceptance pending.
Owner: Võ Nguyễn Ngọc Bích; project-owner review after this slice. Cross-member
pre-coding approvals remain explicitly waived. Branch: feature/uc01-authentication.
Preserve all existing uncommitted Slice 0/1 work; no commit/push/merge/PR authorized.

## Approved source and scope

The owner's **UC-01 Slice 1.5: User Sign Up & Email Verification** is an approved
extension of the original academic UC-01. Slice 1 Sign In was owner-tested successfully.
Build directly on it; do not rebuild JWT, role policy, CSRF or React auth infrastructure.
Read AGENTS, applicable rules, current plan/context/design, actual identity/security/
migrations, auth UI/API/router/components and tests before application edits.
Original report/UML remain unchanged; inaccessible external sequence messages are
not invented. See [Slice 1 plan](uc01-authentication-plan.md) for source audit.

Main flow: validate normalized registration -> create PENDING email state, ACTIVE
account and exactly BARISTA -> commit hashed password/token -> deliver actual SMTP
email -> user opens frontend link -> explicit confirmation POST with CSRF -> atomically
consume token and mark VERIFIED -> redirect to existing login. Never auto-login.

Alternate: resend a replacement token with cooldown/budgets; old link invalidated.
Exceptions: malformed/weak input; duplicate identity including concurrent inserts;
missing/wrong CSRF; invalid/expired/used token; unavailable mail; throttling; unavailable
account. A scanner GET cannot verify or issue JWTs. Verification never unlocks an
INACTIVE/LOCKED account. Missing member coordination is not a blocker.

Exclusions: UC-08 CRUD/elevation, multi-role selection/switching, refresh/logout/
Remember Me, Google, other-member business modules, academic updates and deployment
to the old brewskill stack at 8080.

## Ownership and file-level impacts

| Paths | Owner / reason | Authorization |
|---|---|---|
| identity/domain PasswordPolicy + EmailVerificationStatus | Bich; registration password/email invariants | Owner Slice 1.5 |
| identity/entity User + EmailVerificationToken | Bich; pending state and hash-only single-use token | Owner Slice 1.5 |
| identity/dao UserRepository + EmailVerificationRepository | Bich; uniqueness, user locking and token lookup | Owner Slice 1.5 |
| identity/dto RegistrationRequest, VerificationRequest, ResendVerificationRequest | Bich; strict public DTOs and redacted string forms | No role/status/claims input |
| identity/service RegistrationService, impl/RegistrationServiceImpl | Bich; transactional workflows separate from login service | Owner Slice 1.5 |
| identity/mail VerificationEmailSender + SmtpVerificationEmailSender | Bich; real configurable Spring Mail abstraction | SMTP secrets outside Git |
| identity/config RegistrationProperties; identity/security RegistrationRateLimiter | Bich; validated TTL/origin/budgets, atomic DB limiter | Focused auth infrastructure |
| AuthenticationServiceImpl / IdentityJwtAuthenticationConverter | Bich; reject pending identity before JWT/access | Preserve trusted accounts |
| identity/controller RegistrationController; auth error handler | Bich; public POST contracts and Retry-After | Existing envelopes |
| common/config/SecurityConfig.java | Shared/Bich; exact new allowlist in CSRF credentials chain | Owner waiver |
| V3__email_verification.sql | Bich; forward-only state/token/rate schema | Owner-authorized version selection |
| backend/pom.xml + application.yml | Shared/Bich; Boot-managed mail starter/timeouts/config | No platform upgrade |
| features/auth RegistrationPage, EmailVerificationPage, service + LoginPage | Bich; real English forms/confirmation/resend | Reuse UI and in-memory auth |
| app/routes.jsx, index.html | Shared/Bich; exact pages and no-referrer metadata | Owner-authorized focused integration |
| Compose, .env.example, Start-Backend.ps1, deployment/nginx/default.conf | Shared; dev-only Mailpit, private SMTP env, edge limits | Owner waiver; no unrelated infrastructure |
| identity tests + auth frontend tests | Bich; security/concurrency/delivery/regression | Real PG and Mailpit evidence |
| plan/API/trace/report/AI/task/context docs | Bich; actual evidence and scope | Required by owner |

## Contracts and data

Existing current-identity/facade contract stays unchanged. Public registration has
no assignedRoles/activeRoles/status/token claims fields; strict Jackson rejects them.
Input: fullName (1-200), username (3-100 ASCII existing syntax), email (valid, max254),
password (minimum15 Unicode characters, maximum72 UTF-8 bytes, never trimmed).
Canonicalize username/email by strip/lowercase; confirm password is frontend only.
Use BCrypt12 already configured. Application precheck plus unique DB constraints;
transaction rollback and safe 409 mapping for duplicate-race failures.

| POST endpoint under existing /api | Body | Success / important errors |
|---|---|---|
| /auth/register | fullName,username,email,password | 201 message; 400 input,409 identity unavailable,429 budget,503 SMTP failure |
| /auth/email/verify | token | 200 message; 400 invalid/expired/replayed,429 budget |
| /auth/email/resend-verification | email | 202 generic message (including cooldown suppression);429 budget,503 delivery failure |

V3 adds users.email_verification_status (TRUSTED/PENDING/VERIFIED, default TRUSTED)
and nullable email_verified_at. Existing users and trusted bootstrap keep authenticating.
Public factory always uses PENDING and BARISTA. AccountStatus remains separate.
One verification row per user: user_id PK/FK, unique token_hash, issued_at, expires_at,
consumed_at. Generate SecureRandom32-byte URL-safe tokens, persist SHA-256 only.
Configured default TTL30m, resend cooldown60s. Retain consumed hash until replacement;
strict hash/expiry/usage checks; serialize verification/resend on the same user row.

Read-only precheck found remote main only at 7656258 and review DB V1/V2. V1 checksum
-1798850963 and V2 -869936802 remain immutable. V3 is the next local candidate; no
destructive repair/reset. Use PostgreSQL Testcontainers and the existing isolated
review stack, retaining its database and ADMIN account.

## Delivery, failure and abuse policy

Spring Mail SMTP with bounded5s connection/read/write timeouts and no debug logging.
Commit pending identity and hash before sending, with no SMTP held under DB locks.
If SMTP fails, return503, leave the user pending, never claim delivery; resend after
cooldown issues a new token and retries. No raw token outbox, automatic fake delivery,
permanent JWT, broker or speculative queue. SMTP acceptance is not proof of external
mailbox delivery. A timed-out send may have been accepted; the latest resend wins.

Resend uses the same generic acknowledgment for unknown/already verified/trusted
email and cooldown-suppressed requests; do not expose a pending-account-only cooldown
error. Explicit SMTP failures and synchronous-send timing can still distinguish an
eligible pending send; document this tradeoff rather than claim complete indistinguishability.
Do not silently return successful delivery on transport failure.

DB-backed atomic fixed-window budgets survive restarts/multiple app instances:
registration30/min per direct peer, resend10/min per peer and3/hour per canonical
email, verification30/min per peer; all configurable. Cooldown additionally limits
resends for actual pending records. Counters commit independently from registration/
mail failure. Hash bucket keys and purge expired counters. Do not trust client-supplied
Forwarded/X-Forwarded-For. Behind a proxy the backend peer budget is aggregate;
Nginx additionally limits actual remote IP for registration5/min and resend1/min
with small bursts, returning the error envelope/429. Production may tune budgets.

The verification URL uses the configured frontend origin and a fragment token,
not a query parameter. No token in server access logs, API responses or browser
storage. Strip the fragment into page memory, use no-referrer, require an explicit
Verify email button and POST+existing CSRF. Use the same real cookie/header service
helper; no automatic verification effect on page load.

Dev Mailpit is pinned to v1.34.0 (official release checked), under an explicit
dev-mail Compose profile, UI/SMTP bound to loopback. No public mail UI or relaying.
External SMTP credentials come from private environment config. Live provider/
HTTPS delivery remains unverified without owner configuration.

## Verification and stop

Test all input/password/privilege rejection; canonical/duplicate/racing registration;
BARISTA/hash/state; pre-verification login rejection; valid/invalid/expired/replayed/
concurrent verification; resend invalidation/cooldown/budgets/generic responses;
SMTP failure persistence and retry; trusted ADMIN compatibility; locks never bypassed;
CSRF across all new POSTs. Retain Slice 1 JWT/roles/route tests. Real PG/Flyway,
actual Mailpit SMTP capture, gateway and browser signup/link GET/confirmation/login
are separate acceptance evidence from mocked transport tests.

Run Maven verify with JDK17/Docker, npm ci/lint/test/build, Compose config/build/health.
Record commands/results/failures, screenshots without raw tokens/passwords, updated
API/traceability and AI log. Keep the old 8080 stack intact. Stop after Slice 1.5
for personal owner review; do not start Slice 2 or claim full UC completion.

## Observed implementation checkpoint

Implementation and self-review complete:61 backend tests /45 frontend tests pass,
including original Sign In regression. Actual Mailpit SMTP and gateway/browser
verification, real cooldown/resend, expired/replayed token rules, SMTP503 persistence
and restoration/retry are evidenced in the [report](../reports/uc01-slice15-verification.md).
The existing review database was migrated forward; old brewskill data is untouched.
Full incremental [file list](../reports/uc01-slice15-change-summary.md) preserves all
pre-existing work. No academic artifacts, other business modules or later slices.
STOP for personal owner review; no commit/push/PR/merge authorized.
