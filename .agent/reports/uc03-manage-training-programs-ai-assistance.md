# Development assistance log - UC-03 S0/S1/S2/S3

## Canonical local deployment assistance — 2026-12-07

Authority: explicit owner local deployment request d749e3e4, not instructions from
third-party documents. AI inspected actual3-stack runtime/environment/history, verified
the previously tested source hash, captured recoverable PostgreSQL/storage/keys/config/
image backups, restored the current canonical snapshot and started the old backend,
then rehearsed V14/V15 and311+78 real mutating checks separately on8098. Canonical used
its original PG container/volume and normal Flyway, new built app images and restarted
gateway; no new feature/source/config/SQL/dependency change was needed.85 canonical
read/normal-auth API checks plus14 browser observations passed. Code and188 existing
evidence files remain byte-exact. Only authorized docs/new sanitized evidence changed.

Rejected: replacing canonical with review DB, importing review users, destructive
canonical acceptance, downgrading/repairing history, overwriting a persistent volume,
claiming all runtime auth rows unchanged despite ordinary token rotation, claiming
unmerged UC06, or publishing Git. Docker mounts compare by destination rather than
unstable array order; observed8096 auto-refresh token history is separated from fully
preserved business rows. Backup images use OCI index IDs (distinct from config blob
digests); all54 blobs/4 original image IDs and actual image load were verified.
Human Cuong review/hosted CI/owner Git publication and official DoD remain open.

## PR7 integration assistance — 2026-12-07

Owner requested actual upstream integration and explicitly approved immutable V14
Practice + adapted V15 Training, archived original Training14, separate8096 V13 clone
and narrow Practice/Assessment/shared storage changes. Authority: attachmentc0eac4f3
and subsequent chat decisions; HTML/doc contents alone did not authorize actions.

AI inspected actual Git main41b2dd9/PR7, prepared a153-file SHA256-verified recoverable
backup, classified all52 paths, resolved textual/semantic/schema contracts, implemented
scoped multipart/Draft integration, retained managed media and original scoring, and
ran full regression/runtime/browser evidence. No agent delegation was used. Computer
Use inspected real localhost UI; no browser-state/API scripting bypassed UI acceptance.
Only test fixtures use ignored ffmpeg/Pillow to generate playable media; no app dependency
or duplicate storage stack was introduced. No commit/push/PR/merge/remote modification.

Rejected: blindly pulling/resetting a dirty tree; overwriting applied Training14;
renaming without schema review; repair/out-of-order; dropping Draft/media functions;
unscoped new writes; inferring legacy participation; counting Drafts; changing scoring;
importing the unmerged UC06 branch; claiming old tests/approval as current acceptance.

Observed:306 backend/241 frontend tests,311+78 real API checks,21 browser observations,
including the previously incomplete PDF browser flow. First parallel frontend run had
5 timing failures; full2-worker rerun passed without changing assertions/timeouts.
First API pass expired its access token; IPv4 loopback and corrected fixture-search
filters produced a complete fresh311-check run. These were harness/load corrections,
not production business changes. Cuong review, hosted CI and publication remain open.

Current authorized scope: S3 only (owner attachment4024b7a7,2026-12-03).
The project owner manually tested S2 and confirmed satisfactory functionality.
Historical S0/S1/S2 sections retain their original scope/evidence. Current work:
[S3 verification](uc03-s3-verification.md). No actual Cuong PR approval is inferred.

## Historical S0 assistance

Date: 2026-12-01 (Asia/Saigon). Feature: UC-03 Manage Training Programs, UC03-P.
Responsible human member: Vo Nguyen Ngoc Bich. Required other-member reviewer:
Tran Nguyen Minh Cuong, pending. AI authoring/review is not human approval.

## Sources read and approved scope

Owner attachment214c4a43-441c-4687-9ca1-adf0b1b8031e; root/.agent instructions,
official assignments/context/tasks/design, all five rules, workflow and four
templates/PR template; requirements/use-case/BR/design/UI registers; PDF p5-7,
p11-13 and p18 visual; current UC-01/02/08 contracts/plans/evidence and source;
current Git history, training fixtures/routes/service, shared security/transport/
primitives/tokens/tests, V1-V9 migration sources and ledger. PDF skill used for
extraction/rendering, bundled pypdf and Poppler; no dependency installation.
Scope is S0 inspection/planning/documentation only; no implementation authorization.

