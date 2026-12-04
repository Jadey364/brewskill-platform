# UC-03 S2 Create Training Program verification

Subsequent owner acceptance (2026-12-03, attachment4024b7a7):
"The project owner manually tested S2 and confirmed satisfactory functionality."
S2 is ACCEPTED — READY FOR S3; the same attachment explicitly authorizes S3 only.
Historical S2 observations below remain unchanged in context. Current S3 execution
and later verification are recorded in [S3 verification](uc03-s3-verification.md).
No specific owner test cases/screenshots/outcomes beyond that statement are inferred.

Date: 2026-12-03 (Asia/Saigon). Task: UC03-I, S2 only. Responsible member:
Vo Nguyen Ngoc Bich. Required other-member PR reviewer: Tran Nguyen Minh Cuong.
[Official allocation](../../docs/TEAM_ASSIGNMENTS.md). Authority: owner attachment
b57c2790-50a8-4dc9-953b-3588cc124018, following the preserved
[S1 evidence](uc03-s1-verification.md). D01-D06/C01-C06/A-E, responsible Trainer,
ACTIVE-only policy and team coordination confirmed by the owner on 2026-12-01 remain
valid. Formal UC01-V/UC02-V/UC08-V stay open under the scoped S2 provider authorization.

**S2 verdict: READY FOR S3.** This is local slice readiness, not S3 authorization,
whole-UC completion, hosted CI, human review or merge. Stop for explicit S3 approval.
UC03-P IN_REVIEW; UC03-I IN_PROGRESS; UC03-V TODO. Cuong PR review remains required.

## Approved scope and design sources

FR-03/UC-03 report p11, conceptual Class p18, BR-01/02 and NFR-01/02; the existing
[plan](../plans/uc03-manage-training-programs-plan.md),
[API/contracts](../../docs/api/uc03-manage-training-programs.md) and
[trace](../../docs/traceability/uc03-manage-training-programs.md) govern the adapted
design. Full external Class/Sequence sources remain unavailable under the accepted
owner working adaptation; no recovered sequence messages are claimed.

Implemented POST create, two narrow paged assignment selectors, the reusable
one-page Create form, real UC02 dictionary reads and atomic initial assignment
notice writes. S1 domain/invariants/guard semantics and lock ordering are reused.
List/Details/Edit, Barista program projection, recipient notice reads/UI, deletion,
TrainingTask and actual UC04/05 consumers remain later slices. Existing fixture
routes outside Create are unchanged and are not accepted business implementations.

## Git baseline and preservation check

| Check | Observed result |
|---|---|
| Branch / HEAD | feature/uc03-manage-training-programs / cd6722984701ec0e9d19811122d54d8dff85a517 |
| Fresh git fetch origin --prune | exit0 after authorized elevation; origin/main unchanged at cd6722984701ec0e9d19811122d54d8dff85a517 |
| HEAD...origin/main / committed-tree diff | ahead/behind0/0, no upstream integration needed |
| New fetched ref | origin/feature/uc05-assess-performance observed; neither integrated nor edited |
| Original working tree | All40 S0/S1 files fingerprinted before S2; all retained;26 byte-identical and14 intentionally extended |
| Existing tests | All five S1-modified/new test files byte-identical to S2 entry, including all149 baseline backend assertions; existing96 frontend tests retained |
| Migration source | V1-V9 normalized Git objects match HEAD; V10 SHA256 matches the S1 entry fingerprint; no S2 migration |
| Index / unfinished operations | Index empty; no merge/rebase/cherry-pick/sequencer state |
| Git actions | No new branch, stash, discard, reset, commit, push, PR or merge |

The committed-tree diff to main is empty because all UC03 work remains uncommitted;
it does not imply an empty implementation. The full file inventory below covers
the preserved40 files plus32 additional S2 paths, including this report/evidence.
An authenticated open-PR inventory was unavailable (no gh CLI/authenticated GitHub
connector); prior unauthenticated404 is not proof of no open PRs. Recheck before merge.

