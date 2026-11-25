# UC-01 shared Profile / dev ADMIN trace

Authority: owner attachment0552e11f, Tasks A/B; Bich accountable, Cuong review pending.
Extends approved single-role authentication; no academic UML/report modification.
Full external Class/Sequence alignment remains pending, not invented here.

| Requirement / flow | Design and code | Verification |
|---|---|---|
| All four roles read own actual profile | CurrentIdentityFacade / IdentityMapper / GET auth/me; shared /profile | ProfileIntegrationTest EnumSource; profile.test.jsx; live four-role browser |
| Owner-only permitted name/contact update | ProfileController DTO -> ProfileService transaction -> UserRepository lock/User | Unicode/null/duplicate/read-only/target-ID/stale concurrency integration; draft/Cancel/header UI |
| Credential change | ProfileService verifies BCrypt/current password and new PasswordPolicy; version invalidation | Current/wrong/legacy/provider-only/password/JWT assertions; UI confirmation and sign-in notice |
| Real sign-in methods / Google compatibility | Stored credential presence, provider-owned HTTPS photo allowlist | Google-only / photo allowlist integration; existing signed-provider Google regression |
| Private persistent avatar | LocalAvatarStorage validation/canonical PNG; transaction cleanup; named volume | Type/size/dimension/malformed/trailing/WebP/ownership/rollback tests; live upload/replace/recreate/remove |
| Shared header disclosure | SharedUserMenu / UserAvatar / WorkspaceLayout | Keyboard/Escape/focus/outside/Sign Out tests; live Chrome desktop390/320 checks |
| Safe dev ADMIN | DevelopmentAdminBootstrap username-first, dev-only, advisory lock, BCrypt | Bootstrap unit/integration production/conflict/idempotence; synthetic requested ADMIN name/email/password edits preserved |
| Real default ADMIN integration | Ignored owner-supplied .env; same login/ADMIN endpoint guards | Actual localhost login, ADMIN singleton/ACTIVE/COMPLETED, Manager approval, shared Profile |
| Forward database upgrade | V7 metadata; V1-V6 unchanged; unknown legacy date staysNULL | SingleRoleMigrationTest fresh/upgrade/date; live Flyway seven successful versions |
| Browser image policy | frontend nginx img-src blob + Google-owned hosts only | Live browser exposed initial CSP rejection; fixed and reverified |

Contracts: [Profile](../api/uc01-profile.md), [local steps](../development/LOCAL_ADMIN_PROFILE.md).
Evidence: [current report](../../.agent/reports/uc01-profile-admin-verification.md).
Automated provider simulation does not prove live Google consent or external photo delivery.
No UC-08 CRUD, session refresh, server logout or other UC acceptance implied.
