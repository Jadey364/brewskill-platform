# UC-02 competency workspace enhancement

Date: 2026-12-05. UC02-ENH-P/I: IN_REVIEW; UC02-ENH-V: IN_PROGRESS
(other-member review, hosted CI and authorized publication/merge remain).
Owner: Vo Nguyen Ngoc Bich (full vertical slice).
Required other-member reviewer: Tran Nguyen Minh Cuong; approval remains pending.
Branch: feature/uc02-competency-models. Baseline main:
eb34ff7d04e3aee196446dbc9a1fad600083d93a (fresh origin fetch).
Clean entry branch uc01-authentication at 85fd474; local main and existing UC02
branch safely fast-forwarded to baseline. No new branch/worktree/commit/publication.

## Approved sources and audit

Owner attachment 75668519 and subsequent explicit replies authorize E01-E11,
V13 allocation and limited read-only cross-module dependency contracts.
FR-02/UC-02 report pages 9-10, embedded conceptual class page18, BR-01/02/03,
current source, TEAM_ASSIGNMENTS, Git workflow and UI_DESIGN_SYSTEM were inspected.
External full Class/Sequence sources remain unavailable; implementation sequence
below is an approved extension proposal, not a recovered academic diagram.

Existing: protected Group create/update/list; atomic Skill CRUD; optional persisted
Criterion descriptions; deterministic position/id ordering; stable criterion IDs;
1-5 and 0-100; versions, locks, restrictive FKs, assessment protection; responsive
two-column Cards/Dialogs. E05 reuses existing behavior without another column.
Missing: lifecycle, group delete, usage, guides, duplication, navigation filters,
reorder controls, unsaved form confirmation and new-definition duplicate validation.
Existing records have no timestamps or uniqueness constraint; preserve all records.

UC03 uses TrainingSkillCatalog.resolveAndLock for new/changed links and
readReferences for history. UC04 selects GET /competency/skills but submission
does not itself use a competency facade. UC05 calls protectForAssessment inside
its transaction. Its results are supplied by the client and analytics averages all
assessments; latest-completed selection/normalization are not implemented there.
UC07 threshold80 exists. The owner's locked equal-weight/latest/normalized policy
supersedes older configurable-weight prose, but downstream correction is excluded.
No scoring, analytics, certification, identity or enrollment workflow is changed.

## File-level ownership and authorization

| Paths relative to backend/src/main/java/edu/hcmute/brewskill | Owner | Purpose / authorization |
|---|---|---|
| competency/{controller,dto,service,service/impl,domain,dao,entity,mapper} | Bich | E01-E11 provider implementation; approved UC02 scope |
| training/service/CompetencyUsageCatalog.java; training/dto/CompetencyUsage.java; training/service/impl/CompetencyUsageCatalogImpl.java | Bich | Owner explicitly authorizes batch read-only program counts/status, no Training workflow changes |
| practice/service/CompetencyEvidenceUsage.java; practice/dto/EvidenceUsage.java; practice/service/impl/CompetencyEvidenceUsageImpl.java | Cuong | Explicit owner reply authorizes only batch read-only evidence counts/pending state; no content or personal data |
| assessment/service/CompetencyAssessmentUsage.java; assessment/service/impl/CompetencyAssessmentUsageImpl.java | Cuong | Explicit owner reply authorizes only batch distinct assessment counts from supplied criterion/skill mappings; no scores/personal data |

