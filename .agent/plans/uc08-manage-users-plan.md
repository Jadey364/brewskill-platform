# UC-08 - Manage Users

## Enhancement execution - 2026-12-07 (current)

Tasks: UC08.01-UC08.10 IN_REVIEW. Owner: Vo Nguyen Ngoc Bich. Reviewer:
Tran Nguyen Minh Cuong (approval pending). The current owner attachment
`a8382771-6a29-43c0-a2f8-4837877518d8` supersedes the historical read-only/lock-only
scope below. Implementation, UI, tests and documentation use English.

Git: clean entry on UC03 `3da08f0`; fetched origin; safely switched the existing
`feature/uc08-manage-users` and fast-forwarded from `a645b5c` to latest main
`8f0217c`. No commit, push, PR, new branch or worktree is authorized.

### Approved sources and scope

Current owner request approves directory/authentication metadata, actual role/status
statistics, bounded search/filter/sort/pages, account details, safe role changes,
reasoned lock/unlock/deactivation/reactivation, Manager review/history and read-only
administrative audit. Preserve Single Role, UC01/Google/recovery/onboarding and all
historical business records. No invite/delete/impersonation/password reset/session
management/dependency upgrades/global styling. Historical diagram availability
remains as recorded below; no external messages or academic approval are invented.

### Ownership and affected files

| Path/layer | Owner | Planned change | Authorization/review |
|---|---|---|---|
| `backend/.../identity/{controller,dto,service,entity,dao,mapper}` | Bich | Extend existing UC08 services, safe metadata, counts/sort, review history; transactional mutations/audit after coordination | Current owner request; Cuong review pending |
| `frontend/src/features/users/` and `auth/ManagerRequestsPage.jsx` | Bich | Existing shell/primitives; Users, Manager Requests/history, Audit Logs | Current owner request |
| `common/config/SecurityConfig.java`, frontend routes/navigation | Shared | Narrow ADMIN-only new UC08 endpoints/area | Owner explicitly approved in this chat; Cuong review pending |
| Forward V16 migration | Bich | Nullable actual last login and append-only administrative audit | Owner explicitly reserved V16 before SQL creation |
| Read-only dependency providers in training/practice/assessment/certification | Respective UC owner | Reject role changes with business references; never modify dependencies | Owner explicitly authorized only read-only provider DAO/facade/tests |
| Relevant backend/frontend tests and UC08 API/trace/evidence/task/AI records | Bich | Meaningful security, persistence, concurrency and UI coverage | Current owner request |

### Cross-module agreement and blockers

Existing version-based bearer/context invalidation remains authoritative. Directory,
counts, safe authentication methods and Manager history can use existing schema.
Last-login persistence/audit require a reserved forward migration; there is currently
no V16+ on inspected local/fetched refs. Authenticated open-PR inspection is unavailable
(`gh` absent), so absence of competing PRs is not claimed. Required dependency facade
does not exist. A concrete V16/shared-contract and read-only-provider authorization
request was explicitly approved by the owner in this chat before dependent code/SQL.
The reservation is recorded in TEAM_ASSIGNMENTS; exact downstream changes are the
`{Training,Practice,Assessment,Certification}AccountRoleDependenciesQueries` DAOs and
matching service adapters. Existing Training contract/migration regression tests are
updated for the required reason and V16; no downstream writer is modified.

### Security and implementation design

HTTP -> ADMIN facade -> validated bounded query/ordered NOWAIT actor-target locks ->
current actor/target version/state checks -> dependency guard for role changes ->
aggregate mutation -> flush/version invalidation -> audit in same transaction -> safe
DTO. No direct cross-module persistence imports. Audit exposes allowlisted before/after
role/status only, no credentials/provider subjects/token/storage keys. Preserve Manager
approval; ordinary management cannot grant MANAGER or ADMIN. Unknown historical login
stays unknown, refresh is not a new login. All administrative records are read-only.

### Verification, traceability and completion

