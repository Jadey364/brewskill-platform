# UC-01 Authenticate User - staged implementation plan

Date: 2026-11-24 (Asia/Saigon).
Task IDs: UC01-P IN_REVIEW; UC01-I IN_PROGRESS; UC01-V TODO.
Official allocation: [TEAM_ASSIGNMENTS](../../docs/TEAM_ASSIGNMENTS.md).
Responsible member, complete vertical slice: Võ Nguyễn Ngọc Bích (Bich).
Other-member reviewer and contract consumer representative: Trần Nguyễn Minh Cường (Cuong).
Git at audit: clean `main`, HEAD `7656258`; no UC-01 branch exists locally or in cached remote refs.
Authorized implementation branch: `feature/uc01-authentication`.
Slice 0 created no branch/commit/PR. After owner authorization, the UC-01 branch was
created safely; no commit, push, PR, member approval or merge is claimed.

## Approved sources and scope

The owner's attached **UC-01 Master Implementation Instructions**, supplied in this
chat on 2026-11-24, authorize an audit and then **Slice 1 only if design/coordination
prerequisites are satisfied**. They explicitly require stopping on an unapproved
shared contract and stopping again after Slice 1 for owner review. Slices 2-5 are
design context, not implementation authorization.

Read the root AGENTS, official assignments, all five `.agent/rules` files,
`.agent/AGENTS.md`, PROJECT_CONTEXT, TASKS, DESIGN, Git workflow, all four required
templates, requirements/use-case/business-rule indices, design source register,
UI system, API/testing/traceability indices and setup/architecture documentation.
All mandatory repository files listed in the owner instructions were accessible.

Report: `docs/requirements/sources/POSE Report_Group 06.pdf`, 20 pages, SHA-256
`5d3058fa38b07b08f38e380be6ddd2ad24e74e6ff7717aa7630243c8e8b94ffc`.
Read PDF pages 5-9 and 16-18 for FR-01 (p5), NFR-01 and BR-01/02/03 (p6),
UC-01 main/alternate/exception flows (p8-9), UC-08 dependencies (p16-17).
Rendered and visually inspected the embedded Class Diagram (p18).
Both external Class/Sequence links were attempted; the web tool returned
"not accessible via this tool". No external sequence messages were inspected.
No original academic PDF or UML artifact will be edited.

### Owner-approved changes versus historical artifacts

| Historical source | Current owner decision | Implementation consequence |
|---|---|---|
| Three roles in report and `.agent` baseline | BARISTA, TRAINER, MANAGER, ADMIN | Four-role domain; ADMIN is separate and inherits no business role |
| UC-01 p8 selects one active role; conceptual User has one role attribute | Assigned-role set and compatible active-role subset | Normalize `user_roles`; support multiple active roles in Slice 2 |
| Persistent login token without detailed protocol | JWT access plus rotating opaque refresh tokens | Access only in Slice 1; persistence/rotation/Remember Me in Slice 3 |
| UC-01 already specifies Google authentication (owner correction to the initial audit) | Real Google OAuth2 with verified email and stable subject | Slice 4; no fake provider or automatic linking by matching email |
| Initial provisioning unresolved | Explicit development-only ADMIN bootstrap | No public registration or hardcoded password |
| Physical DDL not supplied | PostgreSQL 17 and Flyway are approved | Proposed physical schema below requires migration coordination |

These explicit owner decisions supersede the outdated role/session baseline. The
subsequent authorization below waives pre-coding coordination for this task. Academic
report and original UML updates remain deferred.

### Flows and staged acceptance

Slice 1 main flow: open login, obtain CSRF token, submit username/email and password,
validate credentials, ACTIVE status and assigned-role invariant, issue short-lived
JWT for exactly one role, fetch authoritative current identity, enter the protected
workspace. ADMIN enters a minimal administration shell with no user-management CRUD.
Other single-role workspaces retain clearly marked foundation sample data.

