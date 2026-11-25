# UC-01 Slice 1 - implementation and verification

Date: 2026-11-24 (Asia/Saigon). Tasks: UC01-P IN_REVIEW, UC01-I IN_PROGRESS, UC01-V TODO.
Accountable owner: Võ Nguyễn Ngọc Bích. Personal project-owner review: pending.
Other-member pre-coding coordination was explicitly waived by the owner; no member
approval or human review is invented. Full UC-01 is not DONE.
Branch: feature/uc01-authentication. Baseline: 7656258a92192e06e93176c4b6eeb063437448b2.
Deliverable: uncommitted working tree. No commit, push, PR, hosted CI, merge or
production deployment was performed.

Sources: [plan and owner authorization](../plans/uc01-authentication-plan.md),
report p5-9, p16-18 and embedded Class Diagram; exact external sequence unavailable.
Original academic artifacts unchanged. The owner's correction that UC-01 includes
Google is recorded; actual Google integration remains Slice 4 and unverified.

## Implemented scope

Username/email password login, Bean Validation, canonical lookup, BCrypt strength
12 and byte-limit handling; ACTIVE/LOCKED/INACTIVE checks; four-role domain policy;
normalized persistence; short-lived RS256 JWTs; strict claims/signature validation;
authoritative current identity, state/version revocation; exact CSRF/login/me HTTP
contracts; development-only, transactionally serialized ADMIN bootstrap.

React uses existing primitives/layouts/tokens, real API calls, loading/error handling,
in-memory auth, expiry/401 clearing, protected workspace/module routes, confirmed
single-role navigation and an isolated ADMIN shell. Long account labels are clipped
on desktop and hidden on mobile using the existing layout convention. UI is English.
No Redux/other state library or frontend dependency was added.

Valid BARISTA+TRAINER credentials return 409 ROLE_SELECTION_REQUIRED without access
credentials. Multi-role challenge/selection/switching, refresh/Remember Me/logout,
restoration, Google and UC-08 CRUD remain unimplemented. Clear sign-in is explicitly
local memory clearing and does not pretend to revoke a server token.

## Architecture, data and compatibility

Controller -> public AuthenticationService/CurrentIdentityFacade -> implementation
and focused token/domain collaborators -> UserRepository/User. Controllers import
DTOs/services, never repositories/entities/implementations; ArchUnit passes.
The stable immutable identity DTO exposes ID, display identity, assigned/active roles
and state. Other modules receive no persistence objects. No other-member business
module was edited; unfinished business APIs still deny access. Enrollment/assignment,
self-assessment and score policies remain with their future UCs.

The live database had pre-existing V1 despite missing local SQL. Read-only inspection
and direct recovery from its deployed JAR found matching checksum -1798850963. V1
was restored byte-for-byte, never rewritten. V2 (-869936802) extends role assignments
with ADMIN and adds users.authorization_version. Existing BIGINT IDs, canonical
uniqueness/FK/check constraints and legacy grants are retained. No UUID conversion,
drop/reset/data repair, account overwrite or automatic promotion was attempted.
Legacy auth_grants is preserved but not consumed by Slice 1.

Testcontainers creates an independent PostgreSQL database. A separate legacy-upgrade
test migrates V1, inserts a user/role/grant, applies V2, validates the checksum and
asserts unchanged identity/hash/grant. Its temporary schema is dropped only inside
that disposable test database. No shared data is destroyed.

The full review stack uses project brewskill-uc01-verification, separate network and
volume, gateway 18080, backend 18085 and DB 15440. Existing brewskill on 8080 remains
running with its original database still at V1. No existing service was stopped or
upgraded. Runtime bootstrap created one review-only ADMIN with random privately
supplied credentials; a backend restart preserved both account count and stored hash.

## Security assessment and self-review

JWT uses external RSA keys (minimum 2048 bits; dev initializer generates 3072).
Validate RS256 signature, issuer, audience, token_use, sub, jti, iat/exp, bounded TTL,
integer version and exactly one supported active role. Access TTL defaults to 5m,
configurable within 1m-15m; no permanent tokens or client-granted roles.

Every bearer request reads authoritative state/roles/version once, then stores the
validated DTO as the request principal. No duplicate current-identity DAO query or
cross-request stale cache. Hibernate @Version updates include role collection changes;
the test adding TRAINER to BARISTA proves revocation even while BARISTA remains
assigned. Locks and deletion reject existing tokens. In-flight work is not canceled
retroactively. Future UC-08 must preserve these transactional aggregate contracts.

Separate credential and bearer filter chains prevent the resource-server convenience
CSRF exemption from affecting login. The HttpOnly /api CSRF cookie is SameSite Lax;
the masked token comes from GET csrf and is submitted in its named header. Missing/
wrong token fails even with a valid bearer header. No auth cookie, JSESSIONID, browser
token persistence or permissive CORS. The local HTTP verification explicitly sets
Secure=false; application/Compose default true. Actual HTTPS/TLS is not verified.

Bootstrap defaults disabled, requires exclusively the dev profile and validated
private config, and uses a PostgreSQL advisory transaction lock. It hashes credentials,
never logs secrets, rejects conflicting identity/roles/status, and never changes an
existing matching account's password/name. Concurrent starts are tested. No production
bootstrap or public ADMIN registration. Real deployment needs separate secure provisioning.

Clean Code review: focused cohesive token/config/domain/persistence/application roles;
two necessary service contracts; no speculative empty layers, mapper duplication,
custom cryptography or business logic in controllers/UI. Password DTO/config/result
string forms redact sensitive content. No credential/token appears in documentation,
screenshots or committed configuration. Unit/integration tests retain foundation
health/security/architecture coverage and fixture behavior under an auth harness.

## Actual verification

Environment: Windows PowerShell 7.6.9, JDK17.0.12, Spring Boot3.5.14,
PostgreSQL17.11 Testcontainers, Docker Desktop29.5.3/Compose5.1.4, headless Edge.
Commands below ran locally, outside sandbox where Docker/network required it.
Raw local logs live in ignored work/uc01-audit and Maven target; no hosted result inferred.

| Command / check | Observed final outcome | Evidence / limit |
|---|---|---|
| `git switch -c feature/uc01-authentication` | Success after authorized Git write escalation | Prior Slice 0 work preserved; no reset/commit |
| `git ls-remote origin HEAD refs/heads/main` | Both equal baseline 7656258a... outside sandbox | Initial sandbox name-resolution failure was environmental; no fetch/pull |
| Existing DB history/schema + JAR migration extraction | V1 checksum -1798850963 matches exact recovered source | Read-only existing stack |
| `./mvnw.cmd --batch-mode -DskipTests compile` | BUILD SUCCESS | Compilation only, not test evidence |
| `./mvnw.cmd --batch-mode spotless:apply verify` with JDK17 | BUILD SUCCESS; 39 tests, zero failures/errors/skips | PostgreSQL integration, ArchUnit, Spotless and JaCoCo; final source verified |
| `npm ci` | 245 packages installed from existing lockfile | Three inherited moderate dev-tool advisories; no lockfile mutation |
| `npm run lint` | Exit 0, zero warnings | Final frontend |
| `npm run test:run` | 4 files, 30 tests passed | Includes real transport contract tests and mocked identity UI flows |
| `npm run build` | Exit 0, production bundle created | Final frontend |
| `npm audit --json` | 3 moderate, 0 high/critical | eslint / @eslint/config-array / minimatch; development tools, pre-existing versions |
| `docker compose --env-file work/uc01-audit/verification.env -p brewskill-uc01-verification config --quiet` | Exit 0 | Private disposable review configuration; no secret output |
| Same project `up -d --build` | Backend/frontend built, four services running | Isolated review network/volume; old project unchanged |
| Final frontend rebuild + review gateway restart | Success | Includes final mobile label/memory-lifetime changes |
| Review `ps` | backend/frontend/gateway/postgres healthy | Not a production deployment |
| Review gateway and frontend `nginx -t` | Both syntax/config tests successful | Existing proxy design preserved |
| Gateway API browser-smoke script | Health200; anonymous401; missing/wrong-CSRF403; password401; login200; me200; business403; forged JWT401; bearer cannot bypass login CSRF | Actual HTTP/cookie/header/token flow through Nginx |
| Desktop1440x1000 and mobile390x844 Edge | Real email/username ADMIN login, no business navigation, no storage/auth cookie, clear sign-in, mobile drawer/Escape, no page errors/horizontal overflow | Four screenshots below; not full WCAG certification |
| Review backend restart and readiness wait | One ADMIN and identical original stored hash | Sensitive comparison held in memory, no hashes/credentials printed |
| Key initializer run twice | Existing key pair preserved | No secret output |
| Final old/review Flyway history | Old V1 unchanged; review V1/V2 successful | No shared migration applied by this task |
| Final documentation/scope check | 86 files; 159 local Markdown links valid; whitespace/source/module guards pass | 51 new-to-Git, 35 modified; includes preserved prior Slice 0 artifacts |

Initial checks exposed and corrected a Java test syntax error, shared-label selectors
including the required marker, and csrf() test-helper mutation of token repositories.
The real CSRF integration test now always uses actual cookies/headers; no production
security or test was disabled. A browser smoke assertion was corrected to inspect
the real cookie jar when the server reused an already-issued CSRF cookie. All final
app/test checks above passed after correction. Expected duplicate-key errors occur
inside negative DB-constraint tests; they are not suite failures.

## UI evidence

- [Login desktop](evidence/uc01-login-desktop.png)
- [ADMIN desktop](evidence/uc01-admin-desktop.png)
- [Login mobile](evidence/uc01-login-mobile.png)
- [ADMIN mobile](evidence/uc01-admin-mobile.png)

These contain only a review identity, no credentials/tokens/private business data.
Screenshots were visually inspected; existing primitives/tokens/layouts were retained.

## Remaining limits and next action

No full UC acceptance. Stop for personal owner review now. Slice 2 must implement
single-use role challenges/selection/switching; Slice 3 rotating refresh, replay,
Remember Me, restoration and logout; Slice 4 real Google; Slice 5 final acceptance.
No live Google verification, HTTPS/Secure-cookie deployment test, hosted CI, human
approval or merged PR. External full sequence is unavailable; academic reconciliation
is deliberately deferred. No unrelated business feature was added.

Login throttling/credential-stuffing defenses and operational signing-key rotation
are not added; require an approved deployment policy before public exposure. Stolen
access tokens remain usable up to their short expiry unless account/version invalidates
them; per-session logout/replay revocation awaits Slice 3. Existing grants are legacy
storage only. Three moderate dev-tool advisories remain for a separate dependency review.
Maven verify now requires Docker instead of H2, including configured backend CI runners.

The complete baseline-relative file inventory is in
[change summary](uc01-slice1-change-summary.md). API/setup: [contract](../../docs/api/uc01-authentication.md).
Requirement-to-code tests: [trace](../../docs/traceability/uc01-authentication.md).
