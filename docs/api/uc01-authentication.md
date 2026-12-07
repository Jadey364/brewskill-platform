# UC-01 authentication

Current 2026-12-04 session/email/recovery contract: [Account security](uc01-account-security.md).
It adds session-bound JWTs, rotating HttpOnly refresh, Remember Me, server logout,
verified optional email and restricted OTP recovery. Existing facade/role/onboarding
contracts remain. The access-only descriptions below are preserved historical context;
they no longer describe reload/logout or newly added account-security behavior.

## Earlier access-only owner revision (historical)

Current policy:2026-11-25, exactly one role; optional password-registration email. [Plan](../../.agent/plans/uc01-workflow-revision-plan.md).
[Historical Slice1 evidence](../../.agent/reports/uc01-slice1-verification.md) and
[Slice1.5 evidence](../../.agent/reports/uc01-slice15-verification.md) retain their
original scope and results; current behavior follows the newer owner prompt.
Academic UC-01 p8-9 and conceptual User p18 are sources, external sequence unavailable.

## HTTP contracts

External prefix `/api` is servlet context; controller paths omit it. ApiResponse
and ErrorResponse unchanged. All responses use security no-store headers.

| Method/path | Request | Successful data |
|---|---|---|
| GET /api/auth/csrf | None | {token,headerName}; HttpOnly XSRF-TOKEN cookie |
| POST /api/auth/register | fullName,username,email,password |201 notice; no login |
| POST /api/auth/login | identifier,password |200 completed or restricted outcome |
| GET /api/auth/me | Bearer access JWT | CurrentIdentity |
| GET /api/auth/onboarding | X-Onboarding-Token | onboardingStatus, approval |
| POST /api/auth/onboarding/roles | restricted header; {roles:[...]} |200 completed or pending outcome |
| GET /api/auth/manager-requests?page=0 | ADMIN bearer | Up to50 pending request views |
| POST /api/auth/manager-requests/{id}/approve | ADMIN bearer; empty object optional | Reviewed request view |
| POST /api/auth/manager-requests/{id}/reject | ADMIN bearer; {reason:null or <=500 chars} | Reviewed request view |
| GET /api/auth/google/config | None | {enabled} |
| GET /api/oauth2/authorization/google | Enabled provider | Redirect to Google |
| GET /api/login/oauth2/code/google | OAuth state/code | Fixed frontend redirect, no access JWT |
| POST /api/auth/google/exchange | HttpOnly handoff cookie |200 same completed/restricted outcome |

Credential, restricted and handoff POSTs require real CSRF cookie/header. They are
in a separate chain so resource-server bearer CSRF exemptions cannot bypass them.
Business JWT requests use existing resource-server semantics. ADMIN approval checks
both resource authorization and service identity. Unfinished business routes denied.

Completed outcome preserves `{accessToken,tokenType:"Bearer",expiresIn,user}` and
adds onboardingStatus=COMPLETED. user contains userId, username (nullable for Google),
fullName, assignedRoles, activeRoles, defaultActiveRoles, status, onboardingStatus.
Assigned, active and default role arrays are identical singletons; the persisted
approved role is loaded automatically at Sign In. No business-role switching. Zero-role or pending accounts never get JWTs.

Restricted outcome `{onboardingToken,onboardingStatus,expiresIn:300,approval}` has
no accessToken, tokenType or user; null fields omitted. Challenge is an intentional
restricted credential, not an internal authorization version/entity. Frontend holds
it only in memory and only transmits via X-Onboarding-Token to onboarding endpoints.
See [onboarding/approval](uc01-onboarding.md) and [Google](uc01-google.md).

## Password/JWT policy

Username/email login canonicalizes identifier, never password. Existing hashes,
including old whitespace passwords, remain accepted. New creation uses [registration
policy](uc01-registration.md). Dummy BCrypt hash for unknown/missing-password users
preserves failure behavior.401 INVALID_CREDENTIALS;403 ACCOUNT_UNAVAILABLE for correct
credentials but LOCKED/INACTIVE.403 INVALID_ROLE_ASSIGNMENT for unsafe saved roles.

RS256 signed external RSA>=2048 key, fixed issuer/audience, default5m (allowed1-15m),
zero timestamp tolerance. Validate sub positiveID, iat/exp, jti, token_use=access,
integral nonnegative ver and exactly one valid role in the claim list.
Every bearer request checks authoritative ACTIVE/COMPLETED, exact singleton role/default match and version.
Role/status/default changes use aggregate versioning; external SQL writers must
coordinate invalidation. Already-running requests are not retroactively canceled.
ADMIN exclusive, no business-role inheritance. Future modules must separately enforce
ownership/enrollment/Trainer assignment/self-assessment; sample UI is not permission.

## Local configuration

JDK17/Docker/Node; preserve .env, RSA keys and database volumes. Initialize missing
local environment/key files via existing scripts, then add .env.example entries
privately. Compose mounts private-assets/auth read-only. Native launcher maps AUTH_*,
GOOGLE_*, REGISTRATION_*, APP_PUBLIC_URL and SPRING_PROFILES_ACTIVE. Native dotenv
values are unquoted literals; bootstrap password and Google secret whitespace preserved.

AUTH_JWT_PRIVATE_KEY/PUBLIC_KEY required external file URIs; issuer=brewskill,
audience=brewskill-api, accessTTL=5m. AUTH_COOKIE_SECURE defaults true; local HTTP
explicit false. Development ADMIN bootstrap defaults disabled; dev profile only,
advisory transaction lock, BCrypt12, matching existing account never overwritten,
conflicts never promoted/unlocked. Bootstrap creation uses the same finalized password policy; existing bootstrap
accounts retain their stored hashes. Public registration cannot choose ADMIN.

Review environment: http://127.0.0.1:18080, backend18085/DB15440, project
brewskill-uc01-verification, private ignored work/uc01-audit/verification.env. Old
brewskill8080 remains unchanged. Start/rebuild review only:

```powershell
docker compose --env-file work/uc01-audit/verification.env -p brewskill-uc01-verification config --quiet
docker compose --env-file work/uc01-audit/verification.env -p brewskill-uc01-verification up -d --build
```

No refresh/Remember Me/server logout. Clear sign-in discards client memory only;
reload/expiry requires new Sign In. No login throttling or compromised-password
screening added; operational keys, HTTPS/Secure cookies and deployment protections
require separate verification. Full UC acceptance/human review/merge not claimed.

## Current shared Profile compatibility (2026-11-26)

The review-stack URLs above are dated evidence. The current integrated local target
is http://localhost:8080 (brewskill). GET /auth/me and successful login identity now
include email, createdAt, signInMethods and avatarUrl; existing role/state fields remain.
See [Profile contract](uc01-profile.md) for replacement access tokens after edit/avatar
and password-change revocation. Header Sign Out still clears client memory only.
Dev bootstrap now permits no email and identifies existing ADMIN by immutable username;
subsequent profile/password changes are preserved. [Local guide](../development/LOCAL_ADMIN_PROFILE.md).
