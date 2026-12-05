# UC01 Authentication and Account Management enhancement verification

Date: 2026-12-04, Asia/Saigon. Owner: Vo Nguyen Ngoc Bich. Other-member reviewer:
Tran Nguyen Minh Cuong (pending). [Approved file plan](../plans/uc01-account-enhancement-plan.md),
[current contract](../../docs/api/uc01-account-security.md),
[trace](../../docs/traceability/uc01-account-security.md),
[local/SMTP guide](../../docs/development/UC01_ACCOUNT_SECURITY.md).

Last updated: 2026-12-05, owner manual acceptance and frontend Remember Me refinement.

Full UC01 is not DONE. The original enhancement was deployed on canonical8080 and
passed actual Mailpit/API acceptance. The latest owner-reported manual acceptance
below supersedes the old browser-pending disposition; it is not independent Codex
execution. Earlier sections retain their dated implementation evidence.

## Owner-reported manual acceptance — 2026-12-05

Authority: owner attachment "UC01 — Manual Acceptance Results and Remember Me
Refinement". The owner reports41 original checklist cases:40 PASS,1 NOT VERIFIED,
0 FAIL. These results were supplied by the owner, not independently run by Codex.

| Group | Owner-reported result |
|---|---|
| Registration |4/4 PASS |
| Authentication and Remember Me |6/7 PASS; complete browser restart NOT VERIFIED |
| Email Linking |9/9 PASS |
| Forgot Password |9/9 PASS |
| Profile and UI |8/8 PASS |
| Google Authentication |4/4 PASS |

Owner-verified scenarios: optional registration/no verification, confirmation,
strength/show-hide, role onboarding; reload/protected reload/cross-tab authentication,
normal session after browser closure, logout followed by reload; actual Mailpit link,
wrong/correct OTP, email login/change/removal; Forgot/Reset UI, OTP expiry/resend,
confirmation, old-password rejection/new-password login; name/avatar upload/persistence/
removal/change-password; desktop/tablet/mobile and keyboard; real Google authentication,
Google-only reload, Google reauthentication for email management and Google-only
password recovery restrictions. These close the corresponding owner manual UI/live
Google gates previously left open by the Computer Use URL-confidence stop. The stop
and original independent coverage remain historical facts; no new Codex browser run
is inferred. Full browser-restart Remember Me, external SMTP, other-member review,
hosted CI and remaining DoD gates are still pending.

## Remembered identifier refinement — 2026-12-05

[Scoped plan](../plans/uc01-remembered-login-plan.md). The owner additionally authorizes
the existing Remember Me checkbox to control both persistent session and the last
successful password-login identifier. This adds only a frontend preference, not a
new auth architecture. One localStorage key, brewskill.rememberedLogin, contains only
identifier and rememberMe:true. Save after signIn/current-identity validation resolves;
logout/expiry preserve it; fresh Login initializes identifier/checkbox and empty
password; unchecking removes it immediately; failure never replaces it; another
successful remembered account replaces it. Google exchange does not save/overwrite.

AuthProvider, service, SharedUserMenu, cookie/refresh/CSRF/revocation/status policy,
backend, V12, Mailpit, Compose and other UC modules receive no changes in this
refinement. Blocked/corrupt storage falls back to an ordinary Login without granting
access. No secret or authentication credential is persisted. The browser's own
password manager is separate from this app preference.

### Refinement checks independently executed by Codex

| Check | Actual result |
|---|---|
| npm ci |Sandbox EPERM; approved retry installs245 packages successfully. Same inherited6 advisories, no dependency/lock change |
| Initial focused preference/account-security suite |26 tests/2files PASS; subsequently one additional failure/privacy case added and included in full check |
| VITEST_MAX_WORKERS=2 npm run check |212 tests/17files PASS; lint and production build PASS,0 failed/skipped |
| Remembered preference behavioral coverage |17 new cases PASS; username/email success; logout/return/remount/empty password; immediate clear/normal login; failed-login and invalid-identity preservation; account replacement; expiry/protected rejection; unchanged Google exchange; malformed/blocked storage |
| Existing auth regression |Refresh single-flight/proactive refresh/rejection, logout failure/retry, registration/onboarding, recovery, profile and route suites included in212 passing tests |
| Initial Maven verify |Sandbox/Docker unavailable; test fork stalled after environment errors. Stopped only verified workspace Surefire PID52076; original failed log retained, no tests hidden |
| Maven verify retry outside sandbox |BUILD SUCCESS;248 tests PASS,0 failures/errors/skips; real PostgreSQL Testcontainers; Spotless211 Java files clean, JaCoCo/report and packaged build PASS |
| Compose config |PASS; no config changes; stopped Docker Desktop started via docker desktop start; existing stopped Mailpit container restarted without recreation |
| Frontend Docker build/deploy |PASS; only frontend recreated, existing gateway restarted. Backend/PostgreSQL/Mailpit/gateway container IDs/images/mounts retained |
| Before/after canonical data |All245 rows across25 tables match exact full-row hashes; Flyway history/V12 unchanged; original database/volumes retained |
| Actual8080 HTTP |Health UP; Login200; served /assets/index-CeT_-eJk.js contains new preference implementation; Mailpit8025 returns200; all5 services healthy |
| Browser restart |NOT VERIFIED; no new independent browser acceptance is claimed. Component remount is not full browser restart |

