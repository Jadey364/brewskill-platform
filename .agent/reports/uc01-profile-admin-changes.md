# UC-01 Profile / ADMIN incremental file manifest

Date:2026-11-26. Against the ignored task-start content snapshot, not Git main.
Prior uncommitted UC01 work is preserved. No commit/index mutation.

25 created, 44 modified, 0 removed. Includes this manifest,
current verification report, five screenshots and the explicitly sanitized .env.example.
.env* was excluded from snapshot hashing; template is accounted for separately without
showing removed secret content. Ignored local .env, keys, avatar data and work logs/scripts
are not source artifacts and are excluded.

## Created

| File | Purpose |
|---|---|
| [.agent/plans/uc01-profile-admin-plan.md](../plans/uc01-profile-admin-plan.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.agent/reports/evidence/uc01-profile-admin-desktop.png](evidence/uc01-profile-admin-desktop.png) | Actual local Profile UI evidence; temporary test inputs or restored ADMIN |
| [.agent/reports/evidence/uc01-profile-admin-mobile.png](evidence/uc01-profile-admin-mobile.png) | Actual local Profile UI evidence; temporary test inputs or restored ADMIN |
| [.agent/reports/evidence/uc01-profile-admin-restored-desktop.png](evidence/uc01-profile-admin-restored-desktop.png) | Actual local Profile UI evidence; temporary test inputs or restored ADMIN |
| [.agent/reports/evidence/uc01-profile-admin-restored-mobile.png](evidence/uc01-profile-admin-restored-mobile.png) | Actual local Profile UI evidence; temporary test inputs or restored ADMIN |
| [.agent/reports/evidence/uc01-profile-menu-mobile.png](evidence/uc01-profile-menu-mobile.png) | Actual local Profile UI evidence; temporary test inputs or restored ADMIN |
| [.agent/reports/uc01-profile-admin-changes.md](uc01-profile-admin-changes.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.agent/reports/uc01-profile-admin-verification.md](uc01-profile-admin-verification.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [backend/src/main/java/edu/hcmute/brewskill/identity/avatar/LocalAvatarStorage.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/avatar/LocalAvatarStorage.java) | Bounded image validation and private local storage |
| [backend/src/main/java/edu/hcmute/brewskill/identity/config/AvatarProperties.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/AvatarProperties.java) | Bounded image validation and private local storage |
| [backend/src/main/java/edu/hcmute/brewskill/identity/controller/ProfileController.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/controller/ProfileController.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/PasswordChange.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/PasswordChange.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/ProfileUpdate.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/ProfileUpdate.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/mapper/IdentityMapper.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/mapper/IdentityMapper.java) | Central authoritative current-profile DTO mapping |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/ProfileService.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/ProfileService.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ProfileServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ProfileServiceImpl.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/resources/db/migration/V7__self_service_profile.sql](../../backend/src/main/resources/db/migration/V7__self_service_profile.sql) | Forward-only real join date and private avatar metadata |
| [backend/src/test/java/edu/hcmute/brewskill/identity/ProfileIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/ProfileIntegrationTest.java) | Meaningful regression / profile / bootstrap / migration verification |
| [docs/api/uc01-profile.md](../../docs/api/uc01-profile.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/development/LOCAL_ADMIN_PROFILE.md](../../docs/development/LOCAL_ADMIN_PROFILE.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/traceability/uc01-profile-admin.md](../../docs/traceability/uc01-profile-admin.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [frontend/src/features/auth/ProfilePage.jsx](../../frontend/src/features/auth/ProfilePage.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/SharedUserMenu.jsx](../../frontend/src/features/auth/SharedUserMenu.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/UserAvatar.jsx](../../frontend/src/features/auth/UserAvatar.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/profile.test.jsx](../../frontend/src/features/auth/profile.test.jsx) | Meaningful regression / profile / bootstrap / migration verification |

## Modified

| File | Purpose |
|---|---|
| [.agent/DESIGN.md](../DESIGN.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.agent/PROJECT_CONTEXT.md](../PROJECT_CONTEXT.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.agent/TASKS.md](../TASKS.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.agent/reports/uc01-ai-assistance.md](uc01-ai-assistance.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [.env.example](../../.env.example) | Sanitized exposed OAuth template; avatar placeholder; no removed secret shown |
| [backend/Dockerfile](../../backend/Dockerfile) | Persistent nonroot avatar volume |
| [backend/pom.xml](../../backend/pom.xml) | Pinned WebP ImageIO reader only |
| [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [backend/src/main/java/edu/hcmute/brewskill/identity/README.md](../../backend/src/main/java/edu/hcmute/brewskill/identity/README.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/config/DevelopmentAdminBootstrap.java) | Username-first idempotent dev ADMIN, optional email |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/CurrentIdentity.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java) | Persisted profile metadata and permitted domain transitions |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/IdentityJwtAuthenticationConverter.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/security/JwtConfiguration.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/OnboardingServiceImpl.java) | Shared owner-only profile contract / credentials / identity integration |
| [backend/src/main/resources/application.yml](../../backend/src/main/resources/application.yml) | Local avatar environment configuration |
| [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/DevelopmentAdminBootstrapTest.java) | Meaningful regression / profile / bootstrap / migration verification |
| [backend/src/test/java/edu/hcmute/brewskill/identity/SingleRoleMigrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/identity/SingleRoleMigrationTest.java) | Meaningful regression / profile / bootstrap / migration verification |
| [backend/src/test/resources/application-test.yml](../../backend/src/test/resources/application-test.yml) | Meaningful regression / profile / bootstrap / migration verification |
| [deployment/nginx/default.conf](../../deployment/nginx/default.conf) | Bounded raw avatar upload gateway limit |
| [docker-compose.yml](../../docker-compose.yml) | Persistent nonroot avatar volume |
| [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/api/README.md](../../docs/api/README.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/api/uc01-authentication.md](../../docs/api/uc01-authentication.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/architecture/README.md](../../docs/architecture/README.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/development/DEPENDENCIES.md](../../docs/development/DEPENDENCIES.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [docs/testing/README.md](../../docs/testing/README.md) | Meaningful regression / profile / bootstrap / migration verification |
| [docs/traceability/README.md](../../docs/traceability/README.md) | Scoped plan / contracts / trace / migration ledger / task status / verification documentation |
| [frontend/nginx.conf](../../frontend/nginx.conf) | CSP allows private blob images and validated Google image hosts |
| [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/app/routes.test.jsx](../../frontend/src/app/routes.test.jsx) | Meaningful regression / profile / bootstrap / migration verification |
| [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/app/workspace/navigation.js](../../frontend/src/app/workspace/navigation.js) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/app/workspace/workspace.css](../../frontend/src/app/workspace/workspace.css) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/AuthProvider.jsx](../../frontend/src/features/auth/AuthProvider.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/LoginPage.jsx](../../frontend/src/features/auth/LoginPage.jsx) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/README.md](../../frontend/src/features/auth/README.md) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/features/auth/onboarding.test.jsx](../../frontend/src/features/auth/onboarding.test.jsx) | Meaningful regression / profile / bootstrap / migration verification |
| [frontend/src/features/users/feature.js](../../frontend/src/features/users/feature.js) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [frontend/src/shared/api/httpClient.js](../../frontend/src/shared/api/httpClient.js) | Shared Profile/menu, actual identity, safe asynchronous session/transport integration |
| [scripts/Start-Backend.ps1](../../scripts/Start-Backend.ps1) | Local avatar environment configuration |

## Preservation

No earlier V1-V6 migration changed; historical verification reports/screenshots remain
byte-identical. Only the cumulative AI assistance log was appended. No other-owner
business module/academic PDF/UML change; users/feature.js only removes obsolete Profile
fixture declaration. No removed source file. No user deletion or password/data reset.
Review shared contracts/POM/config/Compose/CSP with Cuong before any future merge.
