# UC-03 Sequence / Class to code trace

## Integrated main41b2dd9 trace — 2026-12-07

The owner-approved migration/contract decision supersedes the historical Training14
allocation below: exact V14 Practice followed by adapted V15 Training. The full EN01–
EN09 table remains applicable. Additional integration requirements map as follows:

| Requirement/design | Code / preserved upstream capability | Observed verification |
|---|---|---|
| New scoped multipart and authoritative references | PracticeController/Service, TrainingParticipationFacade, existing shared locks | PracticeIntegrationTest; mandatory-program TrainingEnhancementIntegrationTest;311 real API checks |
| Draft never counts; explicit final scope/activation | resolveDraftScope, assignParticipation one-time binding, TrainingEvidenceQueries, V15 partial index | Closed Draft3-state/retire-reactivate/legacy Draft tests;78 extended API checks including real row locks |
| Submitted history survives closed programme | requireAssessmentEvidence, immutable Assessment refs and existing progress ports | Three closed statuses in backend and real API; no automatic lifecycle/certificate |
| Preserve managed media and rollback | Upstream storage/EvidenceMedia; immediate transaction cleanup registration | Original7 Practice integration tests; invalid-notes orphan test; real JPEG/MP4 round trip |
| Preserve legacy and scoring/analytics/certification | Null refs; unchanged assessment AVG and explicit certification threshold80 | Legacy authorized API assessment, nulls/progress unchanged, real analytics SQL and manual certificate API |
| No migration/data overwrite | Exact V14 Practice; archived old14; forward15 |10 migration tests; actual V13 clone row hashes; preservation evidence |
| Real UI integration | Existing Practice tabs + Training context/shared primitives | Browser JPEG Draft edit→MP4→submit→Assessment;50→100% progress;320/390/768/1440px |
| Private theory PDFs | Existing Training document service/UI | Browser upload/download exact624bytes/SHA256; API auth/copy/validation tests |

[Current verification](../../.agent/reports/uc03-enhancements-verification.md) links
sanitized API/browser/preservation evidence. No external diagram approval, Cuong
review, hosted CI or official DONE is inferred from this trace.

## EN01–EN09 implementation extension — 2026-12-07

Source: owner request 21b62ebd-b58b-4722-97d3-324abc2d6040, approved HTML design,
explicit V14/cross-module/PDF authorization and closed-evidence policy, followed
by intentional mandatory-program UC04 contract approval. Original report p11/p18
and unavailable external full-resolution diagrams remain historical sources.
[Current plan](../../.agent/plans/uc03-manage-training-programs-plan.md) and
[API/provider contracts](../api/uc03-manage-training-programs.md).

| Requirement | Code-backed UC/design extension | Implementation | Verification mapping |
|---|---|---|---|
| EN01 | Private Draft -> publish -> close -> archive, preserve history | ProgramLifecycle, existing aggregate/service, ProgramActions/shared form | TrainingEnhancementDomainTest; draftIsPrivateHasNoNoticesAndPublicationRevalidatesAllAssignments; validOldEvidenceRemainsAssessableAfterClosureButNewSubmissionsAreDenied; lockedProgramRejectsLifecycleAndDeadlineWithoutWritingNotices; lifecycle UI tests |
| EN02 | Program/active Skill-link theory material; private file ownership | TrainingMaterial/Repository/Service/Controller, PrivateTrainingDocuments, TrainingMaterialsPanel | TrainingDocumentStorageTest; materialsAreScopedValidatedAndSafeAcrossDocumentDuplication; uploadedDocumentAndAggregateBothRollBackWithTheOuterTransaction; plain-text/versioned material UI tests |
| EN03 | Distinct required link + enrollment + activation; assessment completion separate from competency | TrainingProgressServiceImpl, Training-owned ports, downstream-owned adapters/queries | Actual evidence/assessment/closure integration tests; legacyEvidenceIsNeverAttributedAndKeepsItsAssessmentWorkflow; unavailableRequiredCompetenciesNeverProduceAFalseCompletion; self progress UI tests |
| EN04 | UTC calendar DATE, inclusive3-day Due Soon, versioned extension/actual completion | DeadlinePolicy, ProgramCommands, existing aggregate/notice transaction, DeadlineBadge | Domain date/timezone boundaries; dateExtensionNoticeSnapshotAndConcurrencyAreAtomic; noticePersistenceFailureRollsBackDeadlineAndVersion |
| EN05 | New Draft and material/document identities; no batch/history copy | TrainingMaterialServiceImpl.duplicate, ProgramActions, original create transaction | Source/copy identity/enrollment/date/notice checks and independent PDF ownership tests |
| EN06 | Paged selection Map, stable protected retire/reactivate, explicit change review | BaristaAssignmentDialog, shared form, batch scoped assignment counts | Existing create/edit/activation tests; selector-count/scope integration; page selection preservation UI tests |
| EN07 | Actor scope -> database filters/order -> count/page -> ordered batch projection | ProgramFilter, original repository/list service, TrainingProgramFilters/Page | Existing TrainingReadIntegrationTest bounded queries; allResultFiltersSortAndSelectorCountsRespectTrainerScope; filter/reset UI tests |
| EN08 | Self published history/theory/progress, actual eligible UC04 navigation | Self pages, batch listMine, TrainingProgressPanel, existing PracticePage | Self-only read/routing tests; mandatory-program HTTP/closed/legacy integration; PracticePage.test.jsx program/Skill/navigation/race/empty tests |
| EN09 | Aggregate write + immutable recipient event in one transaction | Existing notice entity/repository/service, TrainingNotifications | Existing activation/privacy tests; publication/deadline/rollback tests; historical inaccessible destination UI test |

