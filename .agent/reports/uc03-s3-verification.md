# UC-03 S3 Listing, Details and Barista projection verification

Date: 2026-12-03 (Asia/Saigon). Task UC03-I, S3 only. Responsible member:
Vo Nguyen Ngoc Bich. Required other-member PR reviewer: Tran Nguyen Minh Cuong.
[Official allocation](../../docs/TEAM_ASSIGNMENTS.md). Owner attachment
4024b7a7-2608-4d10-9289-265811639e6d explicitly authorizes S3 and extends scoped
actual merged UC01/02/08 provider use; formal upstream V tasks remain open.

The project owner manually tested S2 and confirmed satisfactory functionality.
This records only the owner's stated acceptance, not invented owner test cases,
screenshots or specific outcomes. S2 is ACCEPTED — READY FOR S3. D01-D06/C01-C06/A-E
and team coordination confirmed on2026-12-01 remain valid. S0/S1/S2 evidence is
preserved; [S2 report](uc03-s2-verification.md) has a dated subsequent-acceptance note.

**S3 verdict: READY WITH REQUIRED APPROVALS.** All applicable local S3 implementation
and verification below passed. A real remote V10 collision requires owner/two-member
coordination before integration; required Cuong review/hosted CI and explicit S4
authorization remain open. No unilateral migration resolution, S4/S5 or merge is
authorized. UC03-P IN_REVIEW, UC03-I IN_PROGRESS, UC03-V TODO; whole UC is not DONE.

## Requirements, design and implemented scope

FR03/UC03 report p11, conceptual Class p18, BR01/02 and NFR01/02; existing
[feature plan](../plans/uc03-manage-training-programs-plan.md),
[API contracts](../../docs/api/uc03-manage-training-programs.md) and
[trace](../../docs/traceability/uc03-manage-training-programs.md). Full external
Class/Sequence sources remain unavailable under the accepted working adaptation.
No invented sequence messages or actual downstream consumer acceptance is claimed.

Implemented management List/search/page/Details, dedicated self-only Barista
list/Details, recipient Assignment Notice reads/UI, official Create-to-Details
navigation and approved legacy compatibility. Existing S1/S2 domain, write guards,
transaction/notice persistence, selectors and validation are reused. No Edit, PUT,
DELETE, lifecycle/assignment mutation API, TrainingTask persistence, evidence,
assessment, analytics, certification or generic notification infrastructure added.

## Git baseline and preservation check

| Check | Observed outcome | Boundary |
|---|---|---|
| Exact branch / HEAD | feature/uc03-manage-training-programs / cd6722984701ec0e9d19811122d54d8dff85a517 | No new branch or commit |
| Fresh git fetch origin --prune | exit0, origin/main remains cd67229, divergence0/0 | No upstream integration required/performed |
| Entry working tree |72 paths:11 tracked modifications,61 untracked; index empty | SHA256 manifest plus original-byte ZIP in ignored work/uc03-s3 before S3 edits |
| Existing source/evidence | All72 paths retained; original S2 PNG/JSON evidence unchanged | Intentional S3 extensions inventoried below; no discard/stash/reset |
| Unfinished Git operations | No merge/rebase/cherry-pick/revert/sequencer state | No blind conflict resolution |
| Actual Git operations | Fetch/read-only inspection only | No commit/push/PR/merge/new branch/history rewrite |

The committed-tree diff to origin/main is empty because all UC03 work is still
uncommitted. It is not evidence of no implementation. The working tree inventory
includes preserved S0/S1/S2 and new S3 paths, not just the S3 delta.

## Actual remote migration and contract coordination conflict

Initially inspected origin/feature/uc05-assess-performance at bf8d327; final fresh
fetch advances that ref to `da4630e9a48f1d6637a950357355420073891a4b`, while main
remains cd67229/0:0. The final tree still contains
`V10__practice_and_assessments.sql`, while UC03 has the reserved, isolated-applied
`V10__training_programs.sql` (checksum -1714113546). This is a real duplicate-version
integration conflict. That branch also changes SecurityConfig, frontend routes,
competency SkillRepository/service APIs and migration documentation. It does not
contain the uncommitted UC03 TrainingParticipationFacade implementation. The final
commit additionally changes PracticeExceptionHandler, two upstream test classes and
frontend moduleRegistry; those changes were inspected without integration or edits.

No branch integration or other-member business edit occurred. No V1-V10 SQL was
renamed, rewritten or renumbered. S3 itself has no migration and is verified against
its preserved isolated V10. The dated TEAM_ASSIGNMENTS/migration README entries
make the new conflict visible. Before integration/deployment, the owner and both
members must inspect all relevant applied histories and authenticated open PRs,
agree safe migration allocation and reconcile shared/consumer contracts. Do not
assume either remote migration is unapplied elsewhere. Authenticated open-PR
inventory was unavailable; no gh CLI/authenticated GitHub connector was present.
An unauthenticated404 never proves that no PR exists. Required pre-merge coordination
is not waived by local S3 success or the earlier design approvals.

## Ownership and actual implementation

