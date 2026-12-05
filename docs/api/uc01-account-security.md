# UC01 authentication and account security

Owner-approved enhancement, 2026-12-04. Accountable owner: Vo Nguyen Ngoc Bich;
required reviewer: Tran Nguyen Minh Cuong. [Plan and approval](../../.agent/plans/uc01-account-enhancement-plan.md).
This supersedes access-only session and direct profile-email-edit descriptions in
older UC01 documents. Original reports/migrations remain historical evidence.

## Compatibility and authentication

External prefix is `/api`. Existing success/error envelopes, BIGINT user IDs,
CurrentIdentityFacade, Single Role architecture, role arrays and onboarding/Manager
approval policy remain. New CurrentIdentity field `emailVerifiedAt` is nullable.
Internal authenticatedVersion/sessionId and refresh credentials are never JSON fields.
No Google linking, account merging, local-password creation for Google-only accounts,
device-management UI or UC08 password-reset workflow is added.

Registration accepts existing fullName/username/password and optional email. It
does not send mail, require verification, assign a role or sign in automatically.
A newly supplied unverified contact email cannot authenticate or recover an account;
use the username and verify email from Account Security later. Existing legacy
email login remains usable via the migration's compatibility marker, without
granting recovery trust. Newly verified Google provider email has actual provider
provenance; Google-only accounts still cannot recover/create a local password.

## Session endpoints

| Method/path | Request | Result |
|---|---|---|
| GET /auth/csrf | Same origin | Existing masked token/header name and HttpOnly CSRF cookie |
| POST /auth/login | identifier, password, optional rememberMe (default false) | Existing completed/restricted LoginResult; completed result sets refresh cookie |
| POST /auth/refresh | Refresh cookie + real CSRF cookie/header | Rotated refresh cookie, replacement access JWT and current identity |
| POST /auth/logout | Refresh cookie + real CSRF cookie/header | Revoke current family, clear identically scoped cookie; idempotent notice |
| GET /auth/me | Bearer access JWT | Existing authoritative identity/profile plus emailVerifiedAt |

Credential/refresh/logout/recovery POSTs remain in the CSRF-protected credential
chain, even if a caller adds a bearer header. Unsupported methods remain denied.
Business requests require an actual bearer credential and current role/state;
refresh or transient Google cookies never authenticate business APIs alone.

Access TTL remains configurable 5 minutes, bounded by the existing 1–15 minute
policy. New JWTs add signed `sid` and retain strict issuer/audience/RS256/type/role/
version/expiry validation. Every protected request checks the current account and
active refresh family. Legacy JWTs lacking sid fail closed and require one sign-in
after rollout; existing hashes/accounts/business data are not reset.

Normal sessions have a configurable absolute maximum of 24 hours and a browser-session
cookie (no Max-Age). Remembered sessions have a configurable absolute maximum of 30
days and a persistent cookie bounded by remaining lifetime. Rotation never extends
the absolute deadline. Browser handling of session-cookie restoration is ultimately
controlled by browser settings; the server always enforces its absolute deadline.

`BREWSKILL_REFRESH`: random opaque credential, HttpOnly, SameSite=Lax, Path=/api/auth,
Secure by default; the explicitly configured loopback HTTP environment uses false.
Only SHA-256 hashes are persisted. Consumed token history is retained through family
expiry. Identity-first/family-row locking serializes rotation; reuse commits family
revocation before returning 401. Logout also invalidates that family's still-unexpired
access JWT. Password changes/resets and account/role version changes invalidate old
families; resets explicitly revoke all affected families. No user-facing family list.

Frontend credentials stay in memory. Startup restoration completes before protected
route redirects. Automatic refresh runs before access expiry; concurrent requests
share one refresh, retry once and stop on rejection. Web Locks serialize refresh
between same-origin tabs where supported. Without Web Locks, simultaneous reuse is
handled conservatively: one rotation may win, but detected reuse revokes the family
and requires sign-in. Stale/canceled responses cannot restore an older signed-in user.
No token, OTP or reset authorization is written to localStorage/sessionStorage or URLs.

Remember Me is retained through restricted onboarding and Google handoff. Google
launch accepts only the boolean `remember=true` preference; it grants no authority.
Starting restricted onboarding clears/revokes a previously presented browser refresh
family so reload cannot restore a different previously completed identity.

## Optional email management

All paths below require an ACTIVE/COMPLETED current bearer identity. There is no
caller-supplied user ID. Local accounts provide currentPassword for sensitive
requests. Google-only accounts first complete fresh, subject-bound reauthentication.

| Method/path | Body | Result |
|---|---|---|
| POST /auth/me/email/challenges | email,currentPassword (local only) | challengeId,resendAfterSeconds,message |
| POST /auth/me/email/resend | Same body | Same cooldown/replace policy; no duplicate implementation |
| POST /auth/me/email/verify | challengeId,otp (exactly six digits) | Replacement LoginResult/current identity; email only now becomes verified |
| DELETE /auth/me/email | currentPassword (local only) | Replacement LoginResult; email/trust removed, credential methods retained |

