# UC-02 competency model API

## Current enhancement contract - 2026-12-05

This section supersedes incompatible historical lifecycle/consumer statements below.
UC03/04/05 now exist. Owner authorization, exact cross-module scope and V13 allocation
are recorded in [plan](../../.agent/plans/uc02-enhancement-plan.md). Cuong review pending.
Existing identity/current-account/Trainer-or-Manager checks and response envelopes
protect every new management endpoint. GET /competency/skills keeps its approved
Barista dictionary access. No CSRF/session/security policy is changed.

| Method | Path after /api | Input | Result |
|---|---|---|---|
| GET | /competency/workspace | None | groups, skills, usage arrays; all lifecycle states |
| PUT | /competency/groups/{id}/status | status ACTIVE/ARCHIVED, version | GroupView |
| PUT | /competency/skills/{id}/status | status ACTIVE/ARCHIVED, version | SkillView |
| DELETE | /competency/groups/{id}?version=n | None | null |
| POST | /competency/groups/{id}/duplicate | new name, source version | GroupView /201 |
| POST | /competency/skills/{id}/duplicate | new name, source version | SkillView /201 |

GroupView adds status, nullable createdAt/updatedAt. SkillView adds status,
effectivelyActive, nullable createdAt/updatedAt. CriterionView adds position and
scoringGuide array. CriterionInput optionally accepts scoringGuide; omitted guides
on edit preserve existing bands; explicit [] removes configured bands when allowed.
Legacy3-argument Criterion DTO constructors remain for existing consumers; their
unknown position is null, never a fabricated 0. UC02 mapper responses carry actual
persisted positions and deterministic list order.
Existing GET groups/group-skills/all-skills dictionary routes return eligible Active
definitions; management uses workspace to access archived definitions. Historical
TrainingSkillCatalog.readReferences and assessment protection retain old access.

Each RubricBand has numeric minimum/maximum, required level<=200 and description<=2000.
Configured1-5 guides cover exactly integer scores1..5 as singleton bands.
Configured0-100 ranges are contiguous lower-inclusive/upper-exclusive, with100
included in the last range. Empty guides remain valid for old data. Guides do not
compute scores, passing thresholds or analytics. Form order persists Criterion
position without replacing retained IDs. Assessed definitions remain immutable.

Usage entry: skillId, criteriaCount, trainingPrograms (distinct including historical
links), activeTrainingPrograms (nonremoved ACTIVE links), evidenceCount,
pendingEvidence, assessments (distinct across criteria), assessmentProtected,
archiveBlockers[], deleteBlockers[]. No Barista identities, scores, program names,
evidence contents or URLs. Counts are batched through module-owned public readers.
Archive blocks current active program links/pending Evidence. Skill restore requires
active parent; Group restore never restores independently archived Skills.
Group duplication excludes independently archived Skills and never copies usage.

New409 codes: DUPLICATE_NAME, ACTIVE_DEPENDENCY, ARCHIVED_GROUP, GROUP_NOT_EMPTY.
Existing STALE_VERSION, SKILL_IN_USE, REFERENCED_RECORD remain. Unsupported lifecycle,
guide gaps/overlaps/bounds and duplicate Criterion names return400 VALIDATION_ERROR.
All mutations recheck authoritative state inside their transaction; client counts
are explanatory only. No unrelated consumer writer is changed.

V13 is forward-only; existing IDs/descriptions/order/FKs and V1-V12 checksums remain.
Old creation dates stay unknown. New timestamps use actual UTC microsecond precision.
See [design and integration limitations](../design/uc02-competency-workspace.md).

## Historical original implementation contract

Owner: Vo Nguyen Ngoc Bich; reviewer: Tran Nguyen Minh Cuong (pending).
Authority: owner UC-02 request, FR-02, report pages 9-10 and conceptual page-18
Group/Skill/AssessmentCriteria. [Plan](../../.agent/plans/uc02-competency-models-plan.md).
This describes the implemented local contract; full academic sequence alignment is pending.

## Authorization and transport

All paths below include the existing /api context. Use the UC-01 Bearer access
token. Only current, active, completed TRAINER or MANAGER identities may manage
models. BARISTA and ADMIN are denied; no ADMIN bypass is introduced. Both the
security filter and service facade check access. Cookie credential/onboarding
CSRF policies are unchanged. Anonymous unsafe requests without CSRF can be rejected
403 before authentication; authenticated bearer callers follow UC-01 resource policy.
Responses use existing ApiResponse/ErrorResponse envelopes; persistence entities are private.

