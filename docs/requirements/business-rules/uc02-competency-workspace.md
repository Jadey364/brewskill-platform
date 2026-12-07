# UC02 competency integrity extension

Authority: explicit project-owner E01-E11 enhancement and follow-up V13/read-only
contract authorization, 2026-12-05. This is an extension, not an edit to the original
report PDF/UML. Owner Bich; required reviewer Cuong, pending.

1. Hierarchy remains Group -> Skill -> AssessmentCriterion. Equal Criterion weights,
   existing approved hierarchy aggregation/normalization and latest completed
   assessment selection remain locked. Unassessed Skills are not zero; threshold80
   remains. Guides are descriptive only; no numeric calculation is added by UC02.
2. Lifecycle is Active/Archived only. Hard deletion is separate. Effective Active
   requires both Skill and parent Active. Restore of Group preserves child states.
3. Existing Training/Evidence/Assessment/Analytics/Certificate history and scores
   remain. Archive is denied for current active program links or pending Evidence;
   links are never silently removed. New Training link resolution requires effective
   Active; historical reference reads remain usable.
4. Nonempty Groups, including archived children, cannot be deleted. Referenced Skills
   cannot be deleted. Server checks, versions, row locks and restrictive FKs protect
   destructive mutations; client availability is informational.
5. Assessed Skill rubric definitions remain protected. Descriptions/guides/order/scale
   cannot rewrite historical meaning; duplicate creates an independent alternative.
6. Duplication copies definitions only with new IDs and no usage/protection. Group
   copies exclude independently archived Skills. Failure rolls back the whole copy.
7. New Group names are unique in the library; new Skill names within Group; Criterion
   names within Skill. Comparison is stripped/case-insensitive. Legacy duplicate rows
   are preserved; unchanged legacy Group/Skill names may still be edited.
8. Descriptions and guides remain optional for legacy data. A configured guide must
   completely cover its scale: singleton integer1..5 or continuous adjacent0..100
   ranges, upper-exclusive except final100. No gaps/overlaps/out-of-range values.
9. Criterion ordering is deterministic/contiguous and retains IDs. It never computes
   scores. Unknown legacy dates remain unknown; no historical dates are fabricated.
10. Management/usage requires current active completed Trainer/Manager. Usage excludes
    private identities, scores and Evidence content. Public module facades isolate
    persistence and batch reads avoid per-Skill dependency queries.

Current downstream scoring/scope discrepancies and exact boundaries are in
[design](../../design/uc02-competency-workspace.md). They are recorded for separately
authorized owner work, without claiming UC05/06/07 conformance or changing them.
