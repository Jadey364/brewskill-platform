# UC-01 Google OpenID Connect

## Username standardization — 2026-12-08

Owner allocates V17 to fill only missing Google usernames and require a username
for Google identities. Existing lowercase/unique local username rules and username
immutability remain. New Google usernames use random UUIDs, without private email
derivation; collision retries and a per-name transaction lock shared with local
registration protect concurrent creation. The database UNIQUE constraint remains
authoritative. Existing usernames/IDs/subjects/roles/status/relationships are retained.
Google login still resolves the stable subject; no password or linking is introduced.
V1–V16 stay immutable. [Scope and evidence](../../.agent/plans/user-identification-plan.md).

2026-12-04 extension: normal Google login/registration remains the same subject-based
Spring mechanism; remember preference is retained through handoff/onboarding.
Optional email management adds fresh same-subject Google reauthentication with
max_age/auth_time and a restricted HttpOnly proof, without linking/unlinking or
creating local passwords. See [current account-security contract](uc01-account-security.md).
Live provider consent/reauthentication is separate from signed-provider test evidence.

Use Boot-managed Spring OAuth2 Client, not a custom OAuth protocol. Google flow
shares the same AuthenticationCompletion/OnboardingService and persisted role rules
as password Sign In. Production provider endpoints are fixed Google HTTPS endpoints.
No email matching auto-link: stable Google sub is authoritative. New eligible Google
identity creates ACTIVE, no password/username, zero roles, NOT_SELECTED. Returning
subject loads saved account (even if provider email changed); locked/inactive blocked.
Unlinked email collision409 internally -> fixed safe login error; no merge, password
change, recovery or privilege grant. Provider email_verified must be true and valid
email/sub/issuer present; framework validates ID-token signature/issuer/audience/time.

## Configuration

Privately set GOOGLE_OAUTH_ENABLED=true, GOOGLE_CLIENT_ID and GOOGLE_CLIENT_SECRET
from your Google Cloud OAuth web client. Enabled without credentials fails startup;
default false has no OAuth redirect endpoints and UI explains unavailable configuration.
Set APP_PUBLIC_URL to the exact trusted public root origin: HTTPS outside loopback,
no path/userinfo/query/fragment. Configure Google authorized redirect URI exactly:
`APP_PUBLIC_URL + /api/login/oauth2/code/google` (one /api).
Local review: `http://127.0.0.1:18080/api/login/oauth2/code/google`.
Native Vite: `http://localhost:5173/api/login/oauth2/code/google` and
APP_PUBLIC_URL=http://localhost:5173. Gateway default localhost8080 uses its matching URI.
Authorized application origin must match the chosen frontend origin. Configure
Google consent screen/test users as needed; never put client secret in VITE_*.
Compose/native launcher map Google secrets; no credentials committed or generated.
Require AUTH_COOKIE_SECURE=true and HTTPS for deployment.

## Protocol and handoff

Continue with Google performs full navigation to /api/oauth2/authorization/google.
Dedicated exact-path Spring chain keeps transient authorization request in session
(timeout5m), validates OAuth state, OIDC nonce and explicitly enables S256 PKCE.
NullSecurityContextRepository prevents a general authenticated browser session;
resource APIs remain stateless JWT. Provider authorized client exists only in the
transient session; success/failure invalidates it and clears SecurityContext.

Success creates SHA256-only60s GOOGLE_HANDOFF bound to identity/version/purpose,
stored under same user lock, delivered in HttpOnly/SameSite=Lax cookie scoped
/api/auth/google. Redirect is fixed /auth/google/complete, without JWT/handoff/code.
Frontend POST /api/auth/google/exchange with real CSRF consumes cookie and DB record
once; same completion service creates restricted onboarding or current business JWT.
Expiry/replay/stale version401. Response clears cookie even for failure. No provider
access/refresh token is returned/stored by React; app credentials remain memory-only.
Fixed allowlisted oauth_error values are safe UI notices, never provider exception text.

Gateway callback logging strips query (authorization code/state) and suppresses
callback upstream error logs that could include raw request. Application does not
log provider tokens/codes/exceptions; deployment access/APM tracing must preserve
this redaction. No post-login return URL accepted. Nginx proxy keeps /api once.

## Evidence limits

GoogleOAuthIntegrationTest uses a local HTTP provider with real RSA-signed ID tokens,
JWKS, token and UserInfo endpoints. It exercises Spring redirect/state/nonce/PKCE,
callback/session cleanup, subject/collision, shared onboarding and handoff expiry/replay.
This is provider-simulated evidence, not a live Google consent/login result. No real
Google client credentials are available in this task; live Google and deployment
HTTPS/provider configuration remain unverified. Refresh/session-management deferred.

References: [Spring OAuth2 login configuration](https://docs.spring.io/spring-security/reference/servlet/oauth2/login/advanced.html),
[Spring PKCE](https://docs.spring.io/spring-security/reference/6.5-SNAPSHOT/servlet/oauth2/client/authorization-grants.html),
[Google OIDC claims](https://developers.google.com/identity/openid-connect/reference).

Final policy2026-11-25: every completed Google account has exactly one assigned,
active and default role. Provider identity verification does not bypass single-role
onboarding or Manager approval. Optional email applies only to password registration;
Google must still provide its verified provider email/subject. Unlinked collision
handling, state/nonce/PKCE and handoff remain unchanged and regression-tested.
