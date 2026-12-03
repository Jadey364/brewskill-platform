# UC-03 / Foundation refactoring verification

Date: 2026-12-03 (Asia/Saigon). Responsible member: Vo Nguyen Ngoc Bich.
Required other-member reviewer: Tran Nguyen Minh Cuong (pending; no review claimed).
Scope: owner attachment d9697d47; accepted S1-S3, foundation alignment only.
The project owner manually tested S3 and confirmed satisfactory functionality.
The owner identified excessive duplication and authorized implementation, not another
planning-only exercise. S4/S5 and all Git publication remain excluded.

**Verdict: REFACTOR VERIFIED — INTEGRATION BLOCKER REMAINS.**

## Baseline, authority and preservation

Followed root/.agent instructions, all five rules, official assignments, Git workflow,
UI design system and existing feature-plan/verification/trace/AI templates. Requirements,
UC03, approved D01-D06/C01-C06/A-E, recorded Class/Sequence adaptations and existing
S1-S3 traces remain the design authority; no invented diagram behavior or new UC.

Branch feature/uc03-manage-training-programs. HEAD, local main and freshly fetched
origin/main all cd6722984701ec0e9d19811122d54d8dff85a517, ahead/behind 0/0. No newer main
implementation needed integration. Entry: 123 affected paths (15 modified tracked,
108 untracked), empty index, no unfinished Git operation. Ignored
work/uc03-refactor/baseline-files.zip and baseline.json preserve all entry bytes/SHA256.
No stash/reset/branch switch/history rewrite/commit/push/PR/merge was performed.

| Changed area | Owner / authorization | Contract / migration impact |
|---|---|---|
| Training backend/frontend and existing docs/tests | Bich; explicit owner refactor authorization | Same accepted S1-S3 HTTP/business contracts |
| Identity/competency Training providers | Bich; existing scoped provider authorization | Public provider APIs/transactions unchanged; private consolidation |
| app/routes.jsx | Bich; existing shared route scope, simplification | One feature entry import/dispatch; ModuleAccess unchanged |
| Shared coordination ledgers | Existing reservation owner Bich; final owner decision | UC03 V10 retained; SQL never changed; Cuong review still required |
| Cuong business modules and remote branch | Read-only inspection | No source/schema edits or integration |

## Actual foundation audit and implemented actions

Paths below use J = backend/src/main/java/edu/hcmute/brewskill,
F = frontend/src/features/training, UI = frontend/src/components/ui.
Main source was inspected with git show/ls-tree, alongside the complete working tree.
No generic utility was assumed merely from a similarly named symbol.

