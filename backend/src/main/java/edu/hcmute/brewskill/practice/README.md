# Practice Boundary

Practice evidence submission and pending list.

- **Requirement mapping:** UC-04 (barebone)
- **Status:** Implemented locally (barebone); PR review and merge pending.

## Implemented Scope (UC-04 Barebone)

### Controllers

- `controller/PracticeController.java` — HTTP endpoints for evidence submission and pending list.
- `controller/PracticeExceptionHandler.java` — Scoped exception translation for `PracticeFailure`.

### Services

- `service/PracticeService.java` — Public facade interface.
- `service/impl/PracticeServiceImpl.java` — Transactional orchestration with Barista, Trainer, and Manager authorization, including cross-module data loading via `EntityManager` native queries.
- `service/PracticeFailure.java` — Localized runtime failure for practice business rules.

### DTOs

- `dto/PracticeEvidenceView.java` — Safe read DTO for practice evidence.
- `dto/PendingEvidenceView.java` — Safe read DTO for pending evidence.
- `dto/PracticeEvidenceInput.java` — Evidence submission input DTO.

### Entities

- `entity/PracticeEvidence.java` — Aggregate root containing:
  - Barista
  - Skill
  - File URL
  - Notes
  - Status
  - Date

### Repositories

- `dao/PracticeEvidenceRepository.java` — JPA repository for practice evidence.

## Cross-Module Contracts

- Uses `CurrentIdentityFacade` from `identity` for authoritative role checks.
- Uses `EntityManager` native queries for read-only cross-module access to the following tables:
  - `users`
  - `competency_skills`
  - `competency_criteria`
- Respects the no-direct-cross-module-DAO rule.

## Database

`V10__practice_and_assessments.sql` adds the `practice_evidence` table.

Flyway migrations V1-V9 remain unchanged and immutable.

## Pending Integration

- **File upload and storage:** Requires FND-07.
- **Enrollment validation:** Requires UC-03.
- **Media validation:** JPG/MP4 format and 50 MB size limits.
- **Draft functionality.**