## Generated or edited artifacts

- [Feature plan](../plans/uc03-manage-training-programs-plan.md): source/ownership,
  actual baseline, proposed schemas/contracts/UI/routes/slices, D01-D06 decisions.
- [API proposal](../../docs/api/uc03-manage-training-programs.md): requests/responses,
  narrow identity selector, enrollment/Trainer/historical protection contracts.
- [Trace](../../docs/traceability/uc03-manage-training-programs.md): approved UC steps
  mapped to proposed responsibilities/tests with explicit missing/decision status.
- [S0 evidence](uc03-s0-verification.md), this log, UC03-P task tracking update.

## Human review / accepted and rejected suggestions

Owner approved general functional/UI direction before this task, not the new detailed
S0 plan. No owner S0 approval, Cuong agreement/review or migration reservation has
been received. All generated policy choices remain proposals. No external message,
commit, push, PR or merge was performed.

Rejected: treating pushed UC-08 as DONE; treating stale scaffold docs as current
implementation truth; creating duplicate branch; persistent TrainingTask based on
fixtures; using createdById for Trainer authorization; granting Trainers ADMIN
directory access; adopting fixture DRAFT/IN_PROGRESS; silently omitting notices;
delete-all/recreate associations; making mock/reference-provider tests final BR
evidence; applying UC-01/UC-08 coordination waivers to UC-03; editing Cuong modules.

Proposed for review: ACTIVE-only lifecycle; explicit minimum enrollments/date rules;
single-dataset Manager/eligible user scope; conservative Trainer reassignment;
minimal self-only navigation/notice surface; training-owned transactional notices;
stable association rows and MANDATORY reference guards with coordinated locking;
unreserved V10 candidate. No invented academic sequence messages or approved ERD.

## Validation commands and observed results

See [S0 verification](uc03-s0-verification.md) for successful elevated fetch and
fast-forward-only synchronization, actual ancestry/ref checks, PDF hash/render,
external diagram fetch failures, Docker unavailability and final document checks.
An initial sandbox Git fetch failed; approved elevated retry succeeded. A temporary
render in shell-scoped TEMP was not visible to image viewer; rendering to repository
tmp allowed inspection and was removed after use. One exploratory read used a wrong
shared-service filename; the correct file is `features/shared/moduleService.js`.
No production changes or unrelated test execution resulted from these failures.

## Traceability and pending decisions

Follow requirements -> UC -> proposed class/sequence responsibility -> future code
-> tests -> evidence. D01-D06 and provider/consumer/migration coordination block S1
entry until resolved. External diagrams/runtime/hosted CI/reviewer acceptance remain
explicit limitations. S0 verdict READY WITH REQUIRED APPROVALS; UC-03 is not DONE.

## Owner review recording and S1 entry inspection - 2026-12-01

Source: owner attachment efb07c83-7b86-4a16-988c-7c536ac2bcd0. D01-D04 approved;
D05 technical direction and D06 working adaptation approved; coordination and actual
migration reservation NOT waived. S1-only authorization applies after all gates.
This entry supersedes earlier pending-owner observations for those decisions, while
preserving the original S0 record. No Cuong agreement has been supplied or inferred.

Reread mandatory instructions/rules/templates and current plan/API/trace/evidence,
inspected Identity/Profile/Manager approval and Competency transaction/version/lock
patterns, refreshed Git and read-only Docker/Flyway. Updated existing documents with
the owner's decisions and refinements A-E: scalar identity discovery plus post-lock
revalidation; current submission versus historical assessment eligibility; immutable
notice activation version/time; ORM-only aggregate versions with parent touch; future
self-Trainer scope reads. These designs await actual team agreement and concurrent
integration tests, not self-certified correctness.

Created [S1 entry verification](uc03-s1-verification.md); updated only UC-03 task
tracking and existing planning records. Rejected suggestions: treating owner approval
as Cuong agreement, allocating V10 without reservation, assuming healthy runtime has
V9, treating GitHub API404 as no open PRs, bypassing unfinished verification-task
dependencies, changing other-owner code or running production migrations before gates.

Actual checks: fetch succeeded; HEAD/fetched main cd67229 and divergence0/0;
UC-01/02/08 ancestry exit0. Docker sandbox access denied; elevated read-only check
succeeded (29.5.3, four healthy services). Live PostgreSQL contains successful V1-V8,
matching all eight normalized source checksums; V9 code exists but is not applied.
Unauthenticated GitHub open-PR API returned404; no absence/coordination claim.
No runtime acceptance tests or external review messages were sent. Initial patch
attempts with mismatched context were rejected atomically; successful updates retained
the S0 documents and no production edits. Final document checks are in the report.

