# Competency Boundary

Current E01-E11 extension (2026-12-05): owner-reserved V13 adds lifecycle/date/guide
metadata; competency service provides atomic duplication, safe Group deletion and
private-data-free usage through authorized module-owned readers. Dictionary routes
return effectively Active records; management workspace returns all states. See
docs/design/uc02-competency-workspace.md and docs/api/uc02-competency-models.md.
Original dated implementation notes follow; historical no-archive statements are
superseded by this extension. Scoring implementations remain unchanged.

Competency Group → Skill → Assessment Criteria.

- **Requirement mapping:** UC-02

UC-02 implements:

- Competency Group create, update, and list operations
- Atomic Skill and Assessment Criteria CRUD
- Scale and input validation
- Stable criterion IDs
- Versioning
- Role checks
- Historical protection

## Architecture

The competency module follows this flow:

```text
Controller
    ↓
CompetencyService
    ↓
Service Implementation
    ↓
Domain / Repositories
    ↓
PostgreSQL
```

V8 adds the physical database schema. Earlier migrations remain unchanged.

## UC-05 Integration (2026-12-02)

`CompetencyAssessmentCatalog.protectForAssessment(skillId)` is now consumed by the UC-05 assessment service.

The method is called within the same transaction using `MANDATORY` propagation, before assessment scores are saved.

### Protection Behavior

The method:

1. Locks the skill row.
2. Persists the protection marker.
3. Returns an immutable `SkillView` and criterion snapshot.

If the assessment transaction fails, the protection marker is rolled back along with the failed assessment transaction.

Once protection is committed, it blocks all Skill and Criteria edits and deletion.

There is no unprotect, archive, or version workflow.

### UC-05 Integration Guarantees

- UC-05 retains restrictive foreign keys to `competency_skills` and `competency_criteria`.
- UC-05 calls the competency facade atomically.
- Integration tests cover:
  - Real assessment creation
  - Transaction rollback
  - Historical scores
  - Concurrent deletion

The provider and consumer are verified. Real assessment and history integration are evidenced in the UC-05 verification report.

### Historical Protection Policy

The protection flag is conservative: all edits are blocked after the first assessment use.

No archive, version, or unprotect workflow is added.

## API and Integration Documentation

- UC-02 API and integration details: `docs/api/uc02-competency-models.md`
- UC-05 assessment details: `docs/api/uc05-assess-performance.md`