Slice 1 exceptions: missing/malformed/oversized input (400), unknown user or wrong
password (401 with the same safe message and a dummy hash check for unknown users),
correct password with LOCKED/INACTIVE state (403), invalid persisted roles (fail
closed without token), valid BARISTA+TRAINER account (409 ROLE_SELECTION_REQUIRED
without any privileged token; actual challenge/UI deferred), missing/invalid/expired
JWT (401), forbidden role/unfinished endpoint (403), connectivity failure (explicit
UI error), invalid/missing bootstrap or signing configuration (fail startup safely).
Expose account-state errors only after successful password verification.

Slice 2 alternate flow: short-lived, opaque, hashed, single-use role challenge;
server validates selected subset; secure role switching supersedes old credentials.
Slice 3 alternate flow: refresh rotation, Remember Me, restoration and logout.
Slice 4 alternate flow: verified Google subject lookup; new ACTIVE BARISTA only;
duplicate unlinked email is rejected; cancellation/state failures are safe errors.
None of these later flows is to be simulated in Slice 1.

Explicit exclusions: UC-02-08 business work; account CRUD/role-management screens;
assessment/self-assessment logic; enrollment/assignment enforcement implementations;
storage, media, scoring, certification, product AI, infrastructure redesign;
automatic commits, pushes, PR creation or merge; academic artifact changes.

## Observed foundation

Backend uses Java 17, Boot 3.5.14, Security, JPA, Validation, PostgreSQL and Flyway.
`identity` contains only README. The only controller is technical health.
Security permits GET `/health` under servlet context `/api`, enables CSRF, disables
form/basic/logout and denies everything else. Existing ApiResponse/ErrorResponse
and validation handler can be reused; generic exceptions currently become 500.
No JWT/resource-server dependency, users, domain roles, schema or auth API exists.
Hibernate is `validate`, Flyway clean is disabled, open-in-view is false.
Tests include context/Flyway with H2, health/security, Mockito and ArchUnit.

React 19.3.0, Router 7.18.3 and Vite 8.3.5 use JS/JSX with feature boundaries.
LoginPage submits no network request; auth service deliberately throws an unconnected
service error. The existing API client unwraps envelopes and preserves safe errors.
Workspace routes and role select are public presentation; records are fixtures.
Actual routes do **not** include `/ui` or `/ui/dashboard`; UI-design prose describing
those historic previews is stale. Current route tests assert `/ui` is not found.
PublicLayout, DashboardLayout and existing UI primitives/tokens are reusable.

Nginx and Vite proxy same-origin `/api`; no permissive CORS is needed. Compose uses
PostgreSQL 17, gateway 8080, backend loopback 8085, database loopback 5440.
Environment initializer preserves secrets; startup script currently maps DB settings
only. CI is configured for Maven, npm and Compose; no hosted run was inspected.

## Ownership and affected files

The file inventory below was proposed in Slice 0 and guides implementation. The
owner now authorizes shared-file/contract and migration changes without waiting
for Cuong. No change to other-member business modules is authorized.

