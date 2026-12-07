# User identification standardization — 2026-12-07

Status: IN_REVIEW, final local evidence2026-12-08. Owner: Bich (UC01/02/03/08 and shared UI); reviewer: Cuong, pending. Current explicit
owner exception permits this one cross-UC change on feature/uc08-manage-users at
402a42a, preserving its UC08/V16 and inherited UC03 work. Fetched main8f0217c is an
ancestor (1 ahead/0 behind); entry working tree clean. No new branch/worktree,
separate patch, commit/push/PR/main merge or UC04–07/infrastructure edit.

Authority: owner's Standardize User Identification attachment and branch exception.
Read AGENTS/team/context/tasks/design/rules/template/Git workflow and relevant code.
Full original academic Class/Sequence sources remain unavailable; this adapts existing
read contracts, not ownership/scoring/auth design. Display sequence: authorized read
-> safe DTO (id/name/username) -> reusable avatar/name/@username -> existing ID-based
selection/mutation. Full names are never keys. Existing scoped access/locks unchanged.

## Minimal file scope and contract

- Shared: components/UserIdentity.jsx + scoped token-based CSS/tests; reuse existing
  auth/UserAvatar fallback. No new avatar read permissions: approved avatarUrl only,
  otherwise initials. Standard/compact composition; native options use Name (@username)
  and show selected avatar identity beside the existing select.
  UserAvatar now tolerates an absent auth provider for initials/public allowed images;
  private self-avatar fetching still requires the existing authenticated request.
- UC01: User.googleRegistration currently sets username NULL (confirmed gap); generate
  opaque non-email-derived lowercase unique username for new Google accounts. Proposed
  forward V17 backfills only missing Google usernames with collision-checked random
  values and enforces future nonnull Google usernames. Existing IDs, subjects, names,
  emails, versions, credentials, relationships and existing usernames remain untouched.
  Local lowercase+UNIQUE constraint/registration normalization and no-edit policy
  already work. V1–V16 immutable. V17 allocation requires explicit coordination first;
  all inspected local/fetched refs currently have no V17+. Owner subsequently allocates
  V17 explicitly in chat; only missing Google usernames may change. New Google
  allocation retries collisions under a transaction-scoped username advisory lock;
  local registration acquires the same per-name lock before insert. Existing UNIQUE
  remains authoritative, including concurrent creation. No private email derivation.
- Identity -> UC03: UserRepository safe scalar query/TrainingIdentityRef append username;
  candidate search adds username, retaining existing email search compatibility and
  eligibility/scope. Training DTO AssignmentOption/ProgramView/ProgramProgress append
  username; mapper/services forward it. Preserve existing fields and ID operations.
- UC03 UI: selectors/form confirmations, roster, trainer/creator/list/details/progress
  display use UserIdentity; no email in selection labels. Search full name/username.
- UC08: users list/details/account dialogs, ManagerRequests/history/review dialogs and
  existing audit actor/target displays. Directory already searches username/name;
  Manager requests need server-filtered search before paging through existing service/
  repository/controller (optional search parameter, compatible overloads). Safe audit
  DTO appends current actor/target usernames through existing Identity queries only.
- UC02: inspection finds no existing creator/owner display, so no new ownership UI.
- Tests: shared fallback/duplicate names; username/name search; Google username and
  retained migration; Training selections/removal/reassignment submit intended IDs;
  Manager review request IDs; lock/unlock target IDs/version; auth regression retained.
- Docs: this concise plan plus one verification/AI-assistance section, API/trace notes
  and task entry; group changed paths by UC/shared. No redundant reports.

## Verification and deployment

Checkpoint2026-12-08: V17 is now applied on canonical8080, checksum -277294761,
SHA256 A229C9E56C2443FC7320F79B81C43BDC944C28326BE21FF8CC6F546D6C43E946.
It is immutable from this point. Restore-verified108218-byte backup SHA256
1b497e3b9e527bcd54393372ceff43f72fbb1439bdc3e22f7e3152ed12238b54.
All original27 tables/353 rows match, except exactly one approved NULL->generated
Google username; all other values/columns and V1–V16 history match. Original PostgreSQL
container/volume and Mailpit retained; all5 services healthy, health UP. Fixtures/API/
browser acceptance and final regression results are recorded below after execution.