Executed from frontend/backend/repository directories as appropriate:

```text
npm ci
npm run test:run -- src/features/auth/rememberedLogin.test.jsx src/features/auth/accountSecurity.test.jsx
$env:VITEST_MAX_WORKERS='2'; npm run check
.\mvnw.cmd --batch-mode verify
docker desktop start
docker compose --profile dev-mail -p brewskill config --quiet
docker compose --profile dev-mail -p brewskill start mailpit
docker compose --profile dev-mail -p brewskill build frontend
docker compose --profile dev-mail -p brewskill up -d --no-deps --wait --wait-timeout 120 frontend
docker compose -p brewskill restart gateway
python work/uc01-remembered-login/runtime_preservation.py before
python work/uc01-remembered-login/runtime_preservation.py after
```

HTTP/bundle checks and full logs retain evidence under ignored
work/uc01-remembered-login/. No owner credentials, OTPs or private account data are
included in this report. Only LoginPage and its feature-local preference adapter
change production behavior; accountSecurity.test.jsx replaces the obsolete zero-
storage Remember assertion with the exact nonsecret schema and test isolation.
AuthProvider/service/menu/backend are byte-identical to refinement entry. New tests
use synthetic transport, not real browser automation or independent live Google
execution. Real PostgreSQL regression and owner-reported live acceptance remain
separately attributed.

Refinement-only ownership audit compares entry file hashes: backend, AuthProvider,
authentication service, SharedUserMenu, V12, Compose/Mailpit, dependencies and every
other UC business module remain byte-identical. Production edits are exactly
LoginPage.jsx and new rememberedLogin.js; tests are new rememberedLogin.test.jsx and
the scoped accountSecurity.test.jsx assertion/cleanup. Other edits are the scoped
plan and UC01 documentation/status/evidence. [Current full feature manifest](uc01-account-enhancement-files.md)
includes the inherited enhancement too (36 added/60 modified/0 removed relative to
main); those full-feature counts must not be mistaken for this refinement's diff.
No file removed, stage/commit/push/PR/merge/new branch/worktree. Remains on
feature/uc01-authentication at921c55f. Local Markdown targets and git diff --check pass.