| Changed module/shared paths | Owner / approved scope | Responsibility | Migration impact |
|---|---|---|---|
| training controllers/services/DTOs/DAOs/mapper | Bich, owner-authorized S3 | Five scoped read APIs, dedicated safe DTOs, immutable notices and read snapshots | Existing V10 only |
| identity TrainingIdentityCatalog/Impl | Bich provider | Bounded nonlocking display references and same-snapshot actor revalidation | None |
| competency TrainingSkillCatalog/Impl | Bich provider | Bounded current display Skill/group references | None |
| SecurityConfig | Bich/shared, Cuong reviews | Five narrow GET rules; retain S2 selectors/Create and default denial | None |
| frontend training, routes/navigation/footer | Bich/shared, approved S3 | Real read pages, independent notices, compatibility/deferred paths, no active fixtures | None |
| ProtectedRoute/LoginPage + feature-local navigation helper | Bich, recorded S3 refinement | Own-role training URL return after existing memory-only reauthentication | No session/token/CSRF policy change |
| Existing plan/API/trace/AI/TASKS/README, dated ledgers and evidence | Bich, S3 tracking/coordination | Preserve history, record current scope, exact conflict and outcomes | No SQL/reservation ownership change |

No Cuong practice/assessment/analytics/recommendation/certification business source,
shared POM/dependencies/lockfile/transport/global CSS/config/Compose/CI/deployment
files were changed. Training imports only provider public service interfaces/DTOs,
not foreign DAO/entity/ServiceImpl. Existing architecture rules remain unchanged.

## Management List and Details API check

| API | Actor/resource predicate | Wire data |
|---|---|---|
| GET /api/training-programs | MANAGER all; TRAINER assignedTrainerId=current actor | ProgramPage of approved ProgramSummary |
| GET /api/training-programs/{id} | Same role/scope; missing and inaccessible share404 PROGRAM_NOT_FOUND and message | Existing persisted ProgramView |

All resource predicates are applied in SQL before search/count/paging. Creator is
not a permission shortcut. Search strips/max254, case-insensitive literal name/
description substring with !/%/_ escaping. Page>=0, size1-100/default50,
page*size<=2147483647, stable ascending program ID. Empty/out-of-range pages return
actual scoped totals. Typed binding rejects invalid paging; numeric zero ID400,
overflowing numeric ID400, nonnumeric resource path denied403 by narrow matcher.

List queries bounded page IDs/count then one batched ProgramListRow projection
with correlated active counts and one Trainer batch. No entire dataset/in-memory
permission filtering or lazy collection per-row access. The real query-count test
grows from one to15 rows and verifies at most6 service SQL statements, without
page-size-proportional N+1. TrainingPage<T> implements the established
items/page/size/totalElements/totalPages wire shape for all three paged contracts.

Details queries one scoped program plus active Skill links/enrollments directly;
it does not load retired association history. Mapper's active-list overload reuses
ProgramView without changing S2 create output. Creator/responsible Trainer and
current group/Skill names come from safe current providers. Retained locked/inactive
Baristas stay visible with safe availability and nullable email; stable IDs/times,
ACTIVE, aggregate version and reference hints remain truthful. canEdit describes
authorized domain scope; canReassignTrainer requires unreferenced aggregate plus
Manager. Neither is an implemented Edit action/endpoint.

## Self-only Barista API check

| API | Scope | Safe response |
|---|---|---|
| GET /api/training/my-programs | Current eligible BARISTA, ACTIVE program and own nonretired enrollment | MyProgramSummary page |
| GET /api/training/my-programs/{id} | Same current own scope; unknown/peer/retired/missing enrollment404 | MyProgramView |

MyProgramSummary exposes id/name/description/DATE/status/required competency count,
responsible Trainer{id,fullName} and own assignment{enrollmentId,assignedAt}.
Details adds required Skills{skillId,groupId,groupName,name}. No peer identities/
emails/enrollments, creator, aggregate version, management permissions, protection
flags, peer counts, scores or fictional progress. This is a separate DTO, not
ProgramView hidden by CSS. Unknown self query keys, including caller userId/
baristaId, are rejected400. No client identity grants scope. Displaying information
never invokes requireSubmissionScope or requires evidence creation.

## Assignment Notice API and recipient UI check

GET `/api/training/assignment-notices` derives recipient from the authenticated
BARISTA, uses bounded page/size and creation-time DESC/id DESC. Unknown keys,
including recipientId, fail400. AssignmentNoticeService/Impl and repository return
the approved immutable projection: id/programId/programName/targetDate/
enrollmentActivationVersion/assignedAt/assignmentActive. Time is notice.createdAt,
not the current enrollment timestamp. Active means program ACTIVE, enrollment not
retired and matching current activation. Old notices remain inactive after a new
activation. Notice IDs confer no Details or future submission permission.

My Training Programs has independent program and notice loading/error/empty/page/
retry state. Notice failure preserves successfully loaded assigned programs. Only
active notices render View Program; no unread counter/state mutation or global
notification center. Real UI accepted the initial committed S2-create notice and
opened the actual self-only program. Real PostgreSQL automated tests use controlled
retire/reactivate domain setup to verify old activation/time/current notice semantics;
frontend tests verify inactive notices have no link. This is not acceptance of a
future S4 HTTP update/reactivation flow or its final delivery/version behavior.

## Read consistency, provider and no-write check

