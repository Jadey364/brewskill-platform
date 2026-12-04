# UC03 exact manual publication inventory

This is the complete current dirty/untracked UC03 publication scope, not only S5's
new documentation. No staging/commit/push/PR/merge/branch operation is performed.
Owner accepted S1-S4; local S5 passes, with integration/security/CI/Cuong review gates
remaining. HEAD cd67229 on feature/uc03-manage-training-programs; origin/main e409830
already contains UC05 V11. Refresh actual Git status before manual publication.

## Exact staging allowlist

Use the companion evidence/uc03-stage-paths.txt as exact repository-root pathspecs.
Every path below is included, including new files and the tracked fixture deletion.
M = modified tracked file, D = tracked deletion, A = currently untracked new file.
Stage only these exact paths after review; do not use blanket git add . or force-add.

Manual owner command, provided for later use and **not executed by the agent**:

```powershell
git add -A --pathspec-from-file=.agent/reports/evidence/uc03-stage-paths.txt
git diff --cached --stat
git diff --cached --check
```

Total: 179 paths; 17 modified, 1 deleted, 161 new. Index remains empty.

## Plan, requirements, contracts and reports

- M `.agent/TASKS.md`
- A `.agent/plans/uc03-manage-training-programs-plan.md`
- A `.agent/reports/uc03-manage-training-programs-ai-assistance.md`
- A `.agent/reports/uc03-pr-readiness.md`
- A `.agent/reports/uc03-publication-inventory.md`
- A `.agent/reports/uc03-refactoring-verification.md`
- A `.agent/reports/uc03-s0-verification.md`
- A `.agent/reports/uc03-s1-verification.md`
- A `.agent/reports/uc03-s2-verification.md`
- A `.agent/reports/uc03-s3-verification.md`
- A `.agent/reports/uc03-s4-merge-preparation.md`
- A `.agent/reports/uc03-s4-verification.md`
- A `.agent/reports/uc03-s5-merge-review.md`
- A `.agent/reports/uc03-s5-security-review.md`
- A `.agent/reports/uc03-s5-verification.md`
- M `docs/TEAM_ASSIGNMENTS.md`
- A `docs/api/uc03-manage-training-programs.md`
- A `docs/traceability/uc03-manage-training-programs.md`

## Shared narrow security matcher

- M `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java`

## Approved C01/C02 provider support

- M `backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/competency/dto/TrainingSkillRef.java`
- A `backend/src/main/java/edu/hcmute/brewskill/competency/service/TrainingSkillCatalog.java`
- A `backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/TrainingSkillCatalogImpl.java`
- M `backend/src/main/java/edu/hcmute/brewskill/identity/dao/UserRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityPage.java`
- A `backend/src/main/java/edu/hcmute/brewskill/identity/dto/TrainingIdentityRef.java`
- A `backend/src/main/java/edu/hcmute/brewskill/identity/service/TrainingIdentityCatalog.java`
- A `backend/src/main/java/edu/hcmute/brewskill/identity/service/impl/TrainingIdentityCatalogImpl.java`

## Training backend

- M `backend/src/main/java/edu/hcmute/brewskill/training/README.md`
- A `backend/src/main/java/edu/hcmute/brewskill/training/controller/AssignmentNoticeController.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/controller/MyTrainingProgramController.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingExceptionHandler.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/controller/TrainingProgramController.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dao/AssignmentNoticeRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramEnrollmentRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dao/ProgramSkillRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dao/TrainingProgramRepository.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/domain/TrainingValidation.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentNoticeView.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/AssignmentOption.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramSummary.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/MyProgramView.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/ParticipationScope.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramInput.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramListRow.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramSummary.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/ProgramView.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/RequiredSkill.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/dto/TrainingPage.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/entity/AssignmentNotice.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramEnrollment.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/entity/ProgramSkill.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/entity/TrainingProgram.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/mapper/TrainingMapper.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/AssignmentNoticeService.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingFailure.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingParticipationFacade.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/TrainingProgramService.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/impl/AssignmentNoticeServiceImpl.java`
- A `backend/src/main/java/edu/hcmute/brewskill/training/service/impl/TrainingProgramServiceImpl.java`

## Migration documentation and immutable V10

- M `backend/src/main/resources/db/migration/README.md`
- A `backend/src/main/resources/db/migration/V10__training_programs.sql`

## Backend tests

- M `backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingArchitectureTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingCreateIntegrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingProgramIntegrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingReadIntegrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingUpdateIntegrationTest.java`
- A `backend/src/test/java/edu/hcmute/brewskill/training/TrainingValidationTest.java`

## Approved shared UI and Training-only navigation

- M `frontend/src/app/components/BackButton.jsx`
- A `frontend/src/app/components/BackButton.test.jsx`
- M `frontend/src/app/routes.jsx`
- M `frontend/src/app/workspace/WorkspaceLayout.jsx`
- M `frontend/src/app/workspace/navigation.js`
- M `frontend/src/features/auth/LoginPage.jsx`
- M `frontend/src/features/auth/ProtectedRoute.jsx`