| UC03 file/symbol -> actual foundation comparison | Classification / canonical selection and actual action | Behavioral difference and validation |
|---|---|---|
| J/training/dto/AssignmentOptions -> J/training/dto/TrainingPage<T> | CONSOLIDATE WITHIN UC03. Removed duplicate record; controller/service/mapper now TrainingPage<AssignmentOption> | Identical immutable items and five JSON fields; actual selector shape, 174 backend tests pass; no outside Java consumer found |
| J/identity/dto/TrainingIdentityPage -> identity/dto/UserDirectory and TrainingPage | RETAIN UC03-SPECIFIC IMPLEMENTATION. Identity-owned immutable provider page retained | UserDirectory carries Admin-only account projection; importing Training creates dependency cycle. Minimal selector fields verified |
| J/training/domain/TrainingValidation -> competency/domain/CompetencyValidation; common inventory | RETAIN UC03-SPECIFIC IMPLEMENTATION | No generic main validator; distinct exact messages/create-version/date/cardinality/HTTP binding checks. Preserve service/domain trust boundaries; validation tests and real API pass |
| J/competency/service/impl/TrainingSkillCatalogImpl.readReferences/resolveAndLock -> CompetencyServiceImpl.listSkills / CompetencyAssessmentCatalog | CONSOLIDATE WITHIN UC03 provider extension: private requireReferences/references share preconditions and scalar mapper | Main dictionary/assessment criteria APIs do not supply batch Training references with sorted NOWAIT locks. Empty reads allowed, empty writes denied; MANDATORY/lock order unchanged; provider/concurrency tests pass |
| J/identity/service/impl/TrainingIdentityCatalogImpl.readReferences/lockReferences -> CurrentIdentityFacadeImpl, UserManagementServiceImpl, RolePolicy | CONSOLIDATE WITHIN UC03 provider extension: orderedIds/references share bounded ID union, fresh scalar actor check and mapping | Main facade reads SecurityContext; Admin entity directory is different scope; RolePolicy alone does not refresh DB/version. Preserve post-lock SQL, stale actor401 and historical availability. Missing actor also fails closed in shared projection; cached-state/NOWAIT tests pass |
| TrainingIdentityCatalogImpl.eligiblePage -> UserManagementServiceImpl.directory / ProfileServiceImpl | RETAIN UC03-SPECIFIC IMPLEMENTATION | Main Admin/profile policies do not expose eligible minimal selector pages. Retain snapshot count/search/eligibility, historical display policy, and no authorization from stale entities; actual selectors/privacy pass |
| J/training/controller/TrainingExceptionHandler -> common/exception/GlobalExceptionHandler | RETAIN UC03-SPECIFIC IMPLEMENTATION; existing ErrorResponse reused | Global invalid-message text differs and does not map all Training type/JSON/provider failures to approved status/code. Removing scoped translation would change behavior; real400/403/404 and sanitized rollback500 tests pass |
| Training controllers -> common/response/ApiResponse and ErrorResponse | REUSE EXISTING FOUNDATION (already reused, no duplicate transport) | Create uses exact approved success message; controller explicit version-presence/type/unknown-field rejection retained; all HTTP tests pass |
| J/training/service/TrainingProgramService, impl, TrainingParticipationFacade, AssignmentNoticeService/Impl -> main service conventions | RETAIN UC03-SPECIFIC IMPLEMENTATION | Distinct aggregate orchestration, recipient history, submission/assessment scope guards and repeatable-read GET snapshots. Small facade/service is an approved responsibility, not redundant just because small. Existing stable-ID/reference/atomicity tests pass |
| TrainingMapper / ProgramInput, ProgramView, ProgramSummary, MyProgramView/Summary -> main Identity/Competency mappers | RETAIN UC03-SPECIFIC IMPLEMENTATION except selector-page reuse | Different write/read/query/privacy shapes; no safe generic main projection. Do not collapse own-only Barista into management DTO; no peer fields verified by API/UI/tests |
| Training repositories -> provider-owned SkillRepository/UserRepository extensions | RETAIN UC03-SPECIFIC IMPLEMENTATION | Training never imports foreign DAO/entity/ServiceImpl. Batch scalar references avoid N+1/cached eligibility; existing notice repository list method still used by S1 test, so retained. ArchUnit passes |
| F/TrainingReadComponents.ProgramStatus -> UI/Badge | REUSE EXISTING FOUNDATION; REMOVE REDUNDANT IMPLEMENTATION | Deleted one-line feature wrapper; three pages use shared Badge directly with same tone/status. Component tests and reviewed real screenshots pass |
| F/TrainerSelector, BaristaAssignmentDialog, TrainingProgramCreatePage request state -> F/useTrainingRead/useTrainingService | CONSOLIDATE WITHIN UC03. Removed three parallel effect/retry/result-key implementations and duplicate service memo | Main shared/hooks only supplies media/body-scroll hooks, no generic read hook. Preserve local draft, pending guard, explicit retry, stale/unmounted response suppression, input and focus; no claim of HTTP transport abort. New race/retry test plus existing UI cases pass |
| F/service.create -> F/service.detail; shared/api/httpClient.apiRequest/ApiError | CONSOLIDATE WITHIN UC03. POST and GET use one complete ProgramView mapper; reuse existing transport unchanged | Retains nonempty create Skill/Barista counts and safe nested IDs, additionally validates complete metadata/status. Malformed success remains ambiguous, no retry. New malformed-response test and actual201 -> Details pass |
| app/routes.trainingPage -> F/TrainingProgramsEntryPage; app ModuleAccess/modulePages | REMOVE REDUNDANT IMPLEMENTATION. Moved feature dispatch into existing Training entry, removed four extra app imports and app helper | Same role/legacy/deferred URL behavior. Read test harness uses pageKey instead of removed boolean props; no assertion removed. Global route diff reduced to two added lines/one removed; routing and real navigation pass |
| F/trainingNavigation -> auth/authNavigation.authenticationPath, ProtectedRoute, LoginPage | RETAIN UC03-SPECIFIC IMPLEMENTATION | Main helper chooses only default role/onboarding URL; no bounded same-role deep-link return helper. Existing minimal guard/login edits remain necessary. No persistent token/open redirect; real refresh and role tests pass |
| F/trainingFormatting/safeId/programId -> shared/utils and shared/types/domain | RETAIN UC03-SPECIFIC IMPLEMENTATION | Main has no equivalent safe BIGINT/date utility; conceptual string-ID JSDoc is not runtime validation. Calendar dates remain strings; timestamp formatting centralized locally; unsafe-ID tests pass |
| Training form/read pages -> UI PageHeader/Card/Table/Tabs/Button/Dialog/controls/Alert/LoadingSpinner/EmptyState, app/components/BackButton | REUSE EXISTING FOUNDATION (already used; no new parallel primitives) | Retain Training-specific grouped skills, form/card layout, counted paging and separate notices state; main Users/Competency inline paging is feature-specific, no canonical generic pagination component. Existing and real keyboard/responsive tests pass |
| F/training.css .training-form-actions -> styles/global.css .stack | REUSE EXISTING FOUNDATION; REMOVE REDUNDANT IMPLEMENTATION | Deleted width rule and sole extra class: column flex stack already stretches children. Other CSS uses shared tokens and necessary scoped fieldset/grid/wrapping/scroll layout. Four real form/list/details widths pass |
| F/fixtures.js programs/tasks -> real Training APIs / deferred routes | REMOVE REDUNDANT IMPLEMENTATION | No imports or indirect consumers remain after S3; removed unused conceptual DRAFT/IN_PROGRESS scaffold. Active screens use real services; deferred routes remain; all module routing tests pass |
| SecurityConfig, workspace/navigation, WorkspaceLayout changes -> current main foundation | RETAIN necessary existing extensions | Exact method/numeric-resource roles, Barista own-route navigation, truthful Training footer remain necessary. Shared transport/config/dependencies unchanged. No broad grant, no unfinished writes; real403/404 pass |