Named backend tests above reside in TrainingEnhancementIntegrationTest unless
another class is stated. Frontend mappings reside in existing Training tests,
enhancement.test.jsx and the affected Practice route/feature tests. Mocked UI tests
are not real provider acceptance. Actual commands/results/screenshots are recorded
separately in verification evidence after execution.

TrainingMigrationTest extends fresh/retained upgrade coverage and compares all
original user/competency/program/association/notice/evidence/assessment/criterion
fields and Flyway history, with legacy participation staying null. V1–V13 bytes
are immutable; owner-reserved V14 is forward-only.

New submission layer sequence: UC01 identity -> UC04 transaction -> Training public
submission guard -> sorted Identity locks -> program NOWAIT/fresh revalidation ->
linked Skill locks/protection -> evidence with server-derived refs -> commit.
Assessment sequence: real pending evidence discovery -> Training current-Trainer/
historical-reference guard -> evidence NOWAIT refresh/revalidation -> unchanged
CompetencyAssessmentCatalog/scoring -> persist participation snapshot/mark evidence/
existing analytics recalculation -> commit. Lifecycle closure changes only the new
submission gate. No certificate is automatically issued. These are explicit
owner-approved code-backed adaptations, not invented original academic lifelines.

Official DONE still requires hosted CI, Cuong approval and an authorized reviewed
merge. No publication or full academic-diagram alignment is claimed.

Current status (S5,2026-12-03): owner b081280a manually accepted all S1-S4 behavior,
including corrected UI and concurrent Edit checklist. Standalone implementation and
local final verification are complete; UC03-P/I IN_REVIEW, UC03-V IN_PROGRESS, not DONE.
Current evidence is [S5 verification](../../.agent/reports/uc03-s5-verification.md).
D01-D06/C01-C06/A-E remain approved. Fresh main e409830 includes Cuong UC05 V11;
this branch/runtime has not integrated it. Consumer/academic alignment, hosted CI,
security disposition, Cuong review and merge remain distinct gates.

## Historical S0 design trace (2026-12-01)

UC03-P IN_REVIEW; FR-03, BR-01/02, NFR-01/02; Manage Training Programs.
Responsible UC member: Vo Nguyen Ngoc Bich; other-member reviewer: Tran Nguyen
Minh Cuong (pending). Date2026-12-01. Baseline cd6722984701ec0e9d19811122d54d8dff85a517;
S0 uncommitted documents, no UC-03 PR/implementation.
Sources: report p5-7, UC-03 p11, downstream p12-14 and conceptual Class p18;
full external Class/Sequence unavailable. No academic sequence message is recovered
or invented below. Method/file names are proposed targets, not existing code.
Owner review attachment efb07c83-7b86-4a16-988c-7c536ac2bcd0 approves D01-D04,
D05 technical direction and D06 working adaptation, with conditional S1 authorization.
Final owner96700883 confirms C01-C06 team agreement; V10 reservation is recorded;
UC03-I is now IN_PROGRESS for S1 after final owner confirmation96700883 and V10
reservation. Historical pending-gate observations are retained below; no other-owner
business edit is authorized.
[Plan](../../.agent/plans/uc03-manage-training-programs-plan.md),
[API](../api/uc03-manage-training-programs.md),
[S0 evidence](../../.agent/reports/uc03-s0-verification.md).

Java production base: `backend/src/main/java/edu/hcmute/brewskill/`.
Frontend base: `frontend/src/features/training/`. Future Java tests reside under
`backend/src/test/java/edu/hcmute/brewskill/training/` unless provider-owned.

