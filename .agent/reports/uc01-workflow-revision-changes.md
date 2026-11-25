# UC-01 workflow revision file changes

Incremental to the preserved Slice1/1.5 working tree, not to main. No commit/staging.

52 created, 58 modified, 10 removed. Counts include this manifest and final synthetic UI screenshots.

## Created

| File | Purpose |
|---|---|
| [.agent/plans/uc01-workflow-revision-plan.md](../plans/uc01-workflow-revision-plan.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/evidence/uc01-revision-admin-requests-desktop.png](evidence/uc01-revision-admin-requests-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-combined-desktop.png](evidence/uc01-revision-combined-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-combined-mobile.png](evidence/uc01-revision-combined-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-manager-mobile.png](evidence/uc01-revision-manager-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-pending-mobile.png](evidence/uc01-revision-pending-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-rejected-desktop.png](evidence/uc01-revision-rejected-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-roles-desktop.png](evidence/uc01-revision-roles-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-roles-mobile.png](evidence/uc01-revision-roles-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-signin-desktop.png](evidence/uc01-revision-signin-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-signup-desktop.png](evidence/uc01-revision-signup-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-revision-signup-mobile.png](evidence/uc01-revision-signup-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/uc01-workflow-revision-changes.md](uc01-workflow-revision-changes.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/uc01-workflow-revision-verification.md](uc01-workflow-revision-verification.md) | Owner decisions, current contracts, traceability and honest verification |
| [backend/src/main/java/edu/hcmute/brewskill/identity/config/GoogleProperties.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/GoogleProperties.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/controller/GoogleAuthenticationController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/GoogleAuthenticationController.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/controller/ManagerApprovalController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/ManagerApprovalController.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/controller/OnboardingController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/OnboardingController.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/ManagerRequestRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/ManagerRequestRepository.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/domain/OnboardingStatus.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/OnboardingStatus.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/ManagerRequestView.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/ManagerRequestView.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/OnboardingState.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/OnboardingState.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/RoleSelection.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/RoleSelection.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/entity/ManagerRoleRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/ManagerRoleRequest.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleLoginHandlers.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleLoginHandlers.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleOAuthConfiguration.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/GoogleOAuthConfiguration.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityContexts.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityContexts.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/OpaqueTokens.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/OpaqueTokens.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationCompletion.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationCompletion.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/GoogleIdentityService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/GoogleIdentityService.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/ManagerApprovalService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/ManagerApprovalService.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/OnboardingService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/OnboardingService.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerApprovalServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerApprovalServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerRequestViews.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerRequestViews.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/resources/db/migration/V4__role_onboarding.sql](../../backend/src/main/resources/db/migration/V4__role_onboarding.sql) | Forward schema / migration documentation |
| [backend/src/test/java/edu/hcmute/brewskill/identity/GoogleOAuthIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/GoogleOAuthIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/IdentityHttp.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/IdentityHttp.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/ManagerApprovalIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/ManagerApprovalIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/OnboardingMigrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/OnboardingMigrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/PasswordPolicyTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/PasswordPolicyTest.java) | Meaningful regression / authorization / provider / migration tests |
| [docs/api/uc01-google.md](../../docs/api/uc01-google.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-onboarding.md](../../docs/api/uc01-onboarding.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/testing/uc01-workflow-manual.md](../../docs/testing/uc01-workflow-manual.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/uc01-workflow-revision.md](../../docs/traceability/uc01-workflow-revision.md) | Owner decisions, current contracts, traceability and honest verification |
| [frontend/src/features/auth/GoogleCompletePage.jsx](../../frontend/src/features/auth/GoogleCompletePage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/ManagerRequestsPage.jsx](../../frontend/src/features/auth/ManagerRequestsPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/OnboardingPage.jsx](../../frontend/src/features/auth/OnboardingPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/authNavigation.js](../../frontend/src/features/auth/authNavigation.js) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/onboarding.test.jsx](../../frontend/src/features/auth/onboarding.test.jsx) | Meaningful regression / authorization / provider / migration tests |
| [frontend/src/features/auth/passwordPolicy.js](../../frontend/src/features/auth/passwordPolicy.js) | Authentication/onboarding/approval UI and API transport |

## Modified

