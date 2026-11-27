# UC-08 - final code review and manual acceptance preparation

Date: 2026-11-27 (Asia/Saigon). Owner: Vo Nguyen Ngoc Bich.
Other-member reviewer: Tran Nguyen Minh Cuong; final PR review remains pending.
Branch: `feature/uc08-manage-users`.
Approved baseline and current HEAD: `1caa6cd6234414b8ff8dbc02a83258e6be68c514`.

## Result and authority

No actionable UC-08 defect was found in this final review. The implementation is
ready for manual acceptance and explicit Git commit authorization. No application
source, tests, schema, dependency, runtime account or existing screenshot was changed.
This report and the assistance-log entry record the review only. No commit, staging,
push, PR creation, merge, database write, service restart or new screenshot occurred.

The project owner accepted the implementation evidence for this next review stage
and explicitly accepted the scoped NOWAIT design. The approved S0 plan/API/waiver
remain authoritative; the pre-coding coordination waiver is not reopened. No Cuong
review or hosted CI result is inferred from owner acceptance or this agent review.

Read actual tracked diffs and all untracked UC-08 source, tests and documentation,
not just the earlier verification report. Sources include team assignments, root
and `.agent` instructions, context/tasks/design/rules, Git workflow, approved plan,
API and trace, identity/JWT/context/Manager approval source and existing UI guards.
The original S0 findings remain historical evidence and are not restarted.

## Code review findings

| Area | Source inspected and conclusion |
|---|---|
| Ownership/scope | All delivery paths are identity/users, approved shared security/router/navigation and related tests/docs/evidence. No other-owner business module or unrelated UC was edited. |
| Architecture | Controller uses UserManagementService and account DTOs; implementation owns authorization/transactions and repository access; mapper only projects fields. Scoped HTTP advice has no DAO/entity/implementation dependency. ArchUnit passes unchanged. |
| Authorization | Existing ProtectedRoute/WorkspaceLayout/ModuleAccess plus ADMIN-only navigation complement narrow GET/POST server matchers. Facade requires exactly ADMIN and rechecks actor status/onboarding/roles/defaults/authenticated version. No Admin business-module access is granted. |
| DTO/input/privacy | Explicit nine-field UserAccountView; nullable role/email/username/date handled. No password/hash/provider subject/private avatar key/token/context serialization. Mutation accepts only required, integral, nonnegative version; existing unknown-property rejection is retained. |
| Directory/statistics | Escaped literal substring search and combined filters; bounded ID page then roles query; stable ID order. Counts derive from actual AccountStatus independently of filters; INACTIVE contributes only to total. |
| State/rollback | Only ACTIVE->LOCKED or LOCKED->ACTIVE; no self-lock or INACTIVE action. Target version/state validated before mutation. All failures leave the transaction without a partial status change. |
| Version invalidation | Existing User @Version increments on each status change via saveAndFlush. Existing JWT converter and IdentityContexts enforce status/onboarding/version checks. Unlock does not revive old tokens or bypass onboarding/approval. |
| NOWAIT/approval compatibility | UC-08 locks unique actor/target IDs in ascending order with its new management-only NOWAIT query. Pessimistic lock failure becomes ACCOUNT_CONFLICT/409 in the service and rolls back; UI requires explicit reload. Existing UC-01 lockIdentity query and ManagerApprovalServiceImpl remain unchanged. |
| UI behavior | Existing shared primitives and dialog; initial Cancel focus, duplicate-submit/close prevention, stale-response handling, conflict reload, and successful-write versus failed-refresh distinction. Directory/stats refetch on return; filters remain in URL. |
| Preservation | Git comparison confirms WorkspaceLayout, DashboardLayout/layouts, global styles, shared UI components, auth production feature, identity entities/security/Manager approval, competency source/tests, migration history, dependencies/lockfiles, Compose/deployment and CI unchanged. |
| Delivery hygiene | No unexpected path, private key/JWT/provider credential pattern, broken relative link or trailing whitespace found in reviewed deliverables. Test-only dummy credentials remain confined to disposable test fixtures. Ignored environment/keys/work logs/account files/build output are excluded. |