## Ownership and file-level implementation

| Module / shared files | Owner and authorization | Implemented responsibility | Migration impact |
|---|---|---|---|
| training service/domain/mapper/DTO/controller | Bich, approved S2 | One atomic create through existing aggregate and MANDATORY validation foundation; real safe ProgramView | Existing V10 only |
| identity catalog/DTO/UserRepository | Bich, minimal approved S2 pagination extension | Counted bounded candidate page and safe fresh scalar projections | None |
| competency provider | Bich, preserved S1 provider | Existing public TrainingSkillCatalog; latest stable Skill reference under lock | None |
| SecurityConfig | Coordinated shared contract; owner authorizes exact S2 rules, Cuong reviews | Only three method/path rules below | None |
| frontend training + routes.jsx/WorkspaceLayout.jsx | Bich/shared UI, narrow owner-approved exposure | Actual Create route and truthful route footer; existing UI/transport/tokens reused | None |
| plans/API/trace/TASKS/AI/evidence | Bich, S2 documentation | Current status distinguished from historical S0/S1 observations | No reservation change |

No Cuong practice/assessment/analytics/recommendation/certification business source,
CI, dependencies, package lock, tracked runtime config or Compose file was changed.
Training imports only approved Identity/Competency public service interfaces and
DTOs; no foreign repository/entity/ServiceImpl. Existing ArchUnit rules are unchanged.

## Create API check

`POST /api/training-programs` returns201 in the established ApiResponse envelope,
with exact `Training program created successfully.` and a persisted ProgramView.
Java mapping is `/training-programs`, respecting the `/api` servlet context.
Creator/actor are authenticated server context. Trainer may omit responsible ID or
submit self; another ID403. Manager must supply one eligible Trainer. ADMIN/BARISTA
cannot create. The response exposes stable program/link/enrollment IDs, provider
names, nullable email, counts, DATE, ACTIVE, ORM version0 and audit times, without
entities/private account data. Presentation permission hints do not authorize writes.

Binding rejects unknown/forbidden properties, including `version` presence even
when null. String/numeric shape checks reject numeric strings, fractional IDs,
overflowing Long values, non-string textual fields, date arrays/date-times and
invalid ISO calendar dates rather than accepting Jackson coercion. Existing
TrainingValidation owns trimmed nonblank/max200 name, optional/max2000 description,
required DATE,1-1000 unique positive IDs, no nulls/duplicates and minimum counts.
Past target dates are allowed. Existing stable Skill IDs resolve current provider
references without a client Skill-version precondition. Exact required-name,
no-competency and no-Barista messages are preserved.

## Selector API check

| Completed API | Authorized actors | Observed behavior |
|---|---|---|
| GET /api/training-programs/assignment-options/baristas | TRAINER/MANAGER | Minimal id/fullName/email and actual authorized eligible counts |
| GET /api/training-programs/assignment-options/trainers | MANAGER only | Same page shape; Trainer403 |

Response shape: items/page/size/totalElements/totalPages. Identity-owned
TrainingIdentityPage/eligiblePage minimally extends existing eligibleUsers, whose
List contract remains available. The candidate ID query now returns Spring Data
Page with an eligible count, without retrieving the entire directory. Training
does not query UserRepository. The outer selector and provider are read-only
REPEATABLE_READ so count, IDs and fresh scalar data use one snapshot. Current actor
eligibility/version/role is revalidated. Candidates are ACTIVE/COMPLETED with the
required single assigned/default role. Search is stripped/max254, literal
case-insensitive substring with !/%/_ escaping; stable ID ascending; page>=0,
size1-100/default50; page*size<=2147483647. Empty and out-of-range pages retain actual
totals; email may be null. Selectors are hints; submission re-locks/revalidates.

## Transaction, database and notice check

