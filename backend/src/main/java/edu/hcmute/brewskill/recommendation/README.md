# Recommendation boundary
Gap-based training recommendations. **UC-06 support · Owner: Cường.**
Status: implemented (computed, unpersisted); review/CI/merge pending.

RecommendationService consumes the AnalyticsService facade (scope enforced there)
and CurrentIdentityFacade; maps profile gaps to suggestions. Priority is a
deterministic presentation heuristic (≥20 HIGH, ≥10 MEDIUM, else LOW), not an
approved policy. Always unfiltered/latest. No persistence, no engine, no migration.
Contracts: docs/api/uc06-view-competency-analytics.md.