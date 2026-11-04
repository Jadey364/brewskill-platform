# Foundation initialization plan

Scope authorized by initialization task: inspect MTSE-Final, prepare an independent
Java/React modular-monolith foundation, configure PostgreSQL/Flyway/Compose/Nginx,
CI/tests, documentation and agent workflow. No business use cases or final schema.

Affected areas: root tooling; backend common/health/security and package boundaries;
frontend app/shared and feature boundaries; deployment/scripts; docs and templates.
Source report discovered and inspected during preparation; page-18 class image and
hyperlinks are documented, external full design alignment is pending.

Verify Maven compile/test/format/package, npm install/lint/test/build, Compose syntax,
all-service health, API/frontend availability, denied routes, Git independence,
executable wrapper mode and secret/domain contamination checks. Record real outcomes.