Focused tests during implementation, then one required npm ci/check and Maven
spotless:apply verify plus Compose config. Existing brewskill8080 only, rebuild only
changed services; preserve PostgreSQL, volumes, Mailpit and original data/history.
If V17 approved, backup/restore-verify and compare original data allowing only the
approved NULL->generated Google username additions. No DB reset/repair/out-of-order.
Runtime health/affected API/UI evidence; report actual limits, not invented acceptance.
Owner exception authorizes scoped additive shared/provider changes; Cuong review,
hosted CI and official UC DoD remain open. No UC DONE inferred.

## Final verification and manual review — 2026-12-08

| Check | Observed outcome |
|---|---|
| Frontend npm ci |245 packages from unchanged lock;6 inherited advisories, no dependency fix |
| Final VITEST_MAX_WORKERS=2 npm run check |258 tests/23 files PASS; lint/production build PASS |
| New projection tests |13 service tests PASS; selector/detail/progress preserve username and reject malformed type |
| Final backend .\mvnw.cmd --batch-mode verify |319 tests,0 failures/errors/skips; BUILD SUCCESS, Spotless283 files/JaCoCo/package PASS |
| Upgrade / collision / concurrency |Real V16->V17 retained-data test, collision retry/bounded failure and concurrent Google allocation PASS; stable-subject Google OAuth regression retained |
| Actual8080 API |17/17 PASS: full-name/username search, correct Manager request, ID-based assignment/reassignment, no-email accounts, lock/unlock scope, access revocation, refresh/logout, Google usernames |
| Actual browser |Manager login; Training list and selected Trainer username; two same-name Trainer options; Barista chooser; add confirmation and actual save; two same-name roster entries; exact removed username confirmation canceled without removal |
| Canonical preservation |Actual backup restored into labeled network-none/tmpfs PostgreSQL verifier; all original27 tables/353 rows, columns and V1–V16 history match after V17 except one approved Google username; PostgreSQL volume/container and existing Mailpit retained |
| Ownership/source |56 changed/new paths grouped below; no UC04–07, infrastructure/dependency, V1–V16 SQL or recent auth preference/lifecycle changes; no removed files; Markdown links and git diff --check pass |

Commands (from relevant frontend/backend/root directories): npm ci; focused
npm run test:run suites; npm run check; Maven spotless:apply focused test/verify
then final full verify; docker compose --profile dev-mail -p brewskill config --quiet;
build backend/frontend (rebuild only affected service after corrections); up -d
--no-deps --wait --wait-timeout 180 backend frontend; restart existing gateway;
start existing Mailpit. Ignored work/user-identification/ contains full logs,
backup/restore/hash snapshots, source audit, API checks and private fixture setup.

Failures were retained: initial test getter/legacy credential fixture errors; V17
ALTER blocked by existing deferred identity triggers (fixed by validating pending
constraints before ALTER, before shared application); avatar helper required auth
context for pure display (private fetch still authenticated); old email/label/DTO
allowlist assertions updated to the approved contract. Initial full backend319 had
one old projection assertion; corrected focused14 verify and final full319 both pass.
Initial runtime credential belonged to an old fixture and returned401; canonical
bootstrap was read privately in memory for retry, with no password/account reset.
No test skipped, identity rule disabled, old SQL changed or failure hidden.

Browser screenshots were visually inspected inline at the actual446px-wide viewport;
no screenshot-file artifact or exhaustive new desktop/tablet/live-Google run is claimed.
Native selects cannot render avatar images: their labels use Full Name (@username),
with avatar/name/username immediately beside the selected value. Private other-user
photo permissions remain unchanged; initials are used when no approved URL is available.
Audit names remain historical snapshots, usernames are current stable identifiers.