No generic common page abstraction, global data-fetching framework or application-wide
validation/auth rewrite was introduced. Existing main UC01/02/08 source, identity JWT
converter/RolePolicy/current identity/profile/Admin directory, common responses/errors,
security, provider repositories, frontend transport/hooks/utils/layout/components,
route/navigation/auth and token/CSS conventions were inspected. Other integrated
main certification/provider shape was read-only; fixture scaffolds were not treated
as newer complete implementations. REQUIRES SHARED CONTRACT COORDINATION applies to
UC05 migration/consumer integration, not permission to edit Cuong's implementation.

## Removed files

- J/training/dto/AssignmentOptions.java: exact duplicate of TrainingPage<AssignmentOption>.
  All controller/service/mapper references updated; original preserved in entry ZIP.
- frontend/src/features/training/fixtures.js: unreferenced obsolete Training scaffold;
  original recoverable from unchanged HEAD. No fixture/module outside Training removed.
- Removed symbols only: ProgramStatus wrapper, app trainingPage helper, repeated
  selector/dictionary read effects, duplicate POST validator, duplicated provider
  preconditions/scalar mapping and redundant training-form-actions CSS class/rule.

No migration, test, plan, API/trace document, report or historical evidence was deleted.
Historical S2/S3 inventories now explicitly link the retired DTO to this register;
their original results/failures remain historical, not rewritten verification claims.

## Verification commands and actual results

| Command/check | Observed outcome | Evidence / integration limits |
|---|---|---|
| Java17 .\mvnw.cmd --batch-mode spotless:apply verify | PASS, 174 tests, 0 failures/errors/skips; 23 executed suites; Spotless170 Java files, ArchUnit, JaCoCo and packaged JAR pass | work/uc03-refactor/backend-verify.log; actual PostgreSQL17.11 Testcontainers and real HTTP integration. Count executed suite names, exclude old unrun XML |
| npm ci | PASS; 245 installed packages, lock unchanged | work/uc03-refactor/npm-ci.log; isolated Vite stopped first to release Windows native module |
| VITEST_MAX_WORKERS=2; npm run check | PASS, ESLint, 143 tests/13 files, production build | work/uc03-refactor/frontend-check-corrected.log; all141 prior cases plus two meaningful regressions, no timeout/config weakening |
| docker compose config --quiet | PASS | Actual command, no service recreation |
| git diff --check + all changed/untracked text scan | PASS | No whitespace/conflict/credential issue; ownership/dependency/build-config scan passes |
| Real current-build main acceptance | PASS20 groups | [machine evidence](evidence/uc03-refactor-verification.json); headless Edge actual API/DB and three real roles |
| Supplemental Trainer/validation/history and routes | PASS4 extra groups plus4 endpoint/navigation checks | Same evidence; explicit new-only historical fixture, not a new Edit endpoint |
| Current runtime Flyway validation | PASS10 migrations, current publicV10, no migration necessary | New JAR startup log and unchanged source/DB checksums |
| npm audit --json | Six remain:4 moderate,1 high,1 critical | Dependency security debt below; no remediation claimed |

All existing assertions retained. Only existing read-test entry props changed to pageKey.
Two added frontend cases cover complete malformed POST success without replay and
out-of-order selector response plus explicit retry preserving draft. An initial new
assertion used the dialog's selected label after closure; corrected to existing
"1 Baristas assigned". First extra browser run used an ambiguous Trainer label that
also matched Avatar; fixed the harness to target textbox. Application unchanged for
both harness corrections; failed logs remain ignored. Initial restricted Docker read
was retried with authorized elevation; no database operation occurred on that failure.
No hosted CI, other-member review, merge or full-UC acceptance is claimed.

Regression covers Manager search/pagination/selectors/Create -> Details/three tabs;
Trainer self-create/assigned-only list/details/cross-Trainer404/selector403; Barista
own list/details/recipient notices/active navigation/historical inactive no-link/
peer404 and no peer data; exact validation, invalid assignments, legacy/deferred
routes, unfinished PUT/DELETE/status/assignments denial, independent retry and
memory-only reauthentication. Four-width real checks:320/390/768/1440, no page overflow,
internal keyboard table scrolling, dialog Escape/cancel/focus. Existing PostgreSQL
HTTP integration injects failures at all four persistence phases and proves full
rollback with sanitized500; no fault-injection schema change was made to the owner's
retained runtime. Existing submission/assessment reference/role/NOWAIT guards pass.

