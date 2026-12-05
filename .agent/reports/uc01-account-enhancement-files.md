# UC01 account enhancement source manifest

Generated from the actual unstaged working tree on feature/uc01-authentication,
baseline921c55fc6efcaaf4ce9518fd7ba498b9f5f2024e. Ignored runtime logs, backup,
credentials and test mail are excluded. No file is removed. No commit is created.

## Added files

- `.agent/plans/uc01-account-enhancement-plan.md`
- `.agent/plans/uc01-remembered-login-plan.md`
- `.agent/reports/uc01-account-enhancement-files.md`
- `.agent/reports/uc01-account-enhancement-verification.md`
- `backend/src/main/java/edu/hcmute/brewskill/identity/config/AccountSecurityProperties.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/config/IdentityMailConfiguration.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/AccountSecurityController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/SessionController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/SessionCookies.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/AccountSecurityRequests.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/mail/IdentityEmailSender.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/mail/SmtpIdentityEmailSender.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityOtp.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/RefreshSessions.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/AccountSecurityService.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/SessionService.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AccountSecurityServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/SessionServiceImpl.java`
- `backend/src/main/resources/db/migration/V12__account_security.sql`
- `backend/src/test/java/edu/hcmute/brewskill/identity/AccountSecurityIntegrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/AccountSecurityMigrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/AccountSecurityRateLimitTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/SessionIntegrationTest.java`
- `docs/api/uc01-account-security.md`
- `docs/design/uc01-account-security.md`
- `docs/development/UC01_ACCOUNT_SECURITY.md`
- `docs/requirements/business-rules/uc01-account-security.md`
- `docs/traceability/uc01-account-security.md`
- `frontend/src/features/auth/ForgotPasswordPage.jsx`
- `frontend/src/features/auth/OtpVerification.jsx`
- `frontend/src/features/auth/PasswordStrength.jsx`
- `frontend/src/features/auth/RecoveryEmail.jsx`
- `frontend/src/features/auth/accountSecurity.test.jsx`
- `frontend/src/features/auth/rememberedLogin.js`
- `frontend/src/features/auth/rememberedLogin.test.jsx`
- `scripts/Initialize-AccountSecurity.ps1`

## Modified files

- `.agent/DESIGN.md`
- `.agent/PROJECT_CONTEXT.md`
- `.agent/TASKS.md`
- `.agent/reports/uc01-ai-assistance.md`
- `.env.example`
- `README.md`
- `backend/pom.xml`
- `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/README.md`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/GoogleAuthenticationController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/OnboardingController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/ProfileController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginRequest.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginResult.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/mapper/IdentityMapper.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessTokenService.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleLoginHandlers.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleOAuthConfiguration.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityContexts.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/security/RegistrationRateLimiter.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationCompletion.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/GoogleIdentityService.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ProfileServiceImpl.java`
- `backend/src/main/resources/application.yml`
- `backend/src/main/resources/db/migration/README.md`
- `backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/IdentityTestInitializer.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/OnboardingMigrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/ProfileIntegrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java`
- `docker-compose.yml`
- `docs/TEAM_ASSIGNMENTS.md`
- `docs/api/uc01-authentication.md`
- `docs/api/uc01-google.md`
- `docs/api/uc01-profile.md`
- `docs/requirements/business-rules/README.md`
- `docs/testing/uc01-workflow-manual.md`
- `frontend/src/app/routes.jsx`
- `frontend/src/app/routes.test.jsx`
- `frontend/src/features/auth/AuthProvider.jsx`
- `frontend/src/features/auth/LoginPage.jsx`
- `frontend/src/features/auth/OnboardingPage.jsx`
- `frontend/src/features/auth/ProfilePage.jsx`
- `frontend/src/features/auth/ProtectedRoute.jsx`
- `frontend/src/features/auth/README.md`
- `frontend/src/features/auth/RegistrationPage.jsx`
- `frontend/src/features/auth/SharedUserMenu.jsx`
- `frontend/src/features/auth/onboarding.test.jsx`
- `frontend/src/features/auth/profile.test.jsx`
- `frontend/src/features/auth/service.js`
- `scripts/Start-Backend.ps1`

## Shared scope and review

Owner explicitly approved the plan and V12 allocation. Cuong review before merge
remains pending for every shared path below:

- `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java`: exact auth endpoints/CSRF and bearer session validation wiring.
- `backend/pom.xml`, `backend/src/main/resources/application.yml`: Boot mail starter and SMTP/session policies.
- `backend/src/main/resources/db/migration/V12__account_security.sql` and migration `README.md`: owner-allocated forward identity migration and immutable applied evidence.
- `docker-compose.yml`, `.env.example`: scoped auth/SMTP forwarding and opt-in local Mailpit; this is the only Cuong-owned deployment impact.
- `frontend/src/app/routes.jsx` and `routes.test.jsx`: recovery route and existing auth restoration compatibility.
- `scripts/Start-Backend.ps1`, `scripts/Initialize-AccountSecurity.ps1`: scoped secret preservation and local environment initialization.
- `README.md`, `.agent/DESIGN.md`, `.agent/PROJECT_CONTEXT.md`, `.agent/TASKS.md`, `docs/TEAM_ASSIGNMENTS.md`: current contract, evidence, status and owner allocation.

All other paths belong to UC01 documentation/implementation/tests, except the
Bich-owned `TrainingMigrationTest.java` global migration-count/historical-fixture
adjustment. Its data/checksum/fail-closed assertions remain. No UC04/05/06/07
business source, tests, docs or SQL is edited. No global CSS, shared UI primitive,
frontend package/lockfile, Dockerfile, gateway configuration or CI workflow changes.

Counts: 36 added, 60 modified, 0 removed.
