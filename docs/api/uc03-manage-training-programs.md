# UC-03 training programs - API and integration contracts

## User identification extension — 2026-12-08

Owner-approved cross-UC standardization adds nullable `username` to assignment
options, creator/Trainer references, assigned Baristas and progress rows. Existing
fields remain compatible; the frontend validates/forwards the additive field.
Identity's existing facade supplies it, with the same eligibility/scoped locks.
Candidate search now supports full name and username (legacy email search retained).
Selections/writes still use IDs; UI labels use Avatar + Full Name + @username and
omit emails. Native options use Full Name (@username) with selected-avatar display.
No new avatar permission or direct access to Identity persistence from Training.
See [scope, trace and evidence](../../.agent/plans/user-identification-plan.md).

## Integrated PR7 contract — 2026-12-07 (current)

Baseline `41b2dd967bcbce61e5ce41ca787b843c69114c9e`, owner-authorized PR7/UC03
integration. The current default schema is V13 Competency → immutable V14 Practice
→ V15 Training. Earlier dated V14 Training reservations and URL-write examples are
historical and superseded by this integration. No applied SQL history is rewritten.

Practice keeps the upstream managed JPEG/MP4 multipart workflow, private media,
Draft editing/replacement/deletion, own History and shared EvidenceMedia viewer.
Every multipart create (`POST /api/practice/evidence`, `POST /api/practice/drafts`)
requires scalar `programId`, `skillId`, optional `notes` and a `file`. Missing,
noninteger or nonpositive programId returns400. Unknown/duplicated scalar fields,
including forged participation references, return400. Draft edit accepts only
notes/file. Final `POST /api/practice/drafts/{id}/submit?programId={id}` explicitly
requires a valid programme; there is no JSON URL submission endpoint or fallback.

TrainingParticipationFacade derives programme/link/enrollment/activation references
from backend data in the existing transaction. New Drafts require an eligible ACTIVE
self-assigned programme but do not freeze unsubmitted references. Final submission
rechecks lifecycle, current enrollment activation, Skill availability and responsible
Trainer eligibility, then protects historical associations. A bound Draft cannot
silently change programme or activation; stale participation returns409. Legacy
unscoped Drafts can bind only during an explicit eligible new submission, never by
migration/inference. Owners may edit/delete their Draft after closure; cannot submit it.

Locks follow Programme → Evidence. Reused NOWAIT row locks plus refresh/rechecks
protect lifecycle and Draft mutation/submit/delete/assessment races. Only PENDING and
ASSESSED evidence contributes to submitted progress. Valid evidence submitted while
ACTIVE stays assessable after COMPLETED/CANCELLED/ARCHIVED by the current authorized
Trainer; all other scope/reference/privacy checks still apply. Its assessment updates
progress without changing lifecycle or issuing a certificate. Persisted legacy submitted
evidence/assessments keep null participation, retain prior authorized assessment/media
access and never contribute to programme progress. Scoped Trainer media/pending reads
require Training scope; non-owner Barista media remains403, unrelated Trainer404.

Practice reuses Training's actual paged ACTIVE self catalogue, required Skills and
validated deep links, with an empty state when no eligible programme exists. Drafts/
History load only when their tab is selected. Auth/transport/UI/storage/scoring remain
the existing implementations. Details and evidence are recorded in the
[integration verification](../../.agent/reports/uc03-enhancements-verification.md).

## EN01–EN09 extension — 2026-12-06

Owner-approved implementation extends the existing APIs; historical sections below
describe earlier slices. Current integrated baseline:41b2dd9, existing UC03 feature branch. The
[current plan](../../.agent/plans/uc03-manage-training-programs-plan.md) records
explicit owner authorization for exact V14 Practice plus adapted V15 Training, narrow Practice/Assessment integration and
private PDF configuration. Cuong review/CI/publication remain separate gates.

### Program lifecycle, dates and queries

`ProgramInput` adds optional `startDate` (calendar DATE) and boolean `draft`.
`draft=true` creates a private DRAFT with a valid name/responsible Trainer and
possibly empty skill/enrollment lists and absent dates. No draft assignment notice
is generated. Omitted `draft` preserves existing ACTIVE-create compatibility.
Updates use the actual Draft mode and an expected version. Existing ACTIVE clients
may omit the new Start Date without clearing a previously stored value. Closed
programs reject edits. All new assignments/skills are authoritatively revalidated.

| Method | Path | Body / result |
|---|---|---|
| POST | `/api/training-programs/{id}/lifecycle` | `{version,action}`; action PUBLISH/COMPLETE/CANCEL/ARCHIVE; updated ProgramView |
| POST | `/api/training-programs/{id}/deadline` | `{version,targetDate}`; strictly later deadline of ACTIVE program; updated ProgramView |
| POST | `/api/training-programs/{id}/duplicate` | `{version,name}`; new DRAFT ProgramView with new identity and no enrollments/dates/history |

Graph: DRAFT -> ACTIVE -> COMPLETED or CANCELLED -> ARCHIVED. PUBLISH requires
Start Date, target date, at least one available competency and eligible Barista,
eligible responsible Trainer and available documents for every PDF material.
COMPLETE records actualCompletionDate using the existing Clock in UTC. Calendar
ranges require targetDate >= startDate. Due Soon means today through today+3,
inclusive; negative remainingDays is Overdue. Indicators are derived independently
of lifecycle and never trigger automatic transitions or deadline-based rejection.
Previously unknown start/actual dates stay null; no legacy dates are fabricated.