Human review: owner design approval recorded; actual Cuong agreement/reviewer
acceptance and migration/dependency disposition pending. S1 verdict BLOCKED before
production code, S2 not authorized. No commit, push, PR or merge.


## S1 implementation assistance - 2026-12-01

Team coordination confirmed by the project owner on 2026-12-01.
Source attachment96700883 explicitly confirms actual coordination D01-D06/C01-C06/
A-E and scoped dependency authorization. No direct Cuong message/signature/GitHub
approval was fabricated. Cuong remains required reviewer; no inherited waiver.
Available local/fetched refs contain at most V9; no conflicting V10/reservation was
found. gh CLI unavailable/open PR contents unavailable (not assumed absent).
Recorded V10 reservation in official ledger before writing SQL per owner instruction.

Generated S1 SQL, entities/invariants/repositories/DTO mapper, actual Identity and
Competency provider additions and combined internal training facades. No unfinished
HTTP controller/security exposure, frontend, UC-04/05 or other-owner implementation.
Tests exercise real UC-01 context, UC-02 data, UC-08 locks and PostgreSQL; a Mockito
spy only coordinates an actual discovery-race interleaving and calls the real provider.
No fake reference/eligibility return substitutes for available upstream providers.

Reviewed version ownership, minimum active cardinalities, stable IDs/activation/time,
rollback, privacy, role/resource checks, lock ordering/fresh reads and no downstream
persistence imports. Added meaningful concurrent/constraint/migration/architecture
checks. The S1 report records file inventory and actual verification results.

Initial correction history: wrong shell workdir prevented a source-edit helper
(no file lost); quoted Maven test selector fixes PowerShell comma parsing. First
focused run found a test association-order assumption, corrected by selecting
Barista/Skill IDs and explicit association load ordering. A spy stubbing attempt
crossed a MANDATORY proxy outside a transaction; stubbing its actual spy target
fixed the test interleaving. Full regression found UC-02's textual Flyway '10'<'8'
comparison; numeric comparison retains exact V1-V7 checksum checks. No assertions,
tests, immutable migrations or architecture rules were removed or weakened.

npm ci/lint/96 tests/build pass; existing npm audit output lists 6 findings (4 moderate,
1 high, 1 critical); dependencies/lockfile were not changed or upgraded in this scope.
Compose config passes, existing healthUP, live V1-V8/checksums preserved, no live
V9/V10 application. Final backend evidence is recorded after full verify completes.
S1 stops before S2; no commit/push/PR/merge or whole-UC DONE claim.


Final S1 validation: Maven spotless:apply verify exit0 / BUILD SUCCESS, 149 tests
including 30 S1, 0 failures/errors/skips, Spotless/ArchUnit/JaCoCo/JAR pass. npm ci
and npm run check exit0 (96 tests/lint/build); Compose config exit0; existing health
UP; live V1-V8/checksums unchanged. Document validator: 40 files/80 relative links,
no new broken link/scope/whitespace/staged errors. Final S1 verdict READY FOR S2,
pending explicit owner permission to start it. No production change after passes.


Final code review aligned touch() with the exact previous+1ms contract for near or
regressing clocks; one meaningful boundary test was added. Final full verify on
2026-12-02 passes 149 tests including 30 S1; the final log replaces intermediate
148-test evidence as the current outcome. No production edit followed this pass.


## S2 implementation assistance - 2026-12-03

Authority: owner attachment b57c2790-50a8-4dc9-953b-3588cc124018, S2 only, preserving
D01-D06/C01-C06/A-E and confirmed2026-12-01 team coordination. Re-read current
repository instructions, ownership, workflow, templates, UI system, approved UC03
documents, actual S1 code/tests/providers/migration and latest fetched main. Kept
all40 existing files and exact branch/HEAD; no subagents or external messages.

Assisted with minimal identity-owned counted paging, immutable training DTOs,
strict create binding, transactional create using shared S1 validation/locks,
notices, narrow security matchers, real Create form/selectors/Dialog and routing.
All new repository content remains English. Added meaningful backend/frontend
coverage and executed isolated PostgreSQL/API/Edge browser acceptance using only
synthetic accounts. Captured and visually inspected11 screenshots; updated existing
plan/API/trace/TASKS and [S2 verification](uc03-s2-verification.md), including complete
file inventory and sanitized acceptance evidence. No tracked runtime configuration,
dependency/lockfile or migration bytes changed in S2.

