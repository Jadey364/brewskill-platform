# UC03 S5 final verification and manual PR readiness

Date:2026-12-03 (Asia/Saigon). Owner: Vo Nguyen Ngoc Bich. Required reviewer:
Tran Nguyen Minh Cuong. Existing branch feature/uc03-manage-training-programs;
uncommitted HEAD cd6722984701ec0e9d19811122d54d8dff85a517. User attachment
b081280a-dc89-4e73-8e4f-eea2de066bd7 authorizes final verification and preparation
only; the owner will publish manually. No stage/commit/push/PR/merge/new branch.

**S5 VERIFIED — INTEGRATION GATES REMAIN.** Standalone UC03 final verification and
owner business acceptance are complete. Latest-main integration, actual UC04/05
consumer acceptance, security-debt disposition, hosted CI, Cuong review and reviewed
merge remain. UC03 is not DONE: UC03-P/I IN_REVIEW, UC03-V IN_PROGRESS.

## Actual owner acceptance

The owner explicitly confirms satisfactory manual acceptance of every item below;
this is actual supplied acceptance, not inferred from tests or an invented review:

| Accepted scope | Owner record |
|---|---|
| Create Training Program | Accepted |
| Program listing and details | Accepted |
| Barista assigned programs | Accepted |
| Foundation alignment | Accepted |
| UI deduplication and Back navigation | Accepted |
| Standard localhost:8080 runtime | Accepted |
| Edit Training Program | Accepted |
| S4 validation and concurrent-editing checklist | Accepted |

Recorded in the existing plan, TASKS, traceability, S4 subsequent-acceptance note and
AI log. Historical S0-S4 reports/screenshots/JSON retain dated observations; current
S5 facts supersede historical pending-owner-test/unmerged-UC05 statements.

## Requirements, design and final scope review

Reviewed official assignments, root/.agent instructions, PROJECT_CONTEXT/TASKS/DESIGN,
all relevant rules, the feature/verification templates, actual PR template and Git
workflow. Approved sources are report FR03/UC03 p11, BR01/02/NFR01/02 p5-7,
conceptual Class p18, design source registers and recorded D01-D06/C01-C06/A-E.
The embedded Class/physical working adaptation is owner-accepted; full external
Class/Sequence contents remain unavailable. No missing academic messages are invented.

| Reviewed behavior | Actual implementation and verification |
|---|---|
| Main Create/Read/Update | Real protected POST/GET/PUT, provider references, authoritative Details and reused form; actual UI Create201/Edit200 |
| Alternatives/exceptions | Empty/search/page states, exact required validation, invalid dates/IDs/body fields, stale409, protected associations409, unavailable references, sanitized persistence errors, ambiguous outcomes/no automatic mutation replay |
| Manager/Trainer/Barista/Admin | Manager single dataset; Trainer current assigned scope/self; creator immutable; indistinguishable peer404; Barista/Admin management denied; fresh actor status/auth-version checks |
| Associations/history | Stable IDs, logical retirement/reactivation, final-set min/max1000, protected references/Trainer reassignment and retained unavailable assignments |
| Transactions/concurrency | Sorted identity -> fresh program -> sorted Skill NOWAIT, ORM @Version parent touch, metadata/child/notice rollback; actual PostgreSQL competing writers and real two-session stale Edit |
| Notices/privacy | Exactly one notice per new/reactivated enrollment, immutable inactive history, recipient-only API; one Barista card/Details action, no peer management projection |
| Foundation/UI reuse | Existing components/layouts/tokens/Back/read hooks/shared form; bounded same-role training return; deferred task screens, no duplicated notice UI or fixture imports |
| Architecture | Feature controllers/public service DTOs/domain/DAOs, public provider catalogs, no cross-module persistence imports; mandatory facade transactions, bounded batches/read snapshots |