Run focused real PostgreSQL identity/UI tests during work, then backend Maven verify;
frontend npm ci/lint/test:run/build; Compose config; actual PostgreSQL migration and
gateway/API/UI checks at localhost:8080 where changes are available. Preserve canonical
data; use synthetic accounts and isolated databases for mutating regression tests.
Record only observed outcomes in the existing UC08 verification report. Update existing
API/trace/task/AI documents. UC08 stays IN_PROGRESS/IN_REVIEW until CI, Cuong approval
and an explicitly authorized merged PR. Earlier evidence below describes prior scope. Final local gates pass:313 backend/
249 frontend tests,91 clone API+17 race/restart+89 canonical smoke checks, actual
browser/UI/persistence and V15->V16 data preservation. Canonical8080 is healthy.
See the existing verification report for actual command outcomes and limitations.

Date: 2026-11-27 (Asia/Saigon). Tasks: UC08-P IN_REVIEW (S0 owner-approved);
UC08-I IN_REVIEW; UC08-V IN_PROGRESS (other-member review/CI/merge pending).
Owner: Vo Nguyen Ngoc Bich (complete vertical slice).
Other-member reviewer: Tran Nguyen Minh Cuong; agreement/review not yet recorded.
Branch: `feature/uc08-manage-users` (existing branch, retained).
Baseline: fetched `origin/main` / HEAD `1caa6cd6234414b8ff8dbc02a83258e6be68c514`.
S0 inspection and design were explicitly approved by the project/UC-08 owner.
S1-S5 local implementation/verification are complete. See the actual
[verification report](../reports/uc08-manage-users-verification.md) and
[code/test trace](../../docs/traceability/uc08-manage-users.md).
No commit, push, PR, merge into main or replacement branch is authorized here.

## Approved sources and scope

Authority: owner's UC-08 implementation attachment received 2026-11-27, official
[assignments](../../docs/TEAM_ASSIGNMENTS.md), `.agent/AGENTS.md`, current context,
tasks/design/rules, [Git workflow](../../docs/development/GIT_WORKFLOW.md), feature-plan
template, [design system](../../docs/design/UI_DESIGN_SYSTEM.md), current source and
UC-01/UC-02 plans/API/verification records.

The owner explicitly replaces the historical report's Manager administration,
creation, editing and role-assignment scope with ADMIN-only directory, statistics,
search/filter/pagination, read-only details and lock/unlock. Historical report
pages 16-17 and the use-case index retain their original wording; their Manager,
temporary-password and editing requirements are superseded for this task. This
also supersedes the old UC08-I deliverable text and foundation-only statements.
The branch name requested by the owner overrides the workflow's recommended
`feature/uc08-user-management` name. These are recorded scope decisions, not silent
changes to academic source material or repository rules.

The embedded Class Diagram on PDF page 18 was rendered and visually inspected:
User and ACTIVE/INACTIVE/LOCKED are relevant. Existing BIGINT IDs, single-role
onboarding, ADMIN, optional email and authorization version follow current approved
UC-01 rather than mapping the conceptual picture literally. Both external full
Class/Sequence links were attempted on 2026-11-27 and were inaccessible. The
sequence below is a proposed implementation design, not recovered diagram content.
Academic alignment remains pending, as in UC-02.

Approved functions: UC08-F01-F06; inspect F07 and reuse existing Manager Requests.
Exclude account creation/deletion/profile/role editing, new approval workflows,
other business modules, new shells/themes/dependencies and speculative migrations.

## Existing implementation and gaps

- `User` already stores nullable username/email, fullName, AccountStatus,
  OnboardingStatus, createdAt (nullable for legacy accounts), role/default sets and
  `@Version authorizationVersion`. No last-login field exists; omit Last Login.
- `UserRepository` already has scalar `lockIdentity(id)` plus role-loading reads.
  Add UC-08 query capabilities here rather than introducing a backend users module.
- `IdentityJwtAuthenticationConverter` checks ACTIVE/COMPLETED, authoritative
  singleton roles/defaults and version on every bearer request. `IdentityContexts`
  binds restricted onboarding/Google handoff contexts to the same version.
- `User.changeStatus` already changes the aggregate. Dirty checking and flush
  advance its existing version. Reuse this, with UC-08 transition rules in its
  service, without changing UC-01 authentication behavior.
