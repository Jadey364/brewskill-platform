# UC-01 identity/authentication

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