TrainingProgramServiceImpl.create is Spring REQUIRED; the existing public
validateNewAssignments remains MANDATORY. Both reuse a private validateAndLock
result inside their declared active transaction, avoiding proxy self-invocation
assumptions. Order: actor/current policy -> input -> responsible Trainer -> sorted
complete Identity union (provider adds actor) NOWAIT/fresh revalidation -> sorted
Skills NOWAIT/current projections -> domain aggregate/link/enroll -> invariants ->
saveAndFlush Program/links/enrollments -> saveAllAndFlush notices -> mapper -> commit.
Mapper uses the already locked projections; no additional Identity lock follows
Skill locks. ORM owns @Version; no manual increments or automatic retries.

Every initial enrollment generates one AssignmentNotice from its stable ID,
activation0, Barista recipient and matching immutable assignment timestamp. All
four writes share one transaction. Tests install temporary real PostgreSQL trigger
failures at Program, Skill-link, Enrollment and Notice inserts and assert zero
partial business rows. Service translates persistence constraint errors to sanitized
500 PERSISTENCE_FAILURE and rolls back. Bounded real independent-connection account
and Skill lock conflicts409 leave no rows; releasing locks permits a deliberate
subsequent success. No database cleaning/repair is used in the live environment.

Notices are durable in-app assignment records only; no email/broker/scheduler.
Recipient read/display and final notification delivery acceptance remain S3/later.
S1 historical assessment/submission protection and association identity/version
tests remain byte-identical and passing; actual UC04/05 consumers are not integrated.

## Frontend and navigation check

TrainingProgramCreatePage uses the authenticated request client and role guard.
TrainingProgramForm accepts initialValues/onSubmit/submitLabel for future reuse,
but implements no Edit. Four sections cover information, grouped competencies,
assigned Baristas and summary. Trainer sees actual read-only self; Manager uses
the authorized Trainer selector. CompetencySelector uses actual UC02 groups/Skills,
searches group/Skill names and preserves selected IDs. BaristaAssignmentDialog uses
the existing native Dialog, searchable size50 pages, local Map draft and selected
counts; Cancel/Escape discard unconfirmed changes and Confirm updates the form only.
Removing an assignee also remains local until final Create.

Keyed/cancelled reads ignore obsolete results; search/page selection is preserved.
Loading/empty/missing dictionary/no eligible accounts/error/retry states exist.
Field labels/errors and grouped controls reuse existing components. Service rejects
unsafe JavaScript numeric IDs and malformed response counts/structures. DATE stays
a calendar string. Ref-based submission protection plus disabled pending fields
prevents duplicate in-flight POST. Errors retain the full draft. Network/invalid
response/5xx errors explain that a program might exist and require manual outcome
verification; POST is never automatically retried and exactly-once is not claimed.

The owner-approved temporary success confirmation displays actual POST name, ID,
counts, Trainer/date and removes the completed form. Return to workspace goes to
the existing actor workspace. There is no fixture Details link; this is not a
Details implementation. S3 must replace it with the official real Details flow.

## Security and authorization check

Only these rules are added: POST `/training-programs` TRAINER/MANAGER; GET
`/training-programs/assignment-options/baristas` TRAINER/MANAGER; GET
`/training-programs/assignment-options/trainers` MANAGER. No wildcard or future
Training endpoint is granted. Service guards repeat role/account checks; shared
JWT/version, single-role, onboarding, credential CSRF and Admin directory policy
remain intact. Actual unfinished List/Details/PUT and /users for Trainer/Manager403;
BARISTA/ADMIN create403. Real anonymous POST without credential CSRF403; anonymous
MockMvc request supplied with test CSRF reaches authentication401. Credential login
without its CSRF token remains403. A stale/locked actor401 in backend tests, and
a Barista locked through real UC08 after selection causes Create400 and no writes.

## Backend quality gate

| Command / check | Observed result | Evidence / integration boundary |
|---|---|---|
| JAVA_HOME=D:\\Java\\jdk-17; .\\mvnw.cmd --batch-mode spotless:apply verify (backend cwd) | exit0,163 tests,0 failures/errors/skips; BUILD SUCCESS at08:51:15 Asia/Saigon | backend/target/uc03-s2-verify.log; Surefire, JAR, JaCoCo, Spotless159 files and ArchUnit pass |
| Preserved baseline | All149 prior tests pass unchanged; S1 test fingerprints identical | Actual Identity/Competency/Training services, JWT/MockMvc and PostgreSQL17 Testcontainers |
| New TrainingCreateIntegrationTest |14 executions pass | Trainer/Manager201, binding/validation, roles/revocation, latest refs, totals/search/minimal DTO, four real trigger failures, two real concurrent lock conflicts, direct service transaction |

Initial focused execution had a test fixture SecurityContext leak in its anonymous
case; clear the holder before HTTP requests so only actual header auth is used.
The first full build then caught an ArchUnit violation from a Spring DAO exception
annotation in the controller. Sanitized translation was moved into the service;
no rule/assertion was weakened. Final full verification passed, including the added
Enrollment failure phase. These intermediate failures are not hidden pass claims.

## Frontend quality gate

| Command / check | Observed result | Evidence / integration boundary |
|---|---|---|
| npm ci (frontend cwd) | exit0;245 packages installed,246 audited | backend/target/uc03-s2-npm-ci.log; six existing findings, no lockfile change |
| npm run check | exit0; ESLint zero warnings,114 tests in11 files, Vite production build | backend/target/uc03-s2-frontend-final.log |
| Existing regression | All96 prior frontend tests/assertions retained | Auth/competency/users/routes/UI regressions |
| New S2 coverage |18 executions:14 UI,4 service | Role-specific form, groups/search, multi-page draft, Cancel/Confirm/remove, payload, exact errors, pending/success, stale/error/network/race/empty/retry/unsafe responses |

One unchanged competency test timed out during an earlier full frontend run under
concurrent Maven load (113 passed/1 failed). The complete check rerun after that
load passed114/114 with its assertions/timeouts/config unchanged. No frontend
production edits followed the passing check.

## Infrastructure, runtime and schema check

| Command / environment | Observed result | Scope / limitation |
|---|---|---|
| docker compose config --quiet | exit0 | Existing tracked Compose unchanged |
| docker compose ps; GET http://127.0.0.1:8080/api/health | Existing four services healthy;200 UP | Live old images are not claimed to run S2 |
| Live PostgreSQL read-only flyway_schema_history | V1-V8, all success, original checksums below unchanged | No live migrate/rebuild/restart/clean/repair/data writes/volume change |
| Isolated brewskill-uc03-s2-postgres | PostgreSQL17.11; separate127.0.0.1:15453; uc03_s2 DB/user; tmpfs task-owned data | No existing volume/service/config reused or modified |
| Verified JAR copy + isolated Java dev runtime | Backend http://127.0.0.1:19085/api; V1-V10 migrate successfully, ddl-auto validate;200 UP | Same JAR produced by successful verify, not old live image |
| Isolated frontend current source | http://127.0.0.1:19080, Vite runner config, real /api proxy to19085 | Actual local development acceptance, not production deployment |
| Final task trigger query |0 uc03_s2 failure triggers remain | All controlled failures dropped in finally blocks |

JAR SHA256: `ddd04554f0327ef8db59ca1c481183cc41edb67635c268af92e5792aa0268a4e`.
Isolated config/scripts/keys/generated credentials/logs are under ignored
`work/uc03-s2`; no secret is copied into this report or tracked evidence. Synthetic
accounts are created through actual registration/onboarding/Manager approval APIs.
The isolated dev-only bootstrap Administrator, HTTP cookie setting,15-minute access
TTL and separate avatar directory are local test settings; Google remains disabled.
No permanent tracked config or dependency is introduced. The task runtime is left
available for review; its database uses tmpfs and is disposable when its container
is stopped. Existing live services keep their configuration and volumes.