- `features/users` contains fixtures, an unconnected service and Manager-only
  create/edit/list/detail definitions. No directory/statistics/details/status API
  exists. Replace these obsolete UC-08 definitions, not other feature fixtures.
- `WorkspaceLayout` -> `DashboardLayout` already provides sidebar/header/content,
  responsive drawer and shared account menu. It needs no structural/style change.
- Manager Requests already has an ADMIN route, navigation, APIs, persistence and
  authorization. S4 requires inspection/regression evidence only, unless a concrete
  missing integration is discovered. Do not rebuild it.

## Ownership and affected files

| Path/layer | Owner | Proposed change | Authorization/review |
|---|---|---|---|
| `backend/src/main/java/edu/hcmute/brewskill/identity/controller/UserManagementController.java`, `UserManagementExceptionHandler.java` | Bich | UC-08 HTTP/validation/error translation | Owner feature request; Cuong review pending |
| `identity/dto/UserAccountView.java`, `UserDirectory.java`, `AccountStatistics.java`, `AccountStatusChange.java` | Bich | Safe projection, explicit page metadata, version-only mutation DTO | Owner approved; Cuong PR review pending |
| `identity/service/UserManagementService.java`, `UserManagementFailure.java`; `identity/service/impl/UserManagementServiceImpl.java` | Bich | Facade, Admin checks, queries, transitions/concurrency | No other business module edits |
| `identity/dao/UserRepository.java`; `identity/mapper/UserAccountMapper.java` | Bich | Paginated search, counts and account-only mapping | Preserve all UC-01 methods/callers |
| `frontend/src/features/users/{feature.js,service.js,UsersPage.jsx,UserDetailsPage.jsx,AccountStatusDialog.jsx,users.css,users.test.jsx,README.md}`; obsolete `fixtures.js` | Bich | Actual data, directory/details/dialog states; remove obsolete create/edit fixtures | Owner UC-08 request; scoped token CSS only |
| `frontend/src/app/routes.jsx` | Shared/Bich | Render UC-08 list/detail pages under existing guards | Owner-approved scope/coordination waiver; PR review pending |
| `frontend/src/app/workspace/navigation.js` | Shared/Bich | ADMIN-only Users entry and page access; remove obsolete Manager Users entry | Required permission correction; no shell redesign; owner-approved waiver |
| `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java` | Shared/Bich | Narrow GET/POST UC-08 ADMIN matchers only | Owner approved shared security scope/contract; PR review pending |
| `frontend/src/app/routes.test.jsx`; `backend/src/test/java/edu/hcmute/brewskill/identity/UserManagementIntegrationTest.java` | Bich for UC-specific tests | Replace obsolete Manager fixture expectation; add actual security/persistence tests | Preserve unrelated regression coverage |
| `backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java` | Bich/identity security tests | Update two historical ADMIN-denied `/users` expectations to the approved ADMIN-only UC-08 contract; retain other-role/business API denial | Covered by owner's explicit authorization for relevant UC-08 security tests; no new shared production path |
| `.agent/{plans,reports,TASKS.md}`; `docs/api/uc08-manage-users.md`; `docs/traceability/uc08-manage-users.md` | Bich | Plan, API/trace, execution evidence, assistance log | Documentation preparation permitted |

Paths under `identity/` in the table share the backend base in its first row.
Existing shared UI, layouts, auth provider, API transport, all global CSS, competency,
other-owner business modules, manifests/lockfiles, Compose and migrations are excluded.
If inspection during implementation reveals another required path, update this plan
and resolve its applicable gate first.

## Cross-module agreement and mandatory gate

Owner authorization received 2026-11-27 in attachment `1c6eb3b6-5a62-492a-909d-5015046de41d`:
the project owner explicitly approved this S0 plan, API contract, traceability matrix,
implementation/verification scope and listed shared file changes, and waived the
UC-08-specific pre-coding coordination and two-member agreement requirement.
Implementation may proceed without waiting for Cuong's pre-coding agreement.
This waiver is limited to the approved UC-08 scope; no Cuong review is claimed.
Other-member PR review, applicable CI and authorized merge remain separate gates.
The gate discussion below preserves the historical S0 finding; it is now resolved
by this explicit authorization, not by changing repository rules.