TrainingProgramServiceImpl.list/get/getMyAssignedPrograms/readMyProgram and
AssignmentNoticeServiceImpl.listMine use method-level readOnly REPEATABLE_READ.
CurrentIdentityFacade establishes required role; Identity.readReferences freshly
revalidates actor version/account/onboarding/roles/default role in that snapshot.
The MANDATORY bounded display batch includes retained unavailable accounts, separate
from eligible-only assignment selectors. It reuses scalar SQL and adds no public
probing endpoint. Skill.readReferences is also MANDATORY/nonlocking, bounded1000,
returns current safe Skill/group references and never protects assessment history.
Training establishes resource scope before requesting display references.

The real snapshot test changes account eligibility and Skill label in another
connection: the existing RR transaction retains its old references and a subsequent
snapshot sees the new state. The no-lock test holds real User/Skill/Program write
locks in an independent connection while all five GETs succeed within5 seconds.
Before/after all rows/version/times/protection flags remain unchanged. Repeated real
runtime reads also preserve a digest over all four training tables. No read calls
submission/assessment write guards, marks protection, increments ORM version,
changes enrollment, creates notices or mutates read/unread state. Existing S1
submission/historical assessment guard semantics remain unchanged.

## Authorization and exact matcher check

Only five GET rules were added: management root and numeric `/{id}` for
TRAINER/MANAGER; own root/numeric `/{id}` and assignment-notices for BARISTA.
Java paths omit the /api servlet context. No wildcard grant; numeric detail paths
cannot consume the fixed selector routes. Trainer-to-Trainer selector remains403;
Manager selector200, Barista selector retained. ADMIN/BARISTA management403, other
roles self/notices403, anonymous401 and locked/revoked current identities401.
Service-level role/resource/fresh actor checks also apply to direct service calls.
Admin directory stays403 for Manager/Trainer. Real unfinished PUT/DELETE/POST-ID,
POST-status and POST-assignment-write403. Existing JWT/authorization version,
single-role/onboarding, credential CSRF and public routes remain intact.

## Frontend pages, route and creation navigation check

TrainingProgramsPage is real scoped search/server pagination with approved columns,
New Program and Details actions, loading/empty/search-empty/error/retry and stale
response guards. Details renders persisted information/summary plus Overview,
Competencies and Baristas tabs using actual current provider data. Unavailable
assignees are honest; no Edit control. My list/Details are read-only safe projections.
Keyed/cancelled read effects prevent old search/route results replacing current data.
Client service rejects unsafe IDs, invalid typed responses/counts and peer/management
payload fields in Barista contracts. Calendar target date stays a string.

Confirmed POST201 navigates by actual ID to an authoritative Details GET, with exact
success flash consumed from navigation history via replace. Failed GET has its own
Retry; creation is not treated as failed and POST is not replayed. Create Cancel
returns to real List. Ambiguous POST retains draft and offers List in a separate
tab before deliberate resubmission, with no automatic retry/exactly-once promise.
Existing memory-only JWT policy means refresh/direct URL requires sign-in; narrow
own-role training return state restores the requested URL after reauthentication
and fetches current Details. No token storage, refresh-session change, external
redirect or unrelated auth navigation change. One-time success does not replay.

| Route | Actual behavior |
|---|---|
| training/programs[/new|/:recordId] | Manager/Trainer real List/Create/Details; original URLs preserved |
| Barista legacy training/programs[/id] | Redirect to training/assigned-programs[/same id], backend reauthorizes |
| training/assigned-programs[/id] | BARISTA only, sidebar My Training Programs |
| training/assignments | Authorized management redirects to real List |
| training/tasks[/id] | Honest deferred EmptyState and return navigation, no fixture tasks |
| training/programs/:id/edit | Reserved Manager/Trainer deferred screen; no form/action/API |

feature.js is detached from fixtures on every active training screen; no generic
FeatureModulePage/practice/tasks/other-member route redesign. Existing shell,
Table/Tabs/Card/Input/etc and app BackButton/tokens are reused. Explicit list return
links remain deterministic after Create replaces history. Read pages keep headings
for loading/error states. No fabricated scores, progress, tasks or business metrics.

## Backend quality gate

| Command/check | Observed outcome | Evidence / integration boundary |
|---|---|---|
| Java17; .\\mvnw.cmd --batch-mode spotless:apply -Dtest=TrainingReadIntegrationTest,TrainingCreateIntegrationTest test | exit0,25 tests | Focused real PostgreSQL/JWT/MockMvc/provider checks |
| Java17; .\\mvnw.cmd --batch-mode verify | exit0,174 tests,0 failures/errors/skips; BUILD SUCCESS at10:45:38 Asia/Saigon | backend/target/uc03-s3-verify.log, Surefire; JAR/JaCoCo/ArchUnit/Spotless171 files pass |
| Baseline | All163 S2 cases retained;11 new read tests | No assertion loss for validation/atomic create/locks/domain/submission/historical assessment |
| S3 tests | Scope/search/count/order/bounds/IDs, current refs/retained unavailable users, own DTO privacy, notice activation/time, exact role matrix, revocation, actual nonlocking/no-write and snapshot tests, bounded SQL count | Actual disposable PostgreSQL17, Identity/Competency/Training services; no H2 substitute |

