# UC-01 Slice 1 - file-level change summary

Date: 2026-11-24. Branch: feature/uc01-authentication; uncommitted baseline 7656258.
Baseline-relative inventory: **51 files new to Git, 35 modified, 86 total**.
The four previously created Slice 0 documents were preserved, not recreated.
No other-member business module, original report or UML diagram changed.
Ignored logs, random credentials, signing keys, deployed JAR copy and build output are excluded.

Backend uses focused controller/service/domain/persistence/security/config responsibilities.
Frontend reuses the existing UI/layouts, with auth/provider/guards and role-aware entry.
V1 is recovered unchanged; V2 adds only ADMIN assignment and authorization version.
Shared changes are scoped to auth transport/security/config/startup/routing and evidence.

| Change relative to baseline | File | Purpose |
|---|---|---|
| Modified | [.agent/DESIGN.md](../../.agent/DESIGN.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [.agent/PROJECT_CONTEXT.md](../../.agent/PROJECT_CONTEXT.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [.agent/TASKS.md](../../.agent/TASKS.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [.agent/plans/uc01-authentication-plan.md](../../.agent/plans/uc01-authentication-plan.md) | Existing Slice 0 artifact preserved and updated with authorization/current evidence |
| New to Git | [.agent/reports/evidence/uc01-admin-desktop.png](../../.agent/reports/evidence/uc01-admin-desktop.png) | Sanitized desktop/mobile UI evidence |
| New to Git | [.agent/reports/evidence/uc01-admin-mobile.png](../../.agent/reports/evidence/uc01-admin-mobile.png) | Sanitized desktop/mobile UI evidence |
| New to Git | [.agent/reports/evidence/uc01-login-desktop.png](../../.agent/reports/evidence/uc01-login-desktop.png) | Sanitized desktop/mobile UI evidence |
| New to Git | [.agent/reports/evidence/uc01-login-mobile.png](../../.agent/reports/evidence/uc01-login-mobile.png) | Sanitized desktop/mobile UI evidence |
| New to Git | [.agent/reports/uc01-ai-assistance.md](../../.agent/reports/uc01-ai-assistance.md) | Existing Slice 0 artifact preserved and updated with authorization/current evidence |
| New to Git | [.agent/reports/uc01-slice0-traceability.md](../../.agent/reports/uc01-slice0-traceability.md) | Existing Slice 0 artifact preserved and updated with authorization/current evidence |
| New to Git | [.agent/reports/uc01-slice0-verification.md](../../.agent/reports/uc01-slice0-verification.md) | Existing Slice 0 artifact preserved and updated with authorization/current evidence |
| New to Git | [.agent/reports/uc01-slice1-change-summary.md](../../.agent/reports/uc01-slice1-change-summary.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [.agent/reports/uc01-slice1-verification.md](../../.agent/reports/uc01-slice1-verification.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [.env.example](../../.env.example) | Required dependency/environment/secret-mount configuration |
| Modified | [README.md](../../README.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [backend/pom.xml](../../backend/pom.xml) | Required dependency/environment/secret-mount configuration |
| Modified | [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) | Isolated credential-CSRF and bearer chains, exact allowlist and denial |
| Modified | [backend/src/main/java/edu/hcmute/brewskill/identity/README.md](../../backend/src/main/java/edu/hcmute/brewskill/identity/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/config/AuthenticationProperties.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/AuthenticationProperties.java) | Validated environment-driven authentication/bootstrap configuration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java) | Validated environment-driven authentication/bootstrap configuration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationController.java) | HTTP/DTO validation, facade delegation or safe auth failure mapping |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationExceptionHandler.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/AuthenticationExceptionHandler.java) | HTTP/DTO validation, facade delegation or safe auth failure mapping |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Normalized identity persistence and bootstrap locking |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/AccountStatus.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/AccountStatus.java) | Role/account/password invariants |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/PasswordPolicy.java) | Role/account/password invariants |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/Role.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/Role.java) | Role/account/password invariants |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/domain/RolePolicy.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/domain/RolePolicy.java) | Role/account/password invariants |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java) | Persistence-free public request/result/identity contract |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginRequest.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginRequest.java) | Persistence-free public request/result/identity contract |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginResult.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/LoginResult.java) | Persistence-free public request/result/identity contract |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java) | Normalized identity persistence and bootstrap locking |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessClaimsValidator.java) | JWT configuration, validation, issuance or authoritative principal conversion |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessTokenService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/AccessTokenService.java) | JWT configuration, validation, issuance or authoritative principal conversion |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java) | JWT configuration, validation, issuance or authoritative principal conversion |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java) | JWT configuration, validation, issuance or authoritative principal conversion |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationFailure.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationFailure.java) | Public facade or application authentication orchestration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/AuthenticationService.java) | Public facade or application authentication orchestration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/service/CurrentIdentityFacade.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/CurrentIdentityFacade.java) | Public facade or application authentication orchestration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/AuthenticationServiceImpl.java) | Public facade or application authentication orchestration |
| New to Git | [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/CurrentIdentityFacadeImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/CurrentIdentityFacadeImpl.java) | Public facade or application authentication orchestration |
| Modified | [backend/src/main/resources/application.yml](../../backend/src/main/resources/application.yml) | Required dependency/environment/secret-mount configuration |
| Modified | [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [backend/src/main/resources/db/migration/V1__create_identity.sql](../../backend/src/main/resources/db/migration/V1__create_identity.sql) | Recovered immutable deployed migration; checksum verified |
| New to Git | [backend/src/main/resources/db/migration/V2__secure_identity_access.sql](../../backend/src/main/resources/db/migration/V2__secure_identity_access.sql) | Forward ADMIN/version migration |
| Modified | [backend/src/test/java/edu/hcmute/brewskill/BrewSkillApplicationTests.java](../../backend/src/test/java/edu/hcmute/brewskill/BrewSkillApplicationTests.java) | Authentication/security/persistence regression or test configuration |
| Modified | [backend/src/test/java/edu/hcmute/brewskill/common/health/HealthEndpointTest.java](../../backend/src/test/java/edu/hcmute/brewskill/common/health/HealthEndpointTest.java) | Authentication/security/persistence regression or test configuration |
| New to Git | [backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java) | Authentication/security/persistence regression or test configuration |
| New to Git | [backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java) | Authentication/security/persistence regression or test configuration |
| New to Git | [backend/src/test/java/edu/hcmute/brewskill/identity/IdentityTestInitializer.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/IdentityTestInitializer.java) | Authentication/security/persistence regression or test configuration |
| New to Git | [backend/src/test/java/edu/hcmute/brewskill/identity/RolePolicyTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/RolePolicyTest.java) | Authentication/security/persistence regression or test configuration |
| New to Git | [backend/src/test/java/edu/hcmute/brewskill/identity/security/JwtConfigurationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/security/JwtConfigurationTest.java) | Authentication/security/persistence regression or test configuration |
| Modified | [backend/src/test/resources/application-test.yml](../../backend/src/test/resources/application-test.yml) | Authentication/security/persistence regression or test configuration |
| Modified | [docker-compose.yml](../../docker-compose.yml) | Required dependency/environment/secret-mount configuration |
| Modified | [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/api/README.md](../../docs/api/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [docs/api/uc01-authentication.md](../../docs/api/uc01-authentication.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/architecture/README.md](../../docs/architecture/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/design/UI_DESIGN_SYSTEM.md](../../docs/design/UI_DESIGN_SYSTEM.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/development/DEPENDENCIES.md](../../docs/development/DEPENDENCIES.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/development/SETUP.md](../../docs/development/SETUP.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/testing/README.md](../../docs/testing/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [docs/traceability/README.md](../../docs/traceability/README.md) | Current scope, setup, API, traceability, status or verification documentation |
| New to Git | [docs/traceability/uc01-authentication.md](../../docs/traceability/uc01-authentication.md) | Current scope, setup, API, traceability, status or verification documentation |
| Modified | [frontend/src/app/NotFound.jsx](../../frontend/src/app/NotFound.jsx) | Shared routing/navigation/transport or focused layout compatibility |
| Modified | [frontend/src/app/layouts/PublicLayout.jsx](../../frontend/src/app/layouts/PublicLayout.jsx) | Shared routing/navigation/transport or focused layout compatibility |
| Modified | [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) | Shared routing/navigation/transport or focused layout compatibility |
| Modified | [frontend/src/app/routes.test.jsx](../../frontend/src/app/routes.test.jsx) | Authentication/security/persistence regression or test configuration |
| Modified | [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Shared routing/navigation/transport or focused layout compatibility |
| Modified | [frontend/src/app/workspace/navigation.js](../../frontend/src/app/workspace/navigation.js) | Shared routing/navigation/transport or focused layout compatibility |
| Modified | [frontend/src/app/workspace/workspace.css](../../frontend/src/app/workspace/workspace.css) | Shared routing/navigation/transport or focused layout compatibility |
| New to Git | [frontend/src/features/auth/AccessDenied.jsx](../../frontend/src/features/auth/AccessDenied.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/AdminWorkspacePage.jsx](../../frontend/src/features/auth/AdminWorkspacePage.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/AuthProvider.jsx](../../frontend/src/features/auth/AuthProvider.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| Modified | [frontend/src/features/auth/LoginPage.jsx](../../frontend/src/features/auth/LoginPage.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/ModuleAccess.jsx](../../frontend/src/features/auth/ModuleAccess.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/ProtectedRoute.jsx](../../frontend/src/features/auth/ProtectedRoute.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| Modified | [frontend/src/features/auth/README.md](../../frontend/src/features/auth/README.md) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/WorkspacePage.jsx](../../frontend/src/features/auth/WorkspacePage.jsx) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/authContext.js](../../frontend/src/features/auth/authContext.js) | Real auth transport, memory state, guard or minimal ADMIN UI |
| Modified | [frontend/src/features/auth/feature.js](../../frontend/src/features/auth/feature.js) | Real auth transport, memory state, guard or minimal ADMIN UI |
| Modified | [frontend/src/features/auth/service.js](../../frontend/src/features/auth/service.js) | Real auth transport, memory state, guard or minimal ADMIN UI |
| New to Git | [frontend/src/features/auth/service.test.js](../../frontend/src/features/auth/service.test.js) | Authentication/security/persistence regression or test configuration |
| New to Git | [frontend/src/features/auth/useAuth.js](../../frontend/src/features/auth/useAuth.js) | Real auth transport, memory state, guard or minimal ADMIN UI |
| Modified | [frontend/src/shared/api/httpClient.js](../../frontend/src/shared/api/httpClient.js) | Shared routing/navigation/transport or focused layout compatibility |
| New to Git | [scripts/Initialize-Authentication.ps1](../../scripts/Initialize-Authentication.ps1) | Safe external key provisioning or private environment mapping |
| Modified | [scripts/Start-Backend.ps1](../../scripts/Start-Backend.ps1) | Safe external key provisioning or private environment mapping |

Verification: see [report](uc01-slice1-verification.md), [API](../../docs/api/uc01-authentication.md)
and [implementation trace](../../docs/traceability/uc01-authentication.md).
No staged changes, commit, PR, push or merge is claimed. Stop after Slice 1 for owner review.
