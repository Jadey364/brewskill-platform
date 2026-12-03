# UC03 S4 Edit Training Program verification

Date: 2026-12-03 (Asia/Saigon). Responsible member: Vo Nguyen Ngoc Bich.
Required other-member reviewer: Tran Nguyen Minh Cuong. Owner attachment9e54a2ee
authorizes S4 and separate UC01 Slice3; owner later confirms Cuong V11 and requests
compatible migration ordering. Existing uncommitted branch
feature/uc03-manage-training-programs, HEAD cd6722984701ec0e9d19811122d54d8dff85a517.
No commit/push/PR/merge/new branch. UC03-P IN_REVIEW, UC03-I IN_PROGRESS, UC03-V TODO;
whole UC03 is not DONE and S5 has not started.

**S4 VERIFIED — READY FOR OWNER TEST.** S4 is deployed and verified on standard
http://localhost:8080. Separate Task A verdict is
**AUTH SESSION BLOCKED — COORDINATION REQUIRED**; both tasks are not complete.
The separate UC01 proposal is recoverably archived and excluded from publication;
see [current authentication boundary](uc03-s5-verification.md#authentication-boundary).

## Requirements, design and ownership

FR03/UC03 report p11, conceptual Class p18, BR01/02 and NFR01/02; approved D01-D06,
C01-C06 and A-E refinements in the existing
[feature plan](../plans/uc03-manage-training-programs-plan.md),
[API](../../docs/api/uc03-manage-training-programs.md) and
[trace](../../docs/traceability/uc03-manage-training-programs.md).
Full-resolution external Class/Sequence sources remain unavailable under the
accepted working adaptation; no invented sequence/consumer integration evidence.
Owner's accepted corrected S3 UI, Back navigation and one-card Barista presentation
are preserved. S4 uses Bich-owned training and the authorized narrow shared security
matcher; no Cuong business implementation, shared package/dependency/config or SQL
was changed by S4. Required other-member review remains open.

## Part B — Implemented S4

Real `PUT /api/training-programs/{id}` accepts Create fields plus the originally
loaded integral nonnegative version. Strict JSON binding rejects unknown/forged
creator/status fields, wrong JSON types, duplicate/nonpositive/unsafe references,
empty/over1000 associations and invalid calendar dates. Past dates remain allowed.
200 returns current ProgramView and exact `Training program updated successfully.`
Manager edits the single application dataset; Trainer edits only currently assigned
programs and may not reassign self to another Trainer. Creator is immutable and
confers no current management scope. Barista/Admin writes403; unknown/inaccessible
programs are indistinguishable404. Existing actor status/auth-version enforcement
remains. DELETE/status endpoints are still denied.

Provider identity locks are one sorted NOWAIT batch containing actor/current and
requested Trainer/requested Baristas; fresh program NOWAIT/version/scope validation
precedes sorted Skill locks. Immutable creator display resolution is a read, never
a new identity lock after program acquisition. Existing submission/assessment
facade lock/protection protocol is preserved. Sequential stale version yields409
STALE_VERSION; contention/preflight races yield409 ASSIGNMENT_CONFLICT. A live test
found a peer-Trainer payload could fail403 before scope404; the final implementation
checks fresh scope before Trainer reassignment policy, with a dedicated regression.

Aggregate synchronization computes final sets: unchanged rows retain IDs, audit and
activation time/version; removed rows retire logically; reactivated rows reuse IDs.
Final bounds permit full1000-item replacement without transient min/max violations.
Protected Skill/enrollment removal or referenced Trainer reassignment returns409
ASSOCIATION_IN_USE. Metadata changes remain allowed with protected associations.
Retained unavailable accounts stay visible/retain assignments. Added/reactivated
Baristas require current eligibility; Trainer replacement or new Skill/Barista work
requires a currently eligible responsible Trainer. Every accepted update touches
the parent; @Version is ORM-managed, never manually incremented. Metadata, child
changes, version and exactly one notice per new/reactivated enrollment activation
commit atomically. Unchanged/removed assignments and Trainer/metadata/Skill-only
updates create no notice. Failures roll back all four training tables.

TrainingProgramEditPage loads real Details and reuses the Create form, dictionary,
Trainer selector, Barista dialog, read state, shared Back and UI components. List and
Details canEdit actions open the real route. One Back plus Cancel return to Details.
Trainer responsibility is read-only; protected controls/reasons and unavailable
retained Baristas are visible. Pending save disables fields/Cancel/Back and prevents
double submit. Failures preserve the original draft/version. Conflict reload requires
explicit discard confirmation; no automatic version substitution or PUT replay.
Confirmed PUT navigates to authoritative Details with a one-time success flash;
an independent failed GET can retry without repeating the update. Existing deferred
task screens, simplified Barista cards and privacy boundaries remain.

## Quality gates and evidence

| Command/check | Actual final outcome | Evidence / limits |
|---|---|---|
| Java17 `mvnw.cmd --batch-mode spotless:apply verify` | BUILD SUCCESS;222 tests,0 failures/errors/skips | work/uc03-s4/backend-verify-final.log; real disposable PostgreSQL17, architecture/security/provider tests and JaCoCo/Spotless |
| `npm ci`, `VITEST_MAX_WORKERS=2 npm run check` | Install/lint/test/build pass;185 tests in15 files | work/uc03-s4/frontend-ci-retry.log and frontend-full.log |
| `docker compose config --quiet` | Pass | Existing Compose unchanged |
| Compose build/backend+frontend deployment | Pass; all four standard services healthy | compose-build[-final].log, compose-deploy[-final].log, runtime-final.json |
| Current V10 pg_dump and actual restore | Pass;18 tables/125 rows, every row hash equal | standard-before.dump SHA256 df99e04d71dab151202b655504e274073b9a7c0ae7b7f2ec1e8c5cdd84f5d839; restore-verification.json |
| Actual gateway/browser/API/PostgreSQL acceptance |13 groups pass | acceptance-complete.log + acceptance-results.json; notice-acceptance.cjs adds real recipient history checks |
| Four widths320/390/768/1440 | Zero document overflow; one Edit Back to Details | Screenshots and recorded dimensions;320 and1440 visually inspected |
| Original business/history data and migration preservation | Every original row hash preserved; exact same PostgreSQL ID/start/volume, V1-V10 history | database-preserved.json and runtime-final.json |
| Complete dirty/untracked source review | Separate A/B/C inventory, historical evidence unchanged, empty index, credential scan/diff checks | evidence JSON and ignored source-audit.json |

All174 prior backend and169 prior frontend cases remain. Three obsolete unfinished
PUT assertions now expect400 for missing Edit version (DELETE/status/role denials
remain); prior deferred-Edit navigation expectations now test the real form. Added
47 HTTP PostgreSQL Edit cases and one aggregate full-replacement case;16 frontend
Edit cases cover prefill, selectors, exact validation, protected/unavailable items,
pending duplicate prevention, failures/draft preservation, explicit reload, independent
destination GET retry, initial loading/error/404 and Barista/Admin guards.

Initial targeted timestamp assertions compared unrounded POST nanoseconds with
persisted PostgreSQL precision. The baseline now comes from authoritative GET;
exact persisted timestamps and IDs are still asserted. Initial full Maven inside
the Windows sandbox stalled on ByteBuddy agent attachment; only the verified test
processes were stopped and the final full command passed outside that sandbox.
Sandbox npm ci EPERM was retried successfully. The first live pass exposed the real
scope-order defect described above; after fix, full222 gate/build/deploy were repeated.
A later harness pass used an obsolete Barista button label; corrected to current
View Details and reran the entire final acceptance successfully. Earlier logs remain
in ignored work. No failing result is presented as a pass.

The existing npm audit reports6 vulnerabilities (4 moderate,1 high,1 critical).
No unrelated dependency/lockfile upgrade was performed. Hosted CI, actual UC04/05
consumer integration and other-member/owner acceptance are not claimed.

## Real standard-runtime acceptance

Final acceptance uses new synthetic S4 programs only. Original seven programs and
all other entry business rows remain untouched. Three new synthetic programs8-10
are retained, including earlier diagnostic attempts; final complete acceptance is
program10. No test fixture reset/deletion or direct owner-program SQL edit occurred.

1. Manager Edit prefilled real current data; single deterministic Details Back at all four widths.
2. Real form changed name/description/past date, retired one Skill, replaced Barista; PUT200 advanced version, preserved creator/retained Skill ID and displayed current Details success.
3. Details and List Edit links, Cancel and authoritative read navigation worked.
4. Two authenticated pages held the same original version: first200, second409 with intact draft; Keep editing retained it and explicit discard loaded the latest version.
5. Assigned Trainer saved metadata with read-only self; peer Trainer GET/PUT404; retained timestamp and notice count unchanged.
6. Reactivation reused enrollment ID, advanced activation0->1 and created exactly one new notice; Skill rows were retained/reactivated.
7. Current Barista card/Details had one Details action, no peer fields or Edit; retired recipient404, Barista/Admin PUT403 and DELETE403.
8. Manager reassignment changed current Trainer access atomically, kept creator, and safely restored the synthetic program's Trainer.
9. Real confirmed PUT200 followed by a controlled destination GET500 retained the success message; Retry fetched Details without repeating PUT (one write).
10. Persisted changes survived reload and manual reauthentication; success flash did not repeat. This also confirms authentication restoration is still unresolved.
11. Controlled read-only DTO preview rendered protected/unavailable controls and reasons; no write was attempted. **This screenshot uses mocked protection hints**. Actual rejection/rollback is separately proven by real PostgreSQL tests, not by this preview.
12. No page errors, unhandled console errors or non-aborted network failures; API remained same-origin.
13. Actual Barista notice APIs showed two immutable notices for the reactivated recipient (one current activation) and one inactive notice for the removed recipient, with no peer projection.

Screenshot files under evidence: uc03-s4-manager-edit-{320,390,768,1440}.png,
manager-success-1440, stale-draft-390, trainer-edit-390, trainer-success-390,
barista-details-390, saved-get-retry-1440 and protected-preview-{390,1440}.
The [machine-readable evidence](evidence/uc03-s4-verification.json) contains dimensions,
acceptance details, runtime identity, preserved data and complete inventories.

## Part C — Common runtime, migration and integration disposition

All four services on8080 are healthy. Only backend/frontend were recreated; gateway
was restarted. PostgreSQL container/start/volume and all original business/history
hashes are unchanged. Existing avatar/config/key mounts remain configured. The
predeployment V10 backup was actually restored in a network-isolated disposable
PostgreSQL container; only that verifier was stopped. The older isolated UC03 app
stays stopped and its DB/backups remain. Dumps/credentials/private fixture records
are ignored under work and are not publication artifacts.

Flyway remains exactly V1 throughV10, every row successful, with V10 checksum
-1714113546 and raw SHA256
365749b9fb8575fd4895ab58b346fda2234978d8d3476066ee8f02ac78949778.
S4 has no SQL migration. Fetched UC05 b27c229 has actual V11; main cd67229 still lacks
UC03/UC05 feature migrations. No merge/application/consumer acceptance is inferred.
Safe target ordering is UC03V10 -> UC05V11 -> coordinated next auth migration.
V12 is not reserved or created/applied by this task. See
[concrete merge preparation](uc03-s4-merge-preparation.md): normalized preview finds
three conflicting files, with candidate resolutions prepared outside source. They
are not an integrated build or a promise of a conflict-free future merge.

## Separate changed-file inventories

Task A documentation inventory is in its own report (five files, no auth source/schema).
Task B source/test files changed since the recoverable140-path entry snapshot:

- backend training controller/TrainingProgramController.java, entity/TrainingProgram.java, service/TrainingProgramService.java and service/impl/TrainingProgramServiceImpl.java.
- backend common/config/SecurityConfig.java: only the narrow completed PUT matcher is added by S4.
- backend training/README.md and tests TrainingCreateIntegrationTest, TrainingProgramIntegrationTest, TrainingReadIntegrationTest, TrainingUpdateIntegrationTest (new), TrainingValidationTest.
- frontend training/TrainingProgramEditPage.jsx (new), TrainingProgramForm.jsx, CompetencySelector.jsx, BaristaAssignmentDialog.jsx, TrainingProgramsPage.jsx, TrainingProgramDetailsPage.jsx, TrainingProgramsEntryPage.jsx, service.js and feature.js.
- frontend training/training.edit.test.jsx (new), training.read.test.jsx and training.routing.test.jsx.
- UC03 plan, API/traceability/AI log, this verification, merge-preparation report and new uc03-s4 evidence/screenshots.

Common inventory: .agent/TASKS.md and migration/README.md record actual independent
statuses/order. Existing owner-feedback reports/evidence and all other entry changes
are preserved; they are not reattributed to this S4 implementation. The machine-readable
inventory lists every path with category and SHA, including untracked files. No S4
change touches Cuong's practice/assessment/analytics/recommendation/certification
source, identity provider, competency provider, auth source, SQL, dependency, Compose
or global routing. Earlier uncommitted foundation changes in those paths remain.

Final complete-tree status:163 paths (20 modified,1 deleted,142 untracked), empty
index, same branch/HEAD. Relative to the140-path entry snapshot,49 paths changed:
Task A5 documentation, Task B42 source/test/documentation/evidence, common2.
114 entry paths remain byte-identical, including all48 historical evidence files.
Credential-content scan and tracked/untracked whitespace checks pass. Markdown link
validation found no new broken links; the preexisting TASKS UC07 traceability link
is still missing and is not changed as S4 cleanup. Recoverable entry ZIP and all
private backup/acceptance logs remain ignored under work/uc03-s4.

Remaining gates: owner manual S4 test, Cuong shared/other-member review, hosted CI
and authorized integration. UC01 refresh remains blocked separately; S4 requires
manual login after browser reload. No UC03 S5, unrelated business feature or Git
publication was performed.


## Subsequent owner acceptance and S5 - 2026-12-03

Owner b081280a manually completed and accepted all S4 checks, including validation
and concurrent editing, and all preceding UC03 S1-S3/foundation/UI/runtime scope.
This supersedes the pending owner-test status above. [S5](uc03-s5-verification.md)
records final verification/publication scope. Latest remote main now includes UC05
V11 via PR5; the dated S4 unmerged-main observation is historical. S4 evidence JSON
and screenshots remain immutable. UC03 is not DONE; CI/Cuong review/merge are pending.
