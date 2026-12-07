# Analytics boundary
Competency analytics and threshold-based skill gaps. **UC-06 · Owner: Cường.**
Status: implemented read-side; review/CI/merge pending.

Controller → AnalyticsService → AnalyticsServiceImpl → AnalyticsQueries → PostgreSQL.
Module-owned read-only SQL projections (NamedParameterJdbcTemplate) over assessment/
evidence/competency/training/identity tables; display names via the public
TrainingIdentityCatalog facade. No foreign entity/DAO/ServiceImpl imports; no writes.

Locked policy: equal weights, normalized 0–100, latest completed assessment per
skill, unassessed excluded, threshold 80, HALF_UP 2dp; overall = mean of group means;
history = monthly UTC means of all matching assessments (≤24 months).
Does NOT modify the UC-05 analytics.competency_score write path (documented divergence).

Contracts: docs/api/uc06-view-competency-analytics.md.
Tests: CompetencyScoringTest, AnalyticsValidationTest, AnalyticsIntegrationTest.