## Current build, data and migration evidence

New isolated JAR SHA256:
46fdd0e2420139f0dbc6483aeb59340ac435b5a5b467e387f63c211e173586a6.
Copied from successful verify and launched as work/uc03-refactor/review-refactor-backend.jar;
old S3 Java process replaced, same loopback19085/config/DB/key/avatar location.
Frontend19080 serves current source; current production bundle also built successfully.
Health19080/api/health and primary8080/api/health both200 UP. Primary four containers
remain healthy, primary DB remainsV8. Isolated PostgreSQL15453 tmpfs container was
never stopped/recreated. No reset, volume delete, repair, out-of-order or history edit.

All original row hashes in16 business/history tables remain present, including every
original user/role/provider row and all10 Flyway entries. Authentication grants/rate
budgets are operational and excluded from byte-invariance, not deleted/reset by this task.
Training original counts28 programs/54 Skills/40 enrollments/40 notices are preserved
byte-equivalently. Final counts31/58/44/44: one Manager create, one Trainer create,
and one explicitly synthetic historical-notice fixture appended. No existing row
changed, including owner-created programs. Repeated GET digests match before/after.

V1-V9 source matches origin/main. V10 bytes equal the entry SHA256 inventory exactly:
365749b9fb8575fd4895ab58b346fda2234978d8d3476066ee8f02ac78949778.
Recomputed Flyway checksum and actual applied checksum both **-1714113546**.
All V1-V10 applied checksums/history rows unchanged. No SQL file changed.

Owner final decision: UC03 retains V10__training_programs.sql; Cuong must safely move
UC05 to V11__practice_and_assessments.sql. This supersedes earlier proposals to move
UC03. Final fetch: origin/feature/uc05-assess-performance is
2e060be8e17cb15f1659a84311c943714ca3551b (pushed), still contains
V10__practice_and_assessments.sql, noV11. It is not an ancestor of main (exit1),
main remains cd67229. Push is not merge. Authenticated PR inventory is unavailable;
no absence or approval is inferred. Intended sequence remainsV1-V9 -> UC03V10 -> UC05V11.
Duplicate version and overlapping shared consumer contracts block integration until
Cuong's actual reallocation, coordinated review and integrated history verification.

## Measurements and review inventory

<!-- metrics:start -->
Full working tree versus the same origin/main commit, including untracked files and
tracked deletions. SequenceMatcher line additions/removals normalize CRLF; binary PNGs
count as files, not LOC. SQL is separate from production Java/JS/JSX/CSS.

| Measurement | Before refactor | After refactor |
|---|---:|---:|
| Total affected paths | 123 | 129 |
| Production source affected paths | 65 | 65 |
| Test files | 11 | 11 |
| Documentation/evidence files | 46 | 52 |
| SQL migration files | 1 | 1 |
| Production added / removed lines | +2535 / -25 | +2478 / -35 |
| Test added / removed lines | +2647 / -1 | +2692 / -1 |
| Documentation/evidence text added / removed lines | +3615 / -12 | +4397 / -11 |
| SQL added / removed lines | +51 / -0 | +51 / -0 |

Net production reduction:67 lines; currently present affected production files65 ->64.
Affected-path count includes the deleted tracked fixture, while the removed untracked
AssignmentOptions no longer appears in the final main comparison. Two obsolete source
files removed; no tests/evidence removed. Required documentation and three new PNGs
increase total paths, not production complexity. app/routes foundation additions17 ->2
(same one removed line); eight necessary shared foundation files remain modified,
rather than deleting needed authorization/navigation/provider behavior to reduce counts.
<!-- metrics:end -->

The machine evidence includes every affected path before/after with status/category/LOC,
plus refactor-modified entry paths and removal reasons. Production review touches
Training page contract/controller/service/mapper, provider private helpers, Training
UI/read/service/entry/CSS and app route dispatch; all other S1-S3 production bytes
remain intact. Test updates preserve old coverage and add the two regressions.
Docs align API/trace/plan/AI/TASKS/module README and migration/assignment ledgers;
historical S2/S3 reports only gain explicit retirement references. Three new screenshots
were visually reviewed: desktop Manager form,320px Barista table tab,390px Trainer
saved Details. No redundant set of historical20 screenshots was generated.

## Security debt, review limits and next action

Current audit6: cross-spawn critical (Windows batch command execution), react-router
high (SSR/stream rendering/deserialization paths), minimatch/eslint/config-array/
react-router-dom moderate findings. Refactor adds no server renderer/deserializer,
batch-process API or user-controlled glob/CLI execution; existing CSR routing and
trusted build tools remain. This is a path assessment, not a vulnerability fix.
No packages/lock/POM/build tooling changed; no audit fix or dependency upgrade run.
Repository has no additional npm severity threshold; audit findings remain explicit
security debt requiring separately authorized remediation before publication decisions.

