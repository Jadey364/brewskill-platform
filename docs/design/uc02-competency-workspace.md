# UC02 competency workspace design extension

Authority: owner enhancement attachment 75668519, E01-E11, 2026-12-05; explicit
V13 allocation and narrow read-only cross-module authorization. Owner: Vo Nguyen
Ngoc Bich; required reviewer: Tran Nguyen Minh Cuong, pending.
[File plan](../../.agent/plans/uc02-enhancement-plan.md).

## Source alignment

FR02 / UC02 main and alternate flows remain Group -> Skill -> AssessmentCriterion.
Optional descriptions and ordered stable criteria already existed in V8 and are
reused. The embedded conceptual class diagram on report page18 was rendered and
visually inspected. Full external Class/Sequence sources remain inaccessible;
the following sequence describes this extension, not original diagram messages.
The original PDF/UML sources are unchanged.

## Read sequence and boundaries

1. Active completed Trainer/Manager requests GET /competency/workspace.
2. Existing security filters and CurrentIdentityFacade enforce current authority.
3. CompetencyService loads Group counts and all Skill/criteria with parent fetch.
4. Module-owned usage facades read grouped Training links, Evidence counts/status
   and distinct Assessment counts, in batches of at most 1000 Skills.
5. A read-only repeatable-read transaction maps immutable public DTOs.
6. React filters/sorts the loaded snapshot without per-keystroke API requests.

Readers query only module-owned tables. Assessment receives Skill/criterion ID
mapping instead of querying competency tables. Counts contain no person, scores,
evidence content or unscoped program name. This intentionally omits program details
until an existing scoped projection is agreed. New reader beans do not depend on
the existing consumer writers, avoiding runtime circular injection.

## Mutation sequence and concurrency

Controller validates transport shape -> public CompetencyService -> current identity
check -> parent Group lock -> sorted Skill locks -> version/dependency validation ->
aggregate mutation -> flush -> DTO. PostgreSQL restrictive FKs remain the final
defense against concurrent protected references. Group-name checks take a transaction
advisory lock; same-Group Skill name writes serialize on the Group. Names are stripped
and compared case-insensitively in their approved Group/library scopes. Existing
legacy duplicates are preserved; unchanged legacy Group/Skill names may be edited.

Group archive changes only the Group state. Effective Skill availability is Active
Skill AND Active Group. Restoration does not overwrite independently archived child
states. Archive checks active program links and pending Evidence; existing historical
reads and assessment protection remain accessible. New TrainingSkillCatalog resolution
rejects effectively archived Skills; readReferences continues to resolve history.
The generic legacy dictionary GETs return eligible Active definitions; the dedicated
management workspace includes all states. UC03/04/05 workflows are unchanged.

The UC04 writer has a pre-existing direct-ID submission boundary and does not lock
the competency provider. Archive does not prevent assessment of historical Evidence;
the new readers are not an authorization redesign for UC04 or BR01/02. Its existing
submission scope issue remains an integration limitation, not a claim of repair.

Hard delete of Group requires zero children, including archived children, then uses
restrictive FK flush. Skill deletion checks program/evidence/assessment references
and preserves the existing irreversible assessment protection marker. No lifecycle
change removes a relationship or recomputes scores.

Duplication locks a consistent source aggregate, creates fresh Group/Skill/criterion
IDs with Active status, current timestamps and no protection/history, and commits
atomically. Skill destination defaults to the same Active Group. Group duplication
copies only individually Active children, explicitly excluding archived Skills.
All criteria descriptions, guide bands and ordering are preserved independently.

## Rubric and ordering

Criterion.scoringGuide is JSONB containing immutable RubricBand values (minimum,
maximum, level, description). Empty/omitted guide is backward compatible. Omitted
guide on edit preserves existing configuration; explicit empty array removes it
when the Skill is editable. Description limits remain2000; levels/names remain200.
The domain validates guide completeness and bounds against requested Skill scale,
including when changing scale with an existing guide.

For1-5, exactly one band for each integer score1..5. For0-100, contiguous continuous
intervals include minimum, exclude maximum, with100 included in the final interval.
This handles decimal assessment values without gaps between integer example bands.
No passing interpretation is inferred from descriptive levels.

Criterion list order maps to contiguous positions0..n-1; IDs remain stable. Legacy
3-argument CriterionView callers cannot supply position, so it remains null there;
UC02 responses always map the actual persisted position instead of inventing 0.
Existing SQL order by position/id is deterministic. Reordering an assessed Skill
remains blocked by the conservative historical-definition lock, as do descriptions,
scale and guide edits. Duplication provides an editable independent alternative.

## Scoring-policy discrepancy

The owner's current locked policy (equal Criteria weights, existing hierarchy,
normalized0-100, latest completed selection, unassessed excluded, threshold80)
supersedes historical configurable-weight wording for this enhancement. UC02 adds
no calculation. Existing UC05 accepts totalScore and analytics averages historical
assessments; this does not implement the complete locked policy. No downstream
correction or certification acceptance is claimed. UC05/06 owners must reconcile it
in a separately authorized change; existing historical results are untouched.

## Schema and UI

Owner-reserved V13 adds status/date metadata and optional guide JSON. V1-V12 are
immutable. Legacy timestamps stay NULL; known dates sort before unknown dates with
stable ID fallback. New dates are truncated to PostgreSQL microsecond precision.

The existing two-column workspace, Cards, Dialogs, fields, status badges, semantic
tokens and Inter remain. Details/summary provides native keyboard actions and
progressive disclosure. Forms use existing pending guards/retry, contextual errors,
Move Up/Down and dirty-close confirmation. Browser reload uses beforeunload; the
native modal prevents background navigation; the existing data-router blocker also
intercepts route/browser-history navigation while dirty or saving. Global totals include archived records
and never change with filters. No dependencies/global theme/router change.
