# Assessment Boundary

Trainer assessments and criterion-based scoring.

- **Requirement mapping:** UC-05
- **Status:** Implemented locally; PR review and merge pending.

## Implemented Scope (UC-05)

### Controllers

- `controller/AssessmentController.java` — HTTP endpoint for assessment submission.
- `controller/AssessmentExceptionHandler.java` — Scoped exception translation for `AssessmentFailure`.

### Services

- `service/AssessmentService.java` — Public facade interface.
- `service/impl/AssessmentServiceImpl.java` — Transactional orchestration with:
  - Trainer authorization
  - Skill protection via `CompetencyAssessmentCatalog`
  - Criterion validation
  - Evidence status update
  - Analytics recalculation
- `service/AssessmentFailure.java` — Localized runtime failure for assessment business rules.

### DTOs

- `dto/AssessmentView.java` — Safe read DTO.
- `dto/AssessmentInput.java` — Assessment submission DTO.
- `dto/CriterionScoreInput.java` — Criterion score input DTO.

### Entities

- `entity/Assessment.java` — Aggregate root containing evidence, Barista, Trainer, total score, feedback, and assessment date.
- `entity/CriterionScore.java` — Individual criterion scores linked to an assessment.

### Repositories

- `dao/AssessmentRepository.java` — JPA repository for assessments.
- `dao/CriterionScoreRepository.java` — JPA repository for criterion scores.

## Cross-Module Contracts

- Uses `CurrentIdentityFacade` from `identity` for authoritative Trainer role checks.
- Uses the `PracticeService` facade to read pending evidence and mark evidence as assessed.
- Uses `CompetencyAssessmentCatalog.protectForAssessment()` with `MANDATORY` propagation to lock the skill and obtain a criteria snapshot within the same transaction.
- Uses `JdbcTemplate` to update the `analytics` table, completing the UC-07 eligibility loop.
- Respects the no-direct-cross-module-DAO rule.

## Database

`V10__practice_and_assessments.sql` adds the following tables:

- `assessments`
- `criterion_scores`

Flyway migrations V1-V9 remain unchanged and immutable.

## Pending Integration

- **BR-02 Trainer scope validation:** Requires UC-03.
- **BR-03 weighted scoring:** Requires approval.
- **Notification mechanism:** Future work.
