# Verification

Backend: `.\mvnw.cmd --batch-mode verify` (Linux `./mvnw --batch-mode verify`).
Includes Java/Maven Enforcer, compilation, JUnit/Mockito, ArchUnit, Spotless and
JaCoCo report at `backend/target/site/jacoco/index.html`.

Tests cover application context with Flyway enabled, health response and failed
dependency response, deny-by-default routes for anonymous/authenticated callers,
CSRF and method restrictions, connection cleanup/failure, and controller layer
dependencies. UC-01 replaces the context's H2 datasource with PostgreSQL 17 through
Testcontainers JDBC; Maven verification now needs Docker access. Testcontainers uses
its own disposable database/container and never touches the development database.
It covers V1-V4 migration validation, legacy-data preservation, password/JWT/current
identity, version/state revocation, real CSRF cookie/header exchange, constraints
and concurrent bootstrap. Test-only signing keys are generated under ignored target/.
No business-module rule is allowed to pass on fabricated placeholder classes.

Frontend: `npm ci`, `npm run lint`, `npm run test:run`, `npm run build`.
React Testing Library tests identify the project/status and navigation; HTTP client
tests cover success, denied requests, unreachable backend and invalid responses.
Authentication tests cover validation/loading/failures, compatible-role login, protected
URLs/modules, isolated ADMIN, memory lifetime/clearing and provider availability/error behavior.

Current authentication workflow revision replaces obsolete verification/mail tests with
role-free registration, final Unicode password boundaries, onboarding replay/expiry/
concurrency, persisted role defaults and ADMIN approval/rejection. Google integration
uses a local provider with real signed ID tokens/JWKS/token/UserInfo, exercising Spring
state/nonce/PKCE and cookie handoff. Live Google remains separately unverified.

Maven verify uses real PostgreSQL17 Testcontainers for context, fresh and V3 upgrade;
no H2 or disabled negative tests. Frontend npm ci/check retains shared UI/route tests
and adds restricted/pending/combined-role/admin/Google outcomes. Real review gateway
browser/API evidence and actual counts: [revision report](../../.agent/reports/uc01-workflow-revision-verification.md).

Current final single-role implementation and actual rerun results: [report](../../.agent/reports/uc01-single-role-verification.md). Earlier counts/multi-role evidence are historical.

Current [Profile/ADMIN verification](../../.agent/reports/uc01-profile-admin-verification.md)
records the 2026-11-26 build, backend88/frontend68 tests and real localhost8080 checks.
[Manual Profile/ADMIN steps](../development/LOCAL_ADMIN_PROFILE.md) reuse the existing
ignored local environment and preserve database/keys/volumes.

UC-06 manual procedure: [uc06-view-competency-analytics-manual.md](uc06-view-competency-analytics-manual.md).