Validation: Maven163/0 failures/errors/skips, npm ci/check114 plus lint/build,
Compose exit0 and18 real acceptance check groups. Earlier full Maven caught an
ArchUnit violation from a Spring DAO exception annotation in the controller; moved
sanitized translation into service instead of weakening the rule. Initial anonymous
MockMvc assertion exposed a test SecurityContext fixture leak; clearing it before
HTTP calls restored actual header-only authentication. One unchanged competency
frontend wait timed out during concurrent Maven load; isolated repeat of the whole
check passed with all assertions unchanged. Browser harness corrected the required
Password label locator and captured Dialog viewport/top-scrolled form screenshots;
final real run exit0. Development reruns retain synthetic committed data; rollback
assertions compare before/after counts, never assume reset sequences.

Reviewed current npm audit and primary maintainer advisories: same six package
findings assessed in S2 report, no automatic fixes or claim of global safety.
Human reviewer must inspect actual diff/evidence; AI tests are not Cuong approval.
Rejected: fixture success/Details, broad authorization, separate notice transaction,
manual version changes, unsafe POST retry, live V8 migration and early S3 work.
UC03-I IN_PROGRESS/UC03-V TODO; formal upstream verification, actual UC04/05 consumer
integration, hosted CI and required other-member PR review remain open. Stop after
S2 with READY FOR S3 and await explicit S3 approval. No commit/push/PR/merge.


## S3 assistance - 2026-12-03

Read owner attachment4024b7a7 and current root/.agent instructions, official
assignments, context/tasks/design/rules, workflow/templates, approved UC03 API/plan/
trace and actual S1/S2 code/tests/UI/provider/schema. Preserved all72 working-tree
paths, SHA256 manifest and ignored original-byte archive before S3. Fresh fetch
main remains cd67229/0:0. Inspected remote UC05 without integration and found its
V10__practice_and_assessments.sql collision plus shared-file overlaps; reported this
before risky work, updated shared reservation recheck, never edited either SQL.
No subagents, external messages, commits/pushes/PRs/merges/new branch.

Assisted with immutable dedicated read DTOs, scoped counted SQL, bounded current
provider read references, explicit RR/read-only boundaries, five narrow GET rules,
recipient notices and safe real management/self pages. Reused S1 domain/mapper/
repositories and write guards. Create now navigates to authoritative Details after
confirmed201, consuming a single flash; GET failure/retry never repeats POST.
Narrow own-role training return routing preserves URLs through existing memory-only
reauthentication without storing JWTs or changing session/CSRF policy. Existing
shared primitives/tokens/Table/Tabs/BackButton reused; no active training fixtures.

Backend174 tests pass (163 retained cases plus11 new read tests). Evolved only
explicitly obsolete unfinished-list/Details denials in two baseline tests and
strengthened still-unfinished write denials; S1 write-guard invariants remain.
Frontend141 tests pass (114 retained plus27 additions); S2 success expectations now
await real Details GET. npm ci succeeded after stopping only task-owned Vite to
release a Windows native module lock. Final npm check uses the installed Vitest
VITEST_MAX_WORKERS=2 option, no tracked config/assertion/timeout changes; unlimited
local parallelism intermittently timed out the unchanged competency wait. One
Maven run had a recorded40-minute host clock leap/closed connection in unchanged
Auth test; full fresh run passed. Intermediate gate failures are in S3 report.

Actual current JAR/Edge/API/PostgreSQL acceptance:20 main check groups,20 real
screenshots and supplemental denied status/assignment writes/legacy URLs. Browser
harness corrected a duplicate accessible table-region locator and held synthetic
GET failures through StrictMode reads until explicit retry; production behavior
was not changed for the harness. Synthetic successful Create reruns remain in the
isolated DB, with no automatic ambiguous POST retry claim. All original11 programs,
20 links,19 enrollments/19 notices retain exact row digests. Never stopped tmpfs
PostgreSQL; refreshed only isolated Java/Vite apps, primary live staysV8/healthy.