| Source step/message | Lifeline/class responsibility | File and method (proposed) | Layer/module owner | Test (planned) | Evidence | Status/deviation |
|---|---|---|---|---|---|---|
| p11 main1 list | UI -> controller -> public TrainingProgramService -> scoped query | TrainingProgramsPage.jsx; training/controller/TrainingProgramController.list; service/impl/TrainingProgramServiceImpl.list | Bich training | scoped/search/page/read/empty/error tests | Future S3 report | MISSING implementation |
| p11 main2 enter information | One local form, no persistence yet | TrainingProgramCreatePage.jsx, TrainingProgramForm.jsx | Bich frontend | fields/date/Cancel/state retention | Future S2 UI evidence | MISSING implementation |
| p11 main3 dictionary Skills | Existing UC-02 reads; provider validates referenced IDs at submit | CompetencySelector.jsx; competency/service/TrainingSkillCatalog | Bich provider/training | grouping/search/selection; real missing/deleted Skill conflict | Future S1/S2 | ADAPTED proposed batch contract; no model copy |
| p11 main4 Assign Baristas | Dialog local selection; minimal identity read contract | BaristaAssignmentDialog.jsx; identity/service/TrainingIdentityCatalog | Bich identity/training | multi-select/pages/cancel; role/account eligibility/privacy | Future S1/S2 | NEEDS_DECISION C01/D02 |
| p11 main5 submit | Complete DTO, pending protection, actor derived server-side | service.js create; TrainingProgramController.create; TrainingProgramService.create | Bich training | unknown fields/forged creator/duplicate click | Future S2 | MISSING implementation |
| p11 main6 persist | Service transaction -> domain -> DAO -> DB | TrainingProgramServiceImpl.create; TrainingValidation; entity/TrainingProgram, ProgramSkill, ProgramEnrollment | Bich backend | real rows/FKs, rollback after each failure point | Future S1/S2 | NEEDS_DECISION schema/locks/D06 |
| p11 main6 success | Exact message and new-detail navigation | TrainingProgramCreatePage.jsx | Bich frontend | exact success; details persisted after refresh | Future S2/S3 | MISSING implementation |
| p11 alternate2a | Load same form, versioned diff and safe association changes | TrainingProgramEditPage.jsx; TrainingProgramForm.jsx; TrainingProgramServiceImpl.update | Bich training | stable IDs, add/remove/reactivate, stale versions, protected removal/reassignment | Future S4 | NEEDS_DECISION C05/D02 |
| p11 exception2.1 | Required name validation in client and server | TrainingValidation; TrainingProgramForm.jsx | Bich | exact `Program Name is required.`; no writes | Future S2 | MISSING implementation |
| p11 exception3.1 | At least one valid Skill | TrainingValidation; CompetencySelector.jsx | Bich | exact approved no-competency message; zero partial rows | Future S2 | MISSING implementation |
| p11 post-condition notify | Durable training notice, committed recipient-only display | AssignmentNotice entity/service/controller; MyTrainingProgramsPage.jsx | Bich training | notice uniqueness/rollback/recipient isolation/read failure | Future S2/S3/S5 | NEEDS_DECISION D03/D04; no infrastructure today |
| p18 TrainingProgram fields and User/Skill associations | Map conceptual refs to BIGINT + association rows; no TrainingTask | TrainingProgram, ProgramSkill, ProgramEnrollment; mapper/TrainingMapper | Bich | min counts, uniqueness/RESTRICT/stable IDs | Future migration verification | ADAPTED proposal; User1..* does not alone specify Barista predicate |
| p18 targetDate DateTime | Calendar DATE, no timezone-dependent completion | ProgramInput/TrainingProgram | Bich | date roundtrip/past target has no lifecycle effect | Future S1/S2 | NEEDS_DECISION D01 |
| Owner responsible Trainer direction; BR-02 p6 | Separate creator from assignedTrainerId; filter/enforce assignment | TrainingProgramServiceImpl; TrainingParticipationFacade | Bich provider, Cuong consumer | cross-Trainer IDOR, Manager reassignment/ref denial | Future S4/S5 and real UC-05 report | NEEDS_DECISION D02/C04; class amendment |
| BR-01 p6; UC-04 p12 active program | Authoritative self enrollment+linked Skill+program eligibility | TrainingParticipationFacade.requireSubmissionScope | Bich provider / Cuong UC-04 consumer | mandatory transaction/rollback/concurrent retirement + real evidence writer | Future S5 and UC-04 report | NEEDS_DECISION D01/C03/C05; no actual consumer |
| NFR-01, UC-01/08 current policy | Backend role/account/version and safe selectors | SecurityConfig; TrainingIdentityCatalog; service authorization | Shared Bich; Cuong reviews | anonymous/ADMIN/BARISTA/locked/inactive/onboarding/revoked denied | Future S1/S5 | ADAPTED exact narrow matcher/provider additions pending |
| NFR-02 / approved UI | Existing tokens/components/layout and local tabs | training.css; four management pages + conditional self bridge | Bich frontend | desktop/tablet/mobile/keyboard/no fake metrics | Future screenshots/UI tests | MISSING implementation |
| External Sequence main/alt/exception fragments | Original lifelines/messages unavailable | No claim of a matching method/message | Bich alignment; Cuong review | Full-source comparison or explicit owner adaptation decision required | S0 limitation | NEEDS_DECISION D06 |