## Training frontend

- A `frontend/src/features/training/BaristaAssignmentDialog.jsx`
- A `frontend/src/features/training/CompetencySelector.jsx`
- A `frontend/src/features/training/MyTrainingProgramDetailsPage.jsx`
- A `frontend/src/features/training/MyTrainingProgramsPage.jsx`
- M `frontend/src/features/training/README.md`
- A `frontend/src/features/training/TrainerSelector.jsx`
- A `frontend/src/features/training/TrainingDeferredPage.jsx`
- A `frontend/src/features/training/TrainingProgramCreatePage.jsx`
- A `frontend/src/features/training/TrainingProgramDetailsPage.jsx`
- A `frontend/src/features/training/TrainingProgramEditPage.jsx`
- A `frontend/src/features/training/TrainingProgramForm.jsx`
- A `frontend/src/features/training/TrainingProgramsEntryPage.jsx`
- A `frontend/src/features/training/TrainingProgramsPage.jsx`
- A `frontend/src/features/training/TrainingReadComponents.jsx`
- M `frontend/src/features/training/feature.js`
- D `frontend/src/features/training/fixtures.js`
- M `frontend/src/features/training/service.js`
- A `frontend/src/features/training/service.test.js`
- A `frontend/src/features/training/training.css`
- A `frontend/src/features/training/training.edit.test.jsx`
- A `frontend/src/features/training/training.read.test.jsx`
- A `frontend/src/features/training/training.routing.test.jsx`
- A `frontend/src/features/training/training.test.jsx`
- A `frontend/src/features/training/trainingFormatting.js`
- A `frontend/src/features/training/trainingNavigation.js`
- A `frontend/src/features/training/useTrainingRead.js`

## Evidence