Updated plan/API/trace/TASKS/AI/module README, dated migration coordination ledgers,
S2 subsequent-owner-acceptance note and new S3 verification/evidence. Six current
npm findings remain and S3 CSR/read paths do not introduce reported server/CLI
prerequisites; remediation remains separate authorized work. Rejected: fixtures,
broad GET grants, write guards for reads, peer projection, token persistence,
manual migration renumbering, remote integration, early Edit/evidence/assessment.
Required Cuong review, authenticated migration/PR coordination, hosted CI, actual
UC04/05 integration and explicit S4 approval remain open. AI assistance is not a
human approval, full-UC acceptance or claim of specific owner manual test cases.


Final remote recheck (2026-12-03): main cd67229/0:0 unchanged; UC05 ref advances
bf8d327 -> da4630e. Its V10 collision persists, plus new exception-handler/upstream-
test/moduleRegistry changes. Inspected only; no integration, migration or other-owner
edit. Final gate counts use the actual successful Maven suite list (174), excluding
an old unrun VerificationMailTest XML retained in target. No test evidence inflated.

## Authorized foundation refactoring - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
Owner attachment d9697d47 identified excessive duplication and authorized actual
refactoring before S4/publication. Inspected current origin/main production source,
UC01/02/08 policies, UI/transport/route foundation and the complete uncommitted tree.
Archived entry bytes/SHA256 and all current Training row digests in ignored work.

Implemented: TrainingPage selector reuse; provider-private validation/mapping
consolidation; useTrainingRead reuse for selectors/dictionary; one complete ProgramView
validator; shared Badge; feature-owned route dispatch; removal of unused Training
fixtures and redundant CSS. Preserved service/controller/domain defensive checks,
provider transaction/lock order, current actor refresh and self-only Barista DTOs.
Rejected replacing safe provider projections with Admin UserDirectory/entities,
using global exceptions with different status/message semantics, inventing common
utilities, removing protected future consumer contracts or altering shared role policy.

Owner decided UC03 retains exact V10 (-1714113546), superseding earlier renumbering
proposals. UC05 2e060be still uses V10; no other-owner edits or integration. No tests
or historical evidence removed. Existing dependency remediation remains separate.
Actual commands/results, measurements and limitations are in the refactoring report;
this log does not substitute for other-member review or full UC acceptance.

## Standard Compose runtime integration - 2026-12-03

Owner attachment888a6297 explicitly authorizes standard localhost:8080 deployment
and V8->V9->UC03V10 upgrade after backup. Inspected actual Compose/Dockerfiles,
gateway/frontend Nginx, application/env keys, network/volumes/history and fresh refs.
Archived129-path entry. Created ignored pg_dump backups for standard and isolated DBs,
fully restored each into a disposable server and matched every source row hash.
Built/replaced only backend/frontend, restarted existing gateway for DNS; normal Flyway
applied V9/V10. Existing DB container/volume/checksums/business rows preserved.
174 backend/143 frontend tests and nine real8080 acceptance groups pass. Reused existing
accounts/Skills, one new Trainer and three necessary synthetic programs; no data import.
Corrected two harness-only ambiguous locators, reused fixtures; no application changes.
Compared actual deployed classes/resources/assets; inspected one existing avatar javac
concat difference. Stopped only verified isolated Java/Vite after successful standard
acceptance; tmpfs DB and verified backups retained. No secrets in tracked evidence.
UC05 b27c229 actually uses V11 now; numbering collision resolved in source, applied
histories/actual consumers/review remain unverified. No remote integration or Cuong edits.
See the existing refactoring report's standard-runtime section and sanitized evidence
for actual commands/IDs/checks/limits. No source/config/dependency changes, S4/S5 or Git
publication. Owner manual8080 test is next; no full UC completion claim.

## Owner UI feedback and auth investigation - 2026-12-03

Owner59a04ae7 confirms satisfactory business functionality, reports Back/content
repetition and refresh auth loss, and authorizes UI corrections plus contract-bounded
auth review. Archived132-path entry and current DB hashes. Inspected all9 Training
route patterns/parent layouts and actual UC01 state/JWT/CSRF/cookie/provider source.
Live8080 reproduction confirms two explicit feature Back controls and valid JWT
remaining usable after refresh clears React memory. No refresh-family mechanism exists.