Approved contract evolution changed only obsolete unfinished-read expectations:
TrainingProgramIntegrationTest's old denied management-list test now expects200
and adds denied PUT/DELETE; TrainingCreateIntegrationTest expects allowed List200/
missing Details404 while retaining self/notice wrong-role and unfinished-write
denials. Other S1/S2 guard/invariant assertions are preserved. The first full run
found the old GET403 expectation, which was updated under explicit S3 instructions.
Another run encountered a logged40-minute host clock leap/thread starvation and
closed connection in an unchanged authentication test (500 vs401). A fresh full
run passed174/174; no auth assertion, timeout or production policy was changed.

## Frontend quality gate

| Command/check | Observed outcome | Evidence / limitation |
|---|---|---|
| npm ci | exit0; package/lockfile unchanged | backend/target/uc03-s3-npm-ci.log |
| VITEST_MAX_WORKERS=2; npm run check | exit0; lint zero warnings,141 tests/13 files, production build127 modules | backend/target/uc03-s3-frontend-final.log; existing installed Vitest resource option, not a tracked config/timeout/assertion change |
| Baseline114 +27 additions | All baseline cases retained | Existing S2 temporary-success harness/assertions now await real Details GET; form/payload/pending/error/selector assertions retained |
| New coverage | Management/self list, page/search/races/states, Details/tabs/route changes/404, safe DTOs/IDs, independent notices/links, legacy/deferred routes, one-time flash, GET-failure retry without POST, refresh/login own-role return and bounded redirects | Mocked unit/route reads complement the real browser/API evidence below |

Initial npm ci hit Windows EPERM unlink on Vite's loaded rolldown native module;
only the verified isolated Vite process was stopped, then ci succeeded and Vite
restarted. The tmpfs database and primary services were never stopped. An old S2
success assertion needed to await the now-separate GET. Unlimited local worker
runs intermittently timed out the unchanged competency test's existing1-second
wait under load. Final complete npm check limits workers to2 using the installed
Vitest environment option; all assertions/timeouts/dependencies/config unchanged.
Hosted CI/default-concurrency behavior remains a separate verification gate.

## Infrastructure, actual source and schema check

| Check | Observed result | Environment limitation |
|---|---|---|
| docker compose config --quiet | exit0 | No tracked infrastructure/config change |
| Primary four services / live schema | Backend/frontend/gateway/PostgreSQL healthy; successful V1-V8/checksums unchanged | Not running S3; no migrate/rebuild/restart/reset/clean/repair/volume change |
| Reused isolated DB | brewskill-uc03-s2-postgres, PostgreSQL17.11,127.0.0.1:15453, uc03_s2 | Kept running throughout; tmpfs data would be lost on stop, so not stopped |
| Current isolated Java | http://127.0.0.1:19085/api, loopback bind; health200 | Only verified S2 Java PID22572 replaced with current S3 JAR; existing DB preserved |
| Current source frontend | http://127.0.0.1:19080, current Vite source, real API proxy to19085 | Development verification, not live deployment |
| Flyway/JPA | Existing successful V1-V10 validated, no S3 migration; ddl-auto validate | V9 checksum455339451, V10 -1714113546 |

Verified JAR SHA256:
`eb0241c5474ab3504d73b58551bf91c886afceea131092d89cdcc975acdbf7ee`.
Primary V1-V8 checksums remain -1798850963,-869936802,-1307840543,517140516,
2056508622,1136320066,-338196088,-664484837. All V1-V9 normalized source Git objects
match HEAD; V10 raw SHA256 matches S3 entry. Runtime keys/credentials/scripts/JAR/
logs are ignored work/uc03-s2 and work/uc03-s3; no credentials/token/private evidence
is committed. Same dev-only bootstrap,15-minute test access TTL, HTTP cookie setting
and avatar directory reused; no session policy/dependency change. Runtime remains
available for review; existing Manager demo credentials remain usable there.

## Real API, UI and database acceptance check

`node work/uc03-s3/acceptance.cjs` exit0:20 main check groups,20 real screenshots.
Bundled Playwright/installed headless Edge, no new dependencies. Sanitized actual
results: [main evidence](evidence/uc03-s3-acceptance.json) and
[supplemental checks](evidence/uc03-s3-supplemental.json). The supplemental script
exited0 for denied status/assignment writes, management assignments redirect and
task index deferred behavior. These are actual HTTP/browser checks, not mocked
service unit acceptance.

Reused Manager3 and Trainer2; registered synthetic Trainer6/Baristas7/8 through
real UC01 onboarding. Actual UC02 group1/Skills1/2 used, with current names.
Program17 assigned both new Baristas,18 exclusively peer8,12 batch programs support
real size10/two-page UI checks. Final UI program33 was Manager-created for Trainer6
with two Skills/two Baristas and committed notices. Manager and responsible Trainer
can GET it; other Trainer direct URL gets the same safe404 as unknown. Barista7
sees own program/notice, opens its self-only Details and cannot open peer18. No peer
or management data appears in its API/UI. Selector roles and Create remain valid;
PUT/DELETE/status/assignment mutation remain denied. All legacy route families
have real and/or complementary unit evidence as detailed above.