- A `.agent/reports/evidence/uc03-feedback-barista-details-390.png`
- A `.agent/reports/evidence/uc03-feedback-create-320.png`
- A `.agent/reports/evidence/uc03-feedback-manager-details-1440.png`
- A `.agent/reports/evidence/uc03-feedback-my-programs-390.png`
- A `.agent/reports/evidence/uc03-feedback-refresh-requires-login.png`
- A `.agent/reports/evidence/uc03-owner-feedback-verification.json`
- A `.agent/reports/evidence/uc03-refactor-management-details-baristas-320.png`
- A `.agent/reports/evidence/uc03-refactor-manager-create-1440.png`
- A `.agent/reports/evidence/uc03-refactor-routes.json`
- A `.agent/reports/evidence/uc03-refactor-trainer-details-390.png`
- A `.agent/reports/evidence/uc03-refactor-verification.json`
- A `.agent/reports/evidence/uc03-s2-acceptance.json`
- A `.agent/reports/evidence/uc03-s2-manager-barista-dialog-1440.png`
- A `.agent/reports/evidence/uc03-s2-manager-barista-dialog-390.png`
- A `.agent/reports/evidence/uc03-s2-manager-form-1440.png`
- A `.agent/reports/evidence/uc03-s2-manager-form-320.png`
- A `.agent/reports/evidence/uc03-s2-manager-form-390.png`
- A `.agent/reports/evidence/uc03-s2-manager-form-768.png`
- A `.agent/reports/evidence/uc03-s2-manager-server-error-1440.png`
- A `.agent/reports/evidence/uc03-s2-manager-success-1440.png`
- A `.agent/reports/evidence/uc03-s2-manager-validation-1440.png`
- A `.agent/reports/evidence/uc03-s2-trainer-form-390.png`
- A `.agent/reports/evidence/uc03-s2-trainer-success-390.png`
- A `.agent/reports/evidence/uc03-s3-acceptance.json`
- A `.agent/reports/evidence/uc03-s3-barista-details-390.png`
- A `.agent/reports/evidence/uc03-s3-barista-independent-notice-error-1440.png`
- A `.agent/reports/evidence/uc03-s3-barista-peer-404-1440.png`
- A `.agent/reports/evidence/uc03-s3-barista-programs-notices-390.png`
- A `.agent/reports/evidence/uc03-s3-created-details-get-error-1440.png`
- A `.agent/reports/evidence/uc03-s3-cross-trainer-404-1440.png`
- A `.agent/reports/evidence/uc03-s3-deferred-tasks-320.png`
- A `.agent/reports/evidence/uc03-s3-management-details-baristas-1440.png`
- A `.agent/reports/evidence/uc03-s3-management-details-baristas-320.png`
- A `.agent/reports/evidence/uc03-s3-management-details-baristas-390.png`
- A `.agent/reports/evidence/uc03-s3-management-details-baristas-768.png`
- A `.agent/reports/evidence/uc03-s3-management-details-competencies-1440.png`
- A `.agent/reports/evidence/uc03-s3-management-details-overview-1440.png`
- A `.agent/reports/evidence/uc03-s3-management-list-1440.png`
- A `.agent/reports/evidence/uc03-s3-management-list-320.png`
- A `.agent/reports/evidence/uc03-s3-management-list-390.png`
- A `.agent/reports/evidence/uc03-s3-management-list-768.png`
- A `.agent/reports/evidence/uc03-s3-management-search-empty-320.png`
- A `.agent/reports/evidence/uc03-s3-manager-create-1440.png`
- A `.agent/reports/evidence/uc03-s3-responsible-trainer-list-1440.png`
- A `.agent/reports/evidence/uc03-s3-supplemental.json`
- A `.agent/reports/evidence/uc03-s4-barista-details-390.png`
- A `.agent/reports/evidence/uc03-s4-manager-edit-1440.png`
- A `.agent/reports/evidence/uc03-s4-manager-edit-320.png`
- A `.agent/reports/evidence/uc03-s4-manager-edit-390.png`
- A `.agent/reports/evidence/uc03-s4-manager-edit-768.png`
- A `.agent/reports/evidence/uc03-s4-manager-success-1440.png`
- A `.agent/reports/evidence/uc03-s4-protected-preview-1440.png`
- A `.agent/reports/evidence/uc03-s4-protected-preview-390.png`
- A `.agent/reports/evidence/uc03-s4-saved-get-retry-1440.png`
- A `.agent/reports/evidence/uc03-s4-stale-draft-390.png`
- A `.agent/reports/evidence/uc03-s4-trainer-edit-390.png`
- A `.agent/reports/evidence/uc03-s4-trainer-success-390.png`
- A `.agent/reports/evidence/uc03-s4-verification.json`
- A `.agent/reports/evidence/uc03-s5-barista-details-390.png`
- A `.agent/reports/evidence/uc03-s5-manager-create-success-1440.png`
- A `.agent/reports/evidence/uc03-s5-manager-edit-1440.png`
- A `.agent/reports/evidence/uc03-s5-manager-edit-320.png`
- A `.agent/reports/evidence/uc03-s5-manager-edit-390.png`
- A `.agent/reports/evidence/uc03-s5-manager-edit-768.png`
- A `.agent/reports/evidence/uc03-s5-manager-success-1440.png`
- A `.agent/reports/evidence/uc03-s5-protected-preview-1440.png`
- A `.agent/reports/evidence/uc03-s5-protected-preview-390.png`
- A `.agent/reports/evidence/uc03-s5-saved-get-retry-1440.png`
- A `.agent/reports/evidence/uc03-s5-stale-draft-390.png`
- A `.agent/reports/evidence/uc03-s5-trainer-edit-390.png`
- A `.agent/reports/evidence/uc03-s5-trainer-success-390.png`
- A `.agent/reports/evidence/uc03-s5-verification.json`
- A `.agent/reports/evidence/uc03-stage-paths.txt`
- A `.agent/reports/evidence/uc03-standard-barista-details.png`
- A `.agent/reports/evidence/uc03-standard-manager-details.png`
- A `.agent/reports/evidence/uc03-standard-runtime-verification.json`

## Exact exclusions and recovery

These five unrelated UC01 Task A documents must not be part of the UC03 commit.
The four tracked files are now clean at HEAD; the untracked report is archived only.

- `.agent/plans/uc01-authentication-plan.md`
- `.agent/reports/uc01-ai-assistance.md`
- `.agent/reports/uc01-slice3-verification.md`
- `docs/api/uc01-authentication.md`
- `docs/traceability/uc01-authentication.md`

Recoverable ignored archive: work/uc03-s5/uc01-task-a-archive/proposal.zip,
files/, manifest.json, tracked-changes.patch and RECOVERY.md. Full content/SHAs and
patch application check are verified. Keep for the future authorized UC01 branch;
do not force-add the archive. Entry ZIP separately preserves the full S5-start tree.

Also exclude these local roots/files and everything under them: work/ (all backups,
archives, credentials, logs and merge-preview candidates), backend/target/,
frontend/node_modules/, frontend/dist/, frontend/coverage/, .env and .env.*
(the existing tracked .env.example is not a dirty publication candidate).
No key/JWT/dump/build output/preview file belongs in the allowlist.

Approved shared scope: Identity/Competency Training* catalogs/DTOs/repository support
are UC03 C01/C02 provider dependencies. LoginPage/ProtectedRoute preserve bounded
UC03-only return links, not UC01 session restoration. Shared security/router/Back/
navigation and migration/task/assignment records need Cuong review. Deleted
frontend/src/features/training/fixtures.js is intentional; no active training import
uses it. Existing service.notices/backend notice history remains intentional even
though separate Barista notice-list UI was removed.

See uc03-s5-verification.md for complete flow/test/data evidence, uc03-s5-merge-review.md
for unintegrated latest-main candidates and uc03-pr-readiness.md for English PR text.
This manifest is a snapshot, not permission for hidden staging or a conflict-free merge.