Final tree:15 tracked modifications,1 tracked deletion,113 untracked (129 paths), empty index; same branch and no unfinished Git operation,
Cuong edits, credentials, debug/build artifacts or historical evidence deletion.
No new broken documentation link; the pre-existing unrelated TASKS UC07 trace link
remains outside scope. Local requirements/architecture/security gates pass; original
full-UC implementation/review/hosted-CI/integration gates stay open. UC03 is not DONE.
Owner review of this refactored tree is the next step; wait before S4 or publication.


## Standard runtime integration (2026-12-03)

**STANDARD RUNTIME VERIFIED — READY FOR OWNER TEST.** Owner attachment888a6297
explicitly authorizes current UC03 source in canonical Compose at http://localhost:8080
and upgrading the existing standard DB. This supersedes earlier runtime-only V8
preservation/separate-port observations above; those remain historical evidence.
No new feature, S4/S5, source/config/dependency change or Git publication is included.
[Sanitized runtime evidence](evidence/uc03-standard-runtime-verification.json).

Entry remained129 affected paths, same branch/HEAD/main cd67229 and empty index.
A recoverable current-tree ZIP/SHA256 inventory is in ignored work/uc03-standard-runtime.
Actual canonical services: gateway/frontend/backend/postgres, brewskill_network;
DB/user brewskill, named volume brewskill_brewskill_postgres_data. All four were
healthy with old backend2d4943021949/frontenda1015a8b5b3f and standard V1-V8.
Gateway is existing Nginx8080; /api proxies backend8080, root proxies frontend80;
frontend production API base remains /api. No permanent alternate stack introduced.

| Backup (ignored, absolute path under D:/HocTap/POSE/brewskill-platform/work/uc03-standard-runtime/) | Bytes / source | Recorded UTC timestamp | Verification |
|---|---|---|---|
| standard-before.dump | 36519 / V8 | 2026-12-03T05:53:11Z | pg_restore list + full restore,12 tables/81 rows, every hash matches |
| isolated-before.dump | 58453 / V10 | 2026-12-03T05:53:15Z | pg_restore list + full restore,18 tables/219 rows, every hash matches |

Backups are custom pg_dump archives; SHA256 and timestamps in machine evidence.
Recovery procedure: ignored RESTORE.md and restore-check.py; tested in a network-
disabled disposable PostgreSQL17 server, then removed only that verifier. No restore
into live DB, no data/volume reset, repair, clean, out-of-order or manual SQL migration.
Backups and runtime credentials are ignored; no password/key/token is tracked.

Executed canonical commands:
`docker compose build backend frontend`;
`docker compose up -d --no-deps --wait --wait-timeout 180 backend frontend`;
`docker compose restart gateway` (refresh upstream DNS after replacement).
Postgres container ID/start time/volume and avatar volume remained unchanged.
Normal Flyway startup validated10 migrations and applied V9 then UC03 V10 from V8;
Hibernate ddl-auto=validate/startup succeeded. V1-V8 history/checksums preserved;
V9 checksum455339451; V10 checksum-1714113546 and exact SQL bytes preserved.
No UC05 SQL was included. All16 original users,2 Groups,4 Skills,8 Criteria,
original roles/contexts/requests and prior history rows remain hash-equivalent.
Auth request budgets are operational; no pre-existing business row was changed.

Current backend image ebe7b7f34406, frontend ab3d66fe6f96; unchanged gateway
5616878291a2/Postgres18cfe3ef5e68. Full container/image IDs are in machine evidence.
New deployed JAR SHA256421e798eb325c14424a01c5e22119bd3d769b0a9503a048ae38c34a16aea908f;
all Training/provider classes and resources match verified host build. Of173 app
entries172 are byte-identical; existing LocalAvatarStorage has inspected JDK string-
concat code-generation difference (explicit String.valueOf versus direct UUID concat),
not a source change. Existing Admin profile/avatar reads work with preserved volume.
Served JS/CSS bytes exactly match current frontend production build; browser57 API
requests use http://localhost:8080/api, no isolated proxy. No page/console/network errors.

| Current check | Actual outcome |
|---|---|
| Java17 .\mvnw.cmd --batch-mode verify | PASS174 tests,0 failures/errors/skips; Spotless170 files, ArchUnit, JaCoCo/JAR |
| npm run check, VITEST_MAX_WORKERS=2 | PASS143 tests/13 files, lint and build; no weakened assertions |
| Compose config/health/logs, git diff --check | PASS; all four canonical containers healthy,8080/api/health200 UP |
| API/browser standard acceptance | PASS9 groups: Manager selectors/Create201/Details tabs/search/refresh; Trainer self-create/assigned-only/cross-scope404; Barista own notices/details/no peers/legacy routes; exact validation, persistence and no GET writes |
| Existing foundation | Real registration/onboarding, shared Profile/Admin avatar, UC02 Groups/Skills/Criteria, UC08 Admin directory/UI, UC07 eligible/issued reads/UI and role denials pass |

