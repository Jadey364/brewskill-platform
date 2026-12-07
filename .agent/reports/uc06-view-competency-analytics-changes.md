# UC-06 — changed-file inventory

**Base:** `feature/uc06-competency-analytics` before UC-06 work; UC-04 merge and the
post-merge setup repair are listed separately. Confirm the exact diff against the
merge-base during PR preparation (`git diff --stat`), including whether
`navigation.js`/`moduleRegistry.js` needed edits (foundation entries were reused).

## Backend — added (analytics, 11)
controller/AnalyticsController, AnalyticsExceptionHandler; dao/AnalyticsQueries;
domain/AnalyticsValidation, CompetencyScoring; dto/AnalyticsPage, BaristaProgressRow,
CompetencyProfileView, StoreOverviewView; service/AnalyticsFailure, AnalyticsService;
service/impl/AnalyticsServiceImpl.

## Backend — added (recommendation, 7)
controller/RecommendationController, RecommendationExceptionHandler;
dto/RecommendationListView, TrainingRecommendation; service/RecommendationFailure,
RecommendationService; service/impl/RecommendationServiceImpl.

## Backend — tests added (17 cases)
analytics/CompetencyScoringTest (5), AnalyticsValidationTest (4),
AnalyticsIntegrationTest (8).

## Backend — shared modified
common/config/SecurityConfig.java: GET matchers — analytics/my-profile BARISTA;
analytics/baristas, /baristas/{id}, /overview TRAINER|MANAGER;
recommendations/my-recommendations BARISTA; /recommendations/baristas/{id}
TRAINER|MANAGER. Deny-by-default otherwise. **Bích review.**

## Frontend — analytics (added/rewritten)
AnalyticsEntryPage, AnalyticsOverviewPage, BaristaProgressPage, BaristaProfilePage,
CompetencyProfilePanels, RadarChart, ProgressChart, analytics.css,
analyticsNavigation.js, feature.js, service.js, useAnalyticsRead.js,
useProgramOptions.js, README.md. Foundation `fixtures.js` removed (dead scaffold).

## Frontend — recommendation (added/rewritten)
RecommendationsEntryPage, RecommendationsPanel, feature.js, service.js,
useRecommendationService.js, README.md. `fixtures.js` still present and
unreferenced — recommend removal during review cleanup.

## Frontend — shared modified
app/routes.jsx: analytics/recommendation entry dispatch inside existing
ModuleAccess guards. **Bích review.**

## Post-merge, separate concern (disclosed, not UC-06 product scope)
frontend/src/test/setup.js: Node-22 storage repair (prototype-based; preserves
Storage.prototype spies). Shared test infra, Cường-owned, **Bích review required**.

## Merge-in (owner-executed, preserved as received)
UC-04 practice/media slice, V14, AssessmentPage/PracticePage, identity test
hardening (AccountSecurity/GoogleOAuth), infra limits. UC-06 source untouched by
the merge; all four analytics + two recommendation matchers verified intact.

## Documentation (this set)
.agent/plans/uc06-…-plan.md; .agent/reports/uc06-…-{verification,changes,
ai-assistance}.md; docs/api/uc06-….md; docs/traceability/uc06-….md;
docs/testing/uc06-…-manual.md; module READMEs ×4; index/status rows in TASKS,
DESIGN, PROJECT_CONTEXT, docs/api/README, docs/traceability/README,
docs/requirements/use-cases/README, docs/testing/README, root README.

## Unchanged and relied upon
All migrations (no UC-06 migration — justified read-only model); identity/competency/
training sources; httpClient; UI primitives; global CSS; package/lockfiles; Compose.
