# UC-01 CI Flyway lifecycle diagnosis

Date:2026-11-26 (Asia/Saigon). Owner:Bich; reviewer:Cuong pending. Branch:feature/uc01
as observed at task start; no branch switch, commit or push. Authority:owner asks
for verified CI root cause, independent/full comparisons, readable migration states,
original V6 SQL exception and no immutable migration/persistent database changes.
Plan: [investigation](../plans/uc01-ci-flyway-plan.md).

## Verified cause

SingleRoleMigrationTest.execute borrowed a shared Hikari connection and called
Connection.setSchema(single_role_upgrade_test) without restoring it before close.
HikariCP6.3.3 resets a changed schema only when the pool has a non-null configured
schema; test pool has no configured schema. The Spring test context/datasource
is cached/shared with BrewSkillApplicationTests. Migration test cleanup drops its
isolated schema, but a pooled connection retains that search_path.

Reproduction with actual default pool and migration-before-application order showed:

```text
Test datasource: product=PostgreSQL, connection schema=null,
search_path=single_role_upgrade_test, Flyway default schema=null, configured schemas=[]
Schema history table "single_role_upgrade_test"."flyway_schema_history" does not exist yet
```

At the same time public.flyway_schema_history contained versions1–7, all success=true.
Flyway11.7.2 PostgreSQL doGetCurrentSchema falls back to search_path when current_schema
is null; it therefore inspects the deleted test schema's missing history and marks
all available migrations PENDING. No public history/migration was missing or deleted.
This is pooled connection state leaking between tests and depending on class order.

The current application-test.yml uses jdbc:tc:postgresql:17-alpine:///brewskill_test,
ContainerDatabaseDriver, JPA validate. POM has PostgreSQL/Testcontainers, no H2.
The initial tracked-source search found zero jdbc:h2:/DB_CLOSE_DELAY matches. H2 persistence via
DB_CLOSE_DELAY=-1 is not the cause of this checkout. No datasource config was changed.

## Original V6 SQL exception

Captured the deepest SQLException inside the existing expected-failure assertion:

```text
SQLSTATE=23514
ERROR: Explicit role remediation required for account IDs: 3,4
Where: PL/pgSQL function inline_code_block line 7 at RAISE
```

These are synthetic fixture accounts with BARISTA+TRAINER. V6 intentionally blocks
ambiguous roles; the migration rolls back, its failed attempt leaves no version6
history row, explicit authorized fixture remediation runs, then V6/V7 succeed.
This expected policy guard is not a migration defect and does not justify editing V6.
The original exception assertion remains and now also verifies/logs SQLSTATE23514
and the original message. Fixture hashes/personal data are not logged in this report.

## Migration diagnostics

BrewSkillApplicationTests logs product, connection schema/search_path, configured
Flyway schemas, public history version/description/success and each migration's
version/description/state. The pending assertion includes formatted details instead
of relying only on MigrationInfoImpl identity strings; empty-pending and validation
assertions remain.

| Version | Description | Broken ordered run | Fixed result |
|---|---|---|---|
| 1 | create identity | PENDING (wrong schema) | SUCCESS |
| 2 | secure identity access | PENDING (wrong schema) | SUCCESS |
| 3 | email verification | PENDING (wrong schema) | SUCCESS |
| 4 | role onboarding | PENDING (wrong schema) | SUCCESS |
| 5 | optional email and role remediation | PENDING (wrong schema) | SUCCESS |
| 6 | single role policy | PENDING (wrong schema) | SUCCESS |
| 7 | self service profile | PENDING (wrong schema) | SUCCESS |

## Fix and regression scope

Only test helper behavior changes: capture original JDBC schema and exact PostgreSQL
search_path, restore both in finally after success or explicit rollback before the
connection returns to the pool. No hardcoded public reset, pool/schema override,
DirtiesContext, separate JVM, migration skip or assertion deletion. Full original
search_path is restored rather than replacing it with only the resolved schema.

