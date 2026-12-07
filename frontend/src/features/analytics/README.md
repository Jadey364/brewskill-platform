# Analytics module
**Owner: Cường (UC-06).** Real API-backed; no fixtures.
Pages: own Competency Analytics (BARISTA), Barista Progress + Individual profile
(TRAINER/MANAGER), dispatched by AnalyticsEntryPage under existing ModuleAccess.
Strict response validation (service.js), keyed stale-safe reads + retry
(useAnalyticsRead), program options self/scoped (useProgramOptions, limit 100).
Dependency-free SVG RadarChart (text fallback <3 skills) and ProgressChart
(scrollable, target line); tables are the text alternative. Semantic tokens only.
Known gap: no dedicated unit-test file yet (routes.test.jsx guards navigation).