| Path/layer | Primary owner | Planned change | Authorization / evidence | Reviewer |
|---|---|---|---|---|
| `backend/.../identity/domain/{Role,AccountStatus,RolePolicy}.java` | Bich | Four roles, account state, compatible sets/subsets | Explicit owner business decisions | Cuong |
| `backend/.../identity/entity/User.java`, `dao/UserRepository.java` | Bich | User aggregate, normalized assignments, canonical lookup | Schema agreement pending | Cuong |
| `backend/.../identity/dto/{LoginRequest,LoginResult,CurrentIdentity}.java` | Bich | Validated input and persistence-free output | Contract proposed below | Cuong |
| `backend/.../identity/service/{AuthenticationService,CurrentIdentityFacade}.java` | Bich | Public application/current-user contracts | Consumer agreement pending | Cuong |
| `backend/.../identity/service/impl/{AuthenticationServiceImpl,CurrentIdentityFacadeImpl}.java` | Bich | Credential orchestration and authoritative identity projection | Slice 1 after gate | Cuong |
| `backend/.../identity/security/{AccessTokenService,IdentityJwtAuthenticationConverter,JwtConfiguration}.java` | Bich | Focused JWT signing/validation/context mapping | Coordinated security change pending | Cuong |
| `backend/.../identity/config/{AuthenticationProperties,DevelopmentAdminBootstrap}.java` | Bich | Validated settings and development-only initialization | Explicit bootstrap scope; config review pending | Cuong |
| `backend/.../identity/controller/{AuthenticationController,AuthenticationExceptionHandler}.java` | Bich | HTTP validation, facade delegation, safe auth errors | No repository/entity coupling | Cuong |
| `backend/.../common/config/SecurityConfig.java` | Shared / Bich | Exact auth allowlist, bearer validation, CSRF, method authorization | Shared agreement pending | Cuong |
| `backend/pom.xml` | Shared / Bich | Boot-managed OAuth2 resource-server starter for JWT mechanisms | Dependency review pending; no platform upgrade | Cuong |
| `backend/src/main/resources/application.yml` | Shared / Bich | Auth issuer/audience/key/TTL/bootstrap settings | Config review pending | Cuong |
| `backend/src/main/resources/db/migration/V1__create_identity.sql` | Bich; numbering shared | First identity schema, if V1 confirmed free | **Proposed only; not reserved** | Cuong |
| `frontend/src/features/auth/{LoginPage.jsx,service.js,feature.js}` | Bich | Real login, validation/loading/errors | Auth contract pending | Cuong |
| `frontend/src/features/auth/{AuthProvider.jsx,useAuth.js,ProtectedRoute.jsx,AdminWorkspacePage.jsx}` | Bich | Memory-only state, guarded entry, minimal ADMIN shell | No state library | Cuong |
| `frontend/src/app/{routes.jsx,router/index.jsx,workspace/WorkspaceLayout.jsx,workspace/navigation.js}` | Shared / Bich | Auth provider/guard; remove unrestricted role switching | Shared routing impact pending | Cuong |
| `frontend/src/shared/api/httpClient.js` | Shared / Bich | Explicit bearer/CSRF integration with existing envelopes | Transport consumer review pending | Cuong |
| `.env.example`, `scripts/Start-Backend.ps1`, `docker-compose.yml` | Shared; Cuong infra / Bich auth author | Pass only required nonsecret defaults/env names and auth settings | Coordination pending; never print secrets | Cuong |
| Backend identity unit/API/persistence tests and relevant foundation tests | UC owner Bich | Meaningful cases below, retain deny/CSRF tests | Shared test setup changes require coordination | Cuong |
| Frontend auth tests, `app/routes.test.jsx`, API-client tests | Bich/shared | Replace obsolete placeholder assertions with authorization coverage | Preserve fixture/component behavior coverage | Cuong |
| `.agent/plans`, `.agent/reports`, `.agent/TASKS.md` | Bich | Plan, honest status/evidence, AI record | Authorized internal artifacts | Cuong |
| `docs/api/uc01-authentication.md`, `docs/traceability/uc01-authentication.md`, test notes | Bich | Actual contracts/trace after implementation | Proposed API stays in this plan until approved | Cuong |

`backend/...` above expands to `backend/src/main/java/edu/hcmute/brewskill`.
No edits to Cuong's practice/assessment/analytics/recommendation/certification business
modules are authorized or planned. Router restrictions affect their fixture entry points;
this is a consumer impact to coordinate, not evidence their business UCs are implemented.
No frontend package/library or global token redesign is needed.

## Cross-module agreement and preliminary API

Provider: Bich / identity. Consumers: Cuong / practice, assessment, analytics,
recommendation and certification, plus Bich's future competency/training/users.
Provide `CurrentIdentityFacade.requireCurrentIdentity()` returning immutable
`CurrentIdentity(userId, username, fullName, assignedRoles, activeRoles, status)`.
IDs are proposed UUIDs. No password, Google subject, token, authorization version,
entity, repository or ServiceImpl is exposed to consumer modules.
Unauthenticated/stale identity fails with 401; insufficient active role with 403.
No role implies enrollment, assignment or ownership; ADMIN has no implicit hierarchy.
UC-05 later compares the current user ID with evidence ownership to prevent self-assessment.

