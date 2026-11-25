# UC-01 final single-role file changes

Incremental to the preserved completed workflow revision, not to main. No commit/staging.

21 created, 43 modified, 0 removed. Counts include this manifest and final synthetic UI screenshots.

## Created

| File | Purpose |
|---|---|
| [.agent/plans/uc01-single-role-plan.md](../plans/uc01-single-role-plan.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/evidence/uc01-single-role-admin-mobile.png](evidence/uc01-single-role-admin-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-admin-requests-desktop.png](evidence/uc01-single-role-admin-requests-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-barista-desktop.png](evidence/uc01-single-role-barista-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-manager-mobile.png](evidence/uc01-single-role-manager-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-pending-mobile.png](evidence/uc01-single-role-pending-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-rejected-desktop.png](evidence/uc01-single-role-rejected-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-roles-desktop.png](evidence/uc01-single-role-roles-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-roles-mobile.png](evidence/uc01-single-role-roles-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-signin-desktop.png](evidence/uc01-single-role-signin-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-signup-desktop.png](evidence/uc01-single-role-signup-desktop.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-signup-mobile.png](evidence/uc01-single-role-signup-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/evidence/uc01-single-role-trainer-mobile.png](evidence/uc01-single-role-trainer-mobile.png) | Synthetic desktop/mobile UI evidence |
| [.agent/reports/uc01-single-role-changes.md](uc01-single-role-changes.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/uc01-single-role-verification.md](uc01-single-role-verification.md) | Owner decisions, current contracts, traceability and honest verification |
| [backend/src/main/resources/db/migration/V5__optional_email_and_role_remediation.sql](../../backend/src/main/resources/db/migration/V5__optional_email_and_role_remediation.sql) | Forward schema / migration documentation |
| [backend/src/main/resources/db/migration/V6__single_role_policy.sql](../../backend/src/main/resources/db/migration/V6__single_role_policy.sql) | Forward schema / migration documentation |
| [backend/src/test/java/edu/hcmute/brewskill/identity/SingleRoleMigrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/SingleRoleMigrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [docs/development/SINGLE_ROLE_REMEDIATION.md](../../docs/development/SINGLE_ROLE_REMEDIATION.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/uc01-single-role.md](../../docs/traceability/uc01-single-role.md) | Owner decisions, current contracts, traceability and honest verification |
| [scripts/Resolve-LegacyRoles.sql](../../scripts/Resolve-LegacyRoles.sql) | Focused dependency/environment/deployment integration |

## Modified

| File | Purpose |
|---|---|
| [.agent/DESIGN.md](../DESIGN.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/PROJECT_CONTEXT.md](../PROJECT_CONTEXT.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/TASKS.md](../TASKS.md) | Owner decisions, current contracts, traceability and honest verification |
| [.agent/reports/uc01-ai-assistance.md](uc01-ai-assistance.md) | Owner decisions, current contracts, traceability and honest verification |
| [README.md](../../README.md) | Owner decisions, current contracts, traceability and honest verification |
| [backend/src/main/java/edu/hcmute/brewskill/identity/README.md](../../backend/src/main/java/edu/hcmute/brewskill/identity/README.md) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/domain/RolePolicy.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/RolePolicy.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/ManagerRequestView.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/ManagerRequestView.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/RegistrationRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/RegistrationRequest.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/RoleSelection.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/RoleSelection.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerRequestViews.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerRequestViews.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java) | Identity state, contracts, persistence and authentication orchestration |
| [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Forward schema / migration documentation |
| [backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/GoogleOAuthIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/GoogleOAuthIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/RegistrationIntegrationTest.java) | Meaningful regression / authorization / provider / migration tests |
| [backend/src/test/java/edu/hcmute/brewskill/identity/RolePolicyTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/RolePolicyTest.java) | Meaningful regression / authorization / provider / migration tests |
| [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-authentication.md](../../docs/api/uc01-authentication.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-google.md](../../docs/api/uc01-google.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-onboarding.md](../../docs/api/uc01-onboarding.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/api/uc01-registration.md](../../docs/api/uc01-registration.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/design/UI_DESIGN_SYSTEM.md](../../docs/design/UI_DESIGN_SYSTEM.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/development/SETUP.md](../../docs/development/SETUP.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/testing/README.md](../../docs/testing/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/testing/uc01-workflow-manual.md](../../docs/testing/uc01-workflow-manual.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/README.md](../../docs/traceability/README.md) | Owner decisions, current contracts, traceability and honest verification |
| [docs/traceability/uc01-workflow-revision.md](../../docs/traceability/uc01-workflow-revision.md) | Owner decisions, current contracts, traceability and honest verification |
| [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Shared router/workspace integration |
| [frontend/src/app/workspace/workspace.css](../../frontend/src/app/workspace/workspace.css) | Shared router/workspace integration |
| [frontend/src/features/auth/AuthProvider.jsx](../../frontend/src/features/auth/AuthProvider.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/ManagerRequestsPage.jsx](../../frontend/src/features/auth/ManagerRequestsPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/OnboardingPage.jsx](../../frontend/src/features/auth/OnboardingPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/README.md](../../frontend/src/features/auth/README.md) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/RegistrationPage.jsx](../../frontend/src/features/auth/RegistrationPage.jsx) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/authNavigation.js](../../frontend/src/features/auth/authNavigation.js) | Authentication/onboarding/approval UI and API transport |
| [frontend/src/features/auth/onboarding.test.jsx](../../frontend/src/features/auth/onboarding.test.jsx) | Meaningful regression / authorization / provider / migration tests |
| [frontend/src/features/auth/registration.test.jsx](../../frontend/src/features/auth/registration.test.jsx) | Meaningful regression / authorization / provider / migration tests |
| [frontend/src/features/auth/service.test.js](../../frontend/src/features/auth/service.test.js) | Meaningful regression / authorization / provider / migration tests |

## Removed obsolete runtime/tests

| File | Purpose |
|---|---|