Management GET list adds status, Manager-only trainerId, positive skillId, deadline
(OVERDUE/DUE_SOON/ON_SCHEDULE/UNSCHEDULED), sort (ID/NAME/CREATED_DATE/DEADLINE) and
direction (ASC/DESC). Default ID ASC preserves existing callers. Filters/search
apply in the database before paging/counts; stable ID ties preserve pagination.
Unknown query keys/invalid values fail 400; Trainer-supplied trainerId fails 403.
Results preserve the actual sorted page IDs after batched projections.
`statistics={total,active,drafts,overdue}` covers the entire authorized management
scope, independent of selected filters; overdue counts dated programs before today.
Assignment options add activeProgramCount using one batch query. Managers see all
authorized programs; Trainers see only their assigned-program count, without names,
peer assessments or other private details. Existing account eligibility is unchanged.

ProgramSummary/ProgramView and self projections add nullable startDate,
actualCompletionDate and `deadline={status,remainingDays}`. canEdit is true only
for DRAFT/ACTIVE. Drafts remain excluded from every Barista read. Closed published
programs remain visible to their current enrolled Baristas for historical access.
Self details add canSubmitEvidence; the backend still reauthorizes every write.

### Theoretical materials and private PDFs

| Method | Path | Input / result |
|---|---|---|
| GET | `/api/training-programs/{id}/materials` | Scoped MaterialView[]; Manager/assigned Trainer/current self Barista |
| POST | `/api/training-programs/{id}/materials` | `{version,title,category,content,referenceUrl,programSkillId}` |
| PUT | `/api/training-programs/{id}/materials/{materialId}` | Same input; existing category is immutable |
| DELETE | `/api/training-programs/{id}/materials/{materialId}?version=...` | New aggregate version |
| PUT | `/api/training-programs/{id}/materials/{materialId}/document?version=...&filename=...` | Bounded raw `application/pdf` body; updated MaterialView |
| GET | `/api/training-programs/{id}/materials/{materialId}/document` | Authenticated attachment; PDF bytes, no-store, nosniff, sandbox |

Categories: THEORY_NOTE, REFERENCE_LINK, PDF_DOCUMENT. Titles are required/max200;
theory content required/max20000 and rendered as plain text. Reference links are
validated HTTPS URLs without embedded credentials, whitespace or nonstandard ports;
the server does not fetch external links. programSkillId is null for program-wide
content, otherwise an active link owned by this program. Retarget/remove materials
before removing their linked competency. Material changes require editable scope,
current version and the existing aggregate lock order, and advance the parent version.
Mutation MaterialView includes the resulting programVersion for continued editing.
A bounded maximum of 200 reference materials per program limits aggregate responses.