Trace states describe alignment, not task/UC completion. Replace proposed tests with
actual names/results/evidence only after execution; no mock acceptance upgrades.

## Owner review and S1 entry trace update - 2026-12-01

Historical S0 NEEDS_DECISION rows above retain their original proposal context.
The owner design-decision component of D01-D04 and D06 is now resolved. Runtime
implementation remains MISSING; actual C01-C06/team/migration/dependency gates
are not resolved by owner approval alone.

| Review requirement | Concrete design / planned test | Implementation and evidence status |
|---|---|---|
| A: safe discovery/locking | Scalar preflight current Trainer/version -> sorted complete identity union -> program NOWAIT reload/revalidation -> sorted Skills; test changed Trainer/version between discovery/lock, real Identity/Competency conflicts and rollback | Documented in plan/API; no code or concurrency tests run |
| B: historical assessment | New submission requires current Barista eligibility; existing evidence assessment validates persisted association/activation refs and acting assigned Trainer, without requiring historical Barista current eligibility; real evidence lifecycle agreed by Cuong | Owner requirement recorded; exact consumer agreement pending, no UC-04/05 implementation |
| C: activation notices | Persist activation version/time; assignmentActive compares notice version to current nonretired enrollment; test activation0 notice -> retire false -> activation1 old notice still false/new true, recipient isolation and uniqueness | D04 approved; schema/write/read/UI in S1/S2-S4/S3; no SQL or notice code yet |
| D: aggregate version | ORM @Version only, parent touch/flush on all edits and newly committed reference marks; repeated unchanged protection idempotent; test association-only stale writers and rollback | Mechanism documented; no ORM test claim |
| E: scoped consumer reads | Future getMyTrainerProgramScopes(page,size), current actor only; pending evidence query stays in UC-05, writes reauthorize | Contract coordination only; no S1 assessment functionality |

[S1 entry verification](../../.agent/reports/uc03-s1-verification.md) records actual
baseline, runtime/Flyway results and actionable remaining gates. It is not an S1
implementation acceptance report.


## S1 implementation trace - 2026-12-01

Team coordination confirmed by the project owner on 2026-12-01.
Owner attachment96700883 confirms D01-D06/C01-C06/A-E and scoped use of merged
UC-01/02/08 with V tasks remaining open. V10 reserved before SQL creation; Cuong
remains required PR reviewer. Current code mappings below supersede S0 MISSING
only for the explicitly implemented foundations, not complete UC management flows.

