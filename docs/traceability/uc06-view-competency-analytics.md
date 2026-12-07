# UC-06 — implementation trace and acceptance matrix

**Tasks:** UC06-P/I/V · **Requirement:** FR-06; BR-03 (locked policy); NFR-01/02
**Owner:** Trần Nguyễn Minh Cường · **Reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Sources:** report p14–15 (UC-06), p18 conceptual classes; owner scoring decisions
2026-12-05. External full Sequence/Class sources remain unavailable — rows map
implementation responsibilities, not fabricated UML messages.
[Plan](../../.agent/plans/uc06-view-competency-analytics-plan.md) ·
[API](../api/uc06-view-competency-analytics.md) ·
[Verification](../../.agent/reports/uc06-view-competency-analytics-verification.md)

## Requirement / flow → code → test → evidence
| Flow | Code | Test | Observed evidence (2026-12-07 post-merge pass) | Status |
|---|---|---|---|---|
| Main 1–2: Barista opens Analytics; own profile loads | `AnalyticsOverviewPage` → `useAnalyticsRead(myProfile)` → `AnalyticsController.myProfile` → `AnalyticsServiceImpl.profile` | `baristaProfileUsesLatestAssessmentPerSkillAndLockedEqualWeightPolicy` | 76.3 overall / 2 gaps / 4 assessments; after re-assess 82.5 / 1 / 5 | MATCH |
| Main 3: Trainer/Manager directory + store analytics; select Barista | `BaristaProgressPage` (size 20, search, paging) + `overview`; `BaristaProfilePage` | `trainerDirectoryAndProfileStayInsideAssignedScope`, `managerSeesTheSingleStoreDataset` | trainer1: 2 in scope (82.5 Needs practice + No data); trainer2: 0; Manager browser pending (O-2) | MATCH (Manager manual pending) |
| Main 4: latest scores, radar vs target, gaps | `CompetencyScoring`, `AnalyticsQueries.latestAssessments` (DISTINCT ON), `RadarChart`, gaps table | scoring unit tests + integration | Extraction 65→90 replaced older value; gaps 20.0/15.0 ordered; radar text fallback at 2 skills | MATCH |
| Main 5: recommended actions from gaps | `RecommendationServiceImpl.map/recommendation`, `RecommendationsPanel` | `recommendationsMirrorGapsWithDeterministicPriorityAndScope` | Milk HIGH (20.0), Extraction MEDIUM (15.0); after re-assess only Milk | MATCH |
| Alt 4a: date/program filter re-query | `ProfileFilters` → `AnalyticsValidation.date/range`, `resolveProgramFilter` | `dateFiltersSelectAssessmentsByUtcCalendarBounds`, `programFilterRestrictsSkillsAndRequiresOwnActiveEnrollment` | today/today 82.5; future-from empty; program 90.0/0 gaps/3 assessments/history 81.7; Reset restores | MATCH except invalid-range manual repeat (O-1) |
| Exc 4.1: no data | `hasData=false` profile; `NoProfileData`; `NO_DATA` row | `noCompletedAssessmentReturnsTheHonestEmptyProfile` | cuong2 “No data”; future-from empty state with exact message | MATCH |
| Authorization/privacy | SecurityConfig matchers + `actor()/requireBaristaInScope`; shared 404 | `roleAndAuthenticationBoundariesAreEnforced` | URL denial matrix observed for barista1/trainer1; ADMIN/anonymous covered by tests | MATCH |
| Drafts never counted | latest/history start from `assessments`; DRAFT has none | by construction + live check | Latte Art draft saved; assessments stayed 5, scores unchanged | MATCH |
| BR-03 hierarchy/normalization/latest/80 | `CompetencyScoring` + aggregation | `CompetencyScoringTest` (5) | 3/5 → 60.0; group means 77.5/75.0 → 76.25 stored, 76.3 shown | MATCH |
| NFR-02 responsive/keyboard | tokens-only `analytics.css`, shared primitives, scroll regions | pre-merge manual (Steps 17–18) | Carried over; no UC-06 frontend file changed by merge; not re-run this pass | CARRIED |

## Sequence alignment (implementation responsibilities)
Actor → Frontend (`useAnalyticsService/useAnalyticsRead`, keyed stale-guard) →
`AnalyticsController` (query-key allowlist, date parsing) → `AnalyticsService`
(actor/scope, program resolution) → `AnalyticsQueries` (batched read-only SQL) →
PostgreSQL; display names via `TrainingIdentityCatalog.readReferences`.
Recommendation controller → `RecommendationService` → same analytics facade →
gap→recommendation mapping. No cross-module persistence imports; no writes.

## Acceptance checklist
- [x] Locked scoring reproduced live (76.3 → 82.5; history 76.3 → 79.0; program 81.7)
- [x] Latest-assessment-wins; unassessed excluded; gap ordering; priority heuristic
- [x] Filters: today/today, future-from, program, Reset; recommendations unfiltered notice
- [x] Trainer scope 2/0; role URL denials; peer scope (automated + pre-merge manual)
- [x] Draft exclusion live; JPG/MP4 review inside assessment dialog (UC-04 merge)
- [x] Backend 285/0/0/0; frontend lint/224/build after merge + setup repair
- [ ] Invalid-range manual 400 repeat (O-1)
- [ ] Manager browser acceptance (O-2)
- [ ] UC-05 stale-notice refresh fix disposition (O-3, other slice)
- [ ] Frontend analytics/recommendation unit tests (O-5)
- [ ] Screenshots this build; responsive spot re-check
- [ ] Bích review, hosted CI, authorized merge
**UC-06 is IN_REVIEW, not DONE.**
