# UC-08 - Manage Users implementation and local verification

Date: 2026-11-27 (Asia/Saigon). Owner: Vo Nguyen Ngoc Bich.
Other-member PR reviewer: Tran Nguyen Minh Cuong, pending.
Branch: `feature/uc08-manage-users`.
HEAD / fetched baseline: `1caa6cd6234414b8ff8dbc02a83258e6be68c514`.
Delivery is an uncommitted working tree. No commit, push, PR or merge was performed.
Local implementation and verification are complete; whole-UC DONE is not claimed.

## Authority and workflow

Read the official team assignments before `.agent` instructions/context/tasks/design,
all five rules, feature/trace/evidence/AI templates, Git workflow, root documentation,
approved owner requirements, design system and current source. Inspected the actual
UC-01 and UC-02 plans, contracts, tests and verification records before implementation.
S0 evidence is preserved in [its report](uc08-s0-verification.md).

The project/UC-08 owner explicitly approved the plan/API/trace and listed shared-file
scope on 2026-11-27 in attachment 1c6eb3b6 and waived UC-08 pre-coding coordination.
This resolves the historical S0 gate only; no Cuong review or blanket waiver is
claimed. Other-member PR review, applicable hosted CI and authorized merge remain.
The approved scope supersedes the academic Manager/create/edit/role-assignment
scope. Original PDF16-17 and embedded Class Diagram18 were inspected. Full external
Class/Sequence artifacts remain unavailable; implementation design is labeled as such.

Fetch succeeded before S0 and again after approval. HEAD and fetched origin/main
had zero divergence and contained the UC-01/UC-02 merges; no merge into the feature
branch was needed. All work stayed on the existing branch; no data/work was discarded.

## Implemented slices

| Slice | Delivered and observed |
|---|---|
| S1 / F01-F03 | Database-backed Admin directory; stable ID pagination; case-insensitive literal name/username/email search; combined role/status filters; reset; actual total/active/locked statistics independent of filters; bounded role loading |
| S2 / F04 | Safe account DTO and read-only details; initials; actual role/status/onboarding; nullable email/username/legacy date handling; back navigation preserving filters; missing/invalid ID and load-error handling |
| S3 / F05-F06 | Confirmed ACTIVE->LOCKED and LOCKED->ACTIVE; transaction/ordered actor-target locks; revalidated Admin/version; self-lock/INACTIVE/stale-state rejection; existing authorization-version invalidation; duplicate-submit prevention, explicit conflict reload and correct success/refresh-error handling |
| S4 / F07 | Existing Manager Requests route/menu/page/service reused unchanged; existing six approval tests and new pending-account lock/unlock coverage pass; actual local UI approval works; no duplicate workflow/API |
| S5 | Full Maven/npm checks; real PostgreSQL; Compose configuration/build/health; actual local browser/API tests and screenshots; diff/privacy/ownership/migration review; English API/trace/evidence |

No account creation/deletion/general editing/role reassignment API or UI was added.
No new Last Login data, global CSS, shared primitive, shell, auth architecture,
dependency, migration or other-owner business implementation was introduced.

## Changed files by module

Backend identity:

- Controller and scoped error adapter: `UserManagementController.java`,
  `UserManagementExceptionHandler.java`.
- DTOs: `UserAccountView.java`, `UserDirectory.java`, `AccountStatistics.java`,
  `AccountStatusChange.java` (strict integral, nonnegative, required version).
- Public facade/failure/implementation: `UserManagementService.java`,
  `UserManagementFailure.java`, `service/impl/UserManagementServiceImpl.java`.
- Persistence/mapping: added bounded query methods to `dao/UserRepository.java`;
  new `mapper/UserAccountMapper.java`. Existing UC-01 repository methods are unchanged.
- `UserManagementIntegrationTest.java`:15 real PostgreSQL tests.
- `AuthenticationIntegrationTest.java`: update only two historical Admin-denied
  `/users` assertions to the approved Admin-only capability; preserve other-role
  and unfinished/business API denial. This is within the owner's explicit approval
  for relevant UC-08 security tests, recorded in the plan.