Reused six standard accounts/real Skills; one necessary synthetic Trainer additionally
covers registration/onboarding and cross-Trainer scope. Exactly three synthetic
programs persisted (Manager, Trainer self, peer-only) with six Skill links/four
enrollments/four unique matching notices. Counted API pagination uses size1; UI
search/page-size/disabled boundaries verified without generating10+ unnecessary rows.
UI Edit remains deferred; PUT/DELETE/status403. Two harness locator corrections used
actual selector email/ID and distinct Details link; retries reused fixture IDs.
Two new screenshots were visually reviewed. Prior S0-S3/refactor evidence is preserved.

After8080 acceptance, stopped only verified isolated Vite PID3428 and Java PID1848.
Old19080/19085 application listeners are gone; isolated15453 tmpfs DB was never
stopped/recreated and all18-table original row hashes remain. Its31 programs/owner
records remain separate and backed up; no synthetic/owner data was blindly imported.
The standard DB is now canonical. A controlled transfer remains separate work.

Fresh remote UC05 b27c229c66d9b77f2b6494a44bac4f3dd80b4643 actually renames its
unchanged SQL to V11__practice_and_assessments.sql; source version collision is
resolved. Inspected V11 dependencies reference existing users/competency tables;
no V10/V11 table-name collision with Training. It is not merged into main. Cuong's
applied-history handling, actual UC04/05 Training contracts, integrated verification,
other-member review/hosted CI remain pending, not inferred from a rename or push.
Local standalone UC03 deployment has no remaining runtime blocker. Six existing
npm audit findings remain separate security debt; no dependency change/fix claimed.
Only existing verification/AI/task/coordination docs plus sanitized evidence changed
in this deployment task. Whole UC03 is not DONE. Stop for owner's manual8080 test;
no S4/S5, commit, push, PR, merge or new branch.

## Owner feedback UI corrections and authentication review (2026-12-03)

**UI FIXES VERIFIED — AUTHENTICATION APPROVAL REQUIRED.** Owner attachment59a04ae7
confirms satisfactory implemented business functionality and reports duplicate Back,
repeated Barista program/notice content and losing auth/navigation on refresh.
This section supersedes the previous presentation, not historical verification facts.
[Machine evidence and full inventory](evidence/uc03-owner-feedback-verification.json).

Entry:132 affected paths, empty index, same feature/uc03-manage-training-programs;
HEAD/local main/fetched origin/main cd6722984701ec0e9d19811122d54d8dff85a517. Actual
UC05 b27c229 still V11 and unmerged; no integration. Recoverable entry ZIP/SHA256 and
all current DB row hashes are in ignored work/uc03-owner-feedback. Existing owner
programs and all historical screenshots/reports/evidence are preserved.

### Complete Back navigation audit

R = /workspace/{manager|trainer}/training; B = /workspace/barista/training.
Counts exclude distinct form/dialog Cancel, pagination Previous/Next and normal
workspace navigation. Those controls are retained. Each result below was verified
on real8080 at320/390/768/1440px; table role combinations expand to20 route variants.

| Page/Route | Applicable Role | Back Controls Before | Root Cause | Refactoring Action | Back Controls After | Logical Destination | Actual Verification Result |
|---|---|---|---|---|---|---|---|
| TrainingProgramsPage R/programs | MANAGER, TRAINER | 0 | No duplication; root list | Keep no Back | 0 | N/A | PASS loaded/loading/empty/error; search/paging |
| TrainingProgramCreatePage R/programs/new | MANAGER, TRAINER | 1 | Explicit return link; distinct form Cancel | Canonical BackButton with explicit to, pending disabled | 1 | R/programs | PASS loaded/dictionary loading/error, Cancel retained, actual201 -> Details -> Back |
| TrainingProgramDetailsPage R/programs/:id | MANAGER, TRAINER | 2 | Feature explicitly rendered history BackButton plus list link, not layout | Remove list link/import; shared BackButton to logical parent | 1 | R/programs | PASS loaded/tabs/loading/error/actual404, direct URL, reauth, Create-to-Details |
| Reserved R/programs/:id/edit | MANAGER, TRAINER | 1 | Deferred EmptyState return action | Reuse shared BackButton in header | 1 | R/programs | PASS honest deferred state; no form/Edit implementation |
| MyTrainingProgramsPage B/assigned-programs | BARISTA | 0 | Root list; duplicated content was notices, not Back | Keep no Back; one current assignment card | 0 | N/A | PASS loaded/loading/empty/error, real search/card navigation and counted API pages |
| MyTrainingProgramDetailsPage B/assigned-programs/:id | BARISTA | 2 | Feature explicitly rendered history BackButton plus parent link | Remove parent link/import; shared deterministic BackButton | 1 | B/assigned-programs | PASS loaded/loading/error/actual404, direct URL, keyboard Back and reauth |
| Legacy B/programs | BARISTA | 0 | Entry redirect, no Back itself | Keep redirect | 0 | B/assigned-programs | PASS canonical root and no management request |
| Legacy B/programs/:id | BARISTA | 2 after redirect | Same duplicate self Details target | Reuse corrected target; preserve ID | 1 | B/assigned-programs | PASS canonical ID, parent and no peer data |
| TrainingDeferredPage {R|B}/tasks | MANAGER, TRAINER, BARISTA | 1 | One feature-specific EmptyState return | Shared BackButton, no new task feature | 1 | Role's program list | PASS deferred message/parent; API loading/error N/A |
| TrainingDeferredPage {R|B}/tasks/:id | MANAGER, TRAINER, BARISTA | 1 | Same deferred renderer | Same shared BackButton | 1 | Role's program list | PASS reserved task ID route, no task data/form |
| TrainingProgramsEntryPage R/assignments | MANAGER, TRAINER | 0 | Legacy redirect to list | Keep redirect | 0 | R/programs | PASS canonical list, no duplicate transient page |
| TrainingProgramForm and selectors/dialog | MANAGER, TRAINER | 0 Back; Cancel distinct | Embedded form/draft semantics, not parent Back | Keep form Cancel, dialog Cancel/Escape, Confirm, Previous/Next | 0 Back | Existing cancel/draft destinations | PASS existing form/dialog regressions, no Back added |
| WorkspaceLayout -> DashboardLayout -> PageHeader | All applicable roles | 0 automatic Back | Inspected hierarchy renders only supplied actions | No layout/global removal | 0 inherited | N/A | PASS full hierarchy in all real route/state checks |

