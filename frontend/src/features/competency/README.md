# Competency module

Current E01-E11 extension includes a single management workspace snapshot, local
search/effective-status/scale filters and date/name sorting, real library totals,
native contextual actions, safe lifecycle/deletion, independent definition copies,
optional scoring guides, stable Criterion reordering and dirty-form confirmation.
Existing description persistence and shared UI primitives are reused. No consumer
workflow, global theme, dependency or scoring policy is changed. Current evidence:
[enhancement verification](../../../../.agent/reports/uc02-enhancement-verification.md),
[manual checks](../../../../docs/testing/uc02-enhancement-manual.md).

Owner: Võ Nguyễn Ngọc Bích (UC-02). CompetencyModelsPage implements the approved
two-column group/skill layout using shared UI primitives and the existing shell.
GroupDialog, SkillDialog and DeleteSkillDialog use real authenticated requests
through createCompetencyService and the existing auth request wrapper. No production
fixtures remain. The scale is 1-5 or 0-100; no weighting formula is invented.

See [API](../../../../docs/api/uc02-competency-models.md),
[trace](../../../../docs/traceability/uc02-competency-models.md) and
[verification](../../../../.agent/reports/uc02-competency-models-verification.md).
