> Historical slice trace: current behavior and tests are mapped in [workflow revision](uc01-workflow-revision.md). Email verification has been removed by the newer owner decision.

# UC-01 Slice 1 - requirement / responsibility / code / test trace

Date: 2026-11-24. Requirements: FR-01, NFR-01; owner-approved expanded identity design.
Owner: Bich. Other-member review: not performed; pre-coding coordination explicitly
waived by the owner. Branch: feature/uc01-authentication; uncommitted baseline 7656258.
No PR, hosted CI or merge claimed. See [API](../api/uc01-authentication.md),
[plan](../../.agent/plans/uc01-authentication-plan.md),
[verification](../../.agent/reports/uc01-slice1-verification.md).

Sources: report p5 FR-01, p6 NFR-01, p8-9 UC-01, p16-17 UC-08 dependency, embedded
Class Diagram p18; current owner's four-role/JWT/bootstrap and staged instructions.
External sequence source remains inaccessible; the table maps report steps and
responsibilities, not invented UML message names. Original report/UML unchanged.

| Source step / decision | Responsibility | Code | Test | Observed evidence | Status |
|---|---|---|---|---|---|
| UC-01 p8 main 1-2; p9 missing credentials | Validate input and send real login | auth/LoginPage, auth/service; identity LoginRequest / AuthenticationController.login | routes validation/loading/network tests; integration rejectsMissingOversizedMultibyteAndUnknownFields | Vitest and API through gateway | MATCH |
| UC-01 p8 main 3; p9 invalid credentials | Canonical lookup and password check | AuthenticationServiceImpl.login -> UserRepository.findByIdentifier | canonical username/email, wrong/unknown user tests; BCrypt hash assertion | Real PostgreSQL + security filters | MATCH |
| UC-01 p9 account states | Verify ACTIVE before issuing token | AuthenticationServiceImpl; IdentityJwtAuthenticationConverter | unavailable status/wrong password; lock after login | PostgreSQL integration | MATCH |
| p18 User and roles; four-role owner policy | Normalized assignment / invariant | User, Role, AccountStatus, RolePolicy; recovered V1 and forward V2 | all 16 role subsets, active subsets, constraints, invalid assignments | PostgreSQL migrations / unit tests | ADAPTED |
| Owner short-lived JWT | Sign and validate access claims | AccessTokenService, JwtConfiguration, AccessClaimsValidator | invalid issuer/audience/type/dates/roles/version/signature and keys | Spring Security with actual signed tokens | ADAPTED |
| Owner immediate revocation | Authoritative account and version | IdentityJwtAuthenticationConverter; User @Version; CurrentIdentityFacadeImpl | role removal/addition, account lock and deletion | Real commits followed by actual bearer requests | ADAPTED |
| NFR-01; owner no implicit ADMIN privileges | Deny unfinished APIs / role-aware shell | SecurityConfig; ProtectedRoute; WorkspaceLayout; ModuleAccess; AdminWorkspacePage | ADMIN denied business APIs and foreign workspace/module routes | API and browser evidence | ADAPTED |
| Owner CSRF policy | Cookie and masked-header exchange | credentialEndpoints chain; AuthenticationController.csrf; authService.signIn | real token/cookie/header, missing/wrong token, valid bearer cannot bypass login CSRF | MockMvc with real CSRF exchange + live gateway | ADAPTED |
| Initial account owner decision; UC-08 dependency | Development-only idempotent ADMIN | DevelopmentAdminBootstrap, UserRepository.acquireBootstrapLock | disabled/nondev/config/conflict/idempotence/concurrent tests | PostgreSQL advisory lock and actual backend restart check | ADAPTED |
| UC-01 p8 dashboard redirect | Confirm server identity and guard route | AuthProvider / WorkspacePage / navigation | sign-in/current-user check, auth/role URL guards, memory expiry, role-aware public fallback | 30 frontend tests + desktop/mobile browser | MATCH |
| UC-01 p8 multiple roles; new simultaneous active roles | Challenge, selection, switching | Deferred Slice 2; current 409 issues no token | multiRoleAndInvalidAssignmentsNeverReceiveAccessTokens | Safe rejection only, no role flow acceptance | MISSING - deferred |
| UC-01 p8 Remember Me; rotating refresh/logout | Persistent session lifecycle | Deferred Slice 3; legacy auth_grants unused | no simulated refresh or logout; memory clearing tested | No session lifecycle acceptance | MISSING - deferred |
| UC-01 Google authentication (owner correction to audit) | Real verified provider login | Deferred Slice 4 | No fake Google success | Live provider unverified | MISSING - deferred |
| External UC-01 Sequence Diagram | Exact lifeline/message alignment | Source unavailable | Cannot claim message-level match | Access failure recorded in Slice 0 | NEEDS_DECISION |

All Java paths above are under `backend/src/main/java/edu/hcmute/brewskill/identity`
except common/config/SecurityConfig. Auth frontend paths are under features/auth.
Tests are under backend/src/test/.../identity and frontend/src/app/routes.test.jsx /
features/auth/service.test.js. No cross-module DAO/entity access or consumer business
implementation was added. BR-01/02/03 and UC-05 self-assessment remain future UC gates.