| Source / contract | Actual code | Actual verification mapping | Status / boundary |
|---|---|---|---|
| D01 / p11 validation and p18 program | training/domain/TrainingValidation, dto/ProgramInput, entity/TrainingProgram | TrainingValidationTest; aggregate creation/mapping/association version tests | ADAPTED implemented foundation; no create API |
| p18 User/Skill associations + D06 | V10__training_programs.sql; ProgramSkill/ProgramEnrollment entities and training DAOs | TrainingMigrationTest fresh/V8/V9 upgrades; FK/unique/required-row tests | ADAPTED approved physical mapping; no duplicated User/Skill or TrainingTask |
| C01 identity eligibility | identity/service/TrainingIdentityCatalog, impl/TrainingIdentityCatalogImpl, dto/TrainingIdentityRef, UserRepository queries | TrainingProgramIntegrationTest selectors, wrong-role/account-state, cached identity refresh, mandatory transaction, real UC-08 conflict | MATCH agreed foundation; UI selector/API deferred |
| C02 competency references | competency/service/TrainingSkillCatalog, impl/TrainingSkillCatalogImpl, dto/TrainingSkillRef, SkillRepository queries | Existing/missing/deleted/duplicate IDs, NOWAIT conflict, no assessment protection; existing UC-02 regression | MATCH provider implementation; consumer lock order required |
| D02/A authorization and locks | training/service/TrainingProgramService + impl/TrainingProgramServiceImpl.locked/requireManagementScope/validateNewAssignments | Cross-Trainer denial, Manager scope, stale version, actual discovery race using real provider/competing SQL, sorted NOWAIT conflicts | MATCH foundation; no full edit or Trainer reassignment workflow |
| BR-01 / C03/C05 submission foundation | TrainingParticipationFacade.requireSubmissionScope; TrainingProgram.protect; TrainingMapper.scope | Real identity/competency/PostgreSQL guard, reference/version idempotency/rollback, unsafe retirement denied | ADAPTED provider-only; actual UC-04 writer not integrated |
| BR-02 / B historical assessment | TrainingParticipationFacade.requireAssessmentScope | Locked historical Barista still assessable by active assigned Trainer; wrong activation denied; no new submission from revoked actor | ADAPTED provider-only; actual evidence lifecycle/UC-05 remains consumer responsibility |
| D04/C06 + refinement C | AssignmentNotice entity/repository, enrollment activation/time, V10 uniqueness | Retire/reactivate: old false/new true, stable IDs/time, unique activation and database failure rollback | MATCH schema/entity foundation; business writes S2/S4, recipient reads/UI S3 |
| Refinement D | TrainingProgram @Version + touch/flush, no manual production increments | Association-only version bump, stale request, two actual concurrent writers (one wins), new protection versus unchanged guard | MATCH foundation |
| Architecture/security | TrainingArchitectureTest; existing LayerDependencyTest/SecurityConfig unchanged | No provider persistence/downstream imports; controllers use facades; authenticated unfinished training endpoint denied403 | MATCH bounded architecture/security evidence |
| Future E / four management screens | No implementation in S1 | Explicitly deferred, no empty/dummy endpoints or frontend changes | MISSING until authorized slices |

S1 local results/commands are in the existing S1 report. No final BR-01/BR-02,
notification delivery/UI acceptance, full UC DoD, hosted CI or human PR approval
is implied by these provider tests. Unavailable external sequences remain unavailable.

Final S1 re-verification on 2026-12-02: 149 backend tests including 30 S1 pass;
clock monotonicity edge test added without changing slice scope. No consumer acceptance claim.


## S2 implementation trace - 2026-12-03

Owner attachment b57c2790 authorizes S2 only and real merged UC-01/02/08 providers;
formal upstream V tasks stay open. The following supersedes historical MISSING
labels only for these completed Create/selector responsibilities. The original
external diagrams remain unavailable under the accepted working adaptation.

| Source / contract | Actual code and method | Executed verification | Status / boundary |
|---|---|---|---|
| p11 main2; one-page information | TrainingProgramCreatePage, TrainingProgramForm | training.test.jsx role/forms/date/required/error/pending tests; real Manager and Trainer UI | MATCH Create implemented; reusable props prepare future Edit only |
| p11 main3; C02 stable Skills | CompetencySelector; service.dictionary; shared validateAndLock -> TrainingSkillCatalog.resolveAndLock | Grouped/search selection persistence, unsafe IDs/dictionary failure tests; real UC02 read/write regression | MATCH existing Skills only, no free-text names or Skill version precondition |
| p11 main4; C01 safe assignment | BaristaAssignmentDialog; TrainerSelector; controller.baristas/trainers; TrainingIdentityCatalog.eligiblePage | UI multi-page/search race/Cancel/Confirm/remove tests; real minimal DTO/totals/search/null email/current eligibility | MATCH approved minimal paged count extension, no Admin directory access |
| p11 main5; NFR01 | service.create; TrainingProgramController.create; SecurityConfig exact three rules | TrainingCreateIntegrationTest forbidden fields/type/version/roles/stale actor; live HTTP403 and CSRF denials | MATCH authenticated actor only, explicit null version forbidden |
| p11 main6; D01/D02/A/D | TrainingProgramServiceImpl.create/validateAndLock; S1 entity operations/DAOs/mapper.program | Real PostgreSQL commit and four phase trigger failures; actual account/Skill lock conflicts; all S1 guard/version assertions retained | MATCH one REQUIRED transaction, no new schema/manual version/retry |
| p11 postcondition; D04/C06/C | AssignmentNotice::new and AssignmentNoticeRepository.saveAllAndFlush | One notice per initial stable enrollment/activation0/time; real HTTP/UI notice failure leaves four counts unchanged | MATCH durable write only; recipient reads and final delivery acceptance deferred |
| p11 success | TrainingProgramCreatePage actual ProgramView confirmation and workspace link | Real201 UI name/ID/counts; one POST while pending, form removed, no fixture Details links | ADAPTED owner-approved temporary S2 state; real Details navigation deferred to S3 |
| p11 exception2.1/3.1 | S1 TrainingValidation; TrainingProgramForm | Exact required name/no-Skill/no-Barista errors in backend/frontend and real API/UI | MATCH no partial writes, preserve draft |
| NFR02 / approved UI | training.css; existing tokens/layout/Card/Input/Checkbox/Select/Dialog | Actual320/390/768/1440 no horizontal overflow; native Dialog Tab/ShiftTab/Escape/focus return; 11 screenshots | MATCH Create UI only; no fabricated progress |
| BR01/02 and C03/C04/C05/B/E | Existing S1 TrainingParticipationFacade guards unchanged | All149 baseline tests preserved; real provider regression inside163 tests | Provider evidence only; actual UC04/05 consumers, full UC and hosted CI remain open |