No UC03 Back originates from automatic layout rendering, hidden scaffolds or a nested
form. Shared FeatureModulePage/NotFound/UserDetails consumers retain their existing
history/fallback behavior; the optional to prop changes only explicit callers.
Unmatched application routes remain outside this UC03 cleanup; resource404 within
UC03 is verified above. Wrong-role route/API guards are unchanged; no Back grants scope.

State coverage:20 loaded role/route variants plus22 additional cases (list loading/
empty/error for3 roles, Details loading/error for3 roles, Create dictionary loading/
error for2 roles, actual resource404 for3 roles), each at4 widths:168 dimension checks.
No horizontal page overflow; Back is a single keyboard-accessible link to the logical
parent. Deferred screens have no asynchronous API states to claim. Create pending
navigation remains disabled; shared control tests cover this and default history.
Five sanitized screenshots were visually reviewed, including the unresolved refresh.

### Implemented UI and notice changes

Modified symbols: app/components/BackButton({fallbackTo,to,disabled}) retains history
fallback for old callers and uses explicit Link navigation only when to is supplied.
Training Create/Details/self Details/deferred reuse it once. Removed two redundant
Details links/unused Button imports; replaced two feature return controls with the
shared primitive. No Training Back component or shared-layout redesign was introduced.

MyTrainingProgramsPage removes noticePage/notices hook, second Card/list/paging and
View Program links. Removed the orphan training-notice CSS rule. Each existing
Program Card displays name, optional description, ACTIVE, competency count, calendar
target date, Trainer, "Assigned to you" with time.dateTime from current enrollment
assignment.assignedAt, and exactly one View Details action. Search/server counts/
paging/loading/error/retry/stale-response safeguards and self-only projection remain.

This is recipient-facing assignment notification through the existing self card,
not a claim that persistence alone is UI acceptance. No fake new/unread/read state.
Ended activations do not appear as current assignments or obtain active links.
Notice table/entity/repository/service/API, atomic writes, recipient scope, immutable
timestamps and activation history remain unchanged; service.notices stays available.
No unnecessary notice request is made by the page. API/business history tests remain;
old duplicate-list UI assertions were changed only for the owner-approved presentation.

### Authentication findings and unresolved scenarios

A. Authentication state loss: AuthProvider session/activeToken exist only in React
state/ref. Refresh rebuilds the provider with null credentials. Real standard8080
reproduction confirms a captured unexpired JWT still gets200 from /api/auth/me after
the UI returns to Login. This is not token expiry or an isolated-port artifact.

B. Session restoration: there is no backend auth refresh cookie/session family,
refresh endpoint or initialization request to await. SecurityConfig is STATELESS,
AuthenticationController supports login/me/csrf, AccessTokenService emits short-lived
RS256 access JWT and IdentityJwtAuthenticationConverter validates account/role/version.
Only XSRF-TOKEN cookie exists. Purpose-scoped one-time contexts/Google handoff cannot
restore normal auth. Adding a spinner alone would not fix a missing mechanism.

C. Route restoration: trainingReturnPath/ProtectedRoute/LoginPage preserve bounded
same-role Training destinations only after manual reauthentication. That is not
persistent login. Profile/UC02/UC07/UC08 additionally return to default workspace
after reauthentication because existing authNavigation has no general return helper.

D. Scope: this behavior is documented UC01 Slice3 deferral but is a real standard
application demonstration issue, not harmless or development-isolated. No auth fix
was implemented under an incompatible contract. No storage workaround, longer TTL,
relaxed CSRF/account/version/role validation, fake identity or auth cookie was added.