Frontend users:

- New `UsersPage.jsx`, `UserDetailsPage.jsx`, `AccountStatusDialog.jsx`, `users.css`
  and `users.test.jsx` (15 tests).
- Replaced unconnected `service.js` with the existing authenticated request contract;
  `feature.js` now declares list/detail only; removed obsolete `fixtures.js`;
  updated module `README.md`.

Shared integration, all minimal and owner-authorized:

- `common/config/SecurityConfig.java`: ADMIN matchers for exactly the new GET/POST
  capabilities; deny-by-default and existing credential/CSRF/OIDC chains retained.
- `frontend/src/app/routes.jsx`: mount the two pages inside existing guards/layout.
- `frontend/src/app/workspace/navigation.js`: ADMIN access/menu; remove obsolete
  Manager Users access only. No navigation component/layout redesign.
- `frontend/src/app/routes.test.jsx`: obsolete Manager fixture assertion replaced
  with access-denied/no-Users-navigation expectation.

Documentation: `.agent/TASKS.md`, approved plan, preserved S0 evidence, this report,
assistance log, API and traceability matrix; seven intentional browser screenshots.
No manifests/lockfiles, Compose/CI/deployment scripts, migrations, global styles,
layouts, auth feature sources or competency source/tests were changed.

## API and database

Implemented [API contract](../../docs/api/uc08-manage-users.md):

- GET `/api/users` with page/size/search/role/status.
- GET `/api/users/statistics`.
- GET `/api/users/{id}`.
- POST `/api/users/{id}/lock`, `/unlock`, accepting only `{version}`.

Existing ApiResponse/ErrorResponse and servlet prefix conventions remain. Public
DTOs have exactly nine account fields and never serialize entities, credentials,
provider subjects, private avatar keys or auth contexts. The approved numeric version
is a concurrency precondition, not a credential.

No migration required: existing users/status/authorization_version/roles/date fields
support the feature. Live Flyway history remains V1-V8, all successful; checksums:
V1 -1798850963; V2 -869936802; V3 -1307840543; V4 517140516;
V5 2056508622; V6 1136320066; V7 -338196088; V8 -664484837.
No migration source diff, repair, clean, reset, database/volume deletion or account
deletion was performed. INACTIVE contributes to total only and has no supported
transition. ACTIVE onboarding-pending/no-role accounts remain accurately represented.

## Executed verification

| Command/check | Actual outcome | Boundary and evidence |
|---|---|---|
| `git fetch origin`; compare HEAD/origin/main and UC ancestry | Passed; baseline1caa6cd, zero divergence | S0 and pre-code ref checks; Git fetch needed authorized filesystem escalation |
| frontend `npm ci` | Passed;245 packages installed; no manifest/lock change | Existing 3 moderate audit findings reported; no dependency churn |
| backend Java 17 `mvnw.cmd --batch-mode spotless:apply -DskipTests compile` | BUILD SUCCESS | Initial S1 compile/format gate |
| targeted S1/S2 PostgreSQL tests | Passed5/5 after test-harness corrections | Actual PostgreSQL 17/Testcontainers, not H2 |
| targeted S1/S2 frontend/route tests | Passed26/26 | Real UI components with service test doubles |
| backend Java 17 `mvnw.cmd --batch-mode spotless:apply verify` | BUILD SUCCESS;119 tests;0 failures/errors/skips; Spotless, ArchUnit, JaCoCo and JAR pass | `backend/target/uc08-verify-final.log`;104 existing + 15 UC-08 |
| frontend `npm run check` | Lint pass;96 tests in9files pass; production build pass | `work/uc08/frontend-final.log`;81 existing + 15 users tests; runs lint/test:run/build scripts |
| `docker compose config --quiet` | Passed | Existing ignored local environment; no secrets printed |
| `docker compose up -d --build backend frontend gateway`; final frontend rebuild | Passed; local services healthy | Existing PostgreSQL/avatar volumes retained; final root stack on 8080 |
| Live Flyway history read / migration diff | V1-V8 success; sources unchanged | Read-only metadata query; no new migration |
| `node work/uc08/browser.cjs` | Passed 9 groups of checks on localhost:8080 | Actual Edge/gateway/backend/PostgreSQL; plus one response-only long-name layout stress case, no DB change |
| `node work/uc08/regression.cjs` | Passed | Read-only existing Trainer login, actual UC-02 groups/skills UI/API, UC-08 denial and shared Profile UI; no competency/profile edits |
| Scope preservation check | Passed | Git comparison confirms auth feature source, competency, layouts, global styles and migrations unchanged |
| Final diff/links/text/privacy review | Passed as recorded below | New files included in review; no credentials/ignored logs/test account files delivered |