Provider: Bich/identity. Consumer: Bich/users, existing auth bearer integration.
Cuong reviews effects on future protected consumers, current role navigation and
shared security. There is no new consumer implementation or cross-module DAO access.

`.agent/AGENTS.md` requires: "Both members agree relevant contracts before dependent
implementation." Its required workflow also says "agree provider/consumer changes
first." The feature-plan template repeats "Both members agree before dependent code."
Git workflow requires coordinated scope for router/security/shared contracts.
The owner explicitly requests respecting mandatory approval gates. Prior UC-01
waivers are task-specific; no UC-08 waiver or two-member agreement was supplied.

**Before S1:** record either the required Bich/Cuong agreement for this concrete
plan/API/shared paths, or an explicit project-owner waiver of this UC-08 pre-coding
coordination gate. The latter does not authorize edits to other-owner business
modules or remove other-member PR review, applicable CI or merge gates.
S0 preparation is not approval. Do not infer agreement from ownership or old waivers.

## Approved API contract

Approved request/response/error contract: [UC-08 API](../../docs/api/uc08-manage-users.md).
External prefix `/api` remains the servlet context; controllers omit it.

| Method/path | Input | Successful data |
|---|---|---|
| GET `/api/users` | `page=0`, `size=50`, optional `search`, `role`, `status` | UserDirectory with explicit pagination metadata |
| GET `/api/users/statistics` | None | Total, Active, Locked counts across all accounts |
| GET `/api/users/{id}` | Positive account ID | UserAccountView |
| POST `/api/users/{id}/lock` | `{version}` | Updated UserAccountView |
| POST `/api/users/{id}/unlock` | `{version}` | Updated UserAccountView |

All require completed ACTIVE ADMIN bearer identity at route and service levels.
Keep ApiResponse/ErrorResponse and existing CSRF/security chains. No general PATCH,
POST account creation, DELETE or role-assignment endpoint is introduced.

## Security and data

- List every registered account, including zero-role and pending-onboarding accounts.
  Role is nullable and shown as `Not assigned`; preserve actual onboarding status.
  Search name/username/email case-insensitively as literal substrings; escape SQL LIKE
  wildcard characters. Combine role/status/search using AND. Stable ascending ID order.
  Validate nonnegative page, size 1-100, search <=254 and known enums/positive IDs.
- Overall statistics are independent of active filters. INACTIVE contributes only to
  total; do not count it as Locked or invent a new state. Query aggregate counts in
  one read snapshot. Do not load all users or issue per-row role queries; paginate
  IDs first and fetch only that page's roles before mapping.
- Account views allow only id/fullName/username/email/role/status/onboardingStatus/
  createdAt/version. The version is an Admin concurrency precondition backed by the
  existing aggregate version; it is not a bearer credential. Do not serialize entities,
  passwords/hashes, provider subjects, avatar keys, tokens or authentication contexts.
- ACTIVE -> LOCKED and LOCKED -> ACTIVE only. INACTIVE has no status action. Own
  lock attempt is prohibited. Another ADMIN follows the same existing eligibility
  rules; do not invent additional last-Admin or role-management policies.
- A write transaction locks actor/target rows in ascending ID order, reloads both,
  rechecks actor identity/version/ACTIVE/COMPLETED/exact ADMIN assignment/defaults,
  then target existence/version/status/self-lock before mutation and saveAndFlush.
  Deterministic order avoids two Admins creating an actor/target lock cycle.
  UC-08 uses `FOR UPDATE NOWAIT` for both ordered locks and maps contention to 409.
  This also avoids waiting while holding a lower-ID target when the existing UC-01
  Manager approval writer already holds the higher-ID Admin in actor-first order.
  The failed UC-08 transaction rolls back before any account mutation; callers reload
  explicitly. Existing UC-01 `lockIdentity` and approval behavior are unchanged.
  Missing user ->404, stale version/state -> 409, self-lock -> 409, non-Admin ->403,
  expired/revoked authenticated identity ->401. No partial update on failure.
