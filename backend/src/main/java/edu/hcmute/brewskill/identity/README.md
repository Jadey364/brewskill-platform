# UC-01 identity/authentication

Current 2026-12-04 account-security enhancement adds session-bound access JWTs,
rotating hashed refresh families, own-only verified email and one HMAC-protected OTP
mechanism for linking/change/recovery. Existing facade/BIGINT/single-role/Google/
Manager contracts remain. The owner allocated forward V12 and approved minimal
local Mailpit integration. No protected other-member business module is changed.
See [current API](../../../../../../../../docs/api/uc01-account-security.md) and
[verification](../../../../../../../../.agent/reports/uc01-account-enhancement-verification.md).

## Earlier foundation notes (historical)

Current owner workflow revision: public role-free registration, one-time restricted
role onboarding, saved default roles, ADMIN-only Manager approval and Spring Google
OIDC. No custom email verification runtime. Historical V1-V3 and prior evidence kept;
forward V4 preserves legacy accounts and introduces explicit onboarding invariants.

Controllers use public service interfaces; User owns state transitions. Shared
AuthenticationCompletion prevents divergent password/Google role policy. Hash-only
short-lived restricted contexts never authorize business APIs. Existing short JWT,
CSRF, account/version checks and registration budgets retained. UI uses existing
primitives/layouts and memory-only credentials. Exactly one assigned/active/default role is allowed after onboarding. Public
selection uses radios; header role is passive. Registration email is optional. Refresh/Remember Me/server logout remain deferred.

Use repository docs/api for registration, authentication, onboarding and Google
contracts, and .agent/reports/uc01-workflow-revision-verification.md for actual results.

Shared Profile extends the same current-identity facade and JWT chain for all four
roles. ProfileService/IdentityMapper own allowed profile changes and DTO assembly;
LocalAvatarStorage is the private filesystem adapter. Controllers accept no owner ID.
Password updates revoke old versions; profile/avatar updates return fresh JWTs.
V7 is forward-only; dev ADMIN bootstrap remains explicit/idempotent. See
[contract](../../../../../../../../docs/api/uc01-profile.md).