NOWAIT does not acquire the first user row and then wait for the second user row.
That prevents the introduced UC-08 path from forming a wait cycle against existing
Manager approval's actor-first order when an Admin has a higher ID than a candidate.
Existing approval may still wait according to its original policy; its code is not
rewritten. The integration test holds a later Admin row, verifies the older target
lock attempt returns409 and rolls back, then verifies Manager approval succeeds.
Two-Admin races retain one winner and reject the locked actor's subsequent read.
PostgreSQL SQLState55P03 messages in the intentional contention tests are expected;
their asserted HTTP409/rollback outcomes and the suite results pass.

## Git readiness and immutable delivery audit

`git fetch origin` succeeded during this review. Fetched origin/main still equals
the approved baseline and HEAD. `git rev-list --left-right --count HEAD...origin/main`
returned `0 0`; the baseline-to-origin/main log is empty. There is no new main change
or integration conflict to resolve. No main merge/rebase or branch replacement ran.

Before this review report, the complete feature had40 delivery paths, including
tracked modifications, the intentional fixture deletion and all untracked source,
tests, docs and seven PNGs. Adding this review report gives41 paths. Proposed commit
scope is the entire approved vertical UC-08 change, including this review record:

- Backend identity controller/DTO/facade/service/query/mapper and UC-08 tests.
- Frontend users pages/dialog/service/feature CSS/tests/README; obsolete fixtures removed.
- Minimal SecurityConfig, routes, navigation and relevant existing security/route tests.
- Plan/tasks/API/trace, S0 and implementation/final-review evidence, assistance log,
  and the seven existing runtime screenshots.

An explicit path allowlist covered every delivery path, including untracked files.
The32 source/test/image entries (including the intentionally deleted fixture marker)
retain this aggregate SHA-256 across review:

`b6192dd599b1fc9fd8bc48a5568c5162a089a6f13e3898ea6a10dc8c55418811`

No source/test/image content was changed by the review. The Git index remains empty.
Private `.env`, signing keys, account files, work scripts/logs and target/dist output
remain ignored and outside proposed commit scope. No broad add/commit command ran.

Proposed English conventional commit subject (not executed):

```text
feat(identity): implement UC-08 user management
```

## Verification evidence

| Check | Actual evidence and result |
|---|---|
| Fresh focused PostgreSQL/architecture verification | Java17 `mvnw.cmd --batch-mode spotless:check -Dtest=UserManagementIntegrationTest,ManagerApprovalIntegrationTest,LayerDependencyTest test`: BUILD SUCCESS,22 tests,0failures/errors/skips;15 UC-08+6 approval+1 architecture. Log: `backend/target/uc08-final-review.log`. |
| Previously accepted full backend gate | `backend/target/uc08-verify-final.log` confirms119 tests,0failures/errors/skips, full verify/Spotless/ArchUnit/JAR success. Source was not modified in this review. |
| Previously accepted frontend gate | `work/uc08/frontend-final.log` confirms lint,96 tests in9files and production build pass; dependency installation was already accepted. No frontend source/dependency change required rerunning the broad suite. |
| Accepted real runtime evidence | Existing browser-result records localhost8080,9 check groups and7 screenshots, including the separately labeled response-only long-name stress case; prior read-only UC-01/UC-02 smoke log passes. Screenshots were preserved, not regenerated. |
| Fresh availability | `docker compose config --quiet` passed; postgres/backend/frontend/gateway all healthy; GET http://localhost:8080/api/health returned HTTP200 with status UP. No restart was required. |
| Fresh Git/scope/hygiene checks | Fetch/ref comparison, complete path allowlist, preservation diff, secret-pattern review, relative links, whitespace and image integrity checks pass. Index empty; source/test/image fingerprint unchanged. |

The full119/frontend96/runtime results above are existing accepted evidence checked
against actual logs; they are not presented as newly rerun broad suites. The22-test
focused suite and availability/Git/delivery checks were executed for this review.
Private raw logs and account configuration remain ignored; durable earlier evidence:
[implementation report](uc08-manage-users-verification.md),
[API](../../docs/api/uc08-manage-users.md),
[trace/acceptance matrix](../../docs/traceability/uc08-manage-users.md).

## Current local state and manual acceptance