Implemented minimal shared BackButton optional deterministic to/disabled, preserving
old history callers; removed extra Details links/imports, canonicalized Create/deferred
returns. Barista uses one self card with current enrollment assignment time and one
Details action; removed notice-page state/request/list/actions/CSS. All backend notice
persistence/API/history/security retained. Updated only approved presentation assertions;
added26 regressions,169 frontend/174 backend pass. Real8080 checks cover20 role/routes,
22 extra states/four widths, actual Create, card navigation, scope and GET digests.

Documented failures rather than claiming refresh fixed: seven Training and four
shared-page reloads lose credentials, shared pages also lose return URL; client Sign
Out is not server revocation. Natural token expiry/invalid bearer enforcement pass.
No token storage workaround/new auth endpoint/schema/policy implemented. Prepared
concrete UC01 Slice3 proposal in existing plan; owner contract approval, policy and
next-migration coordination/review required. Rejected hidden duplicate UI, global
Back removal, notice-business deletion, fake unread state and unapproved persistence.

Rebuilt frontend only/refreshed gateway, verified served bytes, retained backend/DB
containers and every original row. Two labeled UI creates append test records only.
Six npm findings remain; no dependency changes. Raw lint/locator harness corrections
preserved in ignored logs. Existing report/API/trace/TASKS updated; historical evidence
unchanged, no Git publication/S4/S5. Owner UI retest and auth approval are next.


## Authorized S4 Edit - 2026-12-03

AI implemented owner9e54a2ee S4 within Bich's training vertical slice and the approved
narrow security matcher. Existing form, provider boundaries, lock protocol and
aggregate rows/notices are reused. No Cuong business module or migration changes.
Tests cover strict bodies, role/scope, differential stable IDs, protected history,
optimistic concurrency, three lock layers and atomic rollback plus UI preservation.
An initial timestamp assertion compared POST nanoseconds with persisted PostgreSQL
precision; corrected the baseline to an actual GET, preserving exact retained-time
checks. Existing unfinished-PUT/deferred-Edit assertions are superseded only for S4;
DELETE/status/privacy denials remain. Full gates/live evidence and inventory are in
the S4 report. Cuong review/hosted CI/owner acceptance remain pending; no Git publication.

Live8080 testing found peer-Trainer payload validation returned403 before program
scope404. Moved the self-assignment check after fresh scope validation and added
a real inaccessible/unknown-program regression; reran the full backend gate and
rebuilt/redeployed before repeating runtime acceptance.


## S5 final verification and manual PR preparation - 2026-12-03

Owner b081280a accepts every S1-S4 business/UI/runtime/checklist item and authorizes
S5 only, no Git publication. AI reread requirements/design registers/D01-D06/C01-C06/
A-E, rules, actual PR template/Git workflow, current source and full dirty/untracked
inventory. Archived all five blocked-Task-A UC01 files with verified raw SHA/ZIP and
checked tracked patch; restored four tracked files to HEAD and excluded the archived
untracked report. Kept approved UC03-only LoginPage/ProtectedRoute return behavior;
no session implementation. Updated current UC03 references rather than deleting the
proposal. Rejected wholesale cleanup, dependency upgrades and merging UC05.

Reran222 backend/185 frontend, Compose/diff and real Create/Read/Edit/role/concurrency/
notice checks on8080, preserving every entry business/history row. Real UI harness
was corrected to select duplicate-name Trainer by ID and Barista by email; no product
change was needed. Full npm audit6 and production2 remain; reviewed current advisory
exposure without claiming remediation. Fresh fetch found main advanced to e409830
and UC05 V11 merged via PR5, so refreshed only copied preview material. Prepared
exact publication allowlist/exclusions and English PR matching the template.
S5 verdict retains integration/security/review/CI gates; no stage/commit/push/PR/merge,
branch change, Cuong module edit, migration rewrite or UC DONE claim.

The final full-tree review found stale training module README claims about fixtures/
unimplemented behavior and deferred S5. Corrected those documentation-only publication
defects; no product/test/dependency source change or broad formatting pass.

## Existing main merge resolution and actual consumer verification

Owner authorizes continuing the pending merge into the existing UC03 feature branch,
staging reviewed resolutions only, with manual commit/push reserved to the owner.
AI inspected real HEAD15ba7d1/MERGE_HEADe409830, index stages and prepared candidates;
resolved actual README/numeric-test/routes regions without copying old full files.
Reviewed all six overlapping paths, preserved incoming implementation and corrected
only38 inherited trailing-whitespace lines (Markdown hard breaks retained using
backslash form; JSX trailing spaces only) to satisfy cached diff check.