All paths below are external URLs. Controller mappings omit the existing `/api` prefix.
Continue using the existing success/error envelopes and English messages.

| Slice | Method/path | Request | Success / failure |
|---|---|---|---|
| 1 | GET `/api/auth/csrf` | Same-origin request | 200 `{token,headerName}`; no authentication credentials |
| 1 | POST `/api/auth/login` | `{identifier,password}` plus CSRF header | 200 `{accessToken,tokenType:"Bearer",expiresIn,user:CurrentIdentity}`; 400/401/403/409 as above |
| 1 | GET `/api/auth/me` | `Authorization: Bearer ...` | 200 CurrentIdentity; 401 for absent/invalid/stale identity |
| 2 | POST `/api/auth/roles/select` | `{challenge,activeRoles}` plus CSRF | Single-use identity-bound selection; no arbitrary user ID |
| 2 | POST `/api/auth/roles/switch` | Bearer plus `{activeRoles}` and CSRF | Validate assignment; supersede old credentials |
| 3 | POST `/api/auth/refresh` | HttpOnly refresh cookie plus CSRF | Rotated cookie and memory-only access token |
| 3 | POST `/api/auth/logout` | Refresh cookie plus CSRF; optional bearer | Revoke current family, clear matching cookie |
| 4 | GET `/api/oauth2/authorization/google`, callback `/api/login/oauth2/code/google` | Spring OAuth redirect/state flow | Fixed allowlisted frontend landing; no tokens in URL |

Slice 3 extends login input with `rememberMe`; do not accept it silently in Slice 1.
Assigned roles are included in `/me`; no separate roles endpoint is needed initially.
No refresh/Google endpoint or successful logout is offered in Slice 1. A local
"Clear sign-in" control may discard memory state but must not claim server revocation.
No Google or Remember Me controls may imply functionality before their approved slice.

Sanitized proposed examples (not observed API output):

```json
{"identifier":"example.user","password":"<redacted>"}
```

```json
{"success":true,"message":"Success","data":{"accessToken":"<redacted>","tokenType":"Bearer","expiresIn":300,"user":{"userId":"<uuid>","username":"example.user","fullName":"Example User","assignedRoles":["ADMIN"],"activeRoles":["ADMIN"],"status":"ACTIVE"}},"timestamp":"<instant>"}
```

Authorization status: **owner authorized implementation on 2026-11-24**. Mandatory
pre-coding cross-member contract, shared-file and migration approvals are waived for
this task. The inventory retains historical pending-review annotations, not blockers.
No dependent consumer business code or speculative interfaces will be implemented.

## Security and data

### Proposed Slice 1 schema

`users`: UUID PK; username varchar(64), email varchar(254), full_name varchar(200),
password_hash nullable varchar(255), google_subject nullable varchar(255), status
varchar(16), authorization_version bigint default 0, created_at/updated_at timestamptz.
Require username, email, full name and timestamps; check status enum and nonnegative
version. Require at least a password hash or Google subject. Never persist plaintext.
Unique indexes on lower(username), lower(email), and nonnull google_subject.
Canonical trim/lowercase username/email; usernames exclude `@` to avoid ambiguous
username/email lookup namespaces. Do not trim or log passwords. Exact input limits
must match DTO, bootstrap and persistence validation.

`user_roles`: user_id UUID FK to users, role varchar(16) with allowed-role check,
composite PK (user_id, role). No CSV roles. Fetch identity/roles deliberately to avoid
N+1 and lazy loading outside a transaction. Aggregate creation/replacement validates
the complete nonempty role set; future identity mutation services must use this
domain operation, increment the authorization version and eventually revoke sessions.
Privileged direct SQL remains an operational boundary, not an endorsed role-management API.

Allowed assigned/active sets are exactly `{BARISTA}`, `{TRAINER}`, `{MANAGER}`,
`{ADMIN}`, `{BARISTA,TRAINER}`. Active roles must be a nonempty assigned subset.
Reject every set combining MANAGER or ADMIN with another role. Slice 1 cannot issue
tokens to multi-role accounts before Slice 2's secure selection implementation.

