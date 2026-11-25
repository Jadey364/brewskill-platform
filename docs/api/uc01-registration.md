# UC-01 registration - current owner revision

Authority: final single-role/resume decisions,2026-11-25; supersedes earlier role and required-email behavior.
Historical implementation/evidence remains in the [Slice1.5 report](../../.agent/reports/uc01-slice15-verification.md).
Original academic PDF/UML unchanged. Registration is account creation only.

POST `/api/auth/register`: JSON `{fullName,username,email,password}` ->201
ApiResponse data `{message:"Account created. Sign in to choose your role."}`.
No user, JWT, role or onboarding credential returned. Confirm Password stays in UI.
Unknown properties (roles, AccountStatus, onboarding state, claims) return400.
GET `/api/auth/csrf` supplies HttpOnly cookie plus masked token/headerName; POST
requires this cookie/header even when a bearer is supplied. Existing envelopes apply.

Full name nonblank/max200; username3-100 ASCII letters/digits/dot/underscore/hyphen;
email optional, Bean Validation/max254 when supplied; identity values stripped and lowercased, password unchanged. Missing/null/blank
email becomes SQL NULL; non-null uniqueness remains. No fabricated address. Multiple
username-only accounts are supported; no null-email uniqueness precheck collision.
Passwords: >=8 Unicode code points, <=72 UTF-8 bytes; no composition rules, trimming,
normalization or truncation. Explicit Unicode White_Space (U+0009-000D,0020,0085,
00A0,1680,2000-200A,2028,2029,202F,205F,3000) plus U+FEFF prohibited; malformed
surrogate input rejected. JS and Java share tested boundaries. Existing BCrypt12
hashes and Sign In acceptance are preserved; future creation/change uses this policy.

Create ACTIVE user, zero assigned/default roles, NOT_SELECTED transactionally.
Database uniqueness and precheck return409 IDENTITY_UNAVAILABLE for either field;
concurrent duplicates roll back. No BrewSkill verification state/tokens/mail runtime.
Email is profile/contact/login information, not ownership proof for recovery/linking.
Former verification routes are denied; `/verify-email` is removed.

Errors:400 VALIDATION_ERROR/PASSWORD_POLICY;409 IDENTITY_UNAVAILABLE;
403 FORBIDDEN for CSRF;429 RATE_LIMITED with Retry-After. Atomic PostgreSQL budgets
retain auth_request_limits and commit independently of registration failure: default
30/min direct backend peer, configurable1-1000 via REGISTRATION_LIMIT_PER_MINUTE.
Forwarded headers are not trusted; proxy peer limit is aggregate. Nginx additionally
limits real remote IP5/min burst5. Duplicate409 and timing have enumeration tradeoffs.

After201 the UI returns to Sign In with success notice, never auto-login. Immediate
valid Sign In creates only [restricted onboarding](uc01-onboarding.md).
No SMTP configuration, Mailpit, verification email, resend or recovery flow required.