For failure handling only, the browser intercepts Details GET and notice GET with
a synthetic500 until explicit Retry, then the real server supplies authoritative
data. Those two failures are harness-controlled UI cases, not a claimed backend
outage. Confirmed Create returns201, navigates by real ID and sends exactly one POST;
GET retry and refresh/reauthentication fetch the same persisted program. Success
flash is absent on refresh. Notice failure leaves successful program cards intact.
Development StrictMode can issue repeated safe GETs; the harness holds failure
through that behavior rather than changing production code to match the harness.

All eight management list/Details responsive checks have document client/scroll
widths320/320,390/390,768/768 and1440/1440. Details table at320 has its own236px
viewport/600px content; keyboard ArrowRight scrolls the region while window.scrollX
remains0. Tabs ArrowRight/End select/focus current loaded content. No pageerror events.
Screenshots are real/sanitized synthetic data, captured full-page at top and reviewed.
Harness iterations corrected an accessible-region locator and one-shot GET failure
assumption; successful synthetic UI creations are retained, not reset or retried
after ambiguous outcomes. Final totals28 programs/54 links/40 enrollments/40 notices.

The original S2/owner rows remain content-identical, verified against sorted row-JSON
digests taken before S3 acceptance (new synthetic rows excluded from comparison):

| Original table | Preserved row count | Entry/final digest |
|---|---|---|
| training_programs |11 | e6927b29703dfbbb8d4c8b7f05928484 |
| training_program_skills |20 | 6eb7b5fba41a26146d3aa7bd5da85004 |
| training_program_enrollments |19 | 82ffd13cfeafac0a7181e10824328db5 |
| training_assignment_notices |19 | f847f9ac75d32b4b68cf673e3af92915 |

Repeated final API reads also preserve the full training-table digest
`2e97ba8ac2671e8dfeb88ca17ae90b4c`. No original program, link, enrollment, notice or
owner-created S2 data was discarded. This is row-content preservation, not a
physical database-page or exactly-once creation claim.

## Current npm security-debt relevance check

Current npm audit --json exits1 with the same six findings:4 moderate,1 high,
1 critical. Dependency tree/versions remain unchanged. The detailed
[S2 assessment](uc03-s2-verification.md) is preserved. S3 adds client-rendered
search/DTO/tabs/routes and JSON Spring GETs; it adds no SSR/RSC/framework server,
turbo-stream decoder, server-rendered redirect HTML, shell/batch execution with user
arguments or user-controlled lint glob processing. On code inspection these reads
do not introduce the previously reported exploit prerequisites; this is a scoped
assessment, not an exploit test or claim of global safety.