| File | Purpose |
|---|---|
| [.agent/DESIGN.md](../DESIGN.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/PROJECT_CONTEXT.md](../PROJECT_CONTEXT.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/TASKS.md](../TASKS.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/plans/uc01-authentication-plan.md](../plans/uc01-authentication-plan.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/uc01-ai-assistance.md](uc01-ai-assistance.md) | Owner decisions, current contracts, traceability and honest verification |
| [.env.example](../../.env.example) | Focused dependency/environment/deployment integration |
| [README.md](../../README.md) | Owner decisions, current contracts, traceability and honest verification |
| [backend/pom.xml](../../backend/pom.xml) | Focused dependency/environment/deployment integration |
| [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) | Exact-path JWT, credential and OAuth security boundaries |
| [backend/src/main/java/edu/hcmute/brewskill/identity/README.md](../../backend/src/main/java/edu/hcmute/brewskill/identity/README.md) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/config/RegistrationProperties.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/RegistrationProperties.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/controller/RegistrationController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/RegistrationController.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginResult.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginResult.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/RegistrationRateLimiter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/RegistrationRateLimiter.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/RegistrationService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/RegistrationService.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/RegistrationServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/RegistrationServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/resources/application.yml](../../backend/src/main/resources/application.yml) | Focused dependency/environment/deployment integration |
| [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Forward schema / migration documentation |
| [backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [deployment/nginx/default.conf](../../deployment/nginx/default.conf) | Focused dependency/environment/deployment integration |
| [docker-compose.yml](../../docker-compose.yml) | Focused dependency/environment/deployment integration |
| [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/README.md](../../docs/api/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-authentication.md](../../docs/api/uc01-authentication.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-registration.md](../../docs/api/uc01-registration.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/architecture/README.md](../../docs/architecture/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/design/UI_DESIGN_SYSTEM.md](../../docs/design/UI_DESIGN_SYSTEM.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/development/DEPENDENCIES.md](../../docs/development/DEPENDENCIES.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/development/SETUP.md](../../docs/development/SETUP.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/testing/README.md](../../docs/testing/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/README.md](../../docs/traceability/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/uc01-authentication.md](../../docs/traceability/uc01-authentication.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/uc01-registration.md](../../docs/traceability/uc01-registration.md) | Owner decisions, current contracts, traceability and honest verification |
| [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) | Shared router/workspace integration |
| [frontend/src/app/routes.test.jsx](../../frontend/src/app/routes.test.jsx) | Meaningful regression / authorization / provider / migration tests |
| [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Shared router/workspace integration |
| [frontend/src/app/workspace/navigation.js](../../frontend/src/app/workspace/navigation.js) | Shared router/workspace integration |
| [frontend/src/features/auth/AdminWorkspacePage.jsx](../../frontend/src/features/auth/AdminWorkspacePage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/AuthProvider.jsx](../../frontend/src/features/auth/AuthProvider.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/LoginPage.jsx](../../frontend/src/features/auth/LoginPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/ProtectedRoute.jsx](../../frontend/src/features/auth/ProtectedRoute.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/README.md](../../frontend/src/features/auth/README.md) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/RegistrationPage.jsx](../../frontend/src/features/auth/RegistrationPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/registration.test.jsx](../../frontend/src/features/auth/registration.test.jsx) | Meaningful regression / authorization / provider / migration tests |
| [frontend/src/features/auth/service.js](../../frontend/src/features/auth/service.js) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/service.test.js](../../frontend/src/features/auth/service.test.js) | Meaningful regression / authorization / provider / migration tests |
| [scripts/Start-Backend.ps1](../../scripts/Start-Backend.ps1) | Focused dependency/environment/deployment integration |

## Removed obsolete runtime/tests

| File | Purpose |
|---|---|
| `backend/src/main/java/edu/hcmute/brewskill/identity/dao/EmailVerificationRepository.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/domain/EmailVerificationStatus.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/dto/ResendVerificationRequest.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/dto/VerificationRequest.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/entity/EmailVerificationToken.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/mail/SmtpVerificationEmailSender.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/mail/VerificationEmailSender.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/main/java/edu/hcmute/brewskill/identity/security/VerificationTokens.java` | Identity state, contracts, persistence and authentication orchestration |
| `backend/src/test/java/edu/hcmute/brewskill/identity/VerificationMailTest.java` | Meaningful regression / authorization / provider / migration tests |
| `frontend/src/features/auth/EmailVerificationPage.jsx` | Authentication/onboarding/approval UI and API transport |