Email normalization is strip/lowercase with Locale.ROOT, matching identity lookup.
An existing trusted email stays unchanged until the new challenge is successfully
consumed. Pending challenges do not reserve/replace the login address. Database
uniqueness plus transactional verification prevents two accounts claiming one email.
Changing the requested recipient during cooldown returns 429 instead of returning a
challenge bound to the previous recipient. Duplicate address returns 409. Invalid,
expired, consumed, stale-version, wrong-owner/purpose or exhausted OTP returns safe 400.

PATCH /auth/me now changes fullName. The legacy optional email input is accepted
only when unchanged; a different non-null address returns 409 EMAIL_VERIFICATION_REQUIRED
(or existing EMAIL_UNAVAILABLE). Omitted/null/blank input preserves the stored email;
removal uses the authenticated reauthentication-protected DELETE above. The UI sends
only fullName and manages email exclusively inside Account Security.

Removal cannot delete an email-only local user's sole login identifier. Google
subject is never removed, so Google-only accounts remain accessible after removing
recovery contact. Reauthentication, not adding a local password, protects Google users.

Google-only reauthentication starts at `/oauth2/authorization/google?reauth=true`.
The existing Spring state/nonce/PKCE flow requests max_age=0 and the essential
auth_time claim, validates fresh provider authentication and matches the existing
stable subject. A short-lived, version-bound GOOGLE_REAUTH proof is delivered only
as an HttpOnly /api/auth/me/email cookie, and redirects to fixed /profile. It is
not a general login/bearer token and cannot change another subject's email. No new
Google account is created by reauthentication. Missing/stale proof returns 403
REAUTHENTICATION_REQUIRED without silently ending a valid normal application session.
Live Google/provider support remains a separate acceptance gate.

## Password recovery

| Method/path | Body | Result |
|---|---|---|
| POST /auth/recovery/request | email | 202 challengeId,resendAfterSeconds,generic message for every eligible/ineligible address |
| POST /auth/recovery/verify | challengeId,otp | Short-lived restricted authorization,expiresIn; never a login JWT |
| POST /auth/recovery/reset | authorization,password,confirmPassword | Notice; revoke affected sessions, clear browser cookie, return to Sign In |

Eligibility requires current ACTIVE/COMPLETED, an existing local BCrypt credential
and verified current email. Unknown, unverified, Google-only, locked and inactive
recipients receive equivalent request/cooldown shapes. Challenge metadata is created
uniformly, including ineligible recipients, but no email is sent for them. Public
request budgets also apply equally. SMTP is asynchronous for public recovery so
SMTP latency/failure does not create an eligible-only response or delivery error.
This is response/transport-side enumeration protection, not a claim of formally
constant-time database processing. Delivery failure invalidates the challenge and
logs only a generic operational warning. SMTP-disabled returns the same 503 for all.

Valid OTP consumption produces a random, hashed, purpose-restricted 5-minute reset
grant bound to account/email/version. Reset locks/rechecks and atomically consumes
the grant, enforces confirmation/current password policy, hashes with existing
BCrypt12, increments authorization version and revokes families. Expired/reused/
stale grants return 400 RESET_AUTHORIZATION_INVALID. Reset never unlocks or activates
an account. Email/user ID alone and Google-only identities cannot reset local passwords.

## OTP and abuse policy

One SecureRandom six-digit implementation serves linking/change/recovery. Defaults:
5-minute OTP, 60-second resend cooldown, five verification attempts; replacement
invalidates the old challenge. Low-entropy OTP is protected with HMAC-SHA256 and an
external random key, binding challenge/account/version/purpose/recipient. Comparison
uses MessageDigest.isEqual; failed attempt counters commit rather than roll back.
Only high-entropy refresh/reset credentials use unkeyed SHA-256. No plaintext OTP
is stored in the application database, logged or exposed by an application API.

Durable hashed request buckets retain the existing registration budget and add:
login 60/direct peer/minute + 15/canonical identifier/5 minutes; email requests
20/direct peer/minute + 5/recipient/hour; OTP verification/reset/removal
30/direct peer/minute. Rejection is 429 with Retry-After. Budgets commit independently
of failed business transactions. Arbitrary forwarding headers are not trusted.
Behind Nginx the backend peer budget is aggregate; tune only with coordinated
deployment evidence. Registration/login/Google/error behavior stays independently tested.

V12 is the owner-directed forward migration. V1-V11 source/history are immutable.
Legacy emails get no fabricated verification timestamp. Reset/OTP metadata and
expired refresh families have bounded validity and lazy technical cleanup; no
existing user/business record is deleted. [SMTP/local setup](../development/UC01_ACCOUNT_SECURITY.md),
[design](../design/uc01-account-security.md), [trace](../traceability/uc01-account-security.md),
[actual evidence](../../.agent/reports/uc01-account-enhancement-verification.md).
