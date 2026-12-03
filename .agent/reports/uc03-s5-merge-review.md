# UC03 S5 latest-main and migration review

2026-12-03. Fresh authorized fetch completed. Local HEAD and local main remain
cd6722984701ec0e9d19811122d54d8dff85a517 on the existing UC03 branch.
origin/main is e40983063b6c8e1ab12b32174a08e2a139f1628b, a merge of cd67229 and
UC05 b27c229c66d9b77f2b6494a44bac4f3dd80b4643 via PR5. Actual ancestry confirms UC05
is merged into remote main, superseding earlier S3/S4 observations. This branch is
0 ahead/9 behind; no local integration was performed. PR5's existence/merge does
not establish the identity of its approver or hosted CI success.

Latest main and UC05 have the same tree. They contain V1-V9 and actual
V11__practice_and_assessments.sql; main lacks UC03 V10. Local UC03 has V1-V10.
All shared V1-V9 SQL hashes agree. UC03 V10 is unchanged, checksum-1714113546,
SHA256 365749b9fb8575fd4895ab58b346fda2234978d8d3476066ee8f02ac78949778.
Canonical8080 PostgreSQL still has exactly successful V1-V10; V11 is not applied
there. Intended combined order remains UC03 V10 -> UC05 V11 -> separately coordinated
auth migration, with no auth reservation/schema introduced here.

An environment already migrated to V11 without V10 requires an actual reviewed
applied-history rollout plan before adding UC03. No out-of-order flag, repair/reset,
renumbered applied SQL or automatic data change is used to conceal that situation.
Fresh and preserved-data integrated upgrade/consumer checks are still required.

## Refreshed read-only preview

Compared final local files to actual latest main using git merge-file -p on copies,
normalized LF per .gitattributes. Working source/index/branch are not mutated.

| Intersecting path | Conflict regions | Resolution candidate |
|---|---:|---|
| .agent/TASKS.md |0|Keep both members' task/evidence sections and actual statuses |
| backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java |0|Preserve narrow training and upstream consumer rules; verify combined deny-by-default behavior |
| backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java |0|Preserve both public provider-support methods |
| backend/src/main/resources/db/migration/README.md |1|Preserve dated UC03 history/current order and add upstream practice/assessment section under physical V11 |
| backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java |1|Keep numeric version predicate with explicit nonnull guard; retain the migration test |
| frontend/src/app/routes.jsx |2|Keep TrainingProgramsEntryPage and upstream PracticePage/AssessmentPage imports and dispatch, plus all existing auth/role boundaries |

Concrete candidate full files and exact SHA metadata are ignored under
work/uc03-s5/merge-preview/resolved/ and merge-preview.json. There are three
conflicting files/four regions; candidates have no conflict markers. They are
**not applied, compiled, integration-tested or verified production implementations**.
No UC05 SQL/business implementation is copied into this UC03 source tree.

After owner-authorized integration on an appropriate checkout: refresh heads and
resolve the actual reviewed diff, run combined backend/frontend/Compose checks,
verify V10->V11 with real retained data, and execute real practice/assessment
provider-locking/reference/scope/rollback/routing acceptance. Cuong must review.
The current standalone222/185 results cannot certify that combined application.