[S2 verification](../../.agent/reports/uc03-s2-verification.md) records commands,
counts, screenshots, runtime schema and full file inventory. UC03-I remains
IN_PROGRESS; UC03-V TODO. Required other-member PR review remains outstanding.


## S3 implementation trace - 2026-12-03

Authority: owner attachment4024b7a7, S3 only, scoped actual merged UC01/02/08 use
with formal V tasks open. Historical rows retain original date/context. This matrix
supersedes MISSING only for completed S3 read/navigation responsibilities.

| Source / contract | Actual implementation | Executed evidence | Status / limitation |
|---|---|---|---|
| p11 main1 / D02 management list | TrainingProgramController.list -> TrainingProgramServiceImpl.list -> TrainingProgramRepository.managementIds/summaries -> mapper.summary | TrainingReadIntegrationTest scope/search/count/order/bounds/query-count tests; real Manager and assigned Trainer list | MATCH assignedTrainer predicate before count/page; creator is not permission |
| p11 program information / D02 Details | controller.get -> service.get -> scoped managementDetail, active association queries, display providers -> mapper.program overload | Same404 for other Trainer/missing, current labels, retained unavailable Barista, stable IDs/active counts; real tabs/API/refresh | MATCH existing ProgramView; no Edit endpoint/action |
| D03 self list/details; C03 read bridge | MyTrainingProgramController -> TrainingParticipationFacade.getMyAssignedPrograms/readMyProgram; MyProgramSummary/MyProgramView/RequiredSkill | Own-only HTTP/privacy/retirement tests; real Barista notice-to-Details and peer-exclusive404 | MATCH dedicated DTO; no peer/creator/version/protection/management fields; not submission guard |
| C01 display provider | TrainingIdentityCatalog.readReferences -> existing scalar SQL, bounded IDs plus actor | Actual RR snapshot under concurrent account update; retained locked reference, fresh actor version rejection | MATCH MANDATORY nonlocking read contract separate from eligible selectors; no public probing endpoint |
| C02 display provider | TrainingSkillCatalog.readReferences -> existing batched scalar SQL | Actual current labels/RR old snapshot then next snapshot, while other connection updates; no write locks | MATCH provider-only extension, existing write contract unchanged |
| D04/C06/refinement C recipient notices | AssignmentNoticeController -> AssignmentNoticeServiceImpl.listMine -> AssignmentNoticeRepository.recipientPage | Real committed initial notice; tests retirement/reactivation0/1, immutable old time, recipient isolation/order/totals; UI inactive-link unit test | MATCH S3 recipient initial-notification flow; actual S4 updates remain pending |
| Read-only consistency / refinement D | Method-level readOnly REPEATABLE_READ, current actor scalar revalidation; batched DTO queries | Real independent connection holds User/Skill/Program write locks while all five GETs succeed; before/after rows/version/protection unchanged; bounded list SQL | MATCH no scope write-guard misuse, no read-triggered notices/version/marks |
| p11 success / approved S3 flow | CreatePage confirmed201 -> actual ID Details GET; consumed navigation flash | One POST with intercepted GET failure, manual GET retry, real server Details and refresh/reauthentication; success not repeated | MATCH replaces temporary S2 confirmation; errors never replay POST |
| D03 legacy/approved UI | TrainingProgramsEntryPage, self pages, TrainingDeferredPage; feature metadata detaches fixtures; routes/navigation/footer | Legacy Barista redirects preserve ID, assignments redirects to real List, task/index/detail/Edit deferred; other feature regressions | MATCH no fixture-backed active training page, no practice/tasks change |
| NFR01 authorization | SecurityConfig five exact GET rules with numeric resource matchers; service scope/current actor guards | Role matrix, revoked actors, selectors preserved, Admin directory403, PUT/DELETE/status/assignment-write403 | MATCH no wildcard grants; current credential/CSRF/JWT policies unchanged |
| NFR02 UI | Existing Table/Tabs/Card/Input/etc, feature CSS/read hook/components | Four widths320/390/768/1440 document overflow0, internal table scroll/keyboard tabs, independent notice errors;20 screenshots | MATCH existing tokens/system; no fictional scores/tasks/progress |
| Existing S1/S2 BR01/02 guards | requireSubmissionScope/requireAssessmentScope unchanged | All163 baseline cases retained, two obsolete unfinished GET expectations evolved;174 backend tests pass | Provider-only acceptance, no actual UC04/05 consumer or full UC DoD claim |