Read-only current database snapshot:16 total,15 ACTIVE,1 LOCKED;16 is below the UI's
fixed50-row page size. The review did not change any account. Two preserved synthetic
accounts are safe to identify by display name or search keyword `UC-08 Review`:

| Display name | Current status | Role/onboarding |
|---|---|---|
| UC-08 Review Barista | ACTIVE | BARISTA / COMPLETED |
| UC-08 Review Manager | ACTIVE | MANAGER / COMPLETED; previously approved through existing workflow |

There are currently0 pending Manager requests. Existing screenshots are historical
runtime captures, so their global counts can differ from this later live snapshot.
No screenshots were altered to hide that difference. Credentials/tokens are omitted.

1. Open http://localhost:8080 and sign in using the existing private Admin credential.
   Choose User Management inside the existing sidebar; verify heading, three summary
   cards and All Users table. Confirm global counts independently of applied filters.
2. Search `UC-08 Review`, select BARISTA or MANAGER and an account status, then Apply
   filters. Combine search/filters, try a nonmatching term and Reset filters. Reset
   should also clear draft controls before submission.
3. Check pagination: first-page Previous is disabled; Next is disabled while the
   matching total is at most50. With current16 accounts this is expected. Actual
   multi-page navigation needs an approved acceptance dataset over50; do not create
   or alter accounts just to manufacture it. Backend size1/2 paging and UI page
   transitions already have real PostgreSQL/service-test evidence.
4. Open the review Barista's details. Verify read-only identity, role, status,
   onboarding and creation data; absent data is labeled honestly. Back preserves
   search/filter/page context. No profile/role/create/delete action should appear.
5. Choose Lock Account. Verify title/explanation, initial Cancel focus, Escape/Cancel
   without a write, and explicit confirmation. Confirm only for the synthetic review
   Barista; verify LOCKED and the Unlock Account action. Return to the directory and
   check Active decreases/Locked increases while total stays unchanged.
6. Open Unlock Account confirmation, test Cancel, then confirm. Verify ACTIVE again,
   statistics restored and no role/onboarding change. Fresh sign-in is required;
   old JWT/context rejection remains proven by integration/runtime evidence. Leave
   the preserved review account ACTIVE after acceptance. Own Admin locking remains
   disabled; no operator account/password change is part of acceptance.
7. Open existing Manager Role Requests. With0 pending requests, the empty state is
   expected. The review Manager is already approved; do not reset that account or
   rebuild the workflow to repeat a decision. Approval/rejection and locked-pending
   behavior have existing PostgreSQL and earlier actual UI evidence. A fresh decision
   requires a separately authorized pending test request.
8. Check desktop, tablet768px and mobile390px/320px. Verify the shared drawer/header,
   stacked cards/filters/details and visible dialog controls. Horizontal table scroll
   stays inside the table region; the page should not overflow. Use keyboard Tab,
   Shift+Tab, Escape and Back to check native focus/navigation behavior.

## Existing runtime screenshots

| Evidence | Existing file |
|---|---|
| Directory desktop | [Desktop](evidence/uc08-directory-desktop.png) |
| Directory tablet | [Tablet](evidence/uc08-directory-tablet.png) |
| Directory mobile | [Mobile](evidence/uc08-directory-mobile.png) |
| Read-only details desktop | [Details desktop](evidence/uc08-details-desktop.png) |
| Read-only details mobile | [Details mobile](evidence/uc08-details-mobile.png) |
| Lock dialog desktop | [Dialog desktop](evidence/uc08-lock-dialog-desktop.png) |
| Lock dialog mobile | [Dialog mobile](evidence/uc08-lock-dialog-mobile.png) |

All seven are existing valid PNGs, not mockups. Their bytes and original dimensions
were checked; the main directory and mobile dialog were visually rechecked during
this review. No credential or token is displayed in these deliverables.

## Remaining gates

Manual owner acceptance and explicit commit authorization are next. Commit, push,
PR creation and merge each remain unexecuted until authorized. Cuong's final PR
review, applicable hosted CI, authorized merge and full academic diagram alignment
remain pending. The specific pre-coding coordination waiver remains effective.
No out-of-scope npm audit or historical UC-01 behavior was changed. UC-08 stays
IN_REVIEW/verification IN_PROGRESS and is not marked DONE.