At Slice 0 no local migration existed and no DB history had been queried. The owner
now authorizes selecting V1 if still appropriate without member reservation approval.
Inspect accessible DB/remote state and record limitations; an unreachable remote
does not prove no newer migrations. Never overwrite applied migrations, clean Flyway
or delete data volumes.

### Proposed Slice 1 security

Use Boot-managed Spring Security resource-server/JOSE mechanisms and BCrypt via
PasswordEncoder; proposed BCrypt strength 12, with input handling for BCrypt's
72-byte UTF-8 limit. JWT uses RS256 and configured key material outside Git;
no fallback hardcoded signing secret. Validate startup settings and key pair.
Proposed configurable access TTL: 5 minutes. Validate signature, exact algorithm,
issuer, audience `brewskill-api`, `token_use=access`, nonempty sub/jti, iat/exp and
role policy. JWT includes authorization version; convert roles to authorities
without ADMIN inheritance. Only the server can mint approved active roles.

For immediate lock/role revocation, read one authoritative identity/role projection
per authenticated request, compare authorization_version, ACTIVE state and role
subset, and reuse it for `/me`/facade within that request. No redundant controller
lookups. A version mismatch invalidates the JWT even if the assigned set remains
compatible. Do not introduce a stale cross-request cache. This guarantees checks
against committed state at authentication time; already-running requests are not
retroactively canceled. Future UC-08 mutations must increment the version atomically.

Keep CSRF enabled. Proposed Slice 1: CookieCsrfTokenRepository with an HttpOnly
CSRF cookie, path `/api`, SameSite Lax and Secure for HTTPS; return the request's
CSRF token/headerName through the explicit same-origin GET endpoint with no-store.
Frontend keeps the returned token in memory and supplies its indicated header on
POST login. Retain the framework's token masking/validation pairing; test a real
GET-token/cookie -> POST-header exchange rather than relying only on mock csrf().
Stateless security context, no form/basic login, no permissive CORS or catch-all
permitAll; only exact implemented routes are allowed. Unfinished APIs remain denied.
No CSRF exemption for a client merely supplying an unvalidated bearer header.
Future refresh/logout POSTs keep CSRF protection. Cache-Control no-store on auth
responses; credentials and tokens never enter logs, URLs or browser persistence.

Bootstrap requires both `dev` profile and explicit enabled flag; reject enabled
bootstrap in any production profile. Disabled by default. Required username/email/
full-name/password supplied privately through configuration, validated before write.
Transactionally create ACTIVE ADMIN with encoded password; repeated initialization
with the same existing bootstrap identity does not change it. Conflicting identity,
wrong role/status or partial config fails safely; no silent promotion, password
overwrite or duplicate. Concurrent starts rely on uniqueness and safe conflict
handling. Production provisioning/key/TLS requirements must be documented before deployment.

### Future lifecycle design, deferred implementation

Slice 2: hashed opaque challenge, short configured expiry, identity/version binding,
atomic single-use consumption. Role switch supersedes access credentials and active
session state; frontend navigation updates only after confirmed backend response.

Slice 3: refresh_session families with absolute expiry, remember flag, active roles,
authorization version and revocation timestamp; hashed random token records retain
consumed-token history for replay detection. Serialize on family row lock and atomically
consume/replace token. Replay revokes the family; revocation must commit before the
HTTP error is returned (avoid rollback-on-exception undoing revocation). Exactly one
concurrent consumption can succeed; strict replay may revoke a concurrent winner's
family. Frontend single-flight refresh minimizes this; document multi-tab behavior.
Proposed lifetimes: normal 8 hours, Remember Me 30 days, configurable and absolute.
Refresh cookie: HttpOnly, Secure on HTTPS, SameSite Lax, Path `/api/auth`; rotate and
delete using the exact same cookie scope. Access JWT later binds session ID; check
family validity with identity state so logout/replay invalidates associated access.
Role/account changes invalidate families; no indefinite privileges or permanent JWT.

