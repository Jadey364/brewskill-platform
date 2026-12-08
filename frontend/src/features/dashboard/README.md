# Dashboard module

Role-specific dashboards compose existing authorized Analytics, Training, Assessment
and Certification reads. Missing summaries show unavailable values with retry;
independent successful reads remain visible. Training rows come from the existing
paged catalogue. No scores, thresholds or totals are calculated in the UI.

The former fixtures.js is retained as historical/test-support data and is not
imported by production code. Manager total-user counts and task summaries need
additional contracts and are intentionally absent. No API contract or UI design changes.