- Version advances on both lock and unlock. Existing bearer/restricted contexts
  remain invalid after unlock. Do not reactivate old sessions or bypass pending
  Manager approval/onboarding. Already-running requests retain UC-01's documented
  concurrency semantics; there is no claim of retroactive cancellation.
- No new schema is required: existing account status, version, creation date and
  user_roles support this scope. Preserve immutable V1-V8; no migration reservation
  is needed unless a later approved design proves a migration necessary.
- BR-01/02/03 enrollment/assessment/scoring are outside UC-08; no implementation here.

## UI integration

Reuse PageHeader, Card, Table, Input, Select, Badge, Button, Dialog, Alert,
LoadingSpinner, EmptyState, BackButton and the existing layout/token utility classes.
Use initials instead of exposing another user's private self-avatar endpoint.

Directory title/subtitle: `User Management` / `Manage users and account access.`
Three real summary cards, `All Users` table, labeled search/role/status controls,
reset and Previous/Next pagination. Omit Last Login because it is unsupported.
Dedicated `users/:recordId` read-only page matches current list/detail routes.
Display nullable data honestly (`Not provided` / `Not recorded`) and actual role,
status and onboarding information. Details contain Account Information and Account
Actions, lock/unlock eligibility explanation and return navigation.

Confirmation titles: `Lock Account?` / `Unlock Account?`; describe current security
and onboarding effects, show Cancel and explicit action button, focus Cancel first,
prevent duplicate submissions and accidental close while saving. On success refetch
affected details/directory/statistics; do not show a failed mutation when only the
subsequent refresh failed. On409 prompt reload; never silently retry a stale write.
Use stale-response cancellation for filters/navigation. Handle loading, empty, no
matches, error/retry, expired session, disabled actions, success and mutation failure.

Do not edit the layout/sidebar/header implementations or global design tokens.
Removing Manager's obsolete UC-08 navigation is the minimum authorized access change,
not a redesign of Manager pages. Keep Admin isolated from training/competency/other UCs.

## Implementation slices and acceptance gates

| Slice | Deliverable | Verification before reporting completion |
|---|---|---|
| S0 | Fetched baseline, inspection, plan/API/trace proposal | Exact refs/ancestry, instructions read, approval decision recorded before S1 |
| S1 | Backend directory/stats; real Admin directory UI/routes | PostgreSQL pagination/search/combined filters/counts; all-role/anonymous denial; frontend loading/empty/no matches/error/reset; lint |
| S2 | Safe details API and existing-shell details page | DTO privacy, nullable fields, missing/malformed ID, role denial, navigation/error/retry |
| S3 | Transactional lock/unlock, confirmation and refresh | Version/state/self-lock, duplicate/cancel/error, race/rollback, token/context invalidation and approval preservation |
| S4 | Existing Manager Requests integration inspection | Existing route/menu/API and approval/rejection regression; expected no source changes |
| S5 | Full regression, real UI/API evidence, docs/final diff review | Maven verify, npm ci/lint/test/build, Compose config, real localhost:8080/PostgreSQL/UI; review/CI/merge recorded honestly |

Required tests: [proposed trace and acceptance matrix](../../docs/traceability/uc08-manage-users.md).
Follow UC-02's real PostgreSQL Testcontainers pattern; H2/mocks do not establish
database acceptance. Keep all UC-01/UC-02 tests enabled. Browser checks cover desktop,
tablet/mobile, keyboard/focus, dialog cancel/confirm, filter/page persistence and no
horizontal overflow. Use synthetic test accounts and keep credentials/tokens private.
Never lock the operator's existing account or reset/delete data to simplify testing.

Commands after implementation: backend `.\mvnw.cmd --batch-mode verify` with Java 17
and Docker; frontend `npm ci`, `npm run lint`, `npm run test:run`, `npm run build`;
root `docker compose config --quiet`; affected real gateway/API/UI at localhost:8080;
`git diff --check` and full diff against the baseline including new files.
Fix only UC-08 failures; record unrelated findings separately.

Record execution in `.agent/reports/uc08-manage-users-verification.md`, actual
screenshots under its evidence directory and AI assistance in the feature log.
The final checklist records executed local checks, separately from this design.
UC status cannot become
DONE until applicable CI, other-member approval and merged PR are actually observed.
