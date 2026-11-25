# UC-01 CI Flyway lifecycle investigation

Date:2026-11-26. UC01-I IN_PROGRESS. Owner:Bich; reviewer:Cuong pending.
Current branch:feature/uc01 (observed at task start); no branch switch/commit/push.
Authority:owner requests root-cause diagnosis of seven pending migrations, focused
versus full tests, original V6 SQL exception and verified minimal fix.

## Scope and evidence order

Run BrewSkillApplicationTests independently before implementation, then full suite.
Inspect test datasource (including H2/DB_CLOSE_DELAY hypothesis), pooled connection
schema lifecycle, isolated upgrade schemas and actual Flyway history. Report migration
version/description/state and database/schema diagnostics rather than object identity.
Separate expected V6 conflict-preflight rejection from unintended SQL failures.
Reproduce cross-test lifecycle effects before choosing a fix.

| Path | Owner / impact | Planned action |
|---|---|---|
| BrewSkillApplicationTests | Bich, UC01 test | Useful pending/history assertion diagnostics, keep assertions |
| identity migration tests / test helper if needed | Bich, UC01 test | Repair only proven isolation/connection state defect; regression evidence |
| application-test.yml / test config | Coordinated waiver, if justified | Inspect actual datasource; change only if verified necessary |
| current report / task register / AI log | Bich | Exact pre/post commands, root cause, limits and unchanged migration evidence |

No production behavior/schema migration edits planned. V1-V7 immutable; no new
migration to conceal test state, no skip/repair/clean/assertion deletion/persistent
database reset. Existing academic requirement/diagram alignment remains pending;
this is test infrastructure repair, no new use-case behavior or unrelated UC edits.

## Verification

Focused application test, isolated migration regression, deterministic problematic
test order when necessary, then full Maven verify using Java17/PostgreSQL17 disposable
Testcontainers. Preserve previous reports; append current evidence. No frontend
changes or unrelated frontend retest required. No commit/push authorized in this task.

## Observed completion

Focused1test PASS before/after; default full suite88PASS before because application
test ran first. Reverse alphabetical migration/application pair reproduced1failure
with7PENDING before the fix, then2PASS afterward using unchanged default pool.
Original V6 SQLSTATE23514 is expected synthetic conflict protection. Helper now
restores original schema/exact search_path in finally; public history stays intact.
Final Maven verify88PASS, Spotless/JaCoCo PASS. See
[current evidence](../reports/uc01-ci-flyway-verification.md). No migration/config
change, persistent database access/reset, assertion removal, commit or push.
Ready for owner/other-member review; full UC status remains unchanged.