The six synthetic accounts and Draft13 (Identity Selection Demo ae2472c2) are retained
for review; only these fixtures were mutated by acceptance. Normal Admin login
telemetry/session/rate-limit changes after the strict migration comparison are normal
authentication activity, not a claim that transient rows remain immutable afterward.
Browser addition was saved to this Draft; the subsequent removal was canceled, leaving
both same-name Baristas. No original program/assignment or other user's status changed.

Manual review at http://localhost:8080:

1. Manager -> Training Programs -> search Identity Selection Demo; open Draft13,
   Baristas tab. Same full names have distinct @identity.ae2472c2.barista.1/.2.
2. Edit -> search Trainers/Baristas by name (both) or username (one); inspect selected
   handles and add/remove confirmation. Cancel to preserve the demo.
3. Admin -> User Management -> search Identity Demo Same Name; inspect distinct
   handles/details. Use only synthetic accounts to inspect lock/unlock dialogs.
4. Manager Requests -> search identity.ae2472c2.manager.2; the second same-name
   candidate remains pending; confirmation names its exact username.
5. Google sign-in/Profile should show its generated username; no local password is
   added. A fresh real-provider run is owner review, separate from signed-provider tests.

Shared component/DTO/search/migration changes require Cuong review before merge.
Hosted CI, human approval and official DoD remain; no UC DONE or publication is claimed.

## Actual grouped file manifest

UC01 / Identity provider:

- `backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/entity/User.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleIdentityServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/GoogleUsernameAllocator.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/RegistrationServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java`
- `backend/src/main/resources/db/migration/V17__google_usernames.sql`
- `backend/src/test/java/edu/hcmute/brewskill/identity/AccountSecurityMigrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/UserIdentificationIntegrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/identity/service/impl/GoogleUsernameAllocatorTest.java`
- `frontend/src/features/auth/UserAvatar.jsx`

UC03 / Training:

- `backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java`
- `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramProgress.java`
- `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java`
- `backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java`
- `backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java`
- `backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgressServiceImpl.java`
- `backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java`
- `backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java`
- `frontend/src/features/training/BaristaAssignmentDialog.jsx`
- `frontend/src/features/training/MyTrainingProgramDetailsPage.jsx`
- `frontend/src/features/training/MyTrainingProgramsPage.jsx`
- `frontend/src/features/training/ProgramActions.jsx`
- `frontend/src/features/training/TrainerSelector.jsx`
- `frontend/src/features/training/TrainingProgramDetailsPage.jsx`
- `frontend/src/features/training/TrainingProgramForm.jsx`
- `frontend/src/features/training/TrainingProgramsPage.jsx`
- `frontend/src/features/training/TrainingProgressPanel.jsx`
- `frontend/src/features/training/service.js`
- `frontend/src/features/training/service.test.js`
- `frontend/src/features/training/training.read.test.jsx`

UC08 / Users and Manager requests:

- `backend/src/main/java/edu/hcmute/brewskill/identity/controller/ManagerApprovalController.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dao/AdministrativeAuditLog.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dao/ManagerRequestRepository.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/dto/AdministrativeAuditView.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/ManagerApprovalService.java`
- `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/ManagerApprovalServiceImpl.java`
- `frontend/src/features/auth/ManagerRequestsPage.jsx`
- `frontend/src/features/users/AccountStatusDialog.jsx`
- `frontend/src/features/users/AuditLogsPage.jsx`
- `frontend/src/features/users/UserDetailsPage.jsx`
- `frontend/src/features/users/UsersPage.jsx`
- `frontend/src/features/users/users.test.jsx`

Shared components:

- `frontend/src/components/UserIdentity.jsx`
- `frontend/src/components/UserIdentity.test.jsx`
- `frontend/src/components/userIdentity.css`
- `frontend/src/components/userIdentityLabel.js`

Documentation:

- `.agent/TASKS.md`
- `.agent/plans/user-identification-plan.md`
- `.agent/reports/uc08-manage-users-ai-assistance.md`
- `docs/TEAM_ASSIGNMENTS.md`
- `docs/api/uc01-google.md`
- `docs/api/uc03-manage-training-programs.md`
- `docs/api/uc08-manage-users.md`
- `frontend/src/features/auth/managerRequests.test.jsx`