Frontend141 cases include all114 baseline cases and27 additions; only temporary S2
success assertions/fixtures evolve to authoritative GET navigation. See S3 report
for exact commands, resource-bound test setting, intermediate failures and full
inventory. Original S2 screenshots/evidence remain byte-identical. Remote UC05 V10
collision requires pre-merge owner/two-member coordination, not unilateral renumbering.

## Refactoring trace - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
The owner's duplication concern authorizes structural consolidation only; all
D01-D06/C01-C06/A-E and S1-S3 Requirement -> Use Case -> Sequence/Class -> Code ->
Tests -> Evidence mappings above remain applicable. No new diagram message or UC.

| Existing requirement/design responsibility | Current implementation after refactoring | Regression evidence |
|---|---|---|
| D02/D04 selectors and safe references | TrainingPage<AssignmentOption>, TrainingMapper.options; provider-owned identity page retained | Existing backend selector/eligibility/lock tests; real selectors and create |
| S2 form/read isolation and S3 stale-response safety | useTrainingRead reused by TrainerSelector, BaristaAssignmentDialog and Create dictionary; draft state retained | Existing frontend search/retry/draft/focus tests and real responsive UI |
| S2/S3 immutable complete ProgramView | service.detail validates both create and Details responses | Existing Create-to-Details tests plus malformed complete-response regression |
| D03 bounded legacy/deferred navigation | TrainingProgramsEntryPage owns pageKey dispatch; app routes retains ModuleAccess | Existing role/legacy/deferred routing tests; real refresh/403/404 regression |
| D01 ACTIVE visual state and accepted layout | Shared Badge replaces ProgramStatus; stack replaces redundant width rule | Existing screen tests; four real viewport checks |
| D04 provider boundaries/transaction concurrency | Private provider preconditions and projections consolidated only | Existing S1-S3 fresh identity/NOWAIT/atomicity/protection tests |

[Current verification](../../.agent/reports/uc03-refactoring-verification.md) records
actual results and retained differences. Historical S0-S3 evidence remains unchanged.
UC03 V10 is retained; remote UC05 2e060be still V10 is a separate integration blocker.

## Owner feedback trace - 2026-12-03

Owner59a04ae7 confirms satisfactory implemented business functionality and reports
duplicate Back controls, duplicated Barista program/notice content and auth loss
on refresh. Approved presentation changes preserve D01-D06/C01-C06/A-E/S1-S3.

| Existing responsibility | Corrected code | Required evidence |
|---|---|---|
| Deterministic logical navigation | Shared BackButton optional to; Training Create/Details/self Details/deferred reuse once; existing history callers unchanged | Complete nine-pattern/20 role-route Back audit, state/four-width and Create-to-Details checks |
| D03/D04 recipient-facing assignment | MyTrainingProgramsPage renders one current self card with actual enrollment assignedAt and one Details action | Card timestamp/one-action/privacy/search/retry tests and real8080 browser |
| D04 immutable notice history/atomicity | Existing AssignmentNotice/DAO/service/API and service.notices retained | Existing recipient/retirement/reactivation/immutable-time/rollback tests plus real recipient API |
| Shared UC01 refresh boundary | AuthProvider memory-only initialization + STATELESS bearer backend unchanged | Valid token accepted after browser reload while UI asks sign-in; explicit unresolved session/route distinction and unimplemented shared-contract proposal |

Old notice-list presentation assertions are replaced with card/no-history-navigation
assertions; notice API/security/history tests remain. Current verification/results
and complete file inventory are appended to the existing refactoring report. No S4
or new authentication infrastructure is claimed.


## Authorized S4 Edit - 2026-12-03

