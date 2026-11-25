# UC-01 authentication workflow revision

UC01-P: IN_REVIEW; UC01-I: IN_PROGRESS. Date: 2026-11-24. Owner: Vo Nguyen Ngoc Bich;
other-member reviewer: Tran Nguyen Minh Cuong (not yet reviewed).
Branch: feature/uc01-authentication. No commit, push, PR or merge authorized.

## Approved sources and scope

Owner attachment 55054012-0867-4202-87f0-df4b69e274ae supersedes earlier role,
registration and password decisions. Phases A-E authorized sequentially; prior
pre-coding coordination waiver remains effective. Academic UC-01 p8-9 and User
class p18 remain historical sources; full external sequence unavailable. Original
PDF/UML unchanged. Preserve prior Slice1/1.5 evidence as historical records.

Sign Up creates ACTIVE, role-free NOT_SELECTED identity, no email verification or
automatic login. Password creation: >=8 Unicode code points, <=72 UTF-8 bytes, no
Unicode White_Space or U+FEFF; no transformations. Existing hashes remain usable.
First verified identity uses short-lived one-time restricted onboarding. BARISTA,
TRAINER or both complete immediately. MANAGER creates a persistent pending request,
ADMIN alone approves/rejects. Completed sign-ins reuse valid saved default roles.
Real Spring OIDC Google uses stable subject; matching unlinked email never links.
Refresh/Remember Me/server logout, generic user administration and UCs02-08 excluded.

## Ownership and affected files

| Paths/layer | Owner | Planned changes | Authorization/review |
|---|---|---|---|
| identity domain/entity/dao | Bich | User onboarding/default roles, manager request, hash-only restricted contexts | Owner prompt; Cuong review pending |
| identity service/impl/controller/dto | Bich | Registration simplification; shared authentication completion; onboarding/approval/Google facade | Same |
| identity security/config, common/config/SecurityConfig.java | Bich | Keep JWT/CSRF, add restricted context handling and isolated OIDC chain | Shared-file waiver |
| db/migration/V4__role_onboarding.sql | Bich | Forward removal of verification-only schema, onboarding/default roles/requests/contexts | V1-V3 verified applied; numbering waived |
| frontend features/auth, app/routes and workspace | Bich | Remove email page; role/pending/OAuth callback/admin approval UI; multi-role navigation | Shared-file waiver |
| pom.xml, application.yml, .env.example, Compose/Nginx/native launcher | Coordinated | Replace mail with Boot-managed OAuth client; fixed public origin/provider settings, remove unused mail/limits | Owner-authorized UC01 scope |
| identity tests, frontend auth/route tests | Bich | Replace obsolete mail tests; real PG migration, concurrency, privilege and provider-simulated integration | Cuong review pending |
| internal plans/API/setup/trace/reports | Bich | Current contracts and honest evidence; retain historical reports | Original academic artifacts excluded |

## Security and data decisions

V1-V3 immutable (-1798850963/-869936802/-1307840543). Review DB has V1-V3;
old brewskill DB remains V1 and will not be upgraded. Snapshot incremental changes
before coding; retain current review volume and credentials. V4 copies all valid
legacy assigned roles into saved defaults and marks COMPLETED, including pending
email accounts. AccountStatus, IDs, hashes and authorization versions unchanged.
Zero-role states are explicit; completed role invariants remain strict. Deferred
database constraints validate cross-table role compatibility/default subsets.

Restricted contexts: 32 random bytes, hash-only DB storage, five-minute expiry,
user/version/purpose bound, returned only in no-store credential response and held
in frontend memory. Header X-Onboarding-Token is accepted only by onboarding APIs;
never a business bearer credential. User row lock precedes context recheck; atomic
consume plus transition. New login replaces previous restricted context. Pending
status is read-only; decisions invalidate contexts by authorization version. After
approval/rejection require a fresh sign-in; no promotion of an old challenge.

ADMIN reviews require authoritative current ADMIN identity and request/user locks;
pending request has partial unique index. Audit reviewer/timestamp/reason retained.
All credential/restricted POSTs retain CSRF, JWT business POSTs use existing bearer
resource-server semantics. Registration rate budgets remain durable and independent.

Google uses Spring OAuth2 Client (state, nonce, PKCE) in a dedicated transient-session
chain, fixed configured callback/public origin, no saved general security context.
Success creates 60-second hash-only handoff delivered as HttpOnly SameSite=Lax cookie;
frontend fixed /auth/google/complete exchanges via POST+CSRF, consumes cookie/context
once, then invokes the same completion service. No access token/code in app URLs or
logs. Failure redirects only to fixed login with an allowlisted safe error code.
Provider credentials disabled by default; simulated signed-ID-token provider tests
must be distinguished from unverified live Google.

## Proposed contracts

Existing POST /api/auth/register ->201 notice, POST /api/auth/login ->200 either
existing accessToken/tokenType/expiresIn/user or onboardingToken/onboardingStatus/
approval. GET /api/auth/me remains business JWT only.
GET /api/auth/onboarding and POST /api/auth/onboarding/roles accept restricted header;
role payload {roles:[...]}. GET /api/auth/manager-requests, POST /api/auth/manager-requests/{id}/approve
and /reject are ADMIN-only. GET /api/auth/google/config reports enabled; GET
/api/oauth2/authorization/google and /api/login/oauth2/code/google are Spring endpoints;
POST /api/auth/google/exchange consumes cookie. Email APIs removed/denied.

## Verification and completion

Run focused A->B->C->D tests then complete JDK17 Maven spotless/verify, frontend
npm ci/check, Compose config/build and real review gateway workflows. Test fresh and
V3 upgrade with legacy roles/status/hashes, password boundaries/Unicode whitespace,
single-use/expiry/version/concurrent onboarding, approval authorization/concurrency,
subsequent defaults and JWT invalidation, Google subject/collision/state/nonce/handoff,
desktop/mobile shared UI. Record failures honestly and fix without disabling tests.
Preserve existing working changes and historical screenshots; new evidence prefix
uc01-revision. Full UC remains IN_PROGRESS pending external/human/merge gates.

## Observed implementation checkpoint

Phases A-E implemented and locally verified:70 backend tests,49 frontend tests;
real PG fresh/V3 upgrade and review V4 checksum517140516. Actual gateway/desktop/
mobile role-free signup, compatible roles, pending/ADMIN approve/reject, new sign-in
and backend restart persistence passed. Live Google is still unverified;7 protocol
integration tests use signed simulated provider responses. Current plan IN_REVIEW;
UC remains IN_PROGRESS pending personal/other-member review, CI/merge acceptance.
No refresh/Remember Me/server logout or unrelated business work started.
