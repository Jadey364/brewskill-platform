# UC-02 changed-file inventory

Base: fetched origin/main408ba08. Branch: feature/uc02-competency-models.
All changes are uncommitted. No dependency, identity implementation or other business module is changed.

Backend adds controller, DTO, facade, validation, mapper, aggregate persistence and PostgreSQL tests.
Frontend replaces competency fixtures with the approved API-backed layout and shared dialogs.
V8 adds three tables; V1-V7 remain unchanged. Screenshots are verification evidence.

| Change | Path |
|---|---|
| Updated | [.agent/DESIGN.md](../../.agent/DESIGN.md) |
| Updated | [.agent/PROJECT_CONTEXT.md](../../.agent/PROJECT_CONTEXT.md) |
| Updated | [.agent/TASKS.md](../../.agent/TASKS.md) |
| Updated | [README.md](../../README.md) |
| Updated | [backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java](../../backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java) |
| Updated | [backend/src/main/java/edu/hcmute/brewskill/competency/README.md](../../backend/src/main/java/edu/hcmute/brewskill/competency/README.md) |
| Updated | [backend/src/main/resources/db/migration/README.md](../../backend/src/main/resources/db/migration/README.md) |
| Updated | [docs/traceability/README.md](../../docs/traceability/README.md) |
| Updated | [frontend/src/app/routes.jsx](../../frontend/src/app/routes.jsx) |
| Updated | [frontend/src/app/workspace/WorkspaceLayout.jsx](../../frontend/src/app/workspace/WorkspaceLayout.jsx) |
| Updated | [frontend/src/app/workspace/navigation.js](../../frontend/src/app/workspace/navigation.js) |
| Updated | [frontend/src/features/competency/README.md](../../frontend/src/features/competency/README.md) |
| Updated | [frontend/src/features/competency/feature.js](../../frontend/src/features/competency/feature.js) |
| Removed obsolete fixture | frontend/src/features/competency/fixtures.js |
| Updated | [frontend/src/features/competency/service.js](../../frontend/src/features/competency/service.js) |
| Added | [.agent/plans/uc02-competency-models-plan.md](../../.agent/plans/uc02-competency-models-plan.md) |
| Added | [.agent/reports/evidence/uc02-desktop.png](../../.agent/reports/evidence/uc02-desktop.png) |
| Added | [.agent/reports/evidence/uc02-mobile.png](../../.agent/reports/evidence/uc02-mobile.png) |
| Added | [.agent/reports/evidence/uc02-skill-dialog-desktop.png](../../.agent/reports/evidence/uc02-skill-dialog-desktop.png) |
| Added | [.agent/reports/evidence/uc02-skill-dialog-mobile.png](../../.agent/reports/evidence/uc02-skill-dialog-mobile.png) |
| Added | [.agent/reports/uc02-competency-models-ai-assistance.md](../../.agent/reports/uc02-competency-models-ai-assistance.md) |
| Added | [.agent/reports/uc02-competency-models-changes.md](../../.agent/reports/uc02-competency-models-changes.md) |
| Added | [.agent/reports/uc02-competency-models-verification.md](../../.agent/reports/uc02-competency-models-verification.md) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyController.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyController.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyExceptionHandler.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyExceptionHandler.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dao/CompetencyGroupRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dao/CompetencyGroupRepository.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/domain/CompetencyValidation.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/domain/CompetencyValidation.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/domain/ScoringScale.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/domain/ScoringScale.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionInput.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionInput.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionView.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/CriterionView.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/GroupInput.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/GroupInput.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/GroupView.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/GroupView.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillInput.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillInput.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillView.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/dto/SkillView.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/entity/AssessmentCriterion.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/entity/AssessmentCriterion.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/entity/CompetencyGroup.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/entity/CompetencyGroup.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/entity/Skill.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/entity/Skill.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/mapper/CompetencyMapper.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/mapper/CompetencyMapper.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyAssessmentCatalog.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyAssessmentCatalog.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyFailure.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyFailure.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyService.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyService.java) |
| Added | [backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/CompetencyServiceImpl.java](../../backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/CompetencyServiceImpl.java) |
| Added | [backend/src/main/resources/db/migration/V8__competency_models.sql](../../backend/src/main/resources/db/migration/V8__competency_models.sql) |
| Added | [backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java](../../backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java) |
| Added | [docs/api/uc02-competency-models.md](../../docs/api/uc02-competency-models.md) |
| Added | [docs/traceability/uc02-competency-models.md](../../docs/traceability/uc02-competency-models.md) |
| Added | [frontend/src/features/competency/CompetencyModelsPage.jsx](../../frontend/src/features/competency/CompetencyModelsPage.jsx) |
| Added | [frontend/src/features/competency/DeleteSkillDialog.jsx](../../frontend/src/features/competency/DeleteSkillDialog.jsx) |
| Added | [frontend/src/features/competency/GroupDialog.jsx](../../frontend/src/features/competency/GroupDialog.jsx) |
| Added | [frontend/src/features/competency/SkillDialog.jsx](../../frontend/src/features/competency/SkillDialog.jsx) |
| Added | [frontend/src/features/competency/competency.css](../../frontend/src/features/competency/competency.css) |
| Added | [frontend/src/features/competency/competency.test.jsx](../../frontend/src/features/competency/competency.test.jsx) |

Runtime scripts/logs/generated review credentials remain under ignored work/ and backend/target/.
No build output, local environment, private key or runtime credential is a deliverable.

See [verification and manual run instructions](uc02-competency-models-verification.md) and [API contract](../../docs/api/uc02-competency-models.md).
