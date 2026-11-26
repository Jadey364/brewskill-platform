# Competency boundary

Competency Group → Skill → Assessment Criteria. Requirement mapping: UC-02.

UC-02 now implements group create/update/list, skill/criteria atomic CRUD, scale and
input validation, stable criterion IDs, versions, role checks and historical protection.
Controller -> CompetencyService -> implementation -> domain/repositories -> PostgreSQL.
V8 adds the physical schema; earlier migrations remain unchanged.

CompetencyAssessmentCatalog is the transaction-mandatory provider contract for
future UC-05 assessment writers. Other modules must use public service contracts,
never competency repositories/entities/implementation. No assessment consumer exists
yet; real assessed-result integration and BR-03 weighting remain pending.
API and integration details: docs/api/uc02-competency-models.md.