Native Maven/npm commands initially did not complete promptly in the restricted
sandbox; relevant verification/build/browser commands succeeded with authorized
execution outside it. No automatic approval rejection or bypass occurred.

The initial test iterations caught test-adapter issues: double encoding `%25` in
MockMvc URI construction, assertions for shared loading/relative-router behavior,
native cancel event dispatch and two obsolete `/users` denial expectations. They
were corrected without relaxing the approved account/security policy. Anonymous
unsafe requests retain CSRF behavior; new authorization tests supply a valid CSRF
token to exercise the independent 401 boundary. No tests were disabled or skipped.

## Security and concurrency evidence

The 15 PostgreSQL tests verify actual global counts and role-free onboarding rows,
stable/out-of-range pages, search/combined filters/literal `%`/`_`/`!`, query bounds,
safe DTO fields/null legacy dates, ID validation/not-found, all three non-Admin
roles and anonymous read/write denial, invalid/revoked Admin, strict mutation input,
self-lock, INACTIVE/repeated/stale transition rejection, persisted versions,
old bearer rejection during lock and after unlock, fresh sign-in, pending Manager
approval preservation, context revocation, concurrent stale writers, two Admins
locking each other and transaction rollback. Role loading for a10-row page among
22 accounts uses at most5 SQL statements including authentication, actor revalidation,
page/count and bounded account/roles loading. No per-user role query loop.

Actor/target locks are acquired in ascending ID order before entity loading, followed
by authoritative actor role/default/status/onboarding/version checks. Competing
writers have one winner; a locked in-flight actor is rejected. Both transitions
advance the existing aggregate version. Existing JWT/context mechanisms enforce
revocation; already-running requests retain UC-01's documented semantics.
Unlock does not complete onboarding, approve requests, change roles or restore old
tokens. ADMIN remains denied unrelated competency/training/business access.

Final review also identified interaction with existing Manager approval's actor-first
lock order when an Admin has a higher ID than a candidate. UC-08 now uses NOWAIT
for its ordered row locks and translates lock contention into 409 ACCOUNT_CONFLICT
inside the service, so it never waits for another user row while holding the first.
The new `actorLockContentionRollsBackWithoutWaitingForApprovalLockOrder` test holds
the later Admin row, verifies 409/rollback without changing the older candidate,
then verifies the existing Manager approval still succeeds. UC-01 locking/service
code is unchanged. Two-Admin races allow a contention409 or a revoked-actor401;
exactly one operation succeeds and the locked actor's next read is 401.

An initial placement of the persistence exception adapter in the controller was
caught by ArchUnit. It was moved into the service; the final 119-test verify passes
with the architecture rule unchanged. The existing scoped handler handles only the
feature failure and request-validation types. A feature-scoped wrapping rule also
keeps valid200-character unbroken names within mobile details bounds; the final
browser test verified 390px/320px with a response-only override and no database edit.
All seven deliverable screenshots contain actual account responses.

## Browser evidence and environment history