| Migration | Recorded live and source checksum | Isolated result |
|---|---|---|
| V1 | -1798850963 | success |
| V2 | -869936802 | success |
| V3 | -1307840543 | success |
| V4 | 517140516 | success |
| V5 | 2056508622 | success |
| V6 | 1136320066 | success |
| V7 | -338196088 | success |
| V8 | -664484837 | success |
| V9 | Source-only/live absent:455339451 | success |
| V10 | S1 source/live absent:-1714113546 | success |

## Real API and browser acceptance check

`node work/uc03-s2/acceptance.cjs` exited0 against the isolated runtime, using bundled
Playwright and installed headless Microsoft Edge without adding dependencies.
The final run passed18 check groups; sanitized records are in
[acceptance evidence](evidence/uc03-s2-acceptance.json). It uses real HTTP/services/
PostgreSQL and real UI login; a700ms test-only request delay exercises pending
protection while continuing to the actual server. Frontend unit tests use mocks
where indicated and are not substituted for this integration evidence.

Final actors: Trainer2, Manager3, Baristas4/5; real UC02 group1 and Skills1/2.
Final-run API programs10 (Manager) and11 (Trainer) returned201 with two Skills,
two Baristas and two committed notices each. UI programs14 (Manager,2/2) and15
(Trainer,1/1) returned201 and displayed actual response IDs/counts. API date
2020-02-29 and UI Manager date2026-12-20 round-trip without shifts.

Selector size1 returns two eligible Baristas/two pages in ID order, null emails,
minimal keys and escaped % search; Trainer selector is Manager-only. Exact required
messages, null version400, wrong roles/Trainer scope/Admin directory/future endpoint
denials and unchanged credential CSRF are exercised. UC08 candidate lock after
selection causes400; unlock restores eligibility. Real Notice INSERT failure500
keeps all four before/after counts unchanged; UI failure retains name/selections and
shows sanitized error. Confirm/remove/Cancel before submit leave database counts
unchanged. Two submit attempts during delay cause one POST, with disabled fields
and no completed-form resubmission. Workspace return is verified; no Details link.

Keyboard checks verify search initial focus, Tab from last control to first,
Shift+Tab back, Escape dismissal and focus restoration to Assign Baristas.
Responsive document client/scroll widths are exactly320/320,390/390,768/768 and
1440/1440. No pageerror events observed. Screenshots were captured from actual UI
and visually inspected; modal images use the viewport, full pages start at top
to avoid sticky-header screenshot artifacts.

Development harness reruns corrected a required Password label locator and capture
position; they retained synthetic successful programs rather than resetting data.
Final isolated totals are10 programs,18 Skill links,18 enrollments and18 notices;
zero enrollments lack their matching activation/recipient/time notice. Sequence
gaps after rolled-back inserts are normal. This is not an idempotency claim.

| Actual UI evidence | File |
|---|---|
| Manager form1440 | [Screenshot](evidence/uc03-s2-manager-form-1440.png) |
| Manager form768 | [Screenshot](evidence/uc03-s2-manager-form-768.png) |
| Manager form390 | [Screenshot](evidence/uc03-s2-manager-form-390.png) |
| Manager form320 | [Screenshot](evidence/uc03-s2-manager-form-320.png) |
| Required-name/no-Skill/other field errors1440 | [Screenshot](evidence/uc03-s2-manager-validation-1440.png) |
| Barista Dialog1440 | [Screenshot](evidence/uc03-s2-manager-barista-dialog-1440.png) |
| Barista Dialog390 | [Screenshot](evidence/uc03-s2-manager-barista-dialog-390.png) |
| Real sanitized500 and preserved draft1440 | [Screenshot](evidence/uc03-s2-manager-server-error-1440.png) |
| Manager real persisted response confirmation1440 | [Screenshot](evidence/uc03-s2-manager-success-1440.png) |
| Trainer read-only self form390 | [Screenshot](evidence/uc03-s2-trainer-form-390.png) |
| Trainer persisted response confirmation390 | [Screenshot](evidence/uc03-s2-trainer-success-390.png) |

