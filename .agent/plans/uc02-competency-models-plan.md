# UC-02 - Manage Competency Models

Tasks UC02-P/I: IN_REVIEW; UC02-V: IN_PROGRESS (review/CI/merge pending), 2026-11-26.
Owner: Vo Nguyen Ngoc Bich (complete vertical slice). Reviewer: Tran Nguyen Minh Cuong.
Branch: `feature/uc02-competency-models`. No commit, push, PR or main merge authorized.

## Approved sources and scope

The owner's UC-02 attachment authorizes the full implementation and the two-column
layout, superseding foundation-only status. FR-02, report pages 9-10, conceptual
Group -> Skill -> AssessmentCriteria (page 18), BR-03 and UI_DESIGN_SYSTEM apply.
External full-resolution Class/Sequence artifacts remain unavailable; the following
is an implementation design, not a recovered academic sequence.

Trainer/Manager list/create/update groups; select a group; list/create/update/delete
skills with ordered, nonempty criteria and scoring scales; confirm deletion; show
loading, empty, failure and success states. Barista/Admin/anonymous are denied.
Reuse UC-01 bearer identity, authoritative account/role checks and memory session.
No changes to other owners' business modules, UC-01 behavior, dashboards or theme.

## Ownership and affected files

| Paths/layer | Owner | Change | Authorization/review |
|---|---|---|---|
| backend/.../competency/{controller,dto,service,service/impl,domain,dao,entity,mapper} | Bich | HTTP/facades/transactions/invariants/persistence | Owner UC-02 request; Cuong review pending |
| frontend/src/features/competency | Bich | Real API page, forms, service, scoped token CSS, tests | Owner UC-02 request; Cuong review pending |
| common/config/SecurityConfig.java; app/routes.jsx; app/workspace/WorkspaceLayout.jsx | Shared/Bich | Narrow competency route exposure and accurate competency-only footer | Necessary integration explicitly requested; Cuong review pending |
| db/migration/V8__competency_models.sql | UC-02/Bich | New group/skill/criterion tables | V1-V7 immutable; V8 unused locally/on fetched main; Cuong review pending |
| backend/src/test/.../competency; docs/{api,traceability}; .agent/{TASKS,plans,reports} | Bich | Real PostgreSQL/security tests and evidence | No other business-module edits |

## Cross-module contract and design decisions

Controller -> CompetencyService -> implementation -> repositories/entities -> PostgreSQL.
DTOs isolate persistence. One aggregate read query per selected group, grouped skill
counts for the sidebar; no per-skill criterion query loop. DTO versions reject stale
updates. Skill row locks serialize edits/deletes with future assessment protection.
Criterion IDs survive edits; foreign/duplicate IDs fail atomically.

The attachment permits 1-5 and 0-100. Support exactly those two scales. No existing
weights or formula exist: do not invent weights, conversions, aggregation or thresholds.
Criteria contain a required name and optional description. BR-03 calculation remains
UC-05/06 integration work; changing scale/criteria for an assessed skill is prohibited.

UC-05 does not exist. A competency-owned persistent assessment protection flag and
public `CompetencyAssessmentCatalog` facade allow a future assessment writer to mark
a skill used and obtain a stable snapshot in the SAME transaction as assessment
creation. The method requires an existing transaction and locks the same skill row.
It has no HTTP mutation endpoint and cannot be reversed. This is a provider contract,
not implemented UC-05. Tests exercise the provider and test-only FK consumers; no
real assessment integration is claimed. UC-05 must call it before saving, retain
RESTRICT foreign keys to skill/criterion IDs, and test rollback/concurrent deletion.
UC-03 must use restrictive references. No consumer module is edited here.

## Security and data

Server route checks AND facade role checks require Trainer/Manager from UC-01.
Bearer requests use existing CSRF policy; cookie credential routes are untouched.
Trimmed names: 1-200; descriptions <=2000; 1-100 criteria; allow only documented
scales, positive IDs and nonnegative versions. Application plus database checks/FKs.
Related writes are atomic; optimistic versions and pessimistic locks prevent lost
updates and protection races. Existing references return actionable conflicts.

## Verification and completion

Run Maven verify/Spotless, npm ci/lint/test:run/build, Compose config. Test real
PostgreSQL Flyway, role/state denial, validation, CRUD/persistence, stable IDs,
rollback, stale updates, concurrent writes and future protection contract. Verify
desktop/mobile and modal behavior against existing UI. Update API/trace/evidence
and actual command outcomes. Human review, hosted CI and merge remain pending;
never mark the whole UC DONE from local tests alone.
