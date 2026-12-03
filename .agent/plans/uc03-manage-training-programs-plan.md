# UC-03 Feature plan - Manage Training Programs

Task IDs: UC03-P IN_REVIEW; UC03-I IN_REVIEW (S1-S4 owner accepted); UC03-V IN_PROGRESS (S5 local verification). Updated: 2026-12-03 (Asia/Saigon).
Requirement: FR-03; BR-01/BR-02 provider responsibilities; NFR-01/NFR-02.
Responsible member: Vo Nguyen Ngoc Bich; required reviewer: Tran Nguyen Minh Cuong.
[Official assignments](../../docs/TEAM_ASSIGNMENTS.md). Existing branch:
`feature/uc03-manage-training-programs`; no publication or branch change authorized.
Owner b081280a accepts all S1-S4 behavior and authorizes S5 final verification/manual
PR preparation. D01-D06/C01-C06/A-E and owner-confirmed2026-12-01 coordination remain
valid. [S5 verification](../reports/uc03-s5-verification.md) is the current disposition;
prior slice sections/reports retain their dated evidence. UC03 is not DONE.
Fresh origin/main e409830 includes UC05 V11 via PR5; local HEAD/main cd67229 remain
unchanged, UC03 branch0 ahead/9 behind. Canonical DB remains V1-V10. No merge or
SQL/history rewrite. Authentication Slice3 stays separate and blocked; its five
Task A documents are recoverably archived outside UC03 publication scope.

## Approved sources and scope

Authority: the owner's UC-03 S0 attachment `214c4a43-441c-4687-9ca1-adf0b1b8031e`
and its approved functional/UI direction; then approved report/design and recorded
decisions. English repository content and Vietnamese communication are mandatory.
Earlier UC-01/UC-08 coordination waivers do not apply to UC-03.

Read root AGENTS, official allocation, `.agent/AGENTS.md`, PROJECT_CONTEXT, TASKS,
DESIGN, all five `.agent/rules`, Git workflow, design system, feature/trace/report/AI
templates and PR template. Follow Requirements -> Use Case -> Sequence/Class Design
-> Feature Plan -> Review/Approval -> Code -> Tests -> Traceability -> Evidence ->
PR Review -> Merge. See [inspection evidence](../reports/uc03-s0-verification.md).

| Source | Inspected scope / authority / limitation |
|---|---|
| [Report](../../docs/requirements/sources/POSE%20Report_Group%2006.pdf) | 20 pages; SHA256 `5d3058fa38b07b08f38e380be6ddd2ad24e74e6ff7717aa7630243c8e8b94ffc`; text p5-7 FR/BR/NFR, p11 UC-03, p12-13 UC-04/05; p18 visually inspected |
| [Requirements](../../docs/requirements/README.md), [UC catalogue](../../docs/requirements/use-cases/README.md), [BRs](../../docs/requirements/business-rules/README.md) | FR-03/UC-03, exact approved success/errors, BR-01 enrollment and BR-02 assigned Trainer; old unimplemented statuses do not override merged source |
| [Design register](../../docs/design/README.md), [Class](../../docs/design/class-diagrams/README.md), [Sequence](../../docs/design/sequence-diagrams/README.md), [ERD](../../docs/design/erd/README.md) | Embedded conceptual model available; external Class/Sequence links retried and inaccessible; no approved physical ERD or recovered sequence messages |
| [UI system](../../docs/design/UI_DESIGN_SYSTEM.md) and current CSS/components | Existing Inter, semantic tokens, layouts and primitives govern this feature; historical fixture/status text is not business policy |
| [UC-01 onboarding](../../docs/api/uc01-onboarding.md), [Profile](../../docs/api/uc01-profile.md), [UC-02 API](../../docs/api/uc02-competency-models.md), [UC-08 API](../../docs/api/uc08-manage-users.md) | Current single-role/identity/account/version behavior, competency identifiers/protection and Admin-only directory retained |
| [UC-02 plan](uc02-competency-models-plan.md), [evidence](../reports/uc02-competency-models-verification.md), [UC-08 plan](uc08-manage-users-plan.md), [S0 evidence](../reports/uc08-s0-verification.md), [implementation evidence](../reports/uc08-manage-users-verification.md) | Patterns and historical verification only; older pending-merge statements are superseded by observed Git ancestry, not by an inferred DoD |

Approved scope: accessible list/detail, create/edit information, select existing
Skills, assign existing eligible Baristas, one responsible Trainer, role/resource
authorization, real persistence, notification post-condition and public training
contracts. Trainer/Manager are primary actors. Actor must be authenticated; competency
models exist. Creation/update persists linked skills and assignments and notifies
assigned Baristas. No deletion, lectures/lessons/videos/pricing/payment, evidence
submission, assessment/scoring/analytics/certification or unrelated dependencies.

### Git baseline and dependency status