| Requirement / approved design | Implementation | Evidence |
|---|---|---|
| UC03 Edit / immutable creator / strict optimistic version | Controller PUT binder, TrainingProgramService.update, narrow SecurityConfig matcher | TrainingUpdateIntegrationTest invalid bodies/roles/scope/stale/real concurrent writers |
| BR01/02 identity eligibility and Trainer assignment | Existing provider batch, fresh program NOWAIT and sorted Skill locks | Current actor states, retained unavailable users, replacement scope and three-layer contention tests |
| Stable associations and historical protection | Aggregate differential synchronization, logical retirement/reactivation, protected-removal guards | Stable IDs/timestamps, max1000 replacement, protected Skill/enrollment/Trainer tests |
| D03/D04 atomic activation notices | Only new/reactivated enrollment activation list inserts notices in update transaction | Real PostgreSQL differential/notice assertions and four-table injected rollback tests |
| Shared Create/Edit form and safe navigation | TrainingProgramEditPage + existing form/selectors, List/Details canEdit actions | training.edit/read/routing tests and real8080 Edit/Cancel/Details/Barista acceptance |
| Conflict draft preservation and no unsafe replay | Original loaded version, explicit discard dialog, independent Details GET | Unit/UI stale draft and confirmed PUT-to-failed-GET retry evidence |

[S4 verification](../../.agent/reports/uc03-s4-verification.md) records actual results.
This slice does not complete UC03/S5 or resolve the separate UC01 refresh limitation.

## S5 complete standalone verification - 2026-12-03

Owner b081280a manually accepts Create, management List/Details, self-only Barista
programs, foundation alignment/UI cleanup/standard runtime, Edit and validation/
concurrent editing. S5 adds verification/publication preparation, no product code.

| Approved decision/flow | Actual boundary | Final evidence |
|---|---|---|
| D01 required metadata/minimum associations/ACTIVE/date/retained unavailable | TrainingValidation + TrainingProgram aggregate + shared form | Validation/create/update tests; real UI POST201/PUT200 including past date |
| D02 role/scope/immutable creator/reassignment | Narrow security matchers, identity context, fresh assigned-Trainer scope and reference guards | Manager/Trainer success, peer404/Barista-Admin403, reassignment and protected-history tests |
| D03 shared four management screens and Barista bridge | TrainingProgramsEntryPage, shared Create/Edit form, self-only DTO/card and legacy routes |185 frontend cases and real responsive/navigation/privacy acceptance |
| D04 activation notices | Enrollment activation identity + atomic notice insert + recipient read projection | PostgreSQL rollback/stable-ID/history tests and actual recipient API inactive/current counts |
| D05 C01-C06 provider agreements | Public Identity/Competency catalogs and TrainingParticipationFacade; no foreign DAO/entity access | Approved2026-12-01 owner-confirmed coordination; architecture/provider tests, Cuong final review pending |
| D06 working Class/physical adaptation | Persistent trainer/enrollment/Skill identities, DATE, @Version, audit/reference fields | Immutable V10, migration/final-set/version tests; full external academic sources still unavailable |
| A sorted identity -> fresh program -> Skill locks | Mandatory provider transactions, scalar preflight/refresh/NOWAIT | Real PostgreSQL three-layer lock/conflict tests and fresh account-state cases |
| B historical assessment | Persisted association/activation identity, current Trainer and protected links | Provider contract tests; actual UC04/05 consumer acceptance is not claimed |
| C immutable notice activation history | Per-activation notice time and active flag | Actual Barista notice API: reactivated recipient two notices/one active; removed recipient one inactive |
| D ORM parent version | Strictly increasing parent touch, @Version, atomic flush/protection | Metadata/association/version/stale/concurrent/rollback tests and two real editing sessions |
| E future consumer reads | Unimplemented consumer reads stay deferred; self-only existing reads are bounded | No new consumer endpoint or inferred evidence permission |

[S5 report](../../.agent/reports/uc03-s5-verification.md) records222 backend/185 frontend,
14 actual8080 acceptance groups, exact data/source preservation and publication scope.
Latest-main V11 merge preview is preparation only. CI, security disposition, Cuong
approval, actual downstream integration and reviewed merge remain official gates.

## Actual pending-merge consumer probe

The owner subsequently authorized resolving the existing UC03/main merge. Provider
and UC03 standalone checks remain valid (224 backend/185 frontend;14 actual UC03
groups on the combined clone), but actual consumers do not join the approved C03-C05
and A-D scope/reference/lock protocol. Unenrolled submission, out-of-scope Trainer
read/assessment, absent stable association references, post-submission reassignment/
retirement and program-lock bypass are reproduced with real HTTP/PostgreSQL.
[Merge evidence](../../.agent/reports/uc03-merge-verification.md) distinguishes these
blocked requirements from working positive consumer routes. No secure integrated
BR01/02 acceptance, canonical V11 deployment or UC DONE status is claimed.
