# UC-01 identity/authentication

Current 2026-12-04 enhancement supports rotating HttpOnly refresh cookies, session
restoration/Remember Me/server logout, optional verified recovery email and restricted
OTP password recovery. Access/reset/onboarding values stay in memory; no refresh
token is exposed to JavaScript or browser storage. Personal Information and Account
Security use existing primitives/layouts; no Google linking or device-management UI.
See [current API](../../../../docs/api/uc01-account-security.md) and
[local verification/setup](../../../../docs/development/UC01_ACCOUNT_SECURITY.md).

Owner-approved2026-12-05 refinement: LoginPage uses rememberedLogin.js to keep only
the last successful submitted username/email plus rememberMe:true under
brewskill.rememberedLogin in localStorage. The existing checkbox controls both this
preference and the unchanged persistent session. Uncheck clears immediately; failed
login never replaces; logout/expiry preserve preference; Login password initializes
empty. Google exchange never writes it, and AuthProvider never trusts it. No password,
OTP, reset grant or bearer/refresh credential is stored. Browser storage errors do
not block authentication. Real browser restart requires separate manual acceptance.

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

/profile is now shared across all four completed roles. SharedUserMenu provides
avatar/name/read-only role and My Profile/Sign Out. ProfilePage fetches real current
identity, supports permitted edit/cancel, private avatar upload and local password
change. AuthProvider serializes account mutations and rejects stale/canceled responses;
UserAvatar fetches private image bytes using the current bearer token. No role switch,
new persistent token storage or separate account-settings page.
