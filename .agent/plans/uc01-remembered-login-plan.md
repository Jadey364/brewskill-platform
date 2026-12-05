# UC01 remembered login identifier refinement

Date: 2026-12-05, Asia/Saigon. Task UC01-REMEMBER, IN_REVIEW.
UC: Authenticate User; [official allocation](../../docs/TEAM_ASSIGNMENTS.md).
Responsible member: Vo Nguyen Ngoc Bich. Reviewer: Tran Nguyen Minh Cuong, pending.
Existing branch: feature/uc01-authentication, HEAD921c55fc6efcaaf4ce9518fd7ba498b9f5f2024e.
The existing uncommitted enhancement is preserved. No branch/worktree, commit,
push, PR or merge is authorized.

## Approved sources and scope

Owner attachment: "UC01 — Manual Acceptance Results and Remember Me Refinement",
received2026-12-05. Owner reports40 PASS/1 NOT VERIFIED/0 FAIL across41 manual cases.
These are owner-reported, not independently executed Codex checks. Real browser
restart remains unverified; external SMTP, review, CI and remaining DoD gates remain.

Read team/workflow/context/tasks/design/rules, feature template, UI system, actual
LoginPage, AuthProvider, service, SharedUserMenu, restoration/guards and auth tests.
The existing implementation design and trace remain authoritative. Original external
academic diagrams remain unavailable; no original artifact is rewritten. This is a
frontend preference, with no new backend Class/Sequence/API/DDL contract.

Required flow: successful password sign-in with Remember Me -> save the submitted
username/email and selected preference -> existing authenticated session -> existing
server logout/expiry -> Login reads preference, empty password. Unchecking deletes
the preference immediately. Failed authentication or identity validation never
overwrites a successful identifier. Another successful remembered login replaces it.
Google flow remains unchanged and never writes Google identity/credentials here.

## Ownership and affected files

| Path | Owner | Change | Authorization / reviewer |
|---|---|---|---|
| frontend/src/features/auth/LoginPage.jsx | Bich, UC01 | Initialize identifier/checkbox, successful-save and immediate-uncheck clear; existing checkbox hint | Current explicit owner request; Cuong review pending |
| frontend/src/features/auth/rememberedLogin.js | Bich, UC01 | Narrow validated localStorage adapter, graceful unavailable/corrupt storage handling | Current explicit localStorage permission; Cuong review pending |
| frontend/src/features/auth/rememberedLogin.test.jsx | Bich, UC01 | Route/provider/service-mock behavioral tests including logout/expiry/failures | Owner-requested acceptance tests; Cuong review pending |
| frontend/src/features/auth/accountSecurity.test.jsx | Bich, UC01 | Replace obsolete zero-storage Remember assertion with exact nonsecret schema, isolate preference cleanup | Preserve all auth/security assertions; Cuong review pending |
| UC01 plan/report/AI log, auth README, design/trace/security policy/local guide | Bich | Owner acceptance attribution, preference policy, tests and manual instructions | Current owner request; no other-member edits |
| .agent/TASKS.md, PROJECT_CONTEXT.md | Bich | Current UC01 evidence/status only | Owner request; review remains |

## Cross-module agreement and exclusions

No shared router/API/CSS/config/dependency edit, no UC02–08 business change and no
Cuong-owned infrastructure modification. AuthProvider, authentication service,
SharedUserMenu, HttpOnly cookie, CSRF/rotation/revocation and Google behavior stay.
Deploy only rebuilt frontend in existing brewskill and restart gateway if needed
to resolve its recreated upstream; do not edit Compose or Mailpit. Owner explicitly
authorizes this canonical8080 deployment. Backend/PostgreSQL/volumes/Mailpit retained.

## Security and data

One origin-local key, brewskill.rememberedLogin, stores only an explicit object with
identifier:string and rememberMe:true. Validate trimmed nonempty identifier <=254
characters; accept only true preference on read. Parse/storage failures act as no
preference and cannot block normal login/logout. No password, OTP, reset grant,
access/refresh token or entire response object enters storage. No preference grants
identity/role/access; AuthProvider still verifies backend credentials/current identity.
Unchecking clears immediately even if a subsequent login fails. Existing password
field initializes empty; no app password autofill. Browser password-manager behavior
is independent of this preference. No migration: preference has no server/DB state;
applied V12 remains byte-identical.

## Verification, traceability and completion

Test successful username/email save; logout preserves only preference; returning and
remounting Login restore identifier/checkbox/empty password; explicit uncheck clears
immediately and across remount; normal login retains no identifier; failed login or
invalid identity cannot replace old preference; successful second account replaces;
expired/restoration-rejected sessions never authenticate from preference; Google
exchange never stores/overwrites; malformed/unavailable storage does not break login.
Retain existing refresh single-flight/rotation, logout failure/retry, registration,
recovery/profile/role tests. Run npm ci/check and applicable Maven verify/Compose,
canonical health/preservation checks; record actual commands/results/failures.
Manual instructions must cover username/email logout, clearing, complete browser
restart and secure logout. Do not infer real restart acceptance from jsdom remount.
No UC DONE without other-member approval, required CI and reviewed merged PR.

## Observed implementation checkpoint

Production changes are LoginPage and its feature-local adapter only. Full frontend
check passes212 tests/17files, lint/build. Canonical8080 serves the rebuilt frontend;
Backend Maven verify rerun passes248 tests,0 failures/errors/skips, Spotless/JaCoCo/build.
all245 rows/25tables, V12 and backend/PostgreSQL/Mailpit/gateway container IDs/images/
mounts match the pre-deploy snapshot. All5 services healthy. See the existing
[verification report](../reports/uc01-account-enhancement-verification.md) for exact
commands, Maven retry outcome, owner-reported40/41 acceptance and remaining gates.