## Current npm audit relevance check

`npm audit --json` exited1 because six package findings remain:4 moderate,1 high,
1 critical. `npm ls cross-spawn minimatch react-router --all --json` identifies the
installed paths. No `audit fix`, upgrades or package/lockfile edits were performed.
Assessment combines the current dependency tree, local execution architecture and
primary maintainer advisories; it is not an exploit test or assurance of global safety.

| Package finding | Installed path / relevance to S2 |
|---|---|
| cross-spawn7.0.6, critical | ESLint dev dependency on Windows; crafted arguments to spawned batch commands can cause command injection. S2 form data is not passed into build commands, but developer/CI tool execution remains exposed under the advisory prerequisites. Maintainer patch7.1.0 is future authorized dependency work, not silently applied here. [Maintainer advisory](https://github.com/advisories/GHSA-ghv9-86vm-4v8m) |
| minimatch10.2.6, moderate | ESLint/config-array dev globs. Reported globparts amplification depends on attacker-controlled patterns and optimizationLevel>=2; incorrect escape matching also affects glob behavior. Current fixed repository lint patterns are not S2 user input, but tooling debt remains. [Amplification advisory](https://github.com/advisories/GHSA-g3hv-75wg-m249), [escape advisory](https://github.com/advisories/GHSA-c859-jr93-m5j4) |
| @eslint/config-array0.23.5, moderate | Transitive minimatch finding above, dev configuration path; no S2 runtime directory processing added |
| eslint10.10.0, moderate | Direct dev tool aggregates minimatch finding above; existing lint scripts unchanged |
| react-router7.18.3, high | Runtime dependency via react-router-dom. Advisories describe Framework/SSR lazy-manifest or RSC DoS, Framework serialized turbo-stream decoder prototype pollution and unstable RSC server-rendered redirect HTML injection. BrewSkill uses client-side createBrowserRouter plus JSON Spring APIs, not those server decoder/rendering paths. Based on code inspection, S2 does not introduce the stated exploit prerequisites; the affected installed version remains dependency debt. [DoS](https://github.com/advisories/GHSA-2rq8-3rm6-2w8f), [prototype pollution](https://github.com/advisories/GHSA-qhgm-jj2j-75wj), [redirect XSS](https://github.com/advisories/GHSA-mjj8-rxh9-q8f5) |
| react-router-dom7.18.3, moderate | Direct runtime package affected through its react-router dependency; same scoped relevance assessment, no claim all possible router weaknesses are absent |

The six findings existed at S1 and are still present. Keep a separately authorized
dependency update/retest task, particularly for the Windows critical toolchain
finding. This readiness verdict does not resolve those advisories.

## Documentation, limitations and next gate

Existing plan/API/trace/AI/TASKS updated in English; S0/S1 evidence retained with
dated current/historical context. No current statement leaves V10 unreserved or S1
entry blocked. Full changed-file links and provenance follow. Final checks cover
relative links, whitespace, migration/test preservation, ownership and empty index.
The pre-existing TASKS link to absent UC07 trace remains outside this ownership scope.

Required later work: explicit S3 authorization, real List/Details/recipient reads,
S4 Edit and remaining verification; real UC04/05 writers/lifecycle/BR01/02 consumer
integration; recipient-facing notification delivery; hosted CI, authenticated PR/
migration coordination recheck, required Cuong PR approval and reviewed merge.
Academic external diagram source recovery remains unavailable under the accepted
adaptation. This isolated dev acceptance is not a live deployment or complete UC03
DoD. No final upstream task is marked DONE. No S3 code has begun.

## Complete changed-file inventory

Paths below are the entire uncommitted working tree relative to HEAD, not just the
S2 delta. `Preserved S0/S1` is byte-identical to entry; `Extended S0/S1` is the
intentional S2 extension of an existing path; `Additional S2` is newly affected in
S2 (some were already tracked on HEAD). All original40 paths remain.

| File | S2 provenance |
|---|---|
| [.agent/TASKS.md](../../.agent/TASKS.md) | Extended S0/S1 |
| [.agent/plans/uc03-manage-training-programs-plan.md](../../.agent/plans/uc03-manage-training-programs-plan.md) | Extended S0/S1 |
| [.agent/reports/evidence/uc03-s2-acceptance.json](../../.agent/reports/evidence/uc03-s2-acceptance.json) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-barista-dialog-1440.png](../../.agent/reports/evidence/uc03-s2-manager-barista-dialog-1440.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-barista-dialog-390.png](../../.agent/reports/evidence/uc03-s2-manager-barista-dialog-390.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-1440.png](../../.agent/reports/evidence/uc03-s2-manager-form-1440.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-320.png](../../.agent/reports/evidence/uc03-s2-manager-form-320.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-390.png](../../.agent/reports/evidence/uc03-s2-manager-form-390.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-form-768.png](../../.agent/reports/evidence/uc03-s2-manager-form-768.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-server-error-1440.png](../../.agent/reports/evidence/uc03-s2-manager-server-error-1440.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-success-1440.png](../../.agent/reports/evidence/uc03-s2-manager-success-1440.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-manager-validation-1440.png](../../.agent/reports/evidence/uc03-s2-manager-validation-1440.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-trainer-form-390.png](../../.agent/reports/evidence/uc03-s2-trainer-form-390.png) | Additional S2 |
| [.agent/reports/evidence/uc03-s2-trainer-success-390.png](../../.agent/reports/evidence/uc03-s2-trainer-success-390.png) | Additional S2 |
| [.agent/reports/uc03-manage-training-programs-ai-assistance.md](../../.agent/reports/uc03-manage-training-programs-ai-assistance.md) | Extended S0/S1 |
| [.agent/reports/uc03-s0-verification.md](../../.agent/reports/uc03-s0-verification.md) | Preserved S0/S1 |
| [.agent/reports/uc03-s1-verification.md](../../.agent/reports/uc03-s1-verification.md) | Extended S0/S1 |
| [.agent/reports/uc03-s2-verification.md](../../.agent/reports/uc03-s2-verification.md) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/dto/TrainingSkillRef.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/TrainingSkillRef.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/service/TrainingSkillCatalog.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/TrainingSkillCatalog.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/TrainingSkillCatalogImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/TrainingSkillCatalogImpl.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityPage.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityPage.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/TrainingIdentityCatalog.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/TrainingIdentityCatalog.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/README.md](../../backend/src/main/java/edu/hcmute/brewskill/training/README.md) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingExceptionHandler.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingExceptionHandler.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingProgramController.java](../../backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingProgramController.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/AssignmentNoticeRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/AssignmentNoticeRepository.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramEnrollmentRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramEnrollmentRepository.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramSkillRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramSkillRepository.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dao/TrainingProgramRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dao/TrainingProgramRepository.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/domain/TrainingValidation.java](../../backend/src/main/java/edu/hcmute/brewskill/training/domain/TrainingValidation.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOptions.java](uc03-refactoring-verification.md#removed-files) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ParticipationScope.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ParticipationScope.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramInput.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramInput.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java](../../backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java) | Additional S2 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/AssignmentNotice.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/AssignmentNotice.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramEnrollment.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramEnrollment.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramSkill.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramSkill.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/entity/TrainingProgram.java](../../backend/src/main/java/edu/hcmute/brewskill/training/entity/TrainingProgram.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java](../../backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingFailure.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingFailure.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingParticipationFacade.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingParticipationFacade.java) | Preserved S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingProgramService.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingProgramService.java) | Extended S0/S1 |
| [backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java) | Extended S0/S1 |
| [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) | Preserved S0/S1 |
| [backend/src/main/resources/db/migration/V10__training_programs.sql](../../backend/src/main/resources/db/migration/V10__training_programs.sql) | Preserved S0/S1 |
| [backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java) | Preserved S0/S1 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingArchitectureTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingArchitectureTest.java) | Preserved S0/S1 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java) | Additional S2 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java) | Preserved S0/S1 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingProgramIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingProgramIntegrationTest.java) | Preserved S0/S1 |
| [backend/src/test/java/edu/hcmute/brewskill/training/TrainingValidationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/training/TrainingValidationTest.java) | Preserved S0/S1 |
| [docs/TEAM_ASSIGNMENTS.md](../../docs/TEAM_ASSIGNMENTS.md) | Preserved S0/S1 |
| [docs/api/uc03-manage-training-programs.md](../../docs/api/uc03-manage-training-programs.md) | Extended S0/S1 |
| [docs/traceability/uc03-manage-training-programs.md](../../docs/traceability/uc03-manage-training-programs.md) | Extended S0/S1 |
| [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) | Additional S2 |
| [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) | Additional S2 |
| [frontend/src/features/training/BaristaAssignmentDialog.jsx](../../frontend/src/features/training/BaristaAssignmentDialog.jsx) | Additional S2 |
| [frontend/src/features/training/CompetencySelector.jsx](../../frontend/src/features/training/CompetencySelector.jsx) | Additional S2 |
| [frontend/src/features/training/TrainerSelector.jsx](../../frontend/src/features/training/TrainerSelector.jsx) | Additional S2 |
| [frontend/src/features/training/TrainingProgramCreatePage.jsx](../../frontend/src/features/training/TrainingProgramCreatePage.jsx) | Additional S2 |
| [frontend/src/features/training/TrainingProgramForm.jsx](../../frontend/src/features/training/TrainingProgramForm.jsx) | Additional S2 |
| [frontend/src/features/training/service.js](../../frontend/src/features/training/service.js) | Additional S2 |
| [frontend/src/features/training/service.test.js](../../frontend/src/features/training/service.test.js) | Additional S2 |
| [frontend/src/features/training/training.css](../../frontend/src/features/training/training.css) | Additional S2 |
| [frontend/src/features/training/training.test.jsx](../../frontend/src/features/training/training.test.jsx) | Additional S2 |