The original local bootstrap configuration did not match the stored Admin password,
so login initially returned401. Bootstrap correctly preserved the existing account.
The owner updated the ignored `.env`; after the second update, actual Admin login
and the full 8080 flow passed. No password was reset or account altered by this task.
No credential value is included in tracked artifacts.

While waiting, an isolated `brewskill-uc08-verification` Compose project on 18808
also passed the real flow using a separate PostgreSQL database and synthetic Admin.
It was stopped after main-stack verification; its volumes are retained. The final
screenshots and main browser result are from **localhost:8080**, not this fallback.
No Compose source or standard8080port was changed.

Actual main-stack browser checks: Admin sign-in/navigation; real paged API/counts;
self-lock/non-Admin/anonymous/business isolation; combined search/role/status;
safe details; confirmation cancel/Escape/initial Cancel focus/opener restoration/
Tab wrapping; lock; old token 401; directory/count refresh; unlock/fresh sign-in;
real external status race -> 409 -> explicit reload; existing Manager Requests UI
approval; approved Manager still 403 on UC-08; desktop1440, tablet768, mobile390
and320 without document overflow; network failure/retry; no-match/reset; no page errors.
Horizontal table scrolling remains inside the existing shared Table region.
Dialog screenshots use viewport capture to avoid full-page native top-layer artifacts.

Two synthetic UC-08 accounts were created through real registration/onboarding on
the main stack: review Barista and review Manager. They remain for review; the Barista
is ACTIVE and the Manager was approved through the existing UI. Only the synthetic
Barista was locked/unlocked; the operator's self-lock request was rejected. No
existing account was locked, deleted, reassigned or profile/password-edited.
Private test credentials/scripts/raw logs remain in ignored work directories.

Final screenshots, visually reviewed:

- [Directory desktop](evidence/uc08-directory-desktop.png)
- [Directory tablet](evidence/uc08-directory-tablet.png)
- [Directory mobile](evidence/uc08-directory-mobile.png)
- [Read-only details desktop](evidence/uc08-details-desktop.png)
- [Read-only details mobile](evidence/uc08-details-mobile.png)
- [Lock confirmation desktop](evidence/uc08-lock-dialog-desktop.png)
- [Lock confirmation mobile](evidence/uc08-lock-dialog-mobile.png)

## Completion and remaining gates

[Acceptance checklist and code/test trace](../../docs/traceability/uc08-manage-users.md)
records verified local criteria separately from unobserved external gates. Existing
UC-01/UC-02 regression suites pass; their production sources and the application
shell/design system remain unchanged. No known blocking UC-08 defect remains.

Pending: other-member PR review, hosted CI, authorized commit/push/PR/merge and
external academic diagram alignment. No GitHub reviewer identity is invented.
UC08-I is IN_REVIEW; UC08-V remains IN_PROGRESS for those external gates; whole
UC-08 is not DONE. No review request/message was sent to another person.
Existing npm audit findings and previously documented UC-01 live-Google/refresh/
Remember Me/server-logout limitations are outside this scope; no unrelated fix.

Manual review: open http://localhost:8080, sign in as the existing Admin with the
current private credential, choose User Management, search `UC-08 Review`, inspect
details and cancel/confirm a synthetic account status action. Manager Requests
continues at its existing navigation entry. Use only synthetic accounts for mutation
review; do not lock the operator or unrelated users.

Final checks: `git diff --check` passed; all 8 changed/new Markdown files had zero
broken relative links and zero trailing whitespace. A Git comparison against the
baseline confirmed that migrations, global styles, layouts/WorkspaceLayout, auth
feature production source, competency source/tests, manifests/lockfiles and Compose
are unchanged. All seven final 8080 screenshots were visually inspected. Root
Compose config passed; its four services are healthy and GET `/api/health` is UP.
The temporary isolated stack is stopped; no volume was removed. Final branch/HEAD/
origin-main comparison still shows the approved feature branch and 1caa6cd.