The [manual refinement checklist](../../docs/development/UC01_ACCOUNT_SECURITY.md#remembered-identifier-refinement--2026-12-05)
covers username/email after logout, clear, failure/replacement, secure logout and
complete browser restart. The last remains an owner acceptance gate. External SMTP,
Cuong review, hosted CI/merged PR and remaining DoD gates are open; UC01 is not DONE.

## Original enhancement checkpoint — 2026-12-04

## A. Git and authorization

- Initial clean main and fetched origin/main: 921c55fc6efcaaf4ce9518fd7ba498b9f5f2024e.
- Existing requested feature/uc01-authentication at 7656258 was an ancestor of main;
  safely switched and fast-forwarded to 921c55f. Existing feature/uc01 alias and
  origin/feature/uc01-authentication history at e2e22ce are already preserved in main.
- Work remains uncommitted/unstaged on feature/uc01-authentication. No branch,
  worktree, clone, temporary repository, commit, push, PR, force-push or feature-to-main
  merge was created. main/history and all initial user changes were preserved (entry clean).
- Owner approved the concrete shared paths/session/email/recovery contract in chat,
  directed V12, then authorized Mailpit inside brewskill with only loopback8025/internal
  SMTP. Cuong review before merge remains mandatory. Historical pre-coding waivers
  do not override the current explicit authorization record.
- gh is absent; unauthenticated GitHub PR API returned404. Open PR contents remain
  unverified, not assumed empty. Latest available main/branches were fetched.

## B. Functional checkpoint

| Sub-function | Previous | Current implementation | Verification at this checkpoint |
|---|---|---|---|
| Username/email/Google login, account status, redirects | Existing | Preserved; verified-new-email policy and legacy compatibility | Existing backend/frontend regression passes; live Google separate |
| Registration, confirmation/show-hide, Single Role onboarding/Manager approval | Existing | Preserved; advisory strength/corrected-field feedback/duplicate-submit coverage | Automated pass; actual browser no-email registration, explicit login and Barista onboarding pass |
| Remember Me, refresh/reload restoration | Missing | Normal24h vs remembered30d, cookie rotation, startup gate, single-flight/retry once | Actual browser reload, API rotation and persistent-cookie-jar restoration pass; real browser restart pending |
| Server logout/replay/session revocation/expiry | Missing | Family-bound JWT enforcement and committed revocation | SessionIntegrationTest8 pass |
| Optional email linking/change/remove/status | Missing; direct unverified edit existed | Purpose-bound OTP and reauthentication; atomic trusted replacement; profile bypass closed | AccountSecurityIntegrationTest13 pass; actual Mailpit/API link/change/remove pass; browser link/wrong OTP/verified status pass |
| Forgot/OTP/verify/reset/confirmation | Missing | Uniform public request, restricted single-use grant, BCrypt/version/session revocation | Actual Mailpit/API complete recovery/reset/replay/session revocation pass; UI reset pending |
| Google-only identity/security | Existing | Stable subject preserved; fresh proof for email management; no local password | Provider-constructed proof and existing signed OIDC tests pass; live provider not claimed |
| Profile/name/avatar/password/current role | Existing | Preserved with Personal Information and Account Security areas, password feedback | Existing Profile16 and frontend regression pass; browser name update/email preservation pass; avatar and full layout acceptance pending |
| Login/OTP/email/reset rate limits | Registration only | Reused durable hashed budgets and attempt limits | New rate-limit2 + existing registration tests pass |

## C. Source and database changes

Changes are UC01 identity/auth/profile, their tests/docs, the approved shared security
and router wiring, Boot-managed mail dependency/config/env mapping and local Mailpit.
No frontend dependency/lockfile, global CSS, shared UI primitive, Dockerfile, gateway
configuration or CI workflow change is needed. No old migration is edited/deleted.

V12__account_security.sql is owner-allocated and forward-only: refresh families/token
history, uniform OTP challenge metadata, hashed reset grants, context remember/proof
support and nullable verified-email provenance. Existing email access is retained
separately from recovery trust. Fresh V1-V12, retained V11->V12 and existing V8/V9/V10
upgrade tests preserve data/checksums. The historical V3 removal test is explicitly
pinned to its V7 checkpoint, preserving its original assertions; current V12 behavior
is independently tested. Bich-owned TrainingMigrationTest only updates the global
count to12 and bounds its V11-first historical fixture toV11, preserving all original
data/checksum/fail-closed assertions. No other UC business function is implemented.

See the [exact source manifest](uc01-account-enhancement-files.md). Canonical V12
Flyway checksum is -862319301; file SHA256 is
CC5CEC06B827F51072CA1B1F871DDCB2A603BD67889CC2E8DA4D51D0102DC614.
It is now applied and immutable. V11 checksum is1160746351; all original V1-V10
history/checksums and V1-V11 source bytes remain unchanged.

## D. Security and compatibility

JWT remains RS256/current issuer/audience/type/expiry/single-role/version checked;
new sid enforces server logout/replay revocation on every protected endpoint. Access
TTL remains5m; normal24h and remembered30d are absolute configurable caps. Cookie
HttpOnly/Lax/path=/api/auth, Secure defaulttrue/local HTTP explicitfalse; normal cookie
is session-only and remembered rotation preserves remaining absolute lifetime.
No access/refresh/reset/OTP browser persistence or credential URLs.

OTP: SecureRandom6 digits, HMAC-SHA256 with external32-byte-minimum key and purpose/
account/version/recipient binding;5m/60s/five attempts by default. Failed attempts
commit. Superseded/consumed/expired/mismatched/exhausted challenges fail. Concurrent
email claims have one database-enforced winner. Sensitive local changes require
current password; Google-only changes require fresh same-subject provider proof.
No legacy email is automatically made trusted for recovery. No Google identity/password
is removed or created by email management. Password reset retains locked/inactive state.

Public recovery uses identical response/cooldown shapes and applies budgets equally
to eligible/ineligible recipients; SMTP is asynchronous to avoid eligible-only
transport timing/errors. No formal constant-time database-processing claim is made.
Authenticated link SMTP errors are explicit503 and invalidate the challenge.

CurrentIdentityFacade/BIGINT IDs/singleton role arrays and protected consumer contracts
remain. Full existing unit/integration suites pass, but the seven inherited UC04/05
enrollment/Trainer-scope/reference/locking gaps in the existing main merge report are
not fixed or certified by UC01. No protected consumer module/test is changed.

## E. Executed checks and honest failures

| Check | Observed result |
|---|---|
| git fetch origin | Initial sandbox FETCH_HEAD permission failure; approved rerun succeeds; main921c55f |
| npm ci | Initial sandbox EPERM; approved rerun succeeds,245 packages; inherited6 advisories (4moderate/1high/1critical), no forced upgrade |
| Baseline Maven --batch-mode verify |224 tests,0failures/errors/skips; PostgreSQL Testcontainers, Spotless/JaCoCo pass |
| Baseline VITEST_MAX_WORKERS=2 npm run check |185 tests/15files; lint/build pass |
| First session regression |47 tests,1unsupported-method filter-chain expectation failure; corrected chain selection |
| First new-security tests |17 tests,1new anonymous-status expectation failure; observed CSRF-first403 recorded and asserted explicitly |
| First full enhancement verify |244 tests,7failures/6errors: health-slice advice dependencies; legacy migration scope/count expectations; all investigated, none skipped |
| Corrected full Maven spotless:apply verify |248 tests,0failures/errors/skips; BUILD SUCCESS; Spotless211 Java files clean, JaCoCo generated |
| Frontend npm run check |195 tests/16files; lint/production build pass; one old error-copy assertion updated while retaining invalid-role denial |
| Final focused security verify after bounded cleanup/email-disabled refinements |21 tests pass; verify/Spotless/JaCoCo pass |
| Latest frontend Profile spacing/heading refinement |Lint/build pass;26 targeted tests/2files pass after full195-test check |
| docker compose --profile dev-mail -p brewskill config --quiet |Pass; no full secret-bearing config printed |
| Canonical pre-upgrade health |200/UP; original V1-V10,18 accounts/4emails, no verification columns |
| Canonical backup + actual restore verifier |Pass:18 tables,156 rows, identical columns/every row hash; original DB/container/volumes untouched |
| Mailpit local startup |Pinned v1.34.1 healthy in projectbrewskill; inbox127.0.0.1:8025 only, no published SMTP port |
| Canonical SMTP/API acceptance |49 functional checks pass,0 failed;70 including repeated CSRF exchanges; actual local SMTP delivery, not a sender mock |
| First runtime harness |Core flows passed; harness omitted required UC08 optimistic version for synthetic account lock. Corrected harness reads/submits version; UC08 source unchanged; second run complete |
| Browser acceptance |Actual registration/login/onboarding/reload/link/wrong+correct OTP/name update pass at observed651px viewport; requested viewport sizing had no effect, so no desktop/mobile claim |
| Canonical other-UC smoke |Barista training/role denials, Trainer competency/training/practice/certification, existing Admin directory and synthetic lock/unlock pass; unfinished analytics remains denied |
| Final frontend deployment |Latest Profile spacing/heading build deployed frontend-only; gateway restarted; backend/database unchanged |
| Final runtime |All5 services healthy; application8080, health UP and Mailpit8025 return HTTP200 |
| Final strict156-row recheck after acceptance |Fails on exactly one original auth_request_limits row: normal expiry cleanup during rate-limited requests; observed failure retained |
| Final durable-data recheck |155 original nontransient rows match exact original-column hashes; only that expiring limiter row differs; original PostgreSQL container/mounts and Flyway history match |

Executed commands (PowerShell, relevant project directory; logs retain full output):

```text
git fetch origin
git switch feature/uc01-authentication
git merge --ff-only origin/main
backend: .\mvnw.cmd --batch-mode verify
backend: .\mvnw.cmd --batch-mode spotless:apply verify
backend: .\mvnw.cmd --batch-mode spotless:apply '-Dtest=SessionIntegrationTest,AccountSecurityIntegrationTest' verify
frontend: npm ci
frontend: $env:VITEST_MAX_WORKERS=2; npm run check
frontend: npm run lint
frontend: npm run test:run -- src/features/auth/profile.test.jsx src/features/auth/accountSecurity.test.jsx
frontend: npm run build
docker compose --profile dev-mail -p brewskill config --quiet
docker compose --profile dev-mail -p brewskill build backend frontend
docker compose --profile dev-mail -p brewskill up -d --no-deps --wait --wait-timeout 180 backend frontend
python work/uc01-enhancement/runtime_api.py
docker compose --profile dev-mail -p brewskill build frontend
docker compose --profile dev-mail -p brewskill up -d --no-deps --wait --wait-timeout 120 frontend
docker compose -p brewskill restart gateway
python work/uc01-enhancement/preservation.py after
python work/uc01-enhancement/final_preservation.py
python work/uc01-enhancement/final_evidence.py
git diff --check
```

Docker build/HTTP checks initially hit sandbox buildx/socket restrictions; approved
escalated reruns succeed. Final scope check:33 added/60 modified/0 removed paths,
no protected-module edits, no old SQL edits and no missing local Markdown links.
git diff --check passes; two working-copy LF-normalization warnings do not report
whitespace errors. Hosted CI was not executed.

Raw logs/private backup/test credentials remain ignored under work/uc01-enhancement*
or target. No secrets/real OTP/private account data belong in committed evidence.
Local tests using IdentityEmailSender mock are not real SMTP acceptance. Existing
signed OIDC provider tests are not real Google consent/reauthentication acceptance.

## F. Canonical runtime and data preservation

Before upgrade, actual brewskill8080 has healthy backend/frontend/gateway/PostgreSQL
and Flyway1-10. Restore-verified backup:59,014bytes, SHA256
6fb4c1aea99ba0250f230d275475964c9d8e4d609a9bfdd0ed68eded0e6b2917.
The verifier had no network/host ports and was removed only after matching its
new container ID/verification label; it was not another application stack.
The approved backend/frontend upgrade applied V11 then V12 without changing old SQL.
All156 original rows across18 tables pass comparison using the original column
projection; all old Flyway checksums, original PostgreSQL container identity and
mounts match. PostgreSQL container starts7d2f23240981. No database/volume deletion,
repair, reset or out-of-order migration occurred. Synthetic acceptance accounts and
their Mailpit messages are retained; original business data is preserved.
The post-acceptance strict recheck detects one missing original auth_request_limits
row. RegistrationRateLimiter normally deletes expired counters on consume; this is
transient security metadata. A separate final audit checks every table and confirms
exactly that one difference and155 unchanged original durable rows. It does not
overwrite the earlier strict result. See canonical-final-preservation.json; no claim
is made that all156 counters/rows remain identical after real application usage.

Runtime evidence is ignored under work/uc01-enhancement/: canonical-after.json,
api-verification.json (49 functional checks,0 failed), preservation.py and
runtime_api.py. Actual reset rejects old password, old bearer/refresh sessions and
reused reset authorization; new password works. Remembered persistent CookieJar
restoration is a protocol test, not a real browser restart. Screenshots were
inspected inline; no screenshot-file artifact is claimed. The last Profile spacing/
heading polish passed targeted tests/build; browser recheck is blocked as described.

Manual instructions and provider configuration are in the linked local guide.
Mailpit proves local actual SMTP capture only; the owner will configure a dedicated
external mailbox later. No external SMTP inbox/production TLS or live Google claim.

## G. Cleanup review

The superseded direct profile-email input/its now-unreachable client validator is
removed; name updates preserve the existing email and verified management owns changes.
All old migrations, public facades, active request limiter/opaque context utilities,
avatar lifecycle and other-member code/evidence remain. No broad deletion/refactor.
Historical names such as RegistrationRateLimiter remain actively used and are not
deleted merely because reuse now includes login/OTP. No uncertain cleanup is applied.

## H. Ownership and outstanding gates

No UC04/05/06/07 business code, tests, docs or module-specific migration is modified.
Approved Cuong-owned infrastructure impact is the minimum Mailpit service and scoped
auth/SMTP environment forwarding in docker-compose.yml; no other deployment/CI work.
Other shared changes: SecurityConfig.java, backend/pom.xml, application.yml,
.env.example, frontend app/routes.jsx, scoped Start-Backend.ps1 environment handling,
new account-security initializer, forward V12 and documentation/task/ledger entries.
Each is under the owner's explicit approval; Cuong review remains pending.

Hosted CI, other-member review, PR/merge, full academic alignment, external SMTP and
live Google acceptance remain unverified. Full responsive/keyboard/avatar/browser-
restart and UI password-reset acceptance remain open because Computer Use stopped
on URL-confidence policy. These are genuine remaining gates; no UC DONE, publication,
review or blanket consumer-security clearance is invented.
