# Competency module

Owner: Võ Nguyễn Ngọc Bích (UC-02). CompetencyModelsPage implements the approved
two-column group/skill layout using shared UI primitives and the existing shell.
GroupDialog, SkillDialog and DeleteSkillDialog use real authenticated requests
through createCompetencyService and the existing auth request wrapper. No production
fixtures remain. The scale is 1-5 or 0-100; no weighting formula is invented.

See [API](../../../../docs/api/uc02-competency-models.md),
[trace](../../../../docs/traceability/uc02-competency-models.md) and
[verification](../../../../.agent/reports/uc02-competency-models-verification.md).
