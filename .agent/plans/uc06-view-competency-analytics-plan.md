# UC-06 — View Competency Analytics (feature plan)

**Tasks:** UC06-P / UC06-I: IN_REVIEW · UC06-V: IN_PROGRESS
**Date:** 2026-12-07 (Asia/Saigon)
**Owner:** Trần Nguyễn Minh Cường (complete vertical slice, incl. recommendations)
**Other-member reviewer:** Võ Nguyễn Ngọc Bích — pending
**Branch:** `feature/uc06-competency-analytics` (UC-04 merged in by owner; merge conclusion pending at last recorded status)

## Approved sources and scope
Authority: FR-06; report pages 14–15 (UC-06 main/alternate/exception flows);
conceptual Class Diagram p18; **owner-locked scoring policy 2026-12-05**
(equal criterion weights, Group→Skill→Criteria hierarchy, normalized 0–100,
latest completed assessment per skill, unassessed excluded, threshold 80 —
`docs/requirements/business-rules/uc02-competency-workspace.md`);
`docs/design/UI_DESIGN_SYSTEM.md`. Full external Class/Sequence sources remain
unavailable; the design below is an implementation design, not recovered UML.

### Implemented functions
- Barista personal competency profile: overall/group/skill scores, radar vs target,
  skill gaps, monthly progress history, assessment counts.
- Trainer/Manager scoped Barista directory (search/paging) + store overview cards.
- Individual Barista profile for Trainer/Manager inside authorized scope.
- Date-range (UTC, inclusive) and training-program filters; honest no-data state.
- Gap-based training recommendations (computed, unpersisted) for self and scoped Baristas.
- Role/account/authorization enforcement at filter and service layers; deny-by-default.

### Explicit exclusions
No change to the UC-05 `analytics.competency_score` write path or UC-07 eligibility
(read-side only; divergence documented). No new migration (justified: pure computed
read model over V8/V10/V11 tables). No recommendation persistence/engine, no
threshold-configuration UI, no weighted-configuration policy. BR-01/BR-02 consumer
wiring remains UC-04/UC-05 scope (INT-02). Program filter selects by the program's
active linked skills because V11 evidence stores no program reference (INT-03).

## Ownership and affected files
| Path / layer | Owner | Change |
|---|---|---|
| `backend/.../analytics/{controller,dao,domain,dto,service,service/impl}` | Cường | New read-only module (11 types) |
| `backend/.../recommendation/{controller,dto,service,service/impl}` | Cường | New computed module (7 types) |
| `backend/.../common/config/SecurityConfig.java` | Shared / Cường | 4 analytics + 2 recommendation GET matchers; Bích review |
| `backend/src/test/.../analytics/*` (3 classes, 17 tests) | Cường | Real PostgreSQL/Testcontainers |
| `frontend/src/features/analytics/*` (13 files + README) | Cường | Real API pages, SVG charts, filters, keyed reads |
| `frontend/src/features/recommendation/*` (5 files + README) | Cường | Panel + entry redirect + service |
| `frontend/src/app/routes.jsx` | Shared / Cường | Entry-page dispatch for analytics/recommendation; Bích review |
| `frontend/src/test/setup.js` | Shared test infra / Cường | Post-merge Node-22 storage repair (separate concern; Bích review) |
| Docs: plan/API/trace/manual/verification/changes/AI log, module READMEs, index rows | Cường | This set |

`navigation.js` / `moduleRegistry.js` reuse existing foundation entries (confirm in PR diff).
No other member's business module, migration, dependency or global style changed.

## Cross-module contracts
| Provider | Consumer | Contract |
|---|---|---|
| Bích / identity | analytics, recommendation | `CurrentIdentityFacade.requireCurrentIdentity()`; singleton role; 401 stale |
| Bích / identity | analytics display | `TrainingIdentityCatalog.readReferences(ids)` public batch facade (no User entity) |
| Cường / analytics | recommendation | `AnalyticsService.myProfile/baristaProfile` (scope enforced once, in analytics) |
| Read-only SQL | analytics DAO | Module-owned `NamedParameterJdbcTemplate` joins over assessment/evidence/competency/training/identity tables — precedent: `CertificateRepository`, `PracticeServiceImpl` native reads. No foreign JPA entity/DAO/ServiceImpl import. |

## Security and data
BARISTA reads only self; TRAINER only Baristas with a non-retired enrollment in an
ACTIVE program assigned to them; MANAGER the single store dataset (all BARISTA-role
accounts — consistent with the owner-approved UC-03 single-dataset interpretation;
flagged for reviewer confirmation). Missing and out-of-scope profiles share one 404
message. Search is bounded/escaped; paging bounded; unknown query keys rejected.
All reads `@Transactional(readOnly = true)`; no writes, no locks, no version effects.

## Verification and completion
Observed results, open items and remaining DoD gates:
[verification](../reports/uc06-view-competency-analytics-verification.md).
Contract: [API](../../docs/api/uc06-view-competency-analytics.md).
Trace: [traceability](../../docs/traceability/uc06-view-competency-analytics.md).
**Remaining DoD:** Bích review, hosted CI, authorized merge; Manager browser case;
invalid-range manual repeat; UC-05 notice-refresh fix disposition (O-3).