| Scenario | Actual evidence | Disposition |
|---|---|---|
| Manager List/Create/Details; Trainer List/Details; Barista List/Details refresh | All7 real8080 cases lose auth despite valid server JWT; manual reauth returns same Training URL | UNRESOLVED session restoration; existing route-after-login works |
| Profile/UC02/UC07/UC08 refresh | All4 real cases lose auth; another login returns role workspace rather than former URL | UNRESOLVED session and general return navigation |
| Initialization/loading and valid refresh session | No such restoration mechanism currently exists; protected content remains guarded | NOT IMPLEMENTED, not reported passed |
| Natural300s access expiry | Real login token accepted initially, rejected401 after natural expiry; no clock/TTL change | PASS existing expiration enforcement |
| Sign Out then refresh | UI remains Login, but previous valid token still gets200 | Client clear PASS; server logout/per-session revocation NOT IMPLEMENTED |
| Invalid bearer and unsupported refresh/logout endpoints | Real401 for invalid bearer; unimplemented POST refresh/logout denied403 | PASS fail-closed; not a usable refresh implementation |
| Locked/inactive/stale version, role/onboarding restrictions and revocation | Existing real PostgreSQL HTTP/JWT tests pass in174 suite; no owner account mutated on8080 | Existing backend enforcement PASS; no claim of new live refresh-session tests |
| Wrong-role/external return manipulation | Existing routing/security tests and current own/peer403/404 pass | Existing safeguards retained; no new redirect contract |

The [concrete proposal](../plans/uc03-manage-training-programs-plan.md#proposed-uc01-shared-session-restoration-contract-not-implemented)
records required endpoints/controller/service/DAO/schema/cookie/sid/rotation/revocation,
AuthProvider initialization, safe all-module return handling, lifecycle/CSRF/cutover,
tests and ownership. Owner must authorize separate shared UC01 Slice3 and policy;
next migration (candidateV12 only) needs fresh reservation/coordination with Cuong
and other-member review. No new migration is created/reserved, and V10/V11 stay intact.

### Quality, runtime and preservation

| Check | Actual result / limitation |
|---|---|
| Java17 .\mvnw.cmd --batch-mode verify | PASS174 tests,0 failure/error/skip; Spotless170, ArchUnit, JaCoCo/JAR; no backend/test edits |
| npm run check, VITEST_MAX_WORKERS=2 | PASS169 tests/14 files, ESLint/build.143 prior cases retained with authorized UI assertion changes;26 added cases (20 routes,2 state flows,1 Barista search/retry,3 shared Back) |
| Real browser8080 |20 role/routes +22 rendering states,4 widths; actual Create Manager/Trainer, card -> Details -> keyboard Back, search/scoped API pagination, privacy and notice persistence pass |
| Foundation | Actual Profile/UC02/UC07 screens and UC08 UserDetails history Back continue working; refresh failures are explicitly separate above |
| Compose/git | config --quiet/diff --check pass; all4 canonical services healthy; same-origin API preserved |
| Dependencies | Actual audit still4 moderate/1 high/1 critical; no dependency/tooling/lock changes or newly introduced execution path |

An intermediate new test had an unused vi import; removed it. A browser harness used
an obsolete loading label; corrected to "Loading competency dictionary", no timeout
increase. Resumed only unverified states; earlier route proofs remain against the same
frontend image. All raw failed/success logs remain ignored, not rewritten history.

Deployed only `docker compose build frontend`,
`docker compose up -d --no-deps --wait --wait-timeout 180 frontend`, then
`docker compose restart gateway`. Frontend e62ea826c6b2 serves corrected JS/CSS that
match current production build byte-for-byte. Backend ebe7b7f34406 and PostgreSQL
container IDs/start times unchanged; gateway config, auth/env/keys/volumes unchanged.
No isolated19080/19085 app restarted. API8080/api/health remains200 UP.

All original business rows in18-table snapshot remain; operational auth grant/rate
budgets are distinguished. Entry4 programs/10 Skill links/5 enrollments/5 notices
are unchanged. Two clearly synthetic actual UI creates append2 programs/2 links/
2 enrollments/2 notices: final6/12/7/7, no new accounts. Original17 users/roles,
competency data and10 Flyway rows are preserved. GET digest checks pass. Source
and applied V1-V10 checksums match, V9=455339451 and V10=-1714113546; no schema/SQL
change, repair, reset, volume deletion or unapproved migration/integration.

Changed-file inventory is in machine evidence:7 production UI files,3 test files,
6 existing documents,5 new screenshots and1 sanitized JSON. No backend/Cuong business
source or auth implementation changed. Historical evidence is immutable. Same branch,
empty index; no commit/push/PR/merge/S4/S5. UI is ready for owner retest at8080;
authentication remains unresolved pending explicit shared-contract authorization.

Final owner-feedback tree:140 affected paths (16 tracked modifications,1 tracked
deletion,123 untracked), empty index. This task changes22 paths listed in evidence;
no original evidence, test file, migration or owner data was deleted.