| Method | Path | Input | Data / success |
|---|---|---|---|
| GET | /api/competency/groups | None | GroupView[] / 200 |
| POST | /api/competency/groups | GroupInput | GroupView / 201 |
| PUT | /api/competency/groups/{id} | GroupInput + version | GroupView / 200 |
| GET | /api/competency/groups/{id}/skills | None | SkillView[] with criteria / 200 |
| POST | /api/competency/groups/{id}/skills | SkillInput | SkillView / 201 |
| PUT | /api/competency/skills/{id} | SkillInput + version | SkillView / 200 |
| DELETE | /api/competency/skills/{id}?version={version} | No body | null / 200 |

GroupInput: name (required, trimmed, 1-200), description (optional, <=2000).
GroupView: id, name, description, version, skillCount.
SkillInput: name (required, trimmed, 1-200), scoringScale (ONE_TO_FIVE or
ZERO_TO_HUNDRED), criteria (1-100 ordered entries), version for edits only.
Each criterion: id (only to retain an existing criterion during edit), required
name (1-200), optional description (<=2000). No blank or duplicate/foreign IDs.
Omit an existing ID to remove that criterion; send an entry without ID to add one.
An existing criterion ID is never recreated just to update its label.
SkillView: id, groupId, name, scoringScale, version, assessmentProtected, criteria.
Each criterion response: id, name, description. Versions start at zero and increase
on every successful update/protection. Creation must omit version and criterion IDs.
The scale defines the criterion score range; no score submission/aggregation exists in UC-02.

Example skill creation:

```json
{
  "name": "Dosing",
  "scoringScale": "ONE_TO_FIVE",
  "criteria": [
    {"name": "Dose Accuracy", "description": "Consistent dose preparation"},
    {"name": "Distribution Consistency"}
  ]
}
```

Validation returns 400 / VALIDATION_ERROR. Unknown parent or skill returns
404 / NOT_FOUND. Stale edits/deletes return 409 / STALE_VERSION. Protected skills
return 409 / SKILL_IN_USE. Restrictive downstream FK failures return
409 / REFERENCED_RECORD and the entire operation rolls back. Unexpected errors
retain the existing sanitized 500 envelope. Group-name and required-field messages,
skill-added notice and assessed-skill deletion warning follow the UC-02 specification.

## Persistence and concurrency

V8 adds competency_groups, competency_skills and competency_criteria, BIGINT IDs,
bounded fields, nonempty-name and scale checks, indexed restrictive parent FKs,
versions and a persisted irreversible-through-facade assessment protection marker.
V1-V7 are unchanged. No sample competency or fake assessment data is migrated.
A skill plus its criteria is saved in one transaction. Group counts use one grouped
query; each selected-group skill list fetches all criteria in one query. Existing
skill edits/deletes lock the skill and check the supplied version; concurrent stale
writers cannot silently overwrite each other. Criterion ordering follows form order.
Group creation/edits use the same group-row lock when a skill is added.

## Required downstream integration

UC-05 does not exist. CompetencyAssessmentCatalog.protectForAssessment(skillId)
is a provider-side contract, with no HTTP endpoint. A trusted assessment writer must
call it INSIDE its assessment creation transaction (MANDATORY propagation), before
persisting scores. It locks the same skill row used by UC-02, persists the protection
marker and returns an immutable SkillView/criterion snapshot. Rollback removes the
marker together with the failed assessment transaction. Committed protection blocks
all skill/criteria edits and deletion; there is no unprotect/archive/version workflow.

UC-05 must retain restrictive FKs to competency_skills and competency_criteria,
call the facade atomically, and test real assessment creation, rollback, historical
scores and concurrent deletion. UC-03 must retain restrictive skill references.
A direct persistence consumer that bypasses the facade would not activate the marker.
The UC-02 tests exercise the provider, including a test-only FK consumer; they do
not prove integration with a real assessment implementation. No consumer module was edited.

BR-03 weights, conversion, aggregation, rounding, targets and thresholds remain
unapproved and are not invented. The conceptual criterion maxScore is represented
by the selected skill scale's upper bound (5 or 100), not an independently editable
score policy. No pre-existing weights or historical results are present in this schema.