Other affected files: frontend/src/features/competency/*; backend/src/test/java/
edu/hcmute/brewskill/competency/* (includes cross-facade integration evidence);
backend/src/main/resources/db/migration/V13__competency_workspace.sql;
docs/{requirements,design,api,traceability,testing}/UC02 enhancement documents;
.agent/{plans,reports,TASKS,DESIGN,PROJECT_CONTEXT} and migration allocation ledger.
No consumer business implementation/test edits outside the authorized new readers.
The existing TrainingMigrationTest latest-version assertion must advance12->13
for the owner-reserved migration; retain every checksum/data-preservation assertion.
This is required migration verification, not a Training workflow change.
Reader persistence queries live in new module-owned DAO classes:
training/dao/CompetencyUsageQueries.java, practice/dao/CompetencyEvidenceQueries.java,
assessment/dao/CompetencyAssessmentQueries.java. These only read their own module's
tables; assessment receives criterion-to-skill IDs from the UC02 provider instead
of querying competency persistence. Facades validate authenticated manager/trainer
access and bounded positive batches. No constructor cycle with consumer writers.
No dependency/global style/router/security/Compose configuration change planned.
Shared migration/contract documentation requires Cuong review, not self-approval.

## Implementation sequence and contracts

Read workspace -> Controller -> CompetencyService -> grouped own persistence reads
and batch public usage facades -> immutable DTOs -> locally filtered workspace.
Usage contains counts, pending/active blocking reasons only; no personal fields,
scores or evidence contents. No linked program names are exposed in the initial
minimal projection, avoiding widening existing Trainer program scopes.

Lifecycle/delete/duplicate -> require current Trainer/Manager -> lock Group then
sorted Skills -> verify version/dependencies -> atomic write -> flush -> DTO.
Training new-link resolution rejects effectively archived Skills; historical reads
remain available. Archive blocks current active program links and pending evidence.
Restore Group preserves individually archived Skill states. Skill restore requires
active Group. Empty Group delete never cascades. Skill delete checks all references
and retains FKs as final concurrent-insert protection. Skill duplication defaults
same active destination; deep Group copy includes only individually active Skills,
creates new IDs, no protection or relationships; source versions reject stale copies.

New writes reject stripped case-insensitive duplicate Group names, Skill names
within Group and Criterion names within Skill. Existing duplicate records are not
deleted/backfilled; unchanged legacy names remain editable. Existing limits remain.
Group writes serialize naming checks; transaction advisory lock serializes new Group
names. Criterion input list determines unique contiguous positions; no new reorder
endpoint or weight semantics. Protected Skill definition/reorder edits stay blocked.

Guides are optional per Criterion. Configured 1-5 guides contain exactly five
single-score bands. 0-100 bands cover the continuous range with lower-inclusive,
upper-exclusive intervals, except100 included in final band. Adjacent boundaries
must agree; reject gaps/overlaps/out-of-range/empty descriptions. This describes
scores only, never computes them or changes threshold80. Old DTO constructors and
omitted guide input remain compatible; protected historical semantics stay locked.

## Migration and historical data

Owner explicitly reserves V13 in this chat before SQL creation; no direct Cuong
approval/open-PR clearance is claimed. Inspect all fetched branches for collisions.
V1-V12 immutable. Add lifecycle and nullable unknown legacy timestamps, JSONB guides
default empty; new entities receive actual timestamps. Unknown timestamps sort last
with stable ID fallback, never fabricate legacy creation dates. No data/ID deletion.
Check fresh and V12->V13 on real PostgreSQL, retain old data/checksums.
Back up existing local database before applying V13 to the gateway runtime.

## Verification and traceability

Run baseline and final npm ci/lint/test:run/build, Java17 mvnw.cmd verify,
docker compose config --quiet; real PostgreSQL integration and migration tests.
Test roles/account revocation, direct API validation, stale/concurrent mutations,
archive dependencies/parent status, history/protection, duplicate independence and
rollback, ranges, ordering/IDs, search context/selection/no-results, form retry and
unsaved confirmation. Verify actual gateway8080 UI/API for Trainer and Manager;
never substitute mock results for actual acceptance. Record any environment blocker.
Reports: .agent/reports/uc02-enhancement-{verification,ai-assistance}.md.
API/design/requirement/trace/testing extensions preserve original PDF/UML.
E01-E11 must each have observed status/evidence. No whole-UC DONE without Cuong
review, hosted CI, authorized PR and merge. Push/PR/main merge remain prohibited.