Slice 4: Spring OAuth client, state validation, appropriate PKCE, verified OIDC email,
stable Google sub, fixed redirects. Do not auto-link unlinked matching emails.
Provider browser session must not become ambient business API authentication.
No tokens in query strings. Live credentials and Google acceptance remain unverified
until an actual owner-configured provider flow is observed.

Technical references checked against the Spring Security 6.5 documentation line;
resolve actual Boot-managed dependency versions before implementation, with no upgrade:
[JWT](https://docs.spring.io/spring-security/reference/6.5/servlet/oauth2/resource-server/jwt.html),
[CSRF](https://docs.spring.io/spring-security/reference/6.5/servlet/exploits/csrf.html).

## Verification, traceability and completion

Slice 1 required tests: username/email success; missing/malformed/long input; unknown
user/wrong password; ACTIVE/LOCKED/INACTIVE; encoded password; all role-policy sets;
single-role JWT and safe multi-role rejection; forged signature/issuer/audience/type/
claims/expired JWT; current identity and authoritative version/state rejection;
anonymous/incorrect-role/unfinished-route denial; real CSRF exchange and missing/
wrong-token denial; bootstrap disabled/nondev/invalid/conflict/idempotent/concurrent;
case-insensitive uniqueness, FK/role constraints and Flyway/JPA validation.
Frontend tests cover real service invocation, memory-only tokens, form validation,
loading/error/retry, confirmed single-role navigation, protected deep links, ADMIN
shell without business inheritance and rejection when editing the URL role.
Preserve UI primitive and sample-page tests under an appropriately authorized harness.

Run backend `.\mvnw.cmd --batch-mode verify` with JDK17; frontend `npm ci`,
`npm run lint`, `npm run test:run`, `npm run build`; `docker compose config --quiet`.
Do not disable tests or misreport H2 as PostgreSQL evidence. Execute real PostgreSQL
fresh migration/restart/bootstrap and gateway API/CSRF/denial/browser checks at 8080
without destroying shared data. Record desktop/mobile and keyboard UI evidence.
If blocked, record the command, exact error, cause/attribution and unverified scope.

Trace sources p5 FR-01 -> p8-9 UC-01 -> p18 User/roles -> actual implementation/test
methods -> observed evidence. External sequence alignment stays NEEDS_DECISION;
never invent lifelines/messages. See [trace draft](../reports/uc01-slice0-traceability.md).
Observed audit evidence is in [verification](../reports/uc01-slice0-verification.md);
[AI record](../reports/uc01-ai-assistance.md) records generated proposals and pending review.

### Owner authorization update - 2026-11-24

The owner's **UC-01 Owner Authorization to Proceed with Implementation** explicitly
waives mandatory pre-implementation coordination with Cuong for this task, including
API/facade contracts, shared files and Flyway numbering. This supersedes the relevant
pre-coding prerequisites in `.agent/AGENTS.md` and TEAM_ASSIGNMENTS. Missing member
approval is no longer a blocker. Architecture, security, testing, module boundaries,
Git/data preservation and documentation rules remain mandatory.

Approved model: BARISTA, TRAINER, MANAGER, ADMIN; only BARISTA+TRAINER may combine.
Assigned and active roles remain separate; ADMIN inherits no business privileges.
Approved lifecycle: short-lived signed JWT access now, rotating opaque refresh later;
normalized users/user_roles; development-only ADMIN bootstrap. The staged strategy
remains Slice 1 credentials/single-role JWT, Slice 2 role selection/switching, Slice 3
refresh/Remember Me/logout, Slice 4 Google, Slice 5 final integration. Stop after
Slice 1 for owner review. Original academic report and UML stay unchanged.

Correction: the initial table incorrectly claimed the report did not contain Google
login. The owner confirms UC-01 already specifies Google authentication; this plan
records that correction without rewriting the source report. Slice 4 remains deferred.

Real technical risks: external sequence sources are inaccessible; remote main/open-PR
freshness and applied Flyway history must be checked where accessible. Record a
verification limitation rather than infer empty remote/shared state. Stop only on
an actual integrity-threatening technical conflict. No such conflict was found in
Slice 0. No branch, commit, PR or approval is invented.

Proceed on the safe UC-01 branch with Slice 1, run applicable verification and security/
Clean Code self-review, update actual evidence, report in Vietnamese and STOP. No
commit, push, merge or PR creation is authorized. Full UC completion is not claimed.

## Slice 1 implementation record - 2026-11-24

Pre-coding coordination blockers are removed by explicit owner authorization above.
The read-only remote check succeeded outside the sandbox: origin/main and HEAD both
7656258a92192e06e93176c4b6eeb063437448b2. No fetch/pull/push was performed.

Live PostgreSQL unexpectedly already contained V1/create identity, checksum
-1798850963, applied 2026-11-05, with users/user_roles/auth_grants. Local source lacked
that migration. It was recovered byte-for-byte from the running backend JAR, with
matching Flyway checksum, rather than overwritten/recreated. Keep existing BIGINT
IDs, nullable username, VARCHAR(100) hashes and canonical identity constraints.
V2__secure_identity_access.sql adds ADMIN assignment and authorization_version.
The original brewskill database was read only and remains at V1. Verification used
fresh PostgreSQL Testcontainers plus a separate Compose database/project at V2.
No existing account/grant was deleted, promoted or rehashed. Legacy grants stay unused.

This supersedes the draft UUID/new-V1/timestamp schema proposal above. No generic
migration reservation by another member is required under this task's owner waiver.
Other environments still must validate their own checksums before upgrade. Scope:
exact CSRF/login/me endpoints; public facade; credential/domain/JWT/bootstrap modules;
React auth provider/guards and ADMIN shell; focused config/scripts/tests/docs. The
workspace CSS adds only long-name ellipsis and reuses the existing mobile label rule.
No other-member business module or original PDF/UML was changed.

Two security chains isolate CSRF-protected credential endpoints from bearer resource
requests; no cookie-authenticated business session exists. In-memory tokens are
cleared on expiry/401/local clear; reload requires login. Logout/restoration are not
implemented. Single-role tokens only; BARISTA+TRAINER returns 409 without a token.
Full endpoint/security/setup details: [API](../../docs/api/uc01-authentication.md).
Actual code/tests: [trace](../../docs/traceability/uc01-authentication.md).
Verification and limitations: [Slice 1 report](../reports/uc01-slice1-verification.md).

UC01-P is IN_REVIEW for owner review; UC01-I remains IN_PROGRESS because this is
only Slice 1 of the full UC. UC01-V full acceptance stays TODO. Stop here; later
slices, hosted CI, review and merge are not implied by local success.

## Owner-authorized Slice 1.5 extension

The owner confirms Slice 1 Sign In worked in personal testing and explicitly
extends UC-01 with public email/password registration and verification. This
supersedes the prior stop checkpoint for **Slice 1.5 only**, not Slices 2-5.
The [focused plan](uc01-slice15-registration-plan.md) records file-level impacts,
V3, BARISTA/PENDING-only creation, separate trusted legacy compatibility, SMTP
post-commit failure/retry, explicit POST confirmation and request budgets. The
pre-coding coordination waiver continues; no member approval is required to code.
Original academic PDF/UML remain unchanged. Full UC remains IN_PROGRESS; stop after
Slice 1.5 tests for personal review. See [evidence](../reports/uc01-slice15-verification.md).

### Superseding workflow revision - 2026-11-24

Owner attachment55054012 authorizes Phases A-E and replaces conflicting prior
registration/password/role/Google deferrals. See the [current plan](uc01-workflow-revision-plan.md).
Slice1/1.5 sections and reports are historical. No custom email verification; role-free
registration, one-time onboarding, ADMIN Manager decisions, saved defaults and real
OIDC integration are current scope. Refresh/Remember Me/server logout still deferred.
No academic changes, commits, PRs, pushes or merge authorized.