Inventory: 72 files total;40 original paths retained,32 additional S2 paths.


## Final working-tree and documentation check

Validator exit0:72 paths (37 Java,11 Markdown,1 SQL,8 JSX,2 JS,1 CSS,11 PNG,1 JSON),
all40 original paths present,26 original byte-identical,14 explicitly extended;
all baseline S1 tests and V10 unchanged.178 relative links checked, zero newly
broken links; one known pre-existing TASKS UC07 trace link remains. Zero whitespace,
ownership, migration/package/Compose or staging errors; git diff --check exit0.
Branch/HEAD remain feature/uc03-manage-training-programs/cd67229, divergence0/0.
Index empty;11 tracked modifications and61 untracked files comprise the full
S0/S1/S2 working tree. No other-owner business, commit/push/PR/merge or S3 action.
Final existing gateway health200, all four services healthy, live successful V1-V8
history/checksums unchanged; isolated proxy health200, successful V9/V10 history
and zero remaining synthetic failure triggers verified after browser acceptance.

**Final verdict: READY FOR S3. Await explicit owner S3 approval.**

Historical inventory note (2026-12-03): AssignmentOptions existed at verification
time. Its link now points to the refactoring removal register; the original bytes
are preserved in the ignored entry snapshot. Historical results are not rerun claims.