Initial working tree/index were clean, already on the exact UC-03 branch. Remote:
`https://github.com/Jadey364/brewskill-platform`. `git fetch origin --prune` succeeded
after the sandbox denied writing FETCH_HEAD; an authorized elevated retry removed
the obsolete remote UC-04 branch reference, without deleting local work.
HEAD, local main and fetched origin/main all equal
`cd6722984701ec0e9d19811122d54d8dff85a517` (PR #4 UC-07 merge).
`HEAD...origin/main` ahead/behind = `0 0`; no UC-03-specific commits, remote UC-03
tracking ref or upstream configuration were present. No unfinished merge/rebase was
found. Switched to main, ran `git merge --ff-only origin/main`, returned to the
existing UC-03 branch and ran `git merge --ff-only main`: both already up to date.
No merge commit, stash, reset, rewrite, commit, push or PR action occurred.

| Dependency | Actual fetched-main observation | Readiness / remaining gap |
|---|---|---|
| UC-01 | PR #1 merge `408ba08`; implementation/fix `e2e22ce` is an ancestor | Real JWT/current identity, single role, account revocation, Profile/onboarding; no training eligibility/transaction guard yet. Full academic/session/CI/reviewer acceptance not established by S0 |
| UC-02 | PR #2 merge `1caa6cd`; implementation `8ade72b` is an ancestor | Real Group/Skill/Criteria CRUD, V8, long IDs/version/RESTRICT FKs; batch training validation/locking contract must be added by provider owner after approval |
| UC-08 | PR #3 merge `e301d26`; implementation `a645b5c` is an ancestor | Real ADMIN-only users/search/details/lock/unlock; cannot reuse its privileged directory for Trainer/Manager selectors |
| UC-04/05 | Main contains scaffold only for these modules; former remote UC-04 ref was pruned | No real downstream writer/reference schema/consumer acceptance. Cuong must agree and later implement consumers in his own scope |
| UC-07 | PR #4 integrated, V9 exists | Certification and placeholder analytics are unrelated scope; never modify or depend on their placeholder scores |

Merged is verified from fetched commit graph. Hosted CI results and identities of
approvers were not inspected; none of these UCs is newly marked DONE.

### Current implementation inventory and design discrepancies

Backend `backend/src/main/java/edu/hcmute/brewskill/training/` contains only README.
Frontend `frontend/src/features/training/` contains README, feature.js, fixtures.js
and a throwing/unconnected service.js. Fixture IDs are strings, skills/users are
names, and DRAFT/IN_PROGRESS are illustrative. No training tables, API, domain,
notification service, enrollment or responsible-Trainer contract exists on main.
Shared JSDoc `frontend/src/shared/types/domain.js` also describes a scaffold
TrainingTask; it does not require a persistent entity.

The p18 TrainingProgram shows programId, name, description, targetDate: DateTime,
createdById, baristas: List<User>, skills: List<Skill>. Its User association has
`1..*` at User and `0..*` at program; Skill association shows `1..*` ends. User is a
generic class: its association alone does not encode a BARISTA role predicate.
Together with the approved owner direction, propose at least one eligible Barista
and one Skill per formally created program; no draft workaround. Do not interpret
the reverse Skill cardinality as requiring every UC-02 dictionary Skill to already
belong to a program (UC-02 must create independent skills). Record this adaptation
for academic review. No TrainingTask, program status or responsible Trainer appears.

Proposed class amendments: separate assignedTrainerId from immutable creator,
explicit persistent skill/enrollment association identities and reference markers,
version/audit fields, calendar DATE instead of conceptual DateTime, and the minimal
ACTIVE contract below. BIGINT/Java long replaces conceptual int to match providers.
These are implementation adaptations, not edits to the official diagram. The owner
accepted this working design basis in D06 on 2026-12-01; full-source academic
alignment and applicable team coordination remain pending. No sequence messages are
invented; [trace](../../docs/traceability/uc03-manage-training-programs.md) maps UC
steps and proposed layer responsibilities only.

## Ownership and affected files

Paths below are **planned**, not created by S0. Java base `J` means
`backend/src/main/java/edu/hcmute/brewskill`; test base `T` means
`backend/src/test/java/edu/hcmute/brewskill`. Every relative path in the table is
relative to the repository root after expansion. No authorization is claimed yet
for future shared/provider edits.

| Path/layer | Primary owner | Planned change | Authorization / consumer impact | Reviewer |
|---|---|---|---|---|
| `J/training/controller/TrainingProgramController.java`, `TrainingExceptionHandler.java` | Bich | Narrow HTTP binding/envelopes/scoped failure translation | UC-03 direction; implementation waits for mandatory S1 entry gates | Cuong |
| `J/training/service/TrainingProgramService.java`, `TrainingParticipationFacade.java`, `TrainingFailure.java` | Bich | Management interface, scope/protection facade, sanitized failures | New contracts affect UC-04/05; agreement required | Cuong |
| `J/training/service/impl/TrainingProgramServiceImpl.java`, `TrainingParticipationFacadeImpl.java` | Bich | Transactions, actor/resource checks, diff edits and scope validation | No cross-module entity/DAO access | Cuong |
| `J/training/domain/TrainingValidation.java`, `TrainingProgram.java` under `entity/`, `ProgramSkill.java`, `ProgramEnrollment.java` under `entity/` | Bich | Invariants and persistent aggregate/associations | Owner D06 adaptation accepted; team/schema coordination pending | Cuong |
| `J/training/dao/TrainingProgramRepository.java`, `ProgramSkillRepository.java`, `ProgramEnrollmentRepository.java`; `mapper/TrainingMapper.java` | Bich | Scoped paged reads, row locks, explicit DTO conversion | Database proposal below | Cuong |
| `J/training/dto/{ProgramInput,ProgramView,ProgramSummary,ProgramPage,ParticipationScope,AssignmentOption,AssignmentOptions}.java` | Bich | Bounded management/provider DTOs | Proposed wire/internal contracts in API document | Cuong |
| `J/identity/service/TrainingIdentityCatalog.java`, `service/impl/TrainingIdentityCatalogImpl.java`, `dto/TrainingIdentityRef.java`, `dao/UserRepository.java` | Bich / identity provider | Minimal search, safe reference reads and transactional identity eligibility locks | Same member, different UC: exact prerequisite scope must be approved; UC-08 permissions unchanged | Cuong |
| `J/competency/service/TrainingSkillCatalog.java`, `service/impl/TrainingSkillCatalogImpl.java`, `dto/TrainingSkillRef.java`, `dao/SkillRepository.java` | Bich / competency provider | Batch resolve/validate and lock existing skills for training | Existing CompetencyService lists reused; no scoring/criteria mutation | Cuong |
| `J/common/config/SecurityConfig.java` | Shared, Bich responsible | Exact approved method/path/role rules only | Cuong agreement before coding; preserve credential CSRF and denyAll | Cuong |
| `backend/src/main/resources/db/migration/V{reserved}__training_programs.sql` | UC-03 / Bich | Forward training schema only | V10 candidate, NOT reserved; both members coordinate before writing SQL | Cuong |
| `frontend/src/features/training/{TrainingProgramsPage,TrainingProgramDetailsPage,TrainingProgramCreatePage,TrainingProgramEditPage,TrainingProgramForm,CompetencySelector,BaristaAssignmentDialog,TrainerSelector,TrainingProgramsEntryPage,MyTrainingProgramsPage,MyTrainingProgramDetailsPage,TrainingDeferredPage}.jsx` | Bich | Four management screens, reuse form; minimal own-assignment bridge/notification surface approved by D03/D04 | No practice feature edit | Cuong |
| `frontend/src/features/training/{service.js,feature.js,fixtures.js,training.css,README.md}` | Bich | API adapter, route metadata, detach fixtures from production management, token styles | Retain task route URLs with honest deferred presentation | Cuong |
| `frontend/src/app/routes.jsx`, `app/workspace/navigation.js`, `app/workspace/WorkspaceLayout.jsx` | Shared, Bich responsible | Training-specific page dispatch/roles/legacy entry/footer | Compatibility for Barista entry and other features; no global redesign | Cuong |
| `T/training/{TrainingValidationTest,TrainingProgramIntegrationTest,TrainingParticipationIntegrationTest,TrainingMigrationTest}.java`; `T/identity/TrainingIdentityCatalogIntegrationTest.java`; `T/competency/TrainingSkillCatalogIntegrationTest.java` | Bich | Unit and real provider/database/security/concurrency tests | Disposable Testcontainers; no shared test-infrastructure edits planned | Cuong |
| `frontend/src/features/training/training.test.jsx`, `frontend/src/features/training/service.test.js`, `frontend/src/app/routes.test.jsx` | Bich; shared route tests | Form/selectors/async/API/navigation regression | Preserve existing test cases | Cuong |
| `J/training/controller/AssignmentNoticeController.java`, `service/AssignmentNoticeService.java`, `service/impl/AssignmentNoticeServiceImpl.java`, `entity/AssignmentNotice.java`, `dao/AssignmentNoticeRepository.java`, `dto/AssignmentNoticeView.java` | Bich, approved D04 | Minimal training assignment notices only | No platform/email/queue; actual reservation/coordination required before S1 schema | Cuong |
| `docs/api/uc03-manage-training-programs.md`, `docs/traceability/uc03-manage-training-programs.md`, `.agent/plans/uc03-manage-training-programs-plan.md`, `.agent/reports/uc03-*.md`, `.agent/TASKS.md` | Bich | Plan/contracts/trace/evidence/task state | S0 changes limited to these documents | Cuong |
| `docs/TEAM_ASSIGNMENTS.md` migration ledger, migration README | Shared; Bich author | Record agreed reservation/evidence in later authorized slice | No reservation or general catalogue rewrite in S0 | Cuong |

No changes planned to package/POM/lockfiles, application.yml, API transport, global
CSS/tokens/primitives, Compose/deployment/CI, shared JSDoc scaffold types, or any
practice/assessment/analytics/recommendation/certification business file. Any later
need outside this list requires a plan update and applicable approval.

## Cross-module agreement

Detailed proposed endpoints/DTOs and failure behavior are in the
[API and integration proposal](../../docs/api/uc03-manage-training-programs.md).
Provider author is Bich; consumers practice/assessment are Cuong. They must record
agreement before dependent code; no message/review request has been sent externally.

| Contract | Source / provider -> consumer | Proposed semantics and compatibility | Approval state |
|---|---|---|---|
| C01 Identity eligibility | UC-01/08 -> training | Safe id/fullName/nullable email/role projections; ACTIVE + COMPLETED + exact requested role. Separate scoped search, never ADMIN directory privilege. Recheck/lock actor and selected references inside write transaction | Team agreement confirmed by owner96700883 |
| C02 Competency references | UC-02 -> training | Reuse group/skill GETs; new batch provider validates IDs and locks skills before link additions; immutable DTOs, RESTRICT FKs; no assessment protection just for enrollment | Team agreement confirmed by owner96700883 |
| C03 Enrollment/program skills | BR-01, UC-04 -> training provider | Current authenticated Barista + ACTIVE program + active enrollment + active skill link; stable enrollment/link IDs; missing/denied/stale fail closed | Team agreement confirmed by owner96700883 |
| C04 Trainer scope | BR-02, UC-05 -> training provider | Current authenticated Trainer equals responsible Trainer for program and Barista/skill associations; creator is never a permission shortcut | Team agreement confirmed by owner96700883 |
| C05 Historical reference protection | UC-04/05 writers -> training provider | MANDATORY outer transaction, same program row lock as edits; persist irreversible reference marks before consumer evidence/assessment insert; rollback together; consumers retain restrictive FKs to association IDs | Team agreement confirmed by owner96700883; no consumer code in UC-03 |
| C06 Assignment notices | UC-03 p11 post-condition | One durable in-app notice per enrollment activation, visible only to recipient after commit, new assignees on update | Owner D03/D04 approved; team agreement confirmed by owner96700883 |

Do not introduce cyclic module dependencies. Training never calls practice/assessment
DAOs or services to inspect history. Consumer writers call training; provider-owned
marks serialize protection. Test-only reference tables demonstrate provider failure
and FK behavior, not actual BR-01/02 integrated acceptance.

## Security and data

### Role/resource policy proposal

Preserve UC-01 JWT verification, database account/authorization-version revalidation,
ACTIVE/COMPLETED singleton roles, restricted onboarding denial, CSRF and memory-only
frontend session. `CurrentIdentityFacade` reads the validated principal; by itself
it does not lock/recheck the account for a later write. New identity provider must
perform that transactional recheck, without returning User entities.

| Actor | Management operations | Resource boundary / assignment permission |
|---|---|---|
| MANAGER | List/detail/create/edit | All programs in the current single application dataset; no organization schema exists. Owner approved this global interpretation in D02; do not invent tenant IDs |
| TRAINER | List/detail/create/edit | Only programs with assignedTrainerId = authenticated userId; creation defaults to self; forged alternative Trainer denied. Cannot reassign responsibility |
| BARISTA | No management list/detail/write or directory search | Separate self-only assigned-program projection/notices and downstream C03; never expose peer enrollments |
| ADMIN | No UC-03 management | No inherited Manager or Trainer permission |
| Anonymous, invalid/stale/locked/inactive/incomplete identity | Denied | Existing 401/403 and CSRF precedence retained |

Manager may choose an eligible Trainer and propose reassignment only before any
downstream reference exists for the program (D02). On reassignment, old Trainer loses
current management access immediately after commit; new Trainer gains it. Creator
remains immutable. Once referenced, reject reassignment with 409 until an explicitly
approved historical scope-transfer policy exists. No multi-Trainer feature.
No company/cohort/Trainer-Barista relationship exists in Identity; owner D02 approval accepts all
eligible Baristas as selector candidates. It
does not grant access to existing programs outside the Trainer's assignment.

### Approved validation direction - D01

Preserve exact approved strings: `Program Name is required.`,
`A training program must have at least one competency linked.`,
`Training program created successfully.` Approved planned min-Barista error:
`Please assign at least one Barista.`
Name trimmed 1-200, description optional <=2000, targetDate required ISO calendar
date, IDs positive long, nonnegative version required on update/forbidden on create.
D01 approves date-only representation and historical/past target dates;
past date means overdue, never completion or submission denial. Reject unknown
fields, null/duplicate/foreign/stale IDs, ineligible newly selected accounts,
invalid Trainer, empty final associations and excessive lists (approved planned max1000
Skills/Baristas each). Existing locked/inactive assignees remain visible and retained;
do not silently remove them on unrelated edits. Reactivation/new assignment requires
current eligibility. If responsible Trainer becomes unavailable, retain the link
for history; valid Manager may make metadata edits, but new assignments require an
eligible responsible Trainer. Apply the approved D01 direction with the agreed
provider eligibility contract; no silent loss of existing assignees.

### Approved lifecycle - D01

Owner review approves this lifecycle. Initial and sole state: ACTIVE after successful valid
creation. No draft, activation, pause, completion, archive, delete or transition API
in this UC. ACTIVE means a persisted assignable program; it is not an achieved
competency claim. Enrollment requires active program and eligible identity.
Submission requires active program, current enrollment/link and active Barista;
current responsible Trainer must remain eligible, otherwise fail closed until
Manager repairs scope. Completion conditions are intentionally undefined and
cannot be inferred from the target date. Passing targetDate only derives an overdue
display hint; it changes no authorization or lifecycle state. Status UI may reflect ACTIVE in its authorized later slice. Any future state/transition needs a new coordinated contract.

### Physical mapping and migration proposal

Current migration source is V1-V9 (identity V1-V7, competency V8, certification V9).
users.id and competency_skills.id are BIGINT identity PKs, roles in user_roles with
single-role constraints, dates/audit typically TIMESTAMPTZ, versions BIGINT.
The common ledger still ends at V7; it is not proof V8/V9 or V10 are unallocated.
At S0, Docker was unavailable. S1 entry inspection now confirms healthy Docker
and live successful V1-V8 matching source checksums; V9 remains unapplied live. Before implementation check actual history,
latest main/open PRs and both members' reservations. Candidate V10 is NOT reserved.
Never change V1-V9 or run reset/clean/repair to resolve collisions.

Owner-accepted working SQL shape (not migration SQL or a recovered academic ERD):

| Table | Columns and invariants |
|---|---|
| training_programs | id BIGINT identity PK; name VARCHAR(200) NOT NULL nonblank; description VARCHAR(2000) default ''; target_date DATE NOT NULL; created_by_id and assigned_trainer_id BIGINT NOT NULL FK users RESTRICT; status VARCHAR constrained ACTIVE under approved D01; version BIGINT >=0; created_at/updated_at TIMESTAMPTZ; downstream_referenced BOOLEAN default false |
| training_program_skills | id BIGINT identity PK; program_id FK training_programs RESTRICT; skill_id FK competency_skills RESTRICT; UNIQUE(program_id,skill_id); linked_at TIMESTAMPTZ; removed_at nullable; downstream_referenced BOOLEAN default false |
| training_program_enrollments | id BIGINT identity PK; program_id FK training_programs RESTRICT; barista_id FK users RESTRICT; UNIQUE(program_id,barista_id); assigned_by_id FK users RESTRICT; assigned_at TIMESTAMPTZ; removed_at nullable; activation_version BIGINT >=0; downstream_referenced BOOLEAN default false |
| training_assignment_notices (conditional D04) | id BIGINT identity PK; enrollment_id FK training_program_enrollments RESTRICT; activation_version BIGINT; recipient_id FK users RESTRICT; created_at TIMESTAMPTZ; UNIQUE(enrollment_id,activation_version); no email payload or credentials |

Index all referencing FKs and common responsible-Trainer, active enrollment and
recipient notice access paths. Membership is `removed_at IS NULL`. Retirement preserves
rows; reactivation reuses the same association ID, revalidates eligibility, and
increments enrollment activation_version. Do not allow client control of audit,
reference flags, status, recipient or activation version. Minimum association counts
are aggregate invariants checked in the locked transaction; use checks/FKs/unique
constraints for row invariants, not unsupported cross-table CHECK expressions.
No duplicated User/Role/Skill/Group/Criteria tables, seeded business data or TrainingTask.

### Transactions, historical retention and concurrency

Create program, links, enrollments and notice rows in one transaction; failure at
any point rolls back everything. Notice reads expose only committed rows. Update
locks program, checks request version and resource scope, computes additions,
retirements/reactivations, retains unchanged rows/IDs, updates version/audit, then
flushes all changes. All successful aggregate edits advance version even when only
associations change. No delete-all/reinsert. Referenced link/enrollment retirement
and referenced-program Trainer reassignment return 409 ASSOCIATION_IN_USE.

Agree a lock protocol: identity provider locks the sorted union of actor and relevant
new/changed account IDs with NOWAIT and refreshes eligibility/version; program row
locks serialize edits and consumer protection; competency batch locks skills sorted
by ID. Consumer writers use the same identity -> program -> skill order before their
own persistence. If multi-program operations are later needed, define sorted program
order first. NOWAIT/bounded lock failures return conflicts, no automatic write replay.
This proposed protocol must be tested against UC-08 lock/unlock, Profile and Manager
approval, including caches/reloads; it is not proven safe by the existing principal.

Future UC-04/05 writers invoke a MANDATORY training method inside their write
transaction, validate actual context and mark referenced program/link/enrollment
before saving evidence/assessment. Committed marks cannot be cleared through UC-03.
Rollback removes marks with failed evidence. Restrictive consumer FKs backstop
retention. A read-only precheck outside the write transaction is not authorization.
New reference marks advance the ORM aggregate version to invalidate stale edit forms;
repeated unchanged protection is idempotent as specified in refinement D;
returned scope DTO contains the post-protection version. This is a contract proposal,
not permission to modify consumer modules. Old skill labels remain live UC-02 data
until its assessment protection; future evidence/rubric snapshots belong to a
separately agreed consumer contract, not duplicated training competency models.

### Approved minimal notification design - D04

No existing assignment notification infrastructure was found. Owner D04 approves durable
training-owned in-app notices, atomically inserted for each initial/newly reactivated
enrollment and visible to the recipient only after successful commit. No pre-commit
UI push, external mail, broker, scheduler or new dependency. Unchanged assignees get
no duplicate notice on metadata edits; a new activation gets exactly one. Notice
insertion failure rolls back the program update rather than falsely reporting full
success; fetch failure later shows retry while preserving the stored notice.

Display notice on a minimal training-owned Barista assigned-program entry (D03),
with program name/target date and links only to approved own-program projections.
No peer names, progress, scores or standalone generic notification center. Archived
assignment notices remain visible to the recipient but an ended enrollment must
not authorize details/submission. API must distinguish an inactive assignment notice
from an active link. Owner D04 accepts in-app delivery as fulfilling the post-condition. Email,
brokers, schedulers and generic notification infrastructure remain excluded.
An event log or mock alone is not notification acceptance.

## UI screen and route plan

Reuse DashboardLayout, Sidebar/Topbar/PageHeader, Card/Table/Input/Textarea/native
date Input/Checkbox/Select/Dialog/Tabs/Alert/LoadingSpinner/EmptyState and existing
Button/BackButton. Verified tokens match espresso #49352B, caramel #B78658, cream
#FAF8F5, white, beige #F2ECE5, charcoal #292524 and Inter Variable. Consume CSS vars;
no duplicate colors/primitives or global design-system changes.

| Screen | Real-data composition / behavior |
|---|---|
| Training Programs | Search, New Program, paged scoped table: Program, Target Date, Competencies, Assigned Baristas, Actions (View Details/Edit); no fictional progress. Loading/error retry; exact empty title `No training programs yet.` and description `Create your first training program by selecting competency skills and assigning Baristas.` |
| Create Training Program | One page, Program Information + Linked Competencies grouped/searchable from UC-02 + Assigned Baristas Dialog; eligible Trainer select for Manager/self default for Trainer; summary counts/date; Cancel/Create Program. No wizard/free-text IDs |
| Training Program Details | Header with description/date and authorized Edit; summary counts; local Overview/Competencies/Baristas tabs. Read real created-by/Trainer and safe relevant identities; missing historical email/date shown honestly |
| Edit Training Program | Same TrainingProgramForm as Create, loaded current DTO/IDs/version; Cancel/Save Changes. Preserve selections on failure, stale-write reload choice, show referenced-removal error, no automatic conflict retry |

Selections stay local until one complete submit; no assignment API side effects
while checking boxes or closing Dialog. Disable duplicate submit while pending;
cancel navigates to list/details. Success shows `Training program created successfully.`
then navigates to the new details. Because shared apiRequest returns only data,
show the exact approved UI message in the page; do not change shared transport.
Field validation associates messages with controls; server ErrorResponse has no
field-errors map, so map known codes/messages locally and retain a form-level Alert.
Handle out-of-order searches, cancellation/unmount and deleted/stale selected IDs.
Keep selections across search/pagination; allow optional null emails.

Routes remain `/workspace/:role/training/programs`, `/new`, `/:recordId`,
`/:recordId/edit`. Existing BARISTA list/detail visibility conflicts with management
policy: propose TrainingProgramsEntryPage redirect BARISTA to new training-owned
`training/assigned-programs` (MyTrainingProgramsPage, self-only projection and notices),
Trainer/Manager to management. Legacy Barista detail redirects to the self-only
`training/assigned-programs/:recordId` detail projection (MyTrainingProgramDetailsPage)
with no peer enrollment data; API remains separate.
Owner D03 approves the minimal Barista bridge as a dependency projection,
not a fifth management screen or UC-04 implementation.

Existing `training/tasks`, `training/tasks/:recordId` remain routable but use an
honest deferred EmptyState with Back/View Training Programs instead of sample task
records. `training/assignments` remains routable and points to the accessible program
list to select a program and use the unified Edit form; no separate save/assignment
workflow. Do not delete these URLs or alter `practice/tasks` or its navigation.
Remove task sections from real program details and detach fixtures only for training
dispatch; do not change the generic FeatureModulePage used by other modules. Any
Barista bridge detail UI may reuse the read-only info/competencies portions while
excluding Baristas/creator-sensitive metadata. Date/status rules follow D01.

At >=1024 use existing dashboard/sidebar and flexible form summary; at 640-1023
use existing drawer and reduced padding; below640 stack sections/actions, scroll
tables within labeled region, no page overflow. Verify 320/390/768/1440 widths,
44px controls, keyboard Dialog focus/restore/Escape, accessible tabs/errors and
empty/no eligible users/no competency models states. No data means an actionable
dependency message, not fabricated metrics or fixture fallback.

## Implementation slices and dependencies

S0 is owner-reviewed. S1 has conditional authorization after all entry gates;
S1 authorization is not permission to execute S2-S5. Exact file paths are in the ownership table.

| Slice | Planned file set and result | Entry / exit gates |
|---|---|---|
| S0 | This plan, API, trace, S0 evidence, AI log; UC03-P task row | Inspection/document checks complete; owner design review completed; team gates remain |
| S1 Foundation | All training entity/DAO/domain/DTO/interface files; initial impl foundation; identity/competency provider files and tests; agreed forward migration; SecurityConfig only if necessary (no unfinished endpoints); approved notice schema | D01-D06 approved, both-member contract/migration coordination, diagram decision; real PostgreSQL migration/rollback/FK/provider/authorization tests pass |
| S2 Create | TrainingProgramController/ExceptionHandler and ServiceImpl create; frontend service.js, TrainingProgramCreatePage/Form, selectors/Dialog, training.css, feature metadata/routes; training unit/integration/frontend tests | S1 reviewed and S2 authorized; atomic real create and exact errors/success; persist durable notices now so no missing creation events before S5 |
| S3 List/details | ServiceImpl/DAO/DTO paged reads; TrainingProgramsPage/DetailsPage/EntryPage, MyTrainingProgramsPage + safe self detail, TrainingDeferredPage; route/navigation/footer integration, assignment notice read API/service, route/read tests | S2 reviewed and S3 authorized; real scoped list/detail/search, own-only assignment/notice display, route compatibility/responsive states |
| S4 Edit | ServiceImpl diff/version/protection logic, TrainingProgramEditPage and shared Form, association repositories, edit/concurrency/UI tests | S3 reviewed and S4 authorized; immutable IDs/history, permitted additions/removals/reactivations and Trainer rules, stale writers fail |
| S5 Integration/verification | TrainingParticipationFacadeImpl and participation tests finalized; notice delivery/failure tests; training tests/evidence/API/trace/AI/manual instructions, planned screenshots, PR draft text in evidence | S4 reviewed and S5 authorized; real provider checks and applicable full gates; downstream actual BR acceptance only when Cuong integrates consumers |

Boundary refinement: notification durable write/schema must be established in S1/S2,
not first added in S5, to avoid successfully creating programs without notification
records. S5 verifies complete delivery. Owner D04 approves this sequencing: schema S1, writes S2/S4, reads/UI S3 and
final verification S5, without expanding notification scope.

## Verification, traceability and completion

S0 runs documentation checks only: relative links/anchors, templates, ownership,
flow coverage, intended-vs-existing paths, English content, proposal status,
diff scope/whitespace and final Git identity. No production/runtime acceptance.

Planned meaningful checks after authorization:

| Coverage | Required result / evidence |
|---|---|
| Main p11 steps1-6 | Trainer/Manager real list -> one-page create -> existing skill/user selection -> atomic PostgreSQL rows -> exact success/details -> recipient sees persisted assignment notice after commit |
| Alternate2a | Load same form, modify metadata/skills/Baristas, retain unchanged IDs, diff additions/retirements, reactivation/notice rules, refresh persistence |
| Exceptions2.1/3.1 | Exact required-name/no-competency errors; state retained; invalid/empty Baristas, date/length/IDs/version/duplicates/unknown fields fail with zero partial rows |
| Authorization | Anonymous/expired/revoked/locked/inactive/incomplete denied; BARISTA/ADMIN management denied; cross-Trainer IDOR denied on list/detail/update/selectors; forged actor/creator/Trainer fields rejected; Manager policy verified |
| References/concurrency | UC-08 lock vs selection; Skill delete vs creation; same-version concurrent edits; consumer protection vs removal/reassignment; NOWAIT bounded conflicts; rollback leaves no associations/notices/marks; safe failures expose no existence/private fields |
| Public contracts | Real identity/UC-02/UC-08 provider integration; current enrollment/link/Trainer scope; stale/missing/removed denied; mandatory transaction; FK/history protection with provider fixtures explicitly labeled. Cuong real evidence/assessment tests separately required |
| Frontend | Search/grouping/paged multi-selection/Dialog cancel; create/edit reuse; disabled pending submission; errors/network failure preserve draft; no fixture fallback; authorized navigation and self-only bridge; notice retry/inactive assignment handling; responsive/keyboard tests |
| Migration | Fresh V1-next and V9-next PostgreSQL upgrade, existing rows/checksums intact, constraints/indexes, no seeded data; inspect each real environment history before applying |
| Regression | Existing authentication/onboarding/Profile, UC-02, UC-08, routes/shared primitives and unrelated feature navigation remain passing |

On Windows run backend `./mvnw.cmd --batch-mode verify` (Java17; existing Spotless,
ArchUnit, JUnit/Mockito, Testcontainers and JaCoCo), frontend `npm ci`, `npm run lint`,
`npm run test:run`, `npm run build`, root `docker compose config --quiet`. Run actual
affected UI/API/PostgreSQL and health at `http://localhost:8080` with existing approved
runtime configuration, retaining volumes/data. No automatic environment reset or
unapproved rebuild/configuration change. Record commands and actual results, failure
limits, screenshots and no secrets under `.agent/reports/uc03-manage-training-programs-verification.md`
and its evidence directory. S0 does not create fake runtime screenshots.

Maintain API + [sequence/class trace](../../docs/traceability/uc03-manage-training-programs.md),
main/alternate/exception test mapping, substantive AI log and observed commit/PR/CI
evidence per templates. Official DoD still requires full frontend/backend/data,
relevant real integrations, documented agreed contracts, trace/evidence, passing
applicable CI, explicit Cuong PR approval and merged PR with no blocking regression.
Mocks/provider probes cannot establish final BR-01/BR-02 consumer acceptance.

## Owner review decisions and S1 entry gates

Authority: owner attachment `efb07c83-7b86-4a16-988c-7c536ac2bcd0`, received
2026-12-01. It approves S0 functional/UI/architecture direction and conditionally
S1 only; no commit/push/PR/merge or S2 authorization. No inherited coordination waiver.

| Decision | Recorded owner decision | Remaining gate |
|---|---|---|
| D01 | APPROVED: ACTIVE only, min1 Skill/eligible Barista, exactly1 responsible Trainer, bounded unique positive IDs, required DATE/past allowed, no automatic completion, preserve unavailable retained assignees | Implement/test only after entry gates; no repeat owner design approval |
| D02 | APPROVED: Manager current single dataset; Trainer assigned scope/self default; immutable creator; Manager reassignment before references only; minimal eligible selectors; BARISTA/ADMIN management denied | Actual C01-C05/shared-file agreement with Cuong |
| D03 | APPROVED: four screens/shared form, self-only Barista bridge/legacy redirects, task URLs deferred, assignment through Edit, no practice/tasks changes | Implement in planned slices, shared-impact agreement |
| D04 | APPROVED: durable training notices per activation; schema S1, writes S2/S4, reads/UI S3, verification S5; recipient-only, atomic rollback, no external delivery | Activation-history refinement C below and team agreement |
| D05 | Technical C01-C06/file-scope direction APPROVED, coordination explicitly NOT waived | No actual Cuong agreement supplied or found; obtain recorded provider/consumer/shared-scope acceptance before coding |
| D06 | Documented conceptual-to-physical adaptation ACCEPTED as working basis; external diagram limitation remains; migration reservation NOT granted | Both members agree actual next version, check authenticated open PR/reservation evidence, preserve academic/team coordination |

### Required contract refinements A-E - prepared for team agreement

These refinements implement the owner's review requirements as a concrete design
for Bich/Cuong agreement. They are documentation, not implemented or concurrency-tested.
No additional production file beyond the existing inventory is introduced by them.

**A - Identity discovery, locking and refresh.** For edit/submission/assessment,
start with a training-owned scalar preflight of programId, assignedTrainerId and
program version; do not materialize a managed aggregate as an authoritative snapshot.
Build the complete identity ID union before taking locks: actor + preflight current
Trainer + requested replacement Trainer (edit) + all requested Barista IDs (edit,
including retained ones). Create has no existing program: actor/requested Trainer/
requested Baristas are known from validated input. Submission needs current Barista
actor + preflight Trainer. Assessment needs current Trainer actor; do not impose
current eligibility on the historical submitting Barista.

Identity provider locks the sorted union NOWAIT, then performs authoritative fresh
reads of account/version/roles/defaults/onboarding. It must not rely on a cached
findById after a native lock. It owns scalar reads or explicit refresh internally
and never clears a caller's persistence context or leaks User entities. Locking a
retained unavailable user does not make eligibility mandatory for unrelated edits;
training determines additions/reactivations from the locked current aggregate.

Next lock program NOWAIT and reload its scalar fields and association rows, compare
preflight assignedTrainerId/version, request version when present, and resource scope.
If discovery was stale, roll back with409; never acquire a newly discovered identity
while holding program or silently retry the write. Only then validate new versus
retained user eligibility from the locked identity projections, and lock selected
competency Skills in sorted ID order through the provider. Fresh Skill projections
must follow lock acquisition; FK/row versions handle disappearance/staleness.

All required user locks precede program, which precedes Skill. Future UC-05 must
call training scope before CompetencyAssessmentCatalog.protectForAssessment and its
own persistence. Current UC-08 takes sorted user NOWAIT locks; Profile locks its
owner; Manager approval locks actor then requester with waiting locks. Training
NOWAIT prevents waiting while holding a different user/program/Skill row. Current
UC-02 takes group/Skill locks but never a training program or a later identity lock.
A newly agreed provider must set bounded acquisition (NOWAIT/transaction-local
lock timeout) without changing shared transaction defaults. This is a reviewed
source-compatibility hypothesis, not proof: concurrent real PostgreSQL tests against
lock/unlock/Profile/approval/Skill edit-delete and discovery races remain required.

**B - Historical assessment.** New submission requires current ACTIVE/COMPLETED
Barista, eligible responsible Trainer and current enrollment/Skill link. It captures
programId, programSkillId, enrollmentId, enrollmentActivationVersion and skillId as
immutable references in the future evidence write. The training scope transaction
protects those rows before the actual consumer insert; rollback is atomic.

Assessment of an existing valid submission is a separate operation. The trusted
UC-05 service first loads real persisted evidence through agreed UC-04 access and
validates its lifecycle; client-supplied association IDs are not evidence proof.
It calls training using persisted program/link/enrollment/activation identifiers.
Training derives the Barista from that enrollment, verifies association ownership,
reference protection and activation identity, and authorizes the current responsible
ACTIVE/COMPLETED Trainer. It does NOT require the historical Barista to be currently
ACTIVE/COMPLETED, and does not compare the submission's old program version with the
current edit version. Locking/inactivation does not delete or invalidate evidence.
A wrong association/activation or invalid evidence lifecycle fails closed. Referenced
retirement/reassignment stays prohibited by D02; any future retention exception needs
an agreed contract amendment. Exact persisted evidence lifecycle remains Cuong's
UC-04/05 contract responsibility; no consumer functionality is implemented in S1.

**C - Notice activation history.** Enrollment identity is stable; each activation
has its own monotonically increasing activation_version (initial0). Notice stores
immutable enrollment_id, activation_version, recipient_id and creation/assignment
time of THAT activation. Use notice creation time for displayed assignedAt, never
the mutable enrollment assigned_at after reactivation. Compute assignmentActive as
program ACTIVE AND enrollment.removed_at IS NULL AND notice.activation_version equals
enrollment.activation_version. An old notice remains false after a later reactivation;
the new activation gets one different notice. Read recipient comes only from current
identity. Keep FK to stable enrollment ID; do not add an FK from a historical notice
version to the mutable current version that would prohibit reactivation/history.

**D - ORM versioning.** TrainingProgram uses one ORM @Version BIGINT field, initial0;
never manually increment/set it or combine native version updates with ORM versioning.
Every successful aggregate edit, including association-only changes, touches parent
updated_at to a strictly later millisecond (max(clock instant, prior plus1millisecond))
and flushes the managed parent, so ORM performs the version predicate/increment.
No bulk child-only save path may bypass this aggregate touch. First committed
reference protection, and protection of another previously unprotected association,
also touch/flush the parent and advance version because edit-removal/reassignment
permissions changed. Repeated protection that changes no mark is idempotent and need
not advance version. Rollback restores marks/version. Read-only checks do neither.
Consumers retain association/activation IDs; program version is an edit precondition,
not a reason to reject historically valid evidence. Tests must prove exact version
behavior with the actual ORM; no concurrent acceptance has yet been claimed.

**E - Future consumer reads.** Proposed future internal read operation
getMyTrainerProgramScopes(page,size) derives current Trainer from backend identity,
returns only assigned program IDs/version and bounded necessary scope, and accepts no
arbitrary trainerId or baristaId. UC-05 may use it to filter its pending evidence
query, then reauthorize the real write through B above. Scope read grants no evidence
read permission by itself and cannot authorize a cached write. No HTTP endpoint,
pending-assessment query or assessment code is registered/implemented in S1.

### Historical entry gate register (superseded by final owner confirmation)

| Gate | Observed status | Action needed |
|---|---|---|
| Owner S0 decisions/S1 conditional scope | PASS: recorded above | No repeat D01-D04/D06 working-design approval |
| Latest baseline/integrated source | PASS: fetched origin/main remains cd6722984701ec0e9d19811122d54d8dff85a517, HEAD divergence0/0; UC-01/02/08 ancestors verified | Revalidate again before actual implementation if work resumes later |
| C01-C06 and shared/provider agreement | BLOCKED: no actual Cuong decision evidence supplied/found | Record Bich/Cuong agreement on A-E, identity/competency additions, exact shared file scope and downstream responsibilities; no external message has been sent |
| Migration reservation | BLOCKED: V10 candidate only; code V1-V9, live V1-V8; GitHub open-PR read unavailable (unauthenticated API404) | Obtain authenticated open-PR/reservation check and both-member agreed version/author/scope record before SQL |
| EXT-DESIGN/FND-05 | Owner working adaptation accepted; global full-source academic alignment remains open, no new exact diagrams recovered | Cuong review must record the UC-03 scoped adaptation; do not mark global FND-05 DONE or reopen already accepted owner design |
| FND-06 | BLOCKED for UC-03 contracts: actual two-member agreement absent | Record C01-C06 agreement; leave unrelated global contract work open |
| UC03-I dependency disposition | NOT CLEARED by merge alone: TASKS lists UC01-V TODO, UC02-V IN_PROGRESS, UC08-V IN_PROGRESS | Supply formal verification/dependency evidence or explicit owner decision allowing S1 against merged providers while these V tasks remain open; do not mark them DONE |
| Docker/PostgreSQL | PASS availability: Docker29.5.3, four healthy services, read-only PostgreSQL history success V1-V8 | No need to ask owner to start Docker. Live V9 upgrade is not authorized by this inspection; plan both V9->reserved and actual-live V8->reserved paths in disposable tests |

TASKS permits dependent implementation with approved contracts and actual providers,
but also explicitly names the unfinished V tasks as UC03-I dependencies. It does
not provide an automatic rule equating merge with those gates. This inspection
therefore records the dependency ambiguity and requires a scoped owner disposition
or actual verification evidence; it does not infer an inherited waiver or demand
unrelated global UCs be marked complete.

No migration SQL, production code, tests, endpoints or UI are written while these
mandatory gates remain unresolved. S1-only foundation needs no new public security
matchers until a real authorized endpoint exists; keep unfinished routes denied.
S2 remains unauthorized and cannot be inferred from conditional S1 authorization.


## Final owner coordination and S1 execution authorization - 2026-12-01

Team coordination confirmed by the project owner on 2026-12-01.
Source: attachment 96700883-712e-4ce3-b5a1-cc1ada3c4413. This covers D01-D06,
C01-C06, refinements A-E, responsible Trainer/enrollment/history/locks/notices,
provider/shared scope, Cuong downstream UC-04/05 responsibilities and working
Class/Sequence adaptation. It is owner-reported actual coordination, not a direct
Cuong message or a prior-UC waiver. Cuong remains required other-member PR reviewer.
The owner explicitly allows S1 against merged UC-01/02/08 while formal V tasks stay
open; regression/provider tests and later real consumer acceptance remain mandatory.

Fresh fetch confirms unchanged cd67229 baseline, divergence0/0, seven prior documents
preserved. V10 is now recorded in the official allocation ledger before SQL creation,
after checking all available local/fetched branches and live V1-V8. No competing
version/reservation was found; authenticated open PR contents remain unavailable
(no gh CLI). Latest source V9 is tested in disposable upgrades, never deployed live
by this task. These observations supersede historical BLOCKED entry conclusions;
S1 proceeds, with no public endpoint/UI/create/list/edit/downstream implementation.


## S1 implemented scope and file-level refinements

V10 adds all four approved tables, restrictive FKs, stable unique associations,
logical retirement, enrollment activation version, immutable notice activation/time,
indexes and audit/version constraints. No V1-V9 bytes or live schema were changed.

Implemented TrainingValidation, ProgramInput/ParticipationScope, four entities,
training repositories and TrainingMapper. TrainingProgram owns association methods
and minimum/count/reference invariants; ORM @Version advances via parent touch,
including association-only edits and newly committed reference marks.
TrainingProgramServiceImpl implements both public TrainingProgramService and
TrainingParticipationFacade foundations; a separate duplicate facade implementation
is unnecessary. Operations validate/lock new assignment references, guard management
scope and guard/protect internal submission/assessment scope. No complete create,
list/details/edit orchestration, HTTP controller or external consumer was added.

Identity adds TrainingIdentityCatalog/Impl and TrainingIdentityRef, with narrow
candidate queries and fresh scalar account projections after existing NOWAIT locks.
Competency adds TrainingSkillCatalog/Impl and TrainingSkillRef with sorted NOWAIT
locks and fresh scalar refs. Only the two provider repositories changed in existing
production source; SecurityConfig remains unchanged because S1 opens no endpoints.

Tests: TrainingValidationTest, TrainingProgramIntegrationTest, TrainingMigrationTest
and TrainingArchitectureTest under backend/src/test/java/edu/hcmute/brewskill/training.
Provider integration tests are consolidated in the training integration class so
one real Identity/Competency/PostgreSQL fixture exercises the full lock order.
The discovery-race test uses a spy only as an interleaving hook, delegates to the
real provider SQL and commits a competing real PostgreSQL update; no fake eligibility
or scope result replaces providers. Existing CompetencyIntegrationTest needs numeric
Flyway version comparison: textual '10' < '8' incorrectly included V10 in V1-V7
checksum assertions. The predicate now compares integer versions, preserving the
exact seven historical checksum assertions. No test or migration is weakened.

No other-owner business module, frontend, manifests/lockfiles, common security,
Compose/deployment/CI or global test infrastructure changed. No duplicate planning
document or speculative Create API was created. Runtime verification and remaining
consumer/hosted-review limitations are recorded in the existing S1 report.


S1 completion evidence: backend 149 tests (30 new S1), 0 failures/errors/skips,
Spotless, ArchUnit, JaCoCo and JAR pass; frontend npm ci/lint/96 tests/build pass;
Compose config and existing health UP. Source V1-V9 and live V1-V8 are preserved.
Final S1 verdict READY FOR S2; readiness does not authorize S2. No commit/push/PR/
merge or whole-UC DONE.

Final timestamp refinement verified on 2026-12-02: full Maven verify exit0, 149 tests
including 30 S1; parent touch advances at least 1 ms even for a near/regressing clock.


## S2 authorization and file-level execution scope - 2026-12-03

Owner attachment b57c2790-50a8-4dc9-953b-3588cc124018 approves S2 ONLY and extends
merged UC-01/02/08 dependency authorization to S2, while their V tasks stay open.
Team coordination confirmed by the project owner on 2026-12-01 remains valid;
Cuong is still required other-member PR reviewer. Existing 40-file S0/S1 working
tree was fingerprinted before S2 changes. Fresh fetched main remains cd67229 and
0/0 divergence. New remote UC-05 branch is not integrated and is not edited.

Backend: extend existing TrainingProgramService/Impl/Mapper with one atomic create;
private validated-reference result is shared with existing MANDATORY foundation,
while the create method itself uses REQUIRED interception. Add ProgramView,
AssignmentOption/AssignmentOptions, TrainingProgramController and scoped handler.
Identity adds TrainingIdentityPage/eligiblePage using a counted paged query and
repeatable-read selector snapshot; preserve eligibleUsers compatibility. Training
never imports UserRepository. SecurityConfig opens POST /training-programs and
only the two exact GET assignment-options paths; every unfinished path stays denied.
No migration/config/dependency changes. Explicit version property is forbidden on
HTTP create, including JSON null; DTO structure/type binding enforces integer IDs
without truncation, then existing TrainingValidation owns business validation.

Frontend: implement CreatePage, reusable TrainingProgramForm, CompetencySelector,
BaristaAssignmentDialog, TrainerSelector, service.js, training.css and narrowly
route the existing training-program-new page to real code. Existing shared API/UI/
layouts/tokens are reused. Shared form takes initialValues/onSubmit and submit label
for future Edit, but no Edit implementation. Selection changes remain local; Dialog
Cancel discards its local draft. Keyed/cancelled reads reject stale responses; safe
integer checks reject rounded IDs. POST is never automatically retried.

Temporary authorized S2 success state renders actual returned ProgramView name/id/
counts and links to existing authorized workspace, not fixture list/details. S3 will
replace it with official real Details navigation. Program listings/details/Edit,
notice reads/UI, Barista projections and downstream consumers remain deferred.

Tests/evidence: new TrainingCreateIntegrationTest and training frontend/service
coverage; retain all149 backend and96 frontend tests. Real isolated V10 runtime,
Manager/Trainer UI/API/PostgreSQL create, failure/rollback, role denial, screenshots
at320/390/768/1440 and keyboard/Dialog behavior required. Update existing API/trace/
AI/TASKS and new uc03-s2-verification.md. Assess current npm audit without upgrades.
No commit/push/PR/merge, main edits, live DB changes or S3 work is authorized.


## S2 execution outcome - 2026-12-03

Implemented the scoped file-level plan above. Maven verify passes163 tests
(all149 baseline plus14 S2), including ArchUnit/Spotless/real PostgreSQL failures
and concurrent locks. Frontend npm ci/check passes114 tests (all96 baseline plus18
S2), lint and build. Compose validates. Real isolated V10 Manager/Trainer API/UI
acceptance passes18 check groups with persisted notices, rollback, upstream
providers, keyboard/Dialog and four responsive widths;11 screenshots inspected.
Current six npm audit findings are assessed without changing package/lockfiles.
See [S2 evidence](../reports/uc03-s2-verification.md) for actual commands, limitations
and every changed/new file. All40 original working-tree files remain; S1 methods
were extended safely and its guard/migration/test behavior retained. Live V8 was
not migrated. No commit/push/PR/merge occurred. S2 verdict READY FOR S3 is local
slice readiness; explicit S3 authorization, Cuong PR review and full-UC gates remain.


## S3 authorization, baseline and implementation plan - 2026-12-03

Owner attachment4024b7a7-2608-4d10-9289-265811639e6d authorizes S3 ONLY and
extends scoped use of actual merged UC01/02/08 providers, with upstream V tasks open.
The project owner manually tested S2 and confirmed satisfactory functionality.
D01-D06/C01-C06/A-E and owner-confirmed2026-12-01 coordination remain valid. Bich
owns the complete slice and provider/shared UI/security changes; Cuong remains the
required other-member PR reviewer. No new human review/consumer acceptance inferred.

Entry: preserved all72 S0/S1/S2 files (11 tracked/61 untracked), fingerprinted and
archived original bytes in ignored work/uc03-s3 before editing. Fresh fetch exit0;
HEAD/main/origin/main remain cd6722984701ec0e9d19811122d54d8dff85a517, divergence0/0;
index empty, no unfinished operation. Runtime S2 PostgreSQL remains running with
11 programs,20 Skill links,19 enrollments and19 notices, including owner's manual
data. Never stop this tmpfs container to refresh application source.

Actual coordination risk: fetched origin/feature/uc05-assess-performance at bf8d327
contains V10__practice_and_assessments.sql, colliding with reserved/applied isolated
UC03 V10__training_programs.sql. It also changes shared SecurityConfig/routes/Skill
provider files. No branch integration, migration rewrite/renumber or other-owner
edit is authorized or performed. S3 has no schema change and can proceed isolated;
pre-merge coordination must resolve numbering/applied-history and contract overlap.
Authenticated open-PR contents remain unavailable; do not infer no PRs from404.

### S3 file-level scope and approved read design

| Paths / layer | Owner / planned work | Contract and boundaries |
|---|---|---|
| training/dao/TrainingProgramRepository, ProgramSkillRepository, ProgramEnrollmentRepository | Bich; scoped paged IDs, batched summary counts, scoped Details and active associations | Scope in SQL before search/count/page; correlated active counts; no entire-directory/in-memory permission filter |
| training/dao/AssignmentNoticeRepository | Bich; recipient-scoped counted projection | Immutable notice time, current activation formula; newest time/id first; no write/read-state mutation |
| training/dto/ProgramSummary, ProgramListRow, TrainingPage, MyProgramSummary/MyProgramView, RequiredSkill, AssignmentNoticeView | Bich; immutable safe dedicated read projections | Existing ProgramView reused only for authorized management; Barista receives own assignment and Skills, never peers/management flags |
| identity/service/TrainingIdentityCatalog + impl | Bich; MANDATORY readReferences bounded batch using existing scalar query | Revalidates actor from same snapshot; display names include unavailable retained accounts; no write lock or public probing endpoint |
| competency/service/TrainingSkillCatalog + impl | Bich; MANDATORY readReferences bounded batch using existing scalar query | Current display labels, no write locks/protection; trusted training reads only after resource scope |
| training/service/TrainingProgramService/Impl; TrainingParticipationFacade | Bich; list/details and own list/details | Method-level readOnly REPEATABLE_READ; private read actor recheck; no submission/assessment guard misuse; existing guard semantics unchanged |
| training/service/AssignmentNoticeService + impl | Bich; self-recipient paged read service | Same snapshot/actor validation; no email/generic notification/mark-as-read |
| training/mapper/TrainingMapper | Bich; summary/safe own DTO mapping and active-list ProgramView overload | Conversion only; no permission granting or provider/private persistence coupling |
| training/controller/TrainingProgramController, MyTrainingProgramController, AssignmentNoticeController, scoped exception handler | Bich; five GET mappings, bounds/ID binding | Existing envelopes; same404 for absent/inaccessible; narrow numeric resource matchers preserve selectors |
| common/config/SecurityConfig | Bich coordinated; five exact GET rules only | Manager/Trainer management; Barista self/notices; no PUT/DELETE/status grants; Cuong reviews |
| frontend training read pages, TrainingProgramsEntryPage, TrainingDeferredPage, reusable read components/hook, service, feature, CSS | Bich; real list/Details/self/notices, separate read states, safe IDs, stale response guards | Existing shared primitives/tokens; no fixtures on active training screens; no Edit/Tasks/evidence business functionality |
| frontend TrainingProgramCreatePage; app/routes, workspace/navigation and route-specific footer | Bich shared UI; confirmed201 -> authoritative Details GET with one-time feature-local flash; Cancel/list-inspection path | Preserve pending/draft/no automatic POST retry; Barista legacy redirects, assignments list redirect, honest deferred Edit/task routes; no other module route redesign |
| training backend/frontend/service/route tests, docs API/trace/AI/TASKS, new S3 report/evidence | Bich; preserve163/114 cases and evolve only explicitly obsolete unfinished-read/success assertions | Real PostgreSQL/HTTP/Edge, no write/version/protection effects, privacy/scoping, notices/history, responsive320/390/768/1440 |

Read services establish one read-only REPEATABLE_READ transaction. Actor role is
checked through CurrentIdentityFacade then freshly validated through Identity's
scalar read provider in that snapshot. Training resource predicates scope every
query before provider projections. Display reference providers are bounded batches,
separate from eligible-only new-assignment selectors. List performs bounded page/
count, batched active-count summary and Trainer projections, never lazy collections
per row. Details query active association lists directly to avoid loading retired
history or peer enrollments for a Barista. Notices query joins only training tables,
recipient ID server-derived; old activation time comes from notice.createdAt and
assignmentActive compares program ACTIVE/current enrollment/current activation.
No read acquires a row lock, touches aggregate version/protection or creates notices.

Verification: full Maven verify and npm ci/check preserving meaningful baseline
assertions, Compose config, real isolated source/JAR refresh while keeping existing
DB running, actual Manager/Trainer/Barista and notice navigation/refresh/IDOR/legacy
flows, scoped search/paging, independently failing notice reads, four widths/tabs/
keyboard/table scrolling and sanitized screenshots. Reassess six npm findings for
new affected paths, no dependency/lockfile updates. Complete S3 only; no commit/push/
PR/merge/branch or S4/S5. Final verdict requires actual evidence and explicit S4
approval remains the next gate. Whole UC and upstream verification stay open.


S3 route-refresh refinement before frontend implementation: authentication remains
memory-only, so a browser reload legitimately requires sign-in. Preserve an exact,
feature-local training return path in the login navigation state (no token storage)
through a bounded trainingNavigation helper. Narrow changes to Bich-owned
ProtectedRoute.jsx/LoginPage.jsx implement this UC03 direct-link/refresh requirement
only for matching own-role training URLs; unrelated auth routes/policies retain
existing behavior. After reauthentication Details re-fetches the authoritative GET.
One-time create flash is consumed by clearing navigation state via replace; a
failed Details GET exposes its own retry and never repeats POST. Existing BackButton
is app/components/BackButton.jsx (not a ui primitive); reuse with an explicit list
link so return navigation remains deterministic after Create replaces history.


S3 documentation scope refinement: update the existing training README and append
only a dated coordination recheck to TEAM_ASSIGNMENTS and migration README (Bich
reservation owner). The remote UC05 V10 collision must be discoverable in the shared
reservation register before any integration. No SQL bytes, reservation ownership or
other-member branch are changed. Actual resolution requires owner/two-member
coordination and applied-history verification, not unilateral renumbering.


## S3 verified outcome - 2026-12-03

Current S3 source passes174 backend tests (all163 prior cases plus11 read tests),
Spotless/ArchUnit/JAR/JaCoCo; npm ci and full npm check pass141 tests (all114 prior
cases plus27 additions), lint/build. The check uses VITEST_MAX_WORKERS=2 locally to
avoid oversubscription; no timeout/assertion/config changes. Compose validates.
Real isolated current-JAR acceptance passes20 main API/UI/DB groups with20 reviewed
screenshots, plus supplemental status/assignment denials and legacy URL checks.
Every original S2/owner training row retains its entry digest; reused tmpfs DB never
stopped. Existing primary remainsV8/healthy; V1-V10 source unchanged. All72 entry
paths remain; full inventory/evidence and intermediate failures are in the
[S3 report](../reports/uc03-s3-verification.md). Local S3 is complete and reviewable.
Verdict READY WITH REQUIRED APPROVALS: competing remote UC05 V10 requires actual
owner/two-member coordination before integration, Cuong PR review/hosted CI remain,
and S4/S5 require explicit owner authorization. No S4 code or Git publication.


Final remote recheck (2026-12-03): main cd67229/0:0 unchanged; UC05 ref advances
bf8d327 -> da4630e. Its V10 collision persists, plus new exception-handler/upstream-
test/moduleRegistry changes. Inspected only; no integration, migration or other-owner
edit. Final gate counts use the actual successful Maven suite list (174), excluding
an old unrun VerificationMailTest XML retained in target. No test evidence inflated.

## Authorized foundation alignment and refactoring - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
The owner identified excessive duplication and authorized a comprehensive refactor
before S4 or publication. Entry: unchanged main/HEAD cd67229, 123 affected files
(15 tracked modifications, 108 untracked), empty index. Recoverable bytes and SHA256
inventory are in ignored work/uc03-refactor; complete-tree measurements precede edits.

Audit actual main source, not names alone. Reuse existing UI Badge and authenticated
transport; consolidate assignment pages into TrainingPage, read-state management into
useTrainingRead, provider preconditions/projections within their owning modules and
ProgramView response validation. Move Training route dispatch into the Training entry
component, remove unreferenced Training fixtures and redundant CSS. Retain distinct
identity fresh-read/lock contracts, Barista privacy projections, business validation,
scoped exception semantics and transaction boundaries. Main has no equivalent generic
page/read hook/safe identifier utility. Do not introduce common abstractions or edit
Cuong's business modules. Preserve all tests, historical evidence and accepted S1-S3.

Owner migration decision supersedes earlier allocation proposals: UC03 keeps exact
V10__training_programs.sql, checksum -1714113546; Cuong is responsible for moving UC05
to V11__practice_and_assessments.sql. Fetched UC05 2e060be still uses V10 and remains
unmerged: integration blocker, not a reason to stop safe refactoring. No SQL edits.

Verify Java17 Maven/Spotless/ArchUnit/JaCoCo, npm ci/check (approved two workers),
Compose, full-tree diff/links/security and real current-build API/UI against the
existing V10 DB. Preserve every entry row and tmpfs container. Record findings,
removals, measurements and actual evidence in uc03-refactoring-verification.md.
Stop for owner review; no S4/S5, commit, push, PR, merge or new branch.

## Owner UI feedback execution scope - 2026-12-03

Owner attachment59a04ae7 confirms satisfactory business behavior and requests all-route
Back deduplication, one primary Barista program list and an authentication refresh audit.
Entry132 paths archived in ignored work/uc03-owner-feedback; same branch/main cd67229.
Actual8080 reproduction: two Back controls on both Details screens; refresh redirects
to Login while the previously issued JWT still receives200 from /auth/me. Only CSRF
cookie exists. AuthProvider/STATELESS backend have no refresh-session implementation;
UC01 Slice3 remains deferred. Do not add unapproved auth endpoints/schema/security.

Authorized edits: shared BackButton gains optional deterministic `to` and disabled
support while preserving existing history/fallback callers; Training Create/Details/
self Details/deferred screens reuse it once. Keep meaningful form/dialog Cancel.
MyTrainingProgramsPage removes separate notices state/request/list; each self-only
program card communicates assignment and actual current enrollment time once. Remove
orphan notice CSS only. Keep all backend notice persistence/API/history/security and
service-level notice regressions. Update changed presentation tests and add all-route,
state/destination and card timestamp/privacy/request regressions. No backend/schema edit.

Verify all nine route patterns, role-specific legacy redirects, loaded/loading/empty/
error/not-found/deferred states and four widths on standard8080. Run174 backend tests,
frontend check, Compose/diff/data hash checks; rebuild frontend only and refresh gateway.
Append concise complete audit/evidence and a concrete unimplemented UC01 session proposal
to existing documents. No S4/S5 or Git publication; auth approval is a separate final gate.

## Proposed UC01 shared session-restoration contract (not implemented)

Owner feedback section10 explicitly requires a proposal/approval before new auth
endpoints, persistence, schema or security policy. Verified standard8080 failure:
AuthProvider initializes session=null and stores JWT only in React state/ref;
ProtectedRoute immediately chooses Login. A captured token still receives200 after
reload. Only XSRF-TOKEN exists, not an auth cookie. Backend is STATELESS; /auth/me
requires bearer, access JWT expires after300s and no refresh/logout endpoints exist.
Current UC01 docs/plan deliberately defer Slice3. IdentityContexts one-time purpose
contexts/Google cookies and legacy auth_grants are not a refresh-family protocol.
Training return-path logic restores a URL only AFTER another sign-in; it cannot
restore credentials. This is a real standard-runtime limitation, not isolated-only.

Proposed scope reuses the existing UC01 Slice3 direction, with explicit owner approval:

| Owning path / contract | Required future change |
|---|---|
| identity/controller/AuthenticationController; AuthenticationService/session service implementation | POST /api/auth/refresh and /api/auth/logout, CSRF protected; completed password/Google/onboarding sign-ins create server session; keep raw refresh token out of response DTO/logs |
| identity entity/DAO, one coordinated forward migration | Refresh-session families (user, authorization version, creation/absolute expiry/revocation) and hashed rotating token history (unique hash, family, consumed/replacement/expiry); no plaintext tokens. CandidateV12 only after fresh reservation/team review; do not create/reserve it in this task |
| AccessTokenService, JWT claims/converter/current-identity validation | Bind access to session family via sid and validate active/nonrevoked family in addition to signature/expiry/roles/status/onboarding/current authorization version; invalidate family on replay/logout/account changes |
| AuthenticationCompletion, ProfileService/profile controllers, password/Admin changes | Password/Google/completed onboarding and replacement profile tokens follow the same family policy; password change/lock/inactive/role/version changes invalidate affected sessions. Preserve current profile/password semantics and provider safeguards |
| AuthProvider/context, canonical auth service/httpClient | Initialization state, CSRF-protected refresh bootstrap, single-flight renewal, currentUser verification and generation guards; access remains memory-only. Never automatically replay business mutations; bounded safe GET retry only after approved renewal |
| ProtectedRoute, LoginPage, authNavigation | Shared loading before routing; one bounded same-role/internal return utility covering all protected modules and /profile; no feature-local session manager, external redirect or content flash |
| SharedUserMenu/logout and SecurityConfig | Real server family revocation/cookie clearing followed by client clear; exact refresh/logout method grants, CSRF retained. No blanket API permission or session-cookie trust without server validation |
| Config/gateway/headers | HttpOnly refresh cookie, SameSite=Lax, /api/auth path, Secure on HTTPS; existing explicit local HTTP dev cookie override only. No-store auth responses; same-origin forwarding; preserve signing keys and current access TTL |

Transactionally rotate tokens; reuse of consumed tokens revokes the family. Coordinate
same-origin multi-tab serialization and race tests before implementation (no implicit
replay grace). Reuse existing proposed normal absolute8-hour session only IF owner
confirms; Remember Me/30-day persistence is excluded unless separately authorized.
Legacy access tokens without family binding require an explicit cutover/reauth policy;
no schema backfill can reconstruct their lost browser credentials. No existing user,
role, program or applied migration is reset. UC03 V10 and UC05 V11 stay immutable.

Required regression: valid reload/same-route for all roles/modules; initialization/
no flash; expiry/rotation/replay/concurrent tabs; logout and old-access denial; cookie/
CSRF/HTTPS flags; canceled refresh generations; lock/inactive/stale version/role/
onboarding/Google/profile/password behavior; safe return URLs; no mutation replay;
real PostgreSQL migration and restore-tested backup; full UC01/02/03/07/08 gates.

Approval required: owner authorizes a separate shared UC01 Slice3 implementation,
the exact refresh/logout/session/cookie/sid contracts and lifetime/cutover policy,
plus coordinated next migration allocation with Cuong and mandatory other-member
review. This proposal is concrete preparation only, not authorization or implemented
session persistence. Finish/verify authorized UI independently and stop for review.

## Authorized S4 execution - 2026-12-03

The project owner completed the manual acceptance checklist for the corrected UC03 UI and confirmed satisfactory functionality. Authentication refresh remains unresolved before UC01 Slice3 implementation.
Owner9e54a2ee independently authorizes UC01 Slice3 and UC03 S4. Entry140 paths archived
with SHA256 in ignored work/uc03-s4; HEAD/main cd67229, empty index. Standard V1-V10
and exact UC03 checksum-1714113546 preserved. Latest owner steering confirms Cuong's
V11 and asks compatible ordering; no Cuong auth reservation agreement is inferred.

S4 follows existing D01-D06/C01-C06/A-E, no Training schema/provider contract change.
Files: TrainingProgramController shared strict input binding + narrow PUT; service
interface/impl reuse scalar discovery, precomputed sorted identity locks, program
NOWAIT/fresh version/scope check, then Skill locks. Domain metadata/synchronization
methods apply differential logical retirement/reactivation with final-set bounds,
stable IDs and ORM parent touch; atomic notices only for new enrollment activations.
Retained unavailable users remain; new activations/additions need current eligibility
and an eligible responsible Trainer. Creator is immutable; protected removals/Trainer
reassignment fail409. No identity lock after program/Skill acquisition.

Frontend: real TrainingProgramEditPage reuses shared form/selectors/read hook/Back;
initial version remains authoritative for PUT, protected controls and retained
unavailable assignees visible. Details/list Edit links use existing canEdit hints.
Save success navigates authoritative Details with one-time update message; independent
GET retry never replays PUT. Errors preserve draft; latest-version reload requires
explicit discard confirmation. Keep simplified Barista cards and deferred task routes.

Add separate PostgreSQL HTTP Edit tests for success/eligibility/versions/references/
activation/rollback/NOWAIT/concurrency, and focused frontend Edit regressions. Old
unfinished PUT/deferred-Edit assertions are superseded only for authorized S4; preserve
DELETE/status and Barista/Admin denials. Run Java17 Spotless/verify, npm ci/check,
Compose/diff/security/link/data checks and current-build8080 acceptance with new-only
synthetic programs. Back up/restore-verify current DB before backend replacement.
Keep Task A/B inventories and verdicts separate; no S5/Git publication.

## Owner acceptance and S5 execution - 2026-12-03

Owner attachment b081280a-dc89-4e73-8e4f-eea2de066bd7 confirms satisfactory manual
acceptance of all S1-S4 business behavior: Create, List/Details, Barista assignments,
foundation alignment, UI deduplication, standard8080 runtime, Edit and the S4
validation/concurrent-editing checklist. This authorizes S5 final verification and
manual-publication preparation; it does not authorize staging/commit/push/PR/merge,
a new branch, UC01 Slice3 or Cuong business edits. UC03 is not DONE.

S5 file scope: this plan, TASKS UC03 rows, UC03 trace/API/AI evidence and dated S4
acceptance note; new S5 verification, publication inventory, English PR draft and
sanitized evidence. Preserve all meaningful222 backend/185 frontend tests. Review
requirements/Class-Sequence registers/D01-D06/C01-C06/A-E and actual source; run
Java17 Spotless/verify, npm ci/check, current full/production npm audit, Compose and
diff checks plus actual8080 UI/API/PostgreSQL acceptance. Record source/data/migration
hashes before checks. No large refactoring/dependency/config/schema churn.

Archive the five blocked-Task-A UC01 documentation files byte-for-byte plus tracked
patch and recovery instructions under ignored work/uc03-s5 before restoring the four
tracked files to HEAD and removing only the safely archived untracked Slice3 report
from the UC03 publication tree. Update UC03 references to the S5 authentication
limitation rather than a now-excluded report. Keep the full proposal recoverable.
Existing LoginPage/ProtectedRoute changes implement approved UC03 direct-link returns
only; inspect their exact diff separately from forbidden session-restoration scope.

Fetch latest main/UC05, inspect actual V11/source ancestry without integrating; keep
UC03 V10 checksum-1714113546 and V1-V10 bytes/history. Refresh copied merge preview
only if relevant heads/working files changed; never treat candidates as integrated.
Audit every modified/deleted/untracked publication path and provide exact allowlist
and exclusions. Use actual PR template; reviewer Cuong/hosted CI/merge stay pending.
Final verdict reflects security and integration gates, not just passing test counts.

## Authorized in-progress merge resolution and integration review

Owner now reports UC03 committed/pushed/PR submitted and authorizes resolving the
already-running main merge on feature/uc03-manage-training-programs. Actual HEAD
15ba7d179a29d65ab949a64b1705b41809739b98, MERGE_HEAD e40983063b6c8e1ab12b32174a08e2a139f1628b.
Preserve that merge/index and all incoming member changes; no second merge, branch,
commit/push/force-push/PR or merge into main. Snapshot current files, index and three
conflict stages under ignored work/uc03-merge before edits.

Resolve only actual conflict regions in migration README (both V10/V11 documentation
and safe ordering), CompetencyIntegrationTest (numeric version comparison without
lost assertions) and routes.jsx (Training plus Practice/Assessment and role guards).
Revalidate copied S4/S5 candidates against actual stage2/3 blobs, never blindly apply.
Review auto-merged SecurityConfig, SkillRepository, TASKS and every overlapping file.
Add only justified integration-test version/boundary corrections, never weaken a
security assertion or rewrite either member's business implementation. Any missing
consumer scope/reference integration requires actual owner/member coordination.

Run Java17 Spotless/verify, npm ci/check (two local workers), Compose, both unstaged
and cached diff checks; preserve baseline222/185 and report combined actual counts.
Back up current canonical DB and restore/hash-verify before any V11 application.
Verify fresh V1-V11, restored V10->V11 and fail-closed V11-first compatibility using
disposable PostgreSQL/isolated combined app. Probe actual provider/consumer auth,
references/IDs/locking and UI, not compilation alone. Canonical8080 rebuild/deploy
only after migration and applicable integration/security gates pass; preserve its
data/volume if a genuine blocker remains. No auth session/dependency upgrade.

Record exact resolutions, auto-merge review, tests/data/migration/runtime evidence,
remaining blockers and manual owner commit/push commands in a new merge report/AI
entry. Stage only reviewed resolutions and necessary verification material explicitly;
retain incoming staged changes. Keep MERGE_HEAD for the owner's manual merge commit.