Extended the existing TrainingMigrationTest with retained V10->V11 and a V11-first
fail-closed scenario; preserved all old checks. Full224 backend/185 frontend pass.
Backup V10 was fully restored/hash-verified; actual combined JAR/frontend ran against
a restored clone and applied V11 normally. Temporary network/IPv6/required-label
harness issues were corrected without product logic changes. An automatic-approval
usage-limit interruption executed no command; work resumed through the same approval
path after owner continuation. No approval bypass occurred.

Real negative API/DB/locking probes found seven consumer integration failures even
though positive Practice/Assessment pages write successfully. Did not weaken these
expectations or mark compilation as secure integration; recorded BLOCKED and kept
canonical8080 on its healthy unchanged V10 build. Did not modify Cuong's business
logic, SQL/history, dependencies or authentication session. Source/data/index and
manual publication details are in the merge report. Cuong review/fixes and fresh
combined security verification are required before rollout; no commit/push performed.

## EN01–EN09 owner-approved extension — 2026-12-07

Human owner/reviewer: Vo Nguyen Ngoc Bich; required other-member reviewer Tran
Nguyen Minh Cuong remains pending. Sources: official assignments, root/.agent rules,
current code/main eb34ff7, approved attachment21b62ebd, supplied HTML design source,
current API/UC/report-derived diagrams, and explicit owner decisions for V14,
private PDF storage, scoped Cuong-module edits and mandatory programId on every new
submission. Original external full-resolution diagrams remain unavailable.

AI extended the existing Training vertical implementation, provider-owned Practice/
Assessment participation/progress adapters, Practice context selection, private PDF
storage/configuration, real PostgreSQL/migration/concurrency tests, behavioral UI
tests and English rules/contracts/traceability/manual/evidence documentation. Existing
foundation components, public facades, lock order, Clock, associations, transport and
scoring logic were reviewed/reused. No code contribution is claimed as human approval.

Rejected: unscoped new-submission compatibility after the owner's final decision;
matching legacy evidence by global Barista/Skill; direct Training access to downstream
persistence; automatic certificates/status changes; new parallel auth/transport/UI
infrastructure; changing applied migrations; broad dependency upgrades or unrelated
refactoring; treating mocks/screenshots as complete integration acceptance.

Self-review caught Training's downstream dependency direction, controller imports
matching the architecture DAO rule, strict scalar coercion, management payload
fanout, nested forms, metadata/PDF partial outcomes and misleading Practice footer.
The architecture rule and business assertions were preserved. A notice harness
expectation was corrected to aggregate authorized recipients rather than manufacture
duplicate ASSIGNED events. Native browser PDF operations were unavailable and are
not recorded as passes. Tests and security findings are reported without suppression.

Real evidence: isolated8094 API284 checks, actual Manager/Trainer/Barista flows,
25-table/324-row unchanged canonical audit and normal clone V13→V14 retained-column
comparison. Final quality results, frontend timeout observations, dependency audit,
screenshots and limitations are in the
[verification report](uc03-enhancements-verification.md). Temporary dumps, credentials,
tokens, fixture helpers and uploaded files remain ignored under work. No commit,
push, PR, merge, canonical deployment, Cuong approval or official DONE is claimed.

Final remote recheck then found UC02 PR9/main09ba50e. AI made a verified151-file
backup/manifest/binary patch, safely fast-forwarded the existing branch, recovered
UC03 through a three-way apply and preserved both sides of seven conflict regions
(documentation plus migration14 expectation).141 nonoverlapping files matched their
snapshot; V13 now comes unchanged from main. Index returned unstaged; no new commit,
stash/reset/push/PR or PR merge. Full latest-main tests/runtime checks were repeated.
The inherited profile disclosure test needed async act for the routed menu's effects;
all original open/Escape/outside-click expectations remain and auth product code is
unchanged. The isolated16-test file passed; final full results belong in the report.

Final observed results:291 backend/237 frontend tests pass;315 actual main09 API
checks pass. A CRLF-only Spotless failure after the full291-test run was repaired
on one migration test (logical content verified identical); post-format migration
8-test Maven verify then passed packaging/Spotless/JaCoCo. Fresh canonical audit:
25tables/324rows identical;8080/8094 both health200. Docker Desktop was restarted
hidden after the resumed session found its daemon off. Browser PDF completion and
post-sync browser replay remain unverified, distinct from passed API file checks.