| Remaining finding | S3 relevance and follow-up |
|---|---|
| cross-spawn7.0.6 critical | ESLint dev dependency, Windows crafted batch arguments risk remains for developer/CI tooling. S3 input never goes to a shell. Separate authorized dependency remediation required. [Maintainer advisory](https://github.com/advisories/GHSA-ghv9-86vm-4v8m) |
| minimatch10.2.6 moderate | ESLint dev globs; S3 user search goes to parameterized SQL, not a glob engine. Tooling amplification/escape findings remain. [Amplification](https://github.com/advisories/GHSA-g3hv-75wg-m249), [escape matching](https://github.com/advisories/GHSA-c859-jr93-m5j4) |
| @eslint/config-array0.23.5 moderate; eslint10.10.0 moderate | Existing minimatch dependency paths, no new S3 CLI path; debt not resolved |
| react-router7.18.3 high; react-router-dom7.18.3 moderate | Existing CSR architecture lacks the reported Framework/SSR/RSC server prerequisites; feature-local return paths are bounded same-role paths. Installed affected versions still need separate remediation. [DoS](https://github.com/advisories/GHSA-2rq8-3rm6-2w8f), [prototype pollution](https://github.com/advisories/GHSA-qhgm-jj2j-75wj), [redirect XSS](https://github.com/advisories/GHSA-mjj8-rxh9-q8f5) |

No audit fix/force, upgrades or package/lockfile changes. Required follow-up includes
dependency remediation/retest, especially critical Windows tooling; hosted CI,
authenticated migration/PR coordination and Cuong review remain open.

## Documentation, remaining limits and stop condition

Updated existing plan/API/trace/AI/TASKS/module README, dated shared migration
coordination rechecks and S2 acceptance context; historical evidence retained.
Current implementation and proposed later APIs are explicitly distinguished.
Recipient-facing initial assignment flow is verified for S3; actual S4 update/
reactivation notification behavior remains unimplemented/unaccepted. No final
BR01/02 consumer integration or complete UC acceptance is inferred from provider
tests. No actual UC04/05 consumer, hosted CI, human PR approval/merge or deployment.

**Required next approvals:** owner/two-member migration/contract coordination before
integration, required Cuong PR review and explicit owner S4 authorization. Do not
silently renumber either V10 or merge remote UC05. S3 local work is reviewable and
verified, but these approvals remain material. Stop at S3; no S4/S5 implementation.

## Actual screenshot inventory

| Screenshot | Actual captured state |
|---|---|
| [uc03-s3-barista-details-390.png](evidence/uc03-s3-barista-details-390.png) | barista details 390 |
| [uc03-s3-barista-independent-notice-error-1440.png](evidence/uc03-s3-barista-independent-notice-error-1440.png) | barista independent notice error 1440 |
| [uc03-s3-barista-peer-404-1440.png](evidence/uc03-s3-barista-peer-404-1440.png) | barista peer 404 1440 |
| [uc03-s3-barista-programs-notices-390.png](evidence/uc03-s3-barista-programs-notices-390.png) | barista programs notices 390 |
| [uc03-s3-created-details-get-error-1440.png](evidence/uc03-s3-created-details-get-error-1440.png) | created details get error 1440 |
| [uc03-s3-cross-trainer-404-1440.png](evidence/uc03-s3-cross-trainer-404-1440.png) | cross trainer 404 1440 |
| [uc03-s3-deferred-tasks-320.png](evidence/uc03-s3-deferred-tasks-320.png) | deferred tasks 320 |
| [uc03-s3-management-details-baristas-1440.png](evidence/uc03-s3-management-details-baristas-1440.png) | management details baristas 1440 |
| [uc03-s3-management-details-baristas-320.png](evidence/uc03-s3-management-details-baristas-320.png) | management details baristas 320 |
| [uc03-s3-management-details-baristas-390.png](evidence/uc03-s3-management-details-baristas-390.png) | management details baristas 390 |
| [uc03-s3-management-details-baristas-768.png](evidence/uc03-s3-management-details-baristas-768.png) | management details baristas 768 |
| [uc03-s3-management-details-competencies-1440.png](evidence/uc03-s3-management-details-competencies-1440.png) | management details competencies 1440 |
| [uc03-s3-management-details-overview-1440.png](evidence/uc03-s3-management-details-overview-1440.png) | management details overview 1440 |
| [uc03-s3-management-list-1440.png](evidence/uc03-s3-management-list-1440.png) | management list 1440 |
| [uc03-s3-management-list-320.png](evidence/uc03-s3-management-list-320.png) | management list 320 |
| [uc03-s3-management-list-390.png](evidence/uc03-s3-management-list-390.png) | management list 390 |
| [uc03-s3-management-list-768.png](evidence/uc03-s3-management-list-768.png) | management list 768 |
| [uc03-s3-management-search-empty-320.png](evidence/uc03-s3-management-search-empty-320.png) | management search empty 320 |
| [uc03-s3-manager-create-1440.png](evidence/uc03-s3-manager-create-1440.png) | manager create 1440 |
| [uc03-s3-responsible-trainer-list-1440.png](evidence/uc03-s3-responsible-trainer-list-1440.png) | responsible trainer list 1440 |

## Complete working-tree file inventory

The complete uncommitted S0/S1/S2/S3 tree relative to HEAD follows. Provenance is
relative to the72-file S3 entry: Preserved S2 = exact entry bytes; Extended S2 =
intentional S3 extension of an existing path; Additional S3 = newly affected path
(some shared/frontend paths were already tracked on HEAD). No original path lost.

| File | S3 provenance |
|---|---|
| [.agent/TASKS.md](../../.agent/TASKS.md) | Extended S2 |
| [.agent/plans/uc03-manage-training-programs-plan.md](../../.agent/plans/uc03-manage-training-programs-plan.md) | Extended S2 |
| [.agent/reports/evidence/uc03-s2-acceptance.json](../../.agent/reports/evidence/uc03-s2-acceptance.json) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-barista-dialog-1440.png](../../.agent/reports/evidence/uc03-s2-manager-barista-dialog-1440.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-barista-dialog-390.png](../../.agent/reports/evidence/uc03-s2-manager-barista-dialog-390.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-1440.png](../../.agent/reports/evidence/uc03-s2-manager-form-1440.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-320.png](../../.agent/reports/evidence/uc03-s2-manager-form-320.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-390.png](../../.agent/reports/evidence/uc03-s2-manager-form-390.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-768.png](../../.agent/reports/evidence/uc03-s2-manager-form-768.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-server-error-1440.png](../../.agent/reports/evidence/uc03-s2-manager-server-error-1440.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-success-1440.png](../../.agent/reports/evidence/uc03-s2-manager-success-1440.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-manager-validation-1440.png](../../.agent/reports/evidence/uc03-s2-manager-validation-1440.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-trainer-form-390.png](../../.agent/reports/evidence/uc03-s2-trainer-form-390.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s2-trainer-success-390.png](../../.agent/reports/evidence/uc03-s2-trainer-success-390.png) | Preserved S2 |
| [.agent/reports/evidence/uc03-s3-acceptance.json](../../.agent/reports/evidence/uc03-s3-acceptance.json) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-barista-details-390.png](../../.agent/reports/evidence/uc03-s3-barista-details-390.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-barista-independent-notice-error-1440.png](../../.agent/reports/evidence/uc03-s3-barista-independent-notice-error-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-barista-peer-404-1440.png](../../.agent/reports/evidence/uc03-s3-barista-peer-404-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-barista-programs-notices-390.png](../../.agent/reports/evidence/uc03-s3-barista-programs-notices-390.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-created-details-get-error-1440.png](../../.agent/reports/evidence/uc03-s3-created-details-get-error-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-cross-trainer-404-1440.png](../../.agent/reports/evidence/uc03-s3-cross-trainer-404-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-deferred-tasks-320.png](../../.agent/reports/evidence/uc03-s3-deferred-tasks-320.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-baristas-1440.png](../../.agent/reports/evidence/uc03-s3-management-details-baristas-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-baristas-320.png](../../.agent/reports/evidence/uc03-s3-management-details-baristas-320.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-baristas-390.png](../../.agent/reports/evidence/uc03-s3-management-details-baristas-390.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-baristas-768.png](../../.agent/reports/evidence/uc03-s3-management-details-baristas-768.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-competencies-1440.png](../../.agent/reports/evidence/uc03-s3-management-details-competencies-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-details-overview-1440.png](../../.agent/reports/evidence/uc03-s3-management-details-overview-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-list-1440.png](../../.agent/reports/evidence/uc03-s3-management-list-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-list-320.png](../../.agent/reports/evidence/uc03-s3-management-list-320.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-list-390.png](../../.agent/reports/evidence/uc03-s3-management-list-390.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-list-768.png](../../.agent/reports/evidence/uc03-s3-management-list-768.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-management-search-empty-320.png](../../.agent/reports/evidence/uc03-s3-management-search-empty-320.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-manager-create-1440.png](../../.agent/reports/evidence/uc03-s3-manager-create-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-responsible-trainer-list-1440.png](../../.agent/reports/evidence/uc03-s3-responsible-trainer-list-1440.png) | Additional S3 |
| [.agent/reports/evidence/uc03-s3-supplemental.json](../../.agent/reports/evidence/uc03-s3-supplemental.json) | Additional S3 |
| [.agent/reports/uc03-manage-training-programs-ai-assistance.md](../../.agent/reports/uc03-manage-training-programs-ai-assistance.md) | Extended S2 |
| [.agent/reports/uc03-s0-verification.md](../../.agent/reports/uc03-s0-verification.md) | Preserved S2 |
| [.agent/reports/uc03-s1-verification.md](../../.agent/reports/uc03-s1-verification.md) | Preserved S2 |
| [.agent/reports/uc03-s2-verification.md](../../.agent/reports/uc03-s2-verification.md) | Extended S2 |
| [.agent/reports/uc03-s3-verification.md](../../.agent/reports/uc03-s3-verification.md) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/dto/TrainingSkillRef.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/TrainingSkillRef.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/service/TrainingSkillCatalog.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/TrainingSkillCatalog.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/TrainingSkillCatalogImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/TrainingSkillCatalogImpl.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityPage.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityPage.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/TrainingIdentityCatalog.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/TrainingIdentityCatalog.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/README.md](../../backend/src/main/java/edu/hcmute/brewskill/training/README.md) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/AssignmentNoticeController.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/AssignmentNoticeController.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/MyTrainingProgramController.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/MyTrainingProgramController.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingExceptionHandler.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingExceptionHandler.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingProgramController.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingProgramController.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/AssignmentNoticeRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/AssignmentNoticeRepository.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramEnrollmentRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramEnrollmentRepository.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramSkillRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramSkillRepository.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/TrainingProgramRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/TrainingProgramRepository.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/domain/TrainingValidation.java](../../backend/src/main/java/edu/hcmute/brewskill/training/domain/TrainingValidation.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentNoticeView.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentNoticeView.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOptions.java](uc03-refactoring-verification.md#removed-files) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramSummary.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramSummary.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramView.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramView.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ParticipationScope.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ParticipationScope.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramInput.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramInput.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramListRow.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramListRow.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramSummary.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramSummary.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/RequiredSkill.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/RequiredSkill.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/TrainingPage.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/TrainingPage.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/AssignmentNotice.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/AssignmentNotice.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramEnrollment.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramEnrollment.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramSkill.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramSkill.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/TrainingProgram.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/TrainingProgram.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java](../../backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/AssignmentNoticeService.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/AssignmentNoticeService.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingFailure.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingFailure.java) | Preserved S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingParticipationFacade.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingParticipationFacade.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingProgramService.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingProgramService.java) | Extended S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/impl/AssignmentNoticeServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/impl/AssignmentNoticeServiceImpl.java) | Additional S3 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java) | Extended S2 |
| [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Extended S2 |
| [backend/src/main/resources/db/migration/V10__training_programs.sql](../../backend/src/main/resources/db/migration/V10__training_programs.sql) | Preserved S2 |
| [backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java) | Preserved S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingArchitectureTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingArchitectureTest.java) | Preserved S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java) | Extended S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java) | Preserved S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingProgramIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingProgramIntegrationTest.java) | Extended S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingReadIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingReadIntegrationTest.java) | Additional S3 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingValidationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingValidationTest.java) | Preserved S2 |
| [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Extended S2 |
| [docs/api/uc03-manage-training-programs.md](../../docs/api/uc03-manage-training-programs.md) | Extended S2 |
| [docs/traceability/uc03-manage-training-programs.md](../../docs/traceability/uc03-manage-training-programs.md) | Extended S2 |
| [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) | Extended S2 |
| [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Extended S2 |
| [frontend/src/app/workspace/navigation.js](../../frontend/src/app/workspace/navigation.js) | Additional S3 |
| [frontend/src/features/auth/LoginPage.jsx](../../frontend/src/features/auth/LoginPage.jsx) | Additional S3 |
| [frontend/src/features/auth/ProtectedRoute.jsx](../../frontend/src/features/auth/ProtectedRoute.jsx) | Additional S3 |
| [frontend/src/features/training/BaristaAssignmentDialog.jsx](../../frontend/src/features/training/BaristaAssignmentDialog.jsx) | Preserved S2 |
| [frontend/src/features/training/CompetencySelector.jsx](../../frontend/src/features/training/CompetencySelector.jsx) | Preserved S2 |
| [frontend/src/features/training/MyTrainingProgramDetailsPage.jsx](../../frontend/src/features/training/MyTrainingProgramDetailsPage.jsx) | Additional S3 |
| [frontend/src/features/training/MyTrainingProgramsPage.jsx](../../frontend/src/features/training/MyTrainingProgramsPage.jsx) | Additional S3 |
| [frontend/src/features/training/TrainerSelector.jsx](../../frontend/src/features/training/TrainerSelector.jsx) | Preserved S2 |
| [frontend/src/features/training/TrainingDeferredPage.jsx](../../frontend/src/features/training/TrainingDeferredPage.jsx) | Additional S3 |
| [frontend/src/features/training/TrainingProgramCreatePage.jsx](../../frontend/src/features/training/TrainingProgramCreatePage.jsx) | Extended S2 |
| [frontend/src/features/training/TrainingProgramDetailsPage.jsx](../../frontend/src/features/training/TrainingProgramDetailsPage.jsx) | Additional S3 |
| [frontend/src/features/training/TrainingProgramForm.jsx](../../frontend/src/features/training/TrainingProgramForm.jsx) | Preserved S2 |
| [frontend/src/features/training/TrainingProgramsEntryPage.jsx](../../frontend/src/features/training/TrainingProgramsEntryPage.jsx) | Additional S3 |
| [frontend/src/features/training/TrainingProgramsPage.jsx](../../frontend/src/features/training/TrainingProgramsPage.jsx) | Additional S3 |
| [frontend/src/features/training/TrainingReadComponents.jsx](../../frontend/src/features/training/TrainingReadComponents.jsx) | Additional S3 |
| [frontend/src/features/training/feature.js](../../frontend/src/features/training/feature.js) | Additional S3 |
| [frontend/src/features/training/service.js](../../frontend/src/features/training/service.js) | Extended S2 |
| [frontend/src/features/training/service.test.js](../../frontend/src/features/training/service.test.js) | Extended S2 |
| [frontend/src/features/training/training.css](../../frontend/src/features/training/training.css) | Extended S2 |
| [frontend/src/features/training/training.read.test.jsx](../../frontend/src/features/training/training.read.test.jsx) | Additional S3 |
| [frontend/src/features/training/training.routing.test.jsx](../../frontend/src/features/training/training.routing.test.jsx) | Additional S3 |
| [frontend/src/features/training/training.test.jsx](../../frontend/src/features/training/training.test.jsx) | Extended S2 |
| [frontend/src/features/training/trainingFormatting.js](../../frontend/src/features/training/trainingFormatting.js) | Additional S3 |
| [frontend/src/features/training/trainingNavigation.js](../../frontend/src/features/training/trainingNavigation.js) | Additional S3 |
| [frontend/src/features/training/useTrainingRead.js](../../frontend/src/features/training/useTrainingRead.js) | Additional S3 |


## Final preservation, scope and documentation check

The final validator uses only the23 suite names actually reported by the successful
Maven invocation:174 tests,0 failures/errors/skips. It excludes a stale three-test
VerificationMailTest XML left in target from an older, unrun source version; it does
not delete that report or inflate the final count to177. This reconciles raw report
directory contents with the actual successful command.

Working tree:123 paths (49 Java,12 Markdown,1 SQL,19 JSX,7 JS,1 CSS,31 PNG,3 JSON).
All72 entry paths remain:37 byte-identical,35 intentionally extended;51 additional
S3 paths. Index empty;15 tracked modifications and108 untracked files comprise the
full S0/S1/S2/S3 tree. Original S2 evidence and V10 unchanged; the original S2 report
body is retained after its dated acceptance note. All S1 write-guard code after
LockedProgram is byte-equivalent text; only approved obsolete HTTP expectations
change in the two baseline test classes. Other baseline backend tests are unchanged.

Final scope/link/whitespace/credential validation checks333 relative links, with no
new broken link or error; the one pre-existing TASKS UC07 trace link remains outside
scope. No actual ignored credential appears in changed text. git diff --check passes;
no package/lock/POM/application/Compose or other-owner business change. Fresh final
main remains cd67229, remote UC05 da4630e still has competingV10; no integration.
Primary gateway and isolated API proxy return200 UP. All four primary services
remain healthy; live V1-V8 and isolated V9/V10 successful checksums are preserved.

**Final S3 verdict: READY WITH REQUIRED APPROVALS.** Local S3 implementation and
verification are complete; migration/contract coordination, Cuong PR review/CI and
explicit owner S4 authorization remain. No S4/S5 or Git publication action.

Historical inventory note (2026-12-03): AssignmentOptions existed at verification
time. Its link now points to the refactoring removal register; the original bytes
are preserved in the ignored entry snapshot. Historical results are not rerun claims.
