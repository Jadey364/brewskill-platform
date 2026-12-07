# UC-02 implementation trace

Current2026-12-05 E01-E11 extension: [enhancement trace](uc02-enhancement.md),
[design](../design/uc02-competency-workspace.md),
[verification](../../.agent/reports/uc02-enhancement-verification.md).
The original implementation trace below remains historical evidence; downstream
modules now exist and current extension contracts supersede incompatible statements.

Sources: owner UC-02 attachment; FR-02; report pages 9-10 (main, alternate and
exception flows); conceptual Class Diagram page 18; BR-03; UI_DESIGN_SYSTEM.
Full external Sequence/Class sources remain unavailable. The following maps
implementation responsibilities, not fabricated academic diagram messages.

| Requirement / design responsibility | Code | Verification |
|---|---|---|
| Group -> Skill -> AssessmentCriteria, report p18 | competency entity/dao/mapper, V8 | PostgreSQL schema validation, restrictive FK/check tests, persistence round trip |
| Main 1: load groups, counts and selection | CompetencyService.listGroups/listSkills; CompetencyModelsPage | Trainer/Manager integration tests; UI selection and stale response tests |
| Main 2-3 / alternate 2a: create/edit groups | CompetencyController -> CompetencyServiceImpl -> group repository | required/length/version validation, create/update, concurrent contract |
| Main 4-6: skill, scale and criteria | CompetencyValidation, service transaction, SkillDialog | CRUD, scales, missing fields, ordering/stable IDs, refresh counts |
| Alternate 4a: confirmed deletion | DeleteSkillDialog, service.deleteSkill | cancel/confirm UI, removal of child criteria, stale delete denial |
| Exception 4a.1: assessed skill cannot be deleted | assessmentProtected, CompetencyAssessmentCatalog | provider protection/edit/delete/rollback tests; real UC-05 integration pending |
| Historical references cannot be invalidated | stable criterion IDs, row locks, restrictive FKs | foreign/duplicate IDs, test-only restrictive consumer rollback, concurrent stale updates |
| Active Trainer/Manager only | existing JWT converter, SecurityConfig; service role check; ModuleAccess | anonymous/Barista/Admin denial, revoked identity, direct service denial, UI denial |
| Existing two-column theme and responsive shell | competency.css, shared Cards/Dialogs/Inputs, existing DashboardLayout | frontend interaction tests; browser evidence in verification report |
| No speculative BR-03 calculation | bounded scale enum, no weighting/score service | documented integration boundary; no UC-03-08 implementation |

See [API](../api/uc02-competency-models.md),
[plan](../../.agent/plans/uc02-competency-models-plan.md) and
[verification](../../.agent/reports/uc02-competency-models-verification.md).
Full UC DoD still requires other-member review, hosted CI and an authorized merged PR.