D01-D06 and refinements A-E are individually mapped in
[the current trace](../../docs/traceability/uc03-manage-training-programs.md#s5-complete-standalone-verification---2026-12-03).
Identity/Competency providers are real in this standalone build. Training's trusted
submission/assessment contracts have real PostgreSQL tests; actual practice/evidence/
assessment consumers from latest main have not been integrated/run here. No scoring,
tasks, lifecycle/delete, UC01 session or Cuong business implementation is added.

## Actual quality gates

| Command/check | Result | Evidence and limit |
|---|---|---|
| Java17 .\mvnw.cmd --batch-mode spotless:apply verify |222 tests;0 failures/errors/skips;BUILD SUCCESS | work/uc03-s5/backend-verify.log; actual PostgreSQL17 Testcontainers, Spotless171 files, architecture and JaCoCo |
| npm ci |Pass, manifest/lock unchanged | frontend-ci.log; registry audit findings remain |
| VITEST_MAX_WORKERS=2 npm run check |Lint/test/build pass;185 cases in15 files | frontend-check.log; all meaningful baseline assertions preserved |
| docker compose config --quiet |Pass | Compose source unchanged |
| git diff --check and untracked text review |Pass | No new whitespace/source-format churn; exact publication audit |
| npm audit --json |Exit1;6 findings:4 moderate/1 high/1 critical | Explicit unresolved security debt; not a passing audit |
| npm audit --omit=dev --json |Exit1;2 findings:1 moderate/1 high | Installed production Router packages still reported |
| Real standard8080 UI/API/PG |14 acceptance groups pass;90 same-origin browser API requests; no page/console/non-aborted network errors | acceptance-verified.log + notice-acceptance; one new synthetic S5 program11 only |
| Responsive states |320/390/768/1440 zero overflow; one Edit Back to Details |13 new screenshots; desktop Create and mobile stale draft visually inspected |
| Data/migrations/runtime |All entry business/history row hashes preserved; exact PostgreSQL ID/start/volume and successful V1-V10 unchanged | database-preserved.json, runtime-final.json and immutable source hashes |

All222/185 baseline cases remain. No product/test/dependency source changed in S5;
Spotless introduces no source churn. Early Create harness attempts encountered real
duplicate display names; selectors were corrected to Trainer ID and Barista email.
No product defect or assertion was hidden/relaxed, and no failed attempt created a
program. The complete final pass created program11 through the real UI and retained
it; existing programs1-10 and every entry business/history row were not edited.
Auth operational request budgets may change with logins and are classified separately.

Actual acceptance covers Create selectors/POST201/Details, shared Edit prefill/four
widths, Manager metadata/past-date/Skill/Barista differences, List/Details/Cancel,
two sessions200 then409 with preserved draft/explicit discard, Trainer self-edit and
peer404, stable reactivation and notice counts, Barista privacy/retired404/role-denied
PUT/DELETE, Manager reassignment and restored scope, real PUT200 followed by controlled
GET500 without replay, persisted reload/manual reauthentication/one-time flash, and
actual recipient notice history. Protection/unavailable screenshots use a **controlled
read-only DTO preview**; actual protection/rejection/rollback is proven separately
by real PostgreSQL tests, not those mocked hints. GET500 is intentionally injected;
all other successful role flows use the actual services and database.

Current all-four-service health and the existing S4 image identities remain valid.
No application rebuild/deployment/DB upgrade or persistent service restart is needed
for S5 documentation-only cleanup. Existing restore-tested V10 S4 backup remains
private; S5 adds no dump and does not reset/stop/recreate PostgreSQL or volumes.

## Authentication boundary

UC01 Slice3 remains blocked by actual migration reservation/branch coordination.
Browser reload still loses memory-only login and requires manual sign-in; existing
bounded same-role Training return navigation restores that URL. Server logout/session
revocation/general route restoration are not implemented or certified by UC03.

The five blocked Task A documentation files were inspected, archived byte-for-byte,
SHA-verified and preserved with recovery instructions and a checked tracked patch in
ignored work/uc03-s5/uc01-task-a-archive/. Four tracked files were restored to HEAD;
the safely archived untracked Slice3 report was removed from the publication tree:

- .agent/plans/uc01-authentication-plan.md
- .agent/reports/uc01-ai-assistance.md
- .agent/reports/uc01-slice3-verification.md
- docs/api/uc01-authentication.md
- docs/traceability/uc01-authentication.md

Full ZIP plus expanded copies/manifest and tracked-changes.patch preserve the proposal
for a separately authorized UC01 branch/worktree; git apply --check succeeds on the
recorded base. Do not apply it blindly over newer UC01 decisions. No proposal is lost.
UC03 historical references now point here rather than to an excluded document.

LoginPage.jsx/ProtectedRoute.jsx **remain in UC03 staging**: their inspected diff
implements the already-approved UC03-only safe direct-link return, tested with the
training routes. No token storage/TTL/refresh cookie/session schema is introduced;
AuthProvider/auth service/identity authentication implementation remain unchanged.
Likewise Identity/Competency Training* provider additions are approved C01/C02 UC03
dependencies, not unrelated UC01/UC02 business changes.

## Migration, latest main and remaining gates

Fresh origin/main e40983063b6c8e1ab12b32174a08e2a139f1628b merges UC05
b27c229c66d9b77f2b6494a44bac4f3dd80b4643 via PR5. Local HEAD/main remain cd67229;
this branch0 ahead/9 behind. Source V11 is merged remotely, **not integrated or
applied in this standalone runtime**. Main has V1-V9/V11; this tree/DB has V1-V10.
V1-V9 bytes agree; V10 checksum-1714113546 and raw SHA256
365749b9fb8575fd4895ab58b346fda2234978d8d3476066ee8f02ac78949778 are unchanged.

[Refreshed merge review](uc03-s5-merge-review.md) records six shared paths with three
conflicting files/four regions. Candidate copies are ignored, unmerged/uncompiled/
unverified; no preview file is in the publication allowlist. Future V10->V11 rollout
must check actual applied histories, particularly environments already atV11.
No fake/copied SQL, applied-history rewrite, out-of-order flag, repair/reset or merge.
Auth migration remains separately coordinated, not automatically V12-reserved.

[Security review](uc03-s5-security-review.md) records all six findings and exposure
conditions. The inspected SPA/static Nginx mode does not show the advisory-described
SSR/RSC entry paths, and critical cross-spawn is a development Windows-tool dependency;
these are bounded assessments, not fixes/security clearance. Both audit commands
remain nonzero. Actual CI has no npm severity threshold; no unobserved hosted policy
is invented. Security disposition/coordinated remediation remains for owner/Cuong.

Hosted CI, Cuong's explicit UC03 approval, combined consumer/migration acceptance,
academic source alignment and reviewed merge are not observed. Owner acceptance and
local passing checks do not satisfy all official UC DoD gates. No UC03 DONE claim.

## Complete publication inventory and PR material

[Exact inventory](uc03-publication-inventory.md) lists every modified/new/deleted
publication path and exact exclusions. [Pathspec file](evidence/uc03-stage-paths.txt)
is the complete manual staging allowlist, including deletion of training/fixtures.js;
no git add or other publication command was executed. Evidence JSON records complete
hashes, archive verification, source/data/remote/audit facts and scan results.

[English PR title/body and commit message](uc03-pr-readiness.md) match the actual PR
template. Reviewer is Cuong; reviewer/CI/merge boxes remain pending. Do not silently
enable UC05 endpoints, import preview candidates, stage ignored local artifacts or
publish the archived UC01 proposal as part of UC03.

Final publication scope:179 paths (17 modified tracked,1 tracked deletion,161 new),
empty index. Categories:18 plan/contract/report files,1 shared security file,9 approved
provider-support files,32 training backend files,2 migration/documentation files,
8 backend tests,7 shared UI/navigation files,26 training frontend files and76 evidence
files. All S5-entry evidence is byte-identical, V1-V10 source hashes unchanged, and
no S5 product/test/dependency source change or unnecessary formatting churn exists.
Runtime credentials/JWT/private keys/dumps/build outputs/ignored work/preview files
are absent from the allowlist. Archive/patch recovery checks pass. Markdown validation
has no new broken links; the preexisting TASKS UC07 traceability link remains missing,
outside this UC03-only scope. All scans include tracked, deleted and untracked paths.