PDF entries may exist before their document is uploaded; documentAvailable is false
and publication rejects such entries. The UI performs real metadata/upload requests
and exposes partial/uncertain outcomes. Actual PDFs are parsed using Apache PDFBox
[3.0.8](https://pdfbox.apache.org/download.cgi) with its official
[Loader API](https://pdfbox.apache.org/3.0/migration.html) (no existing private
document contract was available); max10MiB/100 pages,
unencrypted static documents only. Scripts/actions/forms/attachments/active content
are rejected. Original filenames cannot contain paths/control characters. Random
private storage keys never appear in DTOs or public URLs. Upload bodies are bounded
before parsing. Training PDF uses bounded raw application/pdf; Practice multipart
uploads remain enabled with their separate50MiB file/52MiB request limits. New files are removed on transaction
rollback; replaced/deleted files are removed after commit. Duplication makes a new
private document copy, so deleting a source material cannot invalidate the copy.
Crash-orphan cleanup remains an operational limitation; no public access is possible.

Compose adds a Training-owned persistent private volume; the existing Dockerfile
creates it with application-user ownership. Local Start-Backend forwarding uses
TRAINING_DOCUMENT_DIRECTORY. Exact PDF document gateway routes admit up to11MiB;
the application enforces10MiB. Other API request bounds remain3MiB, except the
upstream Practice52MiB route. Applied V1–V14 remain byte-identical to main. V15 adds the
forward Training/material/event schema and nullable authoritative participation
references to evidence/assessments. The committed UC02 V13 is carried forward exactly
for retained-database compatibility, without importing UC02 business code.

### Real participation and progress

UC04 multipart creates and final Draft submit require programId for every new submission/resubmission.
This intentional write-contract change is owner-approved on 2026-12-07. Missing,
noninteger or nonpositive programId fails400. Program-associated submissions
always call requireSubmissionScope in the evidence-write transaction and store its
programId/programSkillId/enrollmentId/activationVersion. Callers select programId;
only the backend derives link/enrollment/activation references. Only ACTIVE accepts new program submissions or resubmissions;
an unsubmitted draft has no historical permission. There is no unscoped new-submission
fallback. Practice uses actual paged/searchable ACTIVE self assignments via
`GET /api/training/my-programs?status=ACTIVE`, then current self details/available
required skills. No eligible assignment gives an empty state and no submit controls.
Training navigation preselects only validated program/Skill context.

Legacy evidence/assessments retain null participation references and their existing
assessment workflow. They are never inferred into a program using Barista+Skill.
No backfill or remapping to new enrollments/activation versions is performed.

UC05 loads the real evidence through PracticeService.requireAssessmentEvidence,
calls Training's assessment guard with its persisted references before taking an
evidence NOWAIT lock, refreshes/rechecks PENDING state/references, and then executes
the existing competency/scoring/analytics logic. Assessment stores the immutable
participation snapshot. Valid evidence submitted during ACTIVE remains assessable
after COMPLETED/CANCELLED/ARCHIVED by the currently authorized responsible Trainer,
without requiring the historical Barista to remain login-eligible. Closed lifecycle
never bypasses role/scope/reference checks. There is no automatic program transition
or certificate issuance. Concurrent assessment of the same evidence fails closed.

`GET /api/training-programs/{id}/progress` returns ProgramProgress: totalBaristas,
completedBaristas, inProgressBaristas, notStartedBaristas, nullable overallPercentage,
available and authorized Barista rows (userId/name, assessedSkills, pendingSkills,
remainingSkills and nullable percentage). Required skill states are returned only
for the self-only Barista projection; management uses paged aggregate rows rather
than a Barista-by-Skill Cartesian payload. A Barista receives
only their own row. Trainer scope is the currently responsible assignment.
Distinct required link + enrollment + activation keys prevent repeated evidence
and assessment double-counting. Completed assessment overrides pending evidence
for the same required skill. No scores, pass/fail or certificate eligibility appear.
Missing/unavailable competencies produce an explicit unavailable state and null
percentage; zero denominators never yield fabricated completion.

The original dependency direction is preserved: Training owns the small public
TrainingEvidenceProgress/TrainingAssessmentProgress ports and TrainingActivity
projection. Practice/Assessment own their adapters and queries over their own tables.
Training never imports downstream persistence/implementation or reads their tables.
Provider reads independently recheck authorized Training scope. No N+1 evidence or
assessment query is used. Self list is enriched in one batch through
TrainingProgressService.listMine, including personal progress and materialCount;
there is no per-program card API fan-out.

### Transactional notices

Events: ASSIGNED, PUBLISHED, DEADLINE_UPDATED, COMPLETED, CANCELLED,
TRAINER_REASSIGNED. Draft mutations generate none. Initial publication generates
one PUBLISHED notice per current enrollment, not an additional ASSIGNED notice.
Later active enrollment activations generate ASSIGNED. Existing recipients receive
deadline/completion/cancellation/reassignment events in the same write transaction.
Uniqueness is enforced per activation for assignment/publication, and per
enrollment/activation/type/aggregate event version for other events. No-op information
updates produce no deadline/reassignment event. Notice failure rolls back the write.
Historical timestamps/activation rows remain unchanged. Legacy deadline snapshots
start with the pre-migration current target, which is all the old contract exposed.
New events persist their event-time target. Recipient reads add eventType while
retaining assignedAt as the immutable event timestamp. assignmentActive means the
same current activation remains enrolled in a published program; closed program
history remains accessible, retired/old activations do not. No read/unread, email,
queue or platform-wide notification architecture is introduced.

The Barista Notifications dialog uses this real recipient-only API and suppresses
navigation for inaccessible historical destinations. Existing auth, layouts, UI
primitives and route guards remain authoritative. Original academic full-resolution
Class/Sequence sources remain unavailable; this is an explicit owner-approved
implementation adaptation, not a claim of academic alignment or final DoD.

Status: S1 foundations, S2 Create/selectors, S3 management/self/notices reads and
owner-authorized S4 Edit implemented. Updated2026-12-03. The nine completed training
endpoints are three S2 endpoints, five S3 GET endpoints and S4 PUT below.
DELETE/status and unimplemented consumer reads remain deferred. Owner b081280a
manually accepts S1-S4 and authorizes S5 verification/manual PR preparation.
S4 owner attachment9e54a2ee supersedes earlier deferred Edit statements. S3 attachment4024b7a7
extends provider use with formal upstream V tasks open.
The project owner manually tested S2 and confirmed satisfactory functionality.
Owner: Vo Nguyen Ngoc Bich; required other-member reviewer: Tran Nguyen Minh Cuong.
Owner attachments214c4a43, efb07c83,96700883 and S2 attachment b57c2790 govern scope.
Team coordination confirmed by the project owner on 2026-12-01.
D01-D06/C01-C06/A-E, scoped merged provider use and existing V10 reservation remain
confirmed. No direct Cuong message or final PR approval is claimed.
[Implementation plan](../../.agent/plans/uc03-manage-training-programs-plan.md).

## Transport and authorization

Keep `/api` servlet context; Java controller/security paths omit that prefix.
Keep existing ApiResponse `{success,message,data,timestamp}` and ErrorResponse
`{success,code,message,path,timestamp}`. Unknown write properties are rejected by
existing Jackson configuration. Frontend uses authenticated request from UC-01 and
existing httpClient; it returns only data. No new auth/session/CSRF policy.
Use positive BIGINT / Java Long IDs as JSON integers, consistently with UC-01/02/08.
Frontend must reject unsafe numeric IDs rather than silently rounding; switching
all providers to string IDs would require separate coordinated compatibility work.
No client role, creator, audit fields, lifecycle or reference flags are accepted.

MANAGER manages all programs in the approved current single-dataset policy;
TRAINER manages assignedTrainerId=self only. Creator does not grant scope.
BARISTA/ADMIN cannot use management or selector endpoints. Existing invalid/locked/
inactive/incomplete/stale identity denial applies. Anonymous unsafe requests may be
rejected by CSRF with403 before authentication; preserve existing behavior.
Nonexistent or inaccessible management program returns the same404 to bound IDOR
disclosure after role validation. Management list is scoped in the database query.

## Management and selectors

| Method | Approved path (implementation status above) | Input | ApiResponse data / result |
|---|---|---|---|
| GET | /api/training-programs | page=0,size=50,search='' | ProgramPage /200 |
| GET | /api/training-programs/{id} | Positive program ID | ProgramView /200 |
| POST | /api/training-programs | ProgramInput without version | ProgramView /201; approved success text |
| PUT | /api/training-programs/{id} | ProgramInput including version | ProgramView /200 |
| GET | /api/training-programs/assignment-options/baristas | page,size,search | TrainingPage<AssignmentOption> /200, eligible minimal identities only |
| GET | /api/training-programs/assignment-options/trainers | page,size,search | TrainingPage<AssignmentOption> /200, MANAGER only; Trainer uses own identity |
| GET | /api/competency/groups | Existing UC-02 contract | Existing GroupView[] |
| GET | /api/competency/groups/{id}/skills | Existing UC-02 contract | Existing SkillView[]; training uses IDs/group/name/version, not free text |

No DELETE, status mutation, standalone assignment-save or public protection endpoint.
Search is stripped, literal case-insensitive substring (escape SQL LIKE wildcard
characters), name/description for programs and fullName/email for eligible users.
Search max254; page>=0, size1-100/default50, page*size<=2147483647; order ID
ascending; out-of-range page empty with accurate totals. Scope filtering precedes
paging/counts. No unbounded directory or arbitrary sort. Fixed paths must not be
mistaken for numeric IDs. Empty eligible list is a valid response, never fixture data.

ProgramInput example (illustrative IDs, not seeded runtime data):

```json
{
  "name": "Espresso Foundations",
  "description": "Practice core espresso preparation skills.",
  "targetDate": "2026-12-20",
  "assignedTrainerId": 5,
  "skillIds": [11, 12, 13],
  "baristaIds": [21, 22]
}
```

Name required/trimmed/max200; description optional/max2000, normalized to empty
string; targetDate required ISO calendar DATE. Past dates allowed (overdue
does not imply completion). Lists1-1000 unique positive IDs; no nulls/duplicates.
TRAINER may omit assignedTrainerId (server defaults self) or supply self; any other
ID403. MANAGER must provide an eligible Trainer. Create forbids version; update
requires nonnegative version and complete desired active skill/Barista lists.
Missing ID or ineligible newly added assignment returns sanitized validation error
without leaking account state. Preserve existing unavailable retained assignees.
References selected before submission are revalidated atomically, not trusted from
selector data. Unknown/write-only/read-only fields fail400.

ProgramSummary: id,name,description,targetDate,status (ACTIVE under D01),version,
competencyCount,assignedBaristaCount,assignedTrainer:{id,fullName},canEdit.
Counts describe active associations, never progress/scores. ProgramPage:
`{items:ProgramSummary[],page,size,totalElements,totalPages}`.
ProgramView extends summary with createdBy:{id,fullName},createdAt,updatedAt,
skills:[{linkId,skillId,groupId,groupName,name,referenced}],
baristas:[{enrollmentId,userId,fullName,email,available,assignedAt,referenced}],
and canReassignTrainer. Permissions are presentation hints; server always rechecks.
Referenced means removal is blocked; it reveals no private evidence or scores.
Names are provider projections; training stores IDs, not duplicate identity models.
Retained unavailable users are visible only to authorized managers of that program.

AssignmentOption: `{id,fullName,email}` with nullable email; role implied by fixed
endpoint, no status/version/onboarding/credentials/provider subjects or private keys.
TrainingPage<AssignmentOption> uses the same paged shape. No direct reuse of `/api/users`.

## Implemented self-only Barista bridge and notices (D03/D04; S3)

| Method | Approved path (implementation status above) | Data / boundary |
|---|---|---|
| GET | /api/training/my-programs | Paged own active program summaries, no peer enrollments or management actions |
| GET | /api/training/my-programs/{id} | Own enrolled program information/required grouped Skills/responsible Trainer only |
| GET | /api/training/assignment-notices | Paged current recipient notices, including ended-assignment notices with assignmentActive=false |

No caller userId query parameter. Actor must be current ACTIVE/COMPLETED BARISTA;
derive recipient/enrollee from backend identity. Other roles403; inaccessible program404.
Notice data: `{id,programId,programName,targetDate,enrollmentActivationVersion,assignedAt,assignmentActive}`.
Each notice retains its immutable activation version and activation timestamp.
assignmentActive = program ACTIVE AND current enrollment not retired AND notice
activation version equals current enrollment activation version. assignedAt comes
from the notice activation time, not the enrollment timestamp changed by later
reactivation. Historical notices stay false after retirement/reactivation; only the
new activation notice may be current. Keep FK to stable enrollment ID and notice
uniqueness per activation, without FK to the mutable current activation version.
No peer identities. Only active own assignment authorizes following details; old
notice still displays assignment information without opening protected program data.
Notice reads do not mark read or mutate state; no generic notification center API.
Same bounded page/search conventions where supported; notices ordered newest
createdAt then id descending, no search required. A durable row is visible only
after program transaction commit. Repeated reads are idempotent. Notice insert
failure rolls back the write; read failure exposes retry, not a false new submission.

## Public provider contracts (internal Java foundations)

Owner final confirmation records actual team coordination. Refinements A-E in
[the existing plan](../../.agent/plans/uc03-manage-training-programs-plan.md) are the
agreed basis for S1 provider foundations; no HTTP provider endpoint is introduced.

C01 TrainingIdentityCatalog is identity-owned. It provides authorized minimal
selectors (id/fullName/nullable email) separately from Admin directory. Its internal
MANDATORY transactional operation locks a precomputed sorted ID union NOWAIT and
freshly resolves current actor version/roles/defaults/account/onboarding and safe
reference eligibility. Retained unavailable users can be represented without being
eligible for new activation. No User/entity/DAO/ServiceImpl crosses the boundary,
no caller persistence-context clear, and no assumption that a cached findById is fresh.
C02 TrainingSkillCatalog is competency-owned: batch positive IDs, sorted bounded
row locks and fresh immutable Skill refs inside the existing transaction; stale or
missing references fail closed. Training links never call protectForAssessment.

Preliminary discovery reads programId/current Trainer/version as scalar hints. Edit
locks actor/current Trainer/requested Trainer/all requested Baristas; submission
locks actor/current Trainer; assessment locks its acting/current responsible Trainer,
without requiring the historical Barista to be currently eligible. After identity
locks, program NOWAIT lock and fresh associations must reproduce discovery IDs/version;
otherwise rollback409. Never discover/acquire an extra identity after program/Skill
locks. Then take sorted Skill locks. No automatic write replay. Provider ownership,
exact NOWAIT/refresh implementation and relevant races require actual agreement/tests.

C03-C05 TrainingParticipationFacade is training-owned. Intended operations:

| Operation | Authorization / transaction / semantics |
|---|---|
| getMyAssignedPrograms(search,page,size), S3 implemented | Current Barista only; read-only snapshot; own active enrollments; paged minimal context |
| requireSubmissionScope(programId,skillId) | Current ACTIVE/COMPLETED Barista; MANDATORY write transaction; ACTIVE program + eligible responsible Trainer + current enrollment/Skill link; lock/protect before consumer persists evidence |
| requireAssessmentScope(programId,programSkillId,enrollmentId,enrollmentActivationVersion) | Trusted UC-05 passes immutable refs loaded from real valid evidence; current ACTIVE/COMPLETED assigned Trainer; MANDATORY transaction, locked association ownership/activation/reference checks; historical Barista account eligibility is NOT a condition |
| readMyProgram(programId), S3 implemented | Current Barista read-only self projection, no mutation/protection marks |
| getMyTrainerProgramScopes(page,size), future read only | Proposed bounded own assigned-program scope for UC-05 pending-evidence filtering; actor derived, no trainerId/baristaId input. Document only; no S1 assessment endpoint/implementation |

ParticipationScope immutable DTO: programId,programVersion,status,targetDate,
skillId,programSkillId,enrollmentId,enrollmentActivationVersion,baristaId,
assignedTrainerId. Future evidence stores authoritative association/activation IDs
inside the same transaction as scope protection. Existing evidence is loaded and
lifecycle-validated by Cuong's consumer service through the agreed UC-04 boundary;
HTTP-supplied IDs alone never prove a valid submission. Training derives Barista
from the referenced enrollment; it does not trust a client-provided actor/role.

A Barista becoming locked/inactive blocks new authenticated activity but does not
delete, invalidate or prevent authorized assessment of previously valid evidence.
An assessment uses current responsible-Trainer authorization and the persisted
association activation, not the submitting Barista's current login eligibility or
the evidence's historical program edit version. Wrong association/activation or
invalid evidence lifecycle fails closed; there is no automatic reenrollment or
remapping to a newer activation. Referenced retirement/reassignment remains blocked
by D02. Owner96700883 confirms the team agreement on these semantics; Cuong must
implement and verify the actual evidence lifecycle/assessment consumer;
this contract does not implement UC-04/05 or claim their final acceptance.

TrainingProgram uses ORM @Version only. Every successful aggregate edit touches
parent updated_at strictly forward (minimum1millisecond) and flushes parent,
including association-only edits. Never manually increment/set version, issue native
version updates or combine competing force-increment paths. New reference marks
on parent/association also touch parent and advance ORM version because edit
permissions changed; repeated protection without new marks is idempotent. Rollback
restores marks/version; reads do neither. Return scope after flush. The version
preconditions edits, not historical assessment eligibility.

Missing/out-of-scope program returns same404 after role validation; acting identity
failure401, wrong role403, concurrent discovery/eligibility/lock or edit version
change409. A missing required transaction is programming misuse, not a public API.
Unexpected provider errors roll back and deny; never return an allowed default.
Existing readonly scope cannot authorize a cached write. Future scope reads only
expose own assigned programs and confer no independent evidence-read permission.
No public arbitrary-user isEnrolled/isTrainerAssigned probing endpoint exists.

Consumers persist RESTRICT FKs to stable training association IDs, call training
before competency assessment protection and their own write, and share its transaction.
Reference marks and evidence/assessment write commit/rollback together. Never call
another module's persistence or use remote/eventual caches for authoritative writes.
The exact evidence-write ordering/lock compatibility requires C01-C05 agreement and
real concurrent PostgreSQL tests, including UC-08/Profile/approval and UC-02 races.
Provider-only tests and test-only FK consumers are not actual BR-01/02 integration.

## Management errors and atomicity

| HTTP/code | Behavior |
|---|---|
| 400 VALIDATION_ERROR | Malformed/bounded/duplicate/unknown/reference input; exact approved name/competency messages; proposed Barista/date messages |
| 401 UNAUTHORIZED | Invalid/expired/revoked/locked/inactive/incomplete acting identity under current UC-01 policy |
| 403 FORBIDDEN | Wrong role or forbidden responsible-Trainer assignment |
| 404 PROGRAM_NOT_FOUND | Unknown or inaccessible scoped program |
| 409 STALE_VERSION | Aggregate changed; reload deliberately before resubmission, preserve local draft |
| 409 ASSIGNMENT_CONFLICT | Concurrent identity/eligibility change or bounded account/program lock conflict |
| 409 ASSOCIATION_IN_USE | Referenced link/enrollment removal or protected Trainer reassignment prohibited |
| 409 REFERENCED_RECORD | Restrictive database reference conflict; entire transaction rolled back |
| 500 existing sanitized envelope | Unexpected storage/provider/notice persistence failure; rollback without internal data leakage |

Program updates are aggregate desired-state requests with stable association diffs;
retire/reactivate rows, never delete/recreate retained associations. Every aggregate
edit advances version. Notification rows are unique by enrollment activation.
No idempotency key is introduced; UI prevents concurrent clicks, but an ambiguous
POST network failure must not be blindly retried. Tell the user to inspect the list
before deliberately creating again; exactly-once program creation is not claimed.

Approval register: owner D01-D04, D05/D06 and actual C01-C06/A-E team agreement
are confirmed by final attachment96700883. Scoped dependency authorization and V10
reservation are recorded. Real provider/migration/concurrency tests pass in S1;
actual downstream consumers, hosted CI and required Cuong PR approval remain later
gates. No direct Cuong message or final human review is inferred.
No BR-01/02 final acceptance or notification delivery is claimed by S0.


## Confirmed coordination - 2026-12-01

Team coordination confirmed by the project owner on 2026-12-01.
Attachment 96700883-712e-4ce3-b5a1-cc1ada3c4413 confirms C01-C06/refinements A-E and
provider/shared scope, including Cuong downstream responsibilities. Owner explicitly
authorizes S1 against real merged upstream implementations with their V tasks open.
V10 reservation is recorded in TEAM_ASSIGNMENTS before SQL creation. No direct Cuong
message, GitHub review, final consumer acceptance or permission for S2 is claimed.
This entry supersedes earlier pending coordination/dependency observations.


## Historical S1 methods and boundaries

TrainingIdentityCatalog.eligibleUsers(role,search,page,size) returns bounded safe
internal TrainingIdentityRef entries (id/fullName/nullable email/role/eligible), only
BARISTA/TRAINER candidate roles; Trainer candidates require Manager actor. The future
HTTP selector must map to the narrower approved id/fullName/email projection and
paged envelope. No Admin directory authorization is expanded.
lockReferences(ids) is MANDATORY; it adds actor, takes sorted user NOWAIT locks and
reads scalar current account/version/role/default data directly from Identity SQL.
No authorization version, password, provider subject or User entity leaves Identity.

TrainingSkillCatalog.resolveAndLock(ids) is MANDATORY and called by trusted internal
writers after their identity/program guard. It validates bounded unique positive IDs,
locks sorted rows NOWAIT, returns latest TrainingSkillRef values, and never marks
assessment protection. A stable existing Skill ID resolves to its current version;
missing/deleted/concurrently locked references fail. No client Skill-version write
precondition has been added to ProgramInput.

TrainingProgramService.validateNewAssignments(input) is MANDATORY and resolves the
responsible Trainer (Trainer defaults self), validates eligible referenced identities
and Skills in the agreed order, and returns Trainer ID. It does NOT save a program.
requireManagementScope(programId,expectedVersion) is a MANDATORY authorization/version
lock guard, not a management read/update endpoint.
TrainingParticipationFacade implements requireSubmissionScope(programId,skillId) and
requireAssessmentScope(programId,programSkillId,enrollmentId,activationVersion) as
MANDATORY internal guards. Submission marks/protects associations and flushes ORM
version atomically; assessment accepts only already protected stable references and
current responsible Trainer. It deliberately does not require current eligibility
of the historical submitting Barista. The consumer must load real evidence and
validate its lifecycle first; S1 has no evidence/assessment implementation.

Future getMyAssignedPrograms/readMyProgram/getMyTrainerProgramScopes remain deferred;
no empty or fixture-backed methods claim to implement them. AssignmentNotice entity
stores immutable activation/time and verifies current membership plus matching
activation; reads/UI/recipient endpoint authorization remain S3 work. S1 persists
notices only in disposable tests; business notice writes belong to S2/S4.


## Implemented S2 Create and selector details - 2026-12-03

Only these three narrow method/path rules are added to SecurityConfig:

| Completed method / Java path | Role | Status / payload |
|---|---|---|
| POST /training-programs | TRAINER or MANAGER | 201 ApiResponse<ProgramView>; exact approved success message |
| GET /training-programs/assignment-options/baristas | TRAINER or MANAGER | 200 ApiResponse<TrainingPage<AssignmentOption>> |
| GET /training-programs/assignment-options/trainers | MANAGER | 200 ApiResponse<TrainingPage<AssignmentOption>> |

TrainingProgramController.create binds JSON presence/types before existing business
validation. Presence of `version` is rejected400 even when explicitly null. Unknown
properties also fail400 under existing Jackson configuration; numeric strings,
floating IDs, overflowing Long values and non-string date/name/description values
are rejected rather than coerced. Dates require a four-digit ISO yyyy-MM-dd valid
calendar date; date-time strings/arrays and invalid calendar dates fail400. A
missing targetDate retains the existing required-date validation. No client creator,
role, status, reference, recipient, activation or audit property is accepted.

TrainingProgramServiceImpl.create is proxy-intercepted REQUIRED. Its private
validateAndLock result is shared with the existing MANDATORY
validateNewAssignments foundation: actor authorization -> business validation ->
responsible Trainer -> sorted Identity actor/reference locks and fresh eligibility
-> sorted existing Skill locks/current projections -> aggregate domain operations.
The same transaction saveAndFlushes Program and both association collections, then
saveAllAndFlushes one AssignmentNotice per initial enrollment. Version is ORM-managed
(initial0), stable generated association IDs are used for notices, and notice time
matches immutable initial assignedAt/activation0. Persistence constraint failures
are translated in the service to sanitized500 PERSISTENCE_FAILURE; the controller
has no dependency on persistence packages. Any create failure rolls back all writes.
Mapper builds ProgramView using the already locked projections, without acquiring
new Identity locks after Skill locks. Existing S1 guards retain their semantics.

Identity-owned TrainingIdentityCatalog.eligiblePage minimally extends eligibleUsers,
which remains available with its existing List contract. UserRepository's bounded
candidate ID query now returns Spring Data Page with an actual eligible count;
training accesses only the public facade and immutable TrainingIdentityPage.
Selector and provider use read-only REPEATABLE_READ so count, IDs and fresh scalar
projections share the same snapshot. Authorization uses current actor state.
No whole-directory fetch, admin privilege, SQL sorting injection or private account
fields are added. Search is stripped, max254, lowercased literal substring with
`!`, `%`, `_` escaped; stable ascending ID, page>=0, size1-100/default50,
offset<=2147483647. Out-of-range pages retain accurate totals and nullable emails.
Selector snapshots are hints: Create always locks and revalidates references.

S2 success is deliberately a temporary confirmation from the actual POST response:
real name, ID, competency count and Barista count, plus date/Trainer, and a link to
the actor's existing workspace. The completed form is removed. It is not Details,
and does not link to fixture-backed management data. S3 replaces it with the real
Details navigation after its read implementation. For an ambiguous POST error,
retain the draft and ask the actor to verify the outcome with their Trainer/Manager
before a deliberate manual retry; no S2 List read or automatic retry is implied.
UI service rejects unsafe JavaScript IDs and malformed counted/created responses;
calendar date strings are submitted unchanged. No idempotency/exactly-once promise.

See [S2 verification](../../.agent/reports/uc03-s2-verification.md) for actual API,
PostgreSQL rollback, authorization, browser and responsive evidence. Recipient
notification delivery, future provider consumer reads and full UC acceptance remain
open. No S3/S4/S5 business implementation is included.


## Implemented S3 reads and route contract - 2026-12-03

| Method/path | Role and database scope | Returned data |
|---|---|---|
| GET /api/training-programs | MANAGER all; TRAINER assignedTrainerId=authenticated actor | ProgramPage of ProgramSummary |
| GET /api/training-programs/{id} | Same role/resource scope; absent and inaccessible share404 PROGRAM_NOT_FOUND/message | Existing ProgramView with active links/enrollments, retained unavailable Baristas |
| GET /api/training/my-programs | BARISTA current actor, ACTIVE programs with own nonretired enrollment | MyProgramPage of MyProgramSummary |
| GET /api/training/my-programs/{id} | BARISTA own ACTIVE/nonretired scope; same404 for unknown/peer/retired | MyProgramView, no peer or management fields |
| GET /api/training/assignment-notices | BARISTA recipientId=authenticated actor, including historical activations | AssignmentNoticePage |

The paged contracts use immutable TrainingPage<T> internally and the established
items/page/size/totalElements/totalPages wire shape. Management and self program
lists share bounded page/search rules above. Notice pagination has page/size only,
ordered createdAt DESC then id DESC. Own program/Details/notices reject unknown
query keys (including userId/baristaId/recipientId)400; actor scope is never supplied
by the caller. Java servlet/security mappings omit /api. S3 adds only these five
GET rules; numeric detail matchers cannot override fixed selector paths. All S2
permissions and unfinished PUT/DELETE/status denials remain intact.

ProgramSummary includes only approved id/name/description/DATE/ACTIVE/version,
active competency/Barista counts, assignedTrainer{id,fullName} and canEdit.
Details preserve generated stable link/enrollment IDs, current provider labels,
nullable emails, safe availability and reference hints. A permission hint describes
domain scope; no Edit action/endpoint is exposed. canReassignTrainer requires
Manager and an unreferenced aggregate. Active associations are queried directly;
retired rows are retained in storage but not serialized as current members.

MyProgramSummary = id,name,description,targetDate,status,competencyCount,
assignedTrainer{id,fullName},assignment{enrollmentId,assignedAt}.
MyProgramView adds skills[{skillId,groupId,groupName,name}]. It has no peers, creator,
aggregate version, counts of other Baristas, management permissions, protection
flags, scores or progress. Its purpose is visibility, not submission authorization.

Notice DTO remains id/programId/programName/targetDate/enrollmentActivationVersion/
assignedAt/assignmentActive. Time comes from immutable notice.createdAt. Current
navigation is allowed only when program ACTIVE, enrollment not retired and notice
activation equals current enrollment activation. Older notices remain inactive after
reactivation. Read does not mark read/unread or create duplicate notices. Recipient
UI is training-owned on My Training Programs; list and notice states/retries/pages
are independent. Inactive notices render no View Program link. Details always
reauthorizes own enrollment; a notice ID is not an access token.

TrainingProgramServiceImpl.list/get/getMyAssignedPrograms/readMyProgram and
AssignmentNoticeServiceImpl.listMine establish read-only REPEATABLE_READ transactions.
Identity.readReferences validates the current actor's scalar version/role/account/
onboarding in that snapshot; it includes retained unavailable display references.
This MANDATORY bounded batch contract is separate from eligible-only selectors.
Skill.readReferences is a MANDATORY read batch returning current safe labels, with
no write lock or assessment protection. Both reuse existing provider scalar queries;
no public identity/competency probing endpoint is added. Caller establishes scoped
training resources before resolving display references. Existing write catalog and
submission/historical assessment guard semantics remain unchanged.

Training SQL applies role/enrollment scope before search, pagination and totals.
List reads page IDs/count then one batch summary (correlated active counts) and one
Trainer batch; own assignment data is also batched. Details load one scoped program
and active associations, resolving bounded provider batches. No entire dataset is
fetched then filtered in memory, no collection per-row N+1 and no read calls a
write scope guard. Read responses share a coherent snapshot, never touch ORM
version/reference protection/enrollment state or insert notices.

Frontend management URLs remain training/programs[/new|/:recordId]. Barista sidebar
uses training/assigned-programs[/:recordId]; legacy Barista programs[/id] redirects
with ID intact. training/assignments redirects authorized management to List;
training/tasks[/id] and reserved Edit display honest deferred EmptyStates. Active
training screens no longer import fixtures. Other feature routes/practice/tasks
remain unchanged.

Confirmed POST201 navigates to Details using actual returned ID; destination GET
is authoritative. Feature-local navigation flash displays exact success once,
then clears history state via replace. A subsequent GET failure has its own Retry
and does not replay POST or claim creation failed. Create Cancel returns to List.
Ambiguous POST errors preserve draft and offer List in a separate tab for inspection
(no automatic retry); existing memory-only authentication may require sign-in there.
A direct URL/browser reload likewise requires sign-in under existing UC01 policy,
then a bounded own-role training return path restores that URL and fetches current
Details. No token persistence/refresh-session change or external redirect is added.

[S3 verification](../../.agent/reports/uc03-s3-verification.md) records actual runtime,
read-only/privacy/notification/UI checks. The remote UC05 branch contains a different
V10; migration integration remains blocked on pre-merge coordination, with both
current migration sources and isolated/live history preserved.

## Foundation alignment - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
Assignment selectors now use the existing TrainingPage<AssignmentOption> record;
only the internal Java type changes. The five paged JSON fields and minimal
AssignmentOption projection are unchanged. TrainingIdentityPage remains identity-owned
so the provider does not depend on Training. ProgramPage is a wire-shape label,
implemented by TrainingPage<ProgramSummary>, not a second Java record.

POST and GET ProgramView responses use one frontend validator; invalid responses
still produce ambiguous-outcome guidance without automatic POST retry. Selector and
dictionary reads reuse useTrainingRead cancellation/retry state. Module routing stays
in TrainingProgramsEntryPage; global authentication/role boundaries are unchanged.
Provider private preconditions/mappings are consolidated without changing public
transactions, sorted NOWAIT locks, scalar fresh reads or reference projection policy.
No HTTP endpoint, approved failure, payload, persistence schema or business scope
is added. See the [refactoring verification](../../.agent/reports/uc03-refactoring-verification.md).

## Owner-approved assignment presentation and Back navigation - 2026-12-03

Owner feedback59a04ae7 supersedes the separate My Training Programs notice-list UI.
Each current self-only Program Card now communicates "Assigned to you" with
assignment.assignedAt from its actual current enrollment, one description/status/
competency count/date/Trainer and one View Details link. The card is the recipient-
facing assignment notification surface; no fabricated unread/new/read state. No
second active-program list or unnecessary notice request. An ended activation is
not in the active self-program projection and grants no current navigation.

The recipient-only notice API, immutable activation timestamps/history and atomic
persistence remain unchanged; no table/entity/service/migration/contract removed.
Historical notice semantics remain independently tested; no historical timestamp is
presented as current assignment time. Back uses shared BackButton explicit logical
parents once per Create/Details/deferred page; lists/redirects add no Back. Form and
dialog Cancel retain their distinct actions.

Refresh still loses memory-only credentials on canonical8080. Existing reauthentication
return URLs do not constitute session restoration. New secure UC01 session contracts
require separate approval; see the proposal in the existing UC03 plan.


## S4 Edit contract - 2026-12-03

Owner9e54a2ee authorizes S4. This supersedes historical deferred-Edit/PUT-denial
observations, with DELETE/status endpoints still denied. No schema migration.

`PUT /api/training-programs/{id}` accepts the Create fields plus required integral,
nonnegative `version`. Missing/null/string/fractional/overflow versions, unknown or
forged fields, invalid identifiers, duplicate/empty/oversize lists and invalid dates
return400. The returned ProgramView and exact message are
`Training program updated successfully.` (200). No creator/status/reference fields
are writable. An authenticated Manager may edit every program; a Trainer may edit
only their current assigned programs and remain the responsible Trainer. Cross-Trainer
access is404; Barista/Admin writes403; invalid current actor/session401.

The original submitted version is required. Sequential stale edits return409
STALE_VERSION; fresh-lock preflight races or NOWAIT contention return409
ASSIGNMENT_CONFLICT. Protected Skill/enrollment removals or Trainer reassignment
return409 ASSOCIATION_IN_USE. These failures leave all program/association/notice
rows unchanged. Database failures are sanitized500 and roll back the transaction.

Acquire the sorted identity provider batch (current/requested Trainer, requested
Baristas and implicit actor), then fresh program NOWAIT/version/scope validation,
then sorted Skill NOWAIT locks. Immutable creator display resolution is read-only;
no identity lock is acquired after the program lock. Existing downstream facade
lock/protection paths are reused. Program @Version is ORM-managed; every accepted
update touches the parent. All final association bounds are checked as a set.

Retained active associations keep their IDs, timestamps and activation versions.
Removed associations are logically retired. Reactivation reuses the existing row
and increments enrollment activation version; it creates one immutable notice, as
does a new enrollment. Metadata/Skill changes, removals, unchanged assignments and
Trainer reassignment do not create notices. Retained unavailable assignees may stay;
new/reactivated Baristas require current eligibility. A Trainer replacement or new
work (added/reactivated Skill or Barista) requires an eligible responsible Trainer.
The immutable creator never implies current Trainer management scope.

List and Details expose Edit through canEdit. The real Edit page loads current
ProgramView, reuses the Create form/selectors, disables protected controls, displays
retained unavailable Baristas and sends the originally loaded version. Save is
single-flight. Failure preserves the draft; explicit reload asks before discarding.
Confirmed PUT navigates to authoritative Details with a one-time update message;
independent GET Retry never replays PUT. One shared Back and Cancel return to Details.
Existing authentication refresh remains unresolved; direct reload requires manual
sign-in. See [S4 verification](../../.agent/reports/uc03-s4-verification.md).


## S5 owner acceptance and current integration status - 2026-12-03

All S1-S4 business/UI behavior and S4 validation/concurrent-edit checklist are manually
accepted by the owner. No API/schema change in S5.222 backend/185 frontend and14 actual
standalone8080 acceptance groups pass. [Final report](../../.agent/reports/uc03-s5-verification.md)
distinguishes real provider/DB tests from controlled UI failure/protection hints.
Latest main e409830 includes UC05 V11; this branch remains at cd67229 and canonical
DB at V10. Source numbering is compatible; combined consumer/upgrade acceptance is
still pending. No merge, SQL rewrite or auth session endpoint is introduced.
