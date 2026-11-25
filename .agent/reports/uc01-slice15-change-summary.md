# UC-01 Slice 1.5 - incremental file summary

Date:2026-11-24. Branch:feature/uc01-authentication. Uncommitted working tree.
Compared with the source snapshot before Slice1.5: **32 new files, 36 extended files; 68 total**.
Existing Slice0/1 files are retained; V1/V2 hashes are unchanged. No original PDF/UML or other-member business module changed.
Private runtime env, mail tokens, logs, JARs, screenshots from historical regression and build output are excluded.

| Change in this slice | File |
|---|---|
| Extended | [.agent/DESIGN.md](../../.agent/DESIGN.md) |
| Extended | [.agent/PROJECT_CONTEXT.md](../../.agent/PROJECT_CONTEXT.md) |
| Extended | [.agent/TASKS.md](../../.agent/TASKS.md) |
| Extended | [.agent/plans/uc01-authentication-plan.md](../../.agent/plans/uc01-authentication-plan.md) |
| New | [.agent/plans/uc01-slice15-registration-plan.md](../../.agent/plans/uc01-slice15-registration-plan.md) |
| New | [.agent/reports/evidence/uc015-check-email-desktop.png](../../.agent/reports/evidence/uc015-check-email-desktop.png) |
| New | [.agent/reports/evidence/uc015-signup-desktop.png](../../.agent/reports/evidence/uc015-signup-desktop.png) |
| New | [.agent/reports/evidence/uc015-signup-mobile.png](../../.agent/reports/evidence/uc015-signup-mobile.png) |
| New | [.agent/reports/evidence/uc015-verified-signin-desktop.png](../../.agent/reports/evidence/uc015-verified-signin-desktop.png) |
| New | [.agent/reports/evidence/uc015-verify-desktop.png](../../.agent/reports/evidence/uc015-verify-desktop.png) |
| New | [.agent/reports/evidence/uc015-verify-mobile.png](../../.agent/reports/evidence/uc015-verify-mobile.png) |
| Extended | [.agent/reports/uc01-ai-assistance.md](../../.agent/reports/uc01-ai-assistance.md) |
| New | [.agent/reports/uc01-slice15-change-summary.md](../../.agent/reports/uc01-slice15-change-summary.md) |
| New | [.agent/reports/uc01-slice15-verification.md](../../.agent/reports/uc01-slice15-verification.md) |
| Extended | [.env.example](../../.env.example) |
| Extended | [README.md](../../README.md) |
| Extended | [backend/pom.xml](../../backend/pom.xml) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/README.md](../../backend/src/main/java/edu/hcmute/brewskill/identity/README.md) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/config/RegistrationProperties.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/RegistrationProperties.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationExceptionHandler.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationExceptionHandler.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/controller/RegistrationController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/RegistrationController.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/dao/EmailVerificationRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/EmailVerificationRepository.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/EmailVerificationStatus.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/EmailVerificationStatus.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/RegistrationRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/RegistrationRequest.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/ResendVerificationRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/ResendVerificationRequest.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/VerificationRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/VerificationRequest.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/entity/EmailVerificationToken.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/EmailVerificationToken.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/mail/SmtpVerificationEmailSender.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/mail/SmtpVerificationEmailSender.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/mail/VerificationEmailSender.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/mail/VerificationEmailSender.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/security/RegistrationRateLimiter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/RegistrationRateLimiter.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/security/VerificationTokens.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/VerificationTokens.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/service/RateLimitFailure.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/RateLimitFailure.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/service/RegistrationService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/RegistrationService.java) |
| Extended | [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java) |
| New | [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/RegistrationServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/RegistrationServiceImpl.java) |
| Extended | [backend/src/main/resources/application.yml](../../backend/src/main/resources/application.yml) |
| Extended | [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) |
| New | [backend/src/main/resources/db/migration/V3__email_verification.sql](../../backend/src/main/resources/db/migration/V3__email_verification.sql) |
| New | [backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java) |
| New | [backend/src/test/java/edu/hcmute/brewskill/identity/VerificationMailTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/VerificationMailTest.java) |
| Extended | [deployment/nginx/default.conf](../../deployment/nginx/default.conf) |
| Extended | [docker-compose.yml](../../docker-compose.yml) |
| Extended | [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) |
| Extended | [docs/api/README.md](../../docs/api/README.md) |
| Extended | [docs/api/uc01-authentication.md](../../docs/api/uc01-authentication.md) |
| New | [docs/api/uc01-registration.md](../../docs/api/uc01-registration.md) |
| Extended | [docs/design/UI_DESIGN_SYSTEM.md](../../docs/design/UI_DESIGN_SYSTEM.md) |
| Extended | [docs/development/DEPENDENCIES.md](../../docs/development/DEPENDENCIES.md) |
| Extended | [docs/development/SETUP.md](../../docs/development/SETUP.md) |
| Extended | [docs/testing/README.md](../../docs/testing/README.md) |
| Extended | [docs/traceability/README.md](../../docs/traceability/README.md) |
| New | [docs/traceability/uc01-registration.md](../../docs/traceability/uc01-registration.md) |
| Extended | [frontend/index.html](../../frontend/index.html) |
| Extended | [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) |
| New | [frontend/src/features/auth/EmailVerificationPage.jsx](../../frontend/src/features/auth/EmailVerificationPage.jsx) |
| Extended | [frontend/src/features/auth/LoginPage.jsx](../../frontend/src/features/auth/LoginPage.jsx) |
| Extended | [frontend/src/features/auth/README.md](../../frontend/src/features/auth/README.md) |
| New | [frontend/src/features/auth/RegistrationPage.jsx](../../frontend/src/features/auth/RegistrationPage.jsx) |
| New | [frontend/src/features/auth/registration.test.jsx](../../frontend/src/features/auth/registration.test.jsx) |
| Extended | [frontend/src/features/auth/service.js](../../frontend/src/features/auth/service.js) |
| Extended | [frontend/src/features/auth/service.test.js](../../frontend/src/features/auth/service.test.js) |
| Extended | [scripts/Start-Backend.ps1](../../scripts/Start-Backend.ps1) |

[Actual verification](uc01-slice15-verification.md), [API](../../docs/api/uc01-registration.md), [trace](../../docs/traceability/uc01-registration.md).
No commit, push, PR or merge. Stop for owner review after Slice1.5.