Existing migration test adds assertions after fixture success, rejected remediation,
successful remediation and cleanup: original search_path/schema unchanged, public
version/description/checksum/success history unchanged, main Flyway has no pending
migrations and validates successfully. Existing identity/role/hash/audit assertions
and isolated schema cleanup remain. No new migration or production code change.

## Actual runs

All Maven commands below from backend with Java17.0.12, Spring Boot3.5.14, Flyway11.7.2,
HikariCP6.3.3, PostgreSQL17.11 in disposable Testcontainers. Local logs are ignored
under work/uc01-ci-flyway; diagnostic excerpts and outcomes are preserved here.

| Run | Command / configuration | Result |
|---|---|---|
| Before: isolated application | .\mvnw.cmd --batch-mode -Dtest=BrewSkillApplicationTests test | 1 test,0 failures/errors/skipped; PASS |
| Before: full default order, diagnostics only | .\mvnw.cmd --batch-mode test | 88 tests,0 failures/errors/skipped; PASS; application test ran before migration test |
| Before: actual failure reproduction | .\mvnw.cmd --batch-mode -Dtest=SingleRoleMigrationTest,BrewSkillApplicationTests -Dsurefire.runOrder=reversealphabetical test | 2 tests,1 failure,0 errors/skipped; application test sees7pending |
| After: same problematic order | Same ordered command, no datasource override | 2 tests,0 failures/errors/skipped; PASS; public schema and exact original search_path restored |
| After: isolated application | .\mvnw.cmd --batch-mode -Dtest=BrewSkillApplicationTests test | 1 test,0 failures/errors/skipped; PASS |
| After: full Maven verification | .\mvnw.cmd --batch-mode verify | BUILD SUCCESS;88 tests,0 failures/errors/skipped; Spotless PASS, JaCoCo generated |

Fixed ordered-run diagnostics show:

```text
connection schema=public, search_path="$user", public,
Flyway default schema=null, configured schemas=[]
version=1..7 state=SUCCESS (each version/description logged individually)
```

The first sandboxed attempt could not access Docker (1context startup error); the
Docker-authorized run above passed. A diagnostic experiment forcing pool size1 caused
2context startup errors because Flyway requires another connection, not pending
migrations. It was discarded; actual reproduction and fix use the unchanged default
pool. No test/database configuration override was retained.

## Files / preservation

- backend/src/test/java/edu/hcmute/brewskill/BrewSkillApplicationTests.java: diagnostic logging/assertion context.
- backend/src/test/java/edu/hcmute/brewskill/identity/SingleRoleMigrationTest.java: lifecycle fix, rollback/success/history regression and original SQL exception.
- .agent/plans/uc01-ci-flyway-plan.md: scoped investigation.
- .agent/TASKS.md: link current UC01 verification follow-up, without marking the UC DONE.
- .agent/reports/uc01-ai-assistance.md: append investigation/fix/rejected-alternative evidence.
- .agent/reports/uc01-ci-flyway-verification.md: this report.

V1–V7 SHA-256 source fingerprints are identical to the pre-fix snapshot; Git SQL diff
against HEAD is empty. Existing history checksums are asserted unchanged by the
regression. No applied migration checksum was edited.
No persistent DB access, repair/clean/reset or production schema change. Only existing
test-owned schemas in disposable Testcontainers are created/dropped by the tests.
No assertion removed, test disabled, migration bypassed or persistent volume touched.
Frontend unchanged; no unrelated frontend rerun. Hosted CI rerun is not claimed
without a push (not authorized in this task).

## Final review outcome

All requested local gates passed after the fix, including the exact previously
failing class order. Full verify finished2026-11-26 01:07:13+07:00, duration02:51.
No additional source/config change after these runs. V1–V7 source fingerprints and
Git SQL diff match pre-fix/HEAD; public history checksums are also verified unchanged.
Six changed/new files listed above, no production/POM/datasource/CI workflow change.
Worktree changes remain unstaged; HEAD unchanged, no commit/push. Local reproduction
proves the order-dependent failure mechanism; a hosted CI rerun still requires the
owner's later authorized push.
