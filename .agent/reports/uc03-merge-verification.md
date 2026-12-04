# UC03/main merge resolution and integrated verification

Responsible member: Vo Nguyen Ngoc Bich. Required consumer owner/reviewer:
Tran Nguyen Minh Cuong. Existing branch: feature/uc03-manage-training-programs.
The owner authorizes continuing the already-running merge, reviewing/staging its
resolutions and verifying the combined app; all commits/pushes remain manual.

**CONFLICTS RESOLVED — INTEGRATED DEPLOYMENT BLOCKED.**
Three actual conflicts are resolved and local quality gates pass. Actual consumer
authorization/reference/locking probes fail despite working positive routes.
Canonical8080 remains healthy on the original V10 build; no unsafe rollout is made.
No new merge/branch/PR, commit/push/force-push, merge into main or UC01 session work.

## Actual merge state and preservation

HEAD:15ba7d179a29d65ab949a64b1705b41809739b98.
MERGE_HEAD:e40983063b6c8e1ab12b32174a08e2a139f1628b (main with UC05 V11).
The merge was already active when work began. Its exact index, three conflict
stages,75 changed paths and raw SQL hashes were snapshotted/recovery-verified in
ignored work/uc03-merge. The merge is deliberately left pending for the owner.
No second merge, reset, stash, abort, checkout or history rewrite was performed.

Read the S4/S5 preparation/review/verification reports and inspected ignored
candidates. Revalidated actual stage2/3 content instead of copying old files.
Older raw candidate hashes differ for README/routes; current conflict regions and
both real branch versions are authoritative. Remaining incoming implementation is
preserved; inherited staged changes are not silently attributed to this author.

## Actual conflicts and resolutions

| Conflict | Reviewed resolution |
|---|---|
| backend/src/main/resources/db/migration/README.md | Keep complete UC03 V10/history notes and actual incoming V11 practice/assessment section; document numeric V1-V9->V10->V11 order, canonical safety checks and V11-first blocker. No SQL change |
| backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java | Keep `version IS NOT NULL AND version::integer < 8`; incoming CAST predicate has equivalent numeric comparison. All meaningful assertions retained; no return to lexicographic version comparison |
| frontend/src/app/routes.jsx | Keep TrainingProgramsEntryPage, PracticePage and AssessmentPage imports/dispatch once each, with existing AuthProvider/ProtectedRoute/ModuleAccess/pageRoles and other feature routes intact |

All six actual overlapping paths were reviewed: the three above plus
SecurityConfig.java, SkillRepository.java and .agent/TASKS.md. Auto-merged security
keeps narrow training routes and incoming role-level consumer matchers; it does
not enforce missing business enrollment/scope on its own. SkillRepository keeps
training NOWAIT/fresh projections and upstream listAllWithCriteria. TASKS retains
both members' status/evidence rows and adds the actual integration blocker note.
Incoming Select supports both options and children; moduleRegistry and route tests
retain consumer pages and role boundaries. Other incoming files match entry content
except the explicitly listed whitespace fixes; business implementation is not overwritten.

Cached diff check exposed38 inherited trailing-whitespace lines in12 incoming files:
10 Markdown files and the Practice/Assessment JSX pages. Only those lines were fixed;
Markdown hard breaks use backslash syntax and JSX changes are trailing spaces only.
No consumer logic was changed. The final frontend gate was rerun after this cleanup.
The exact line/path audit and complete changed-file inventory are in the evidence JSON.

## Combined quality gates and meaningful tests

| Actual check | Result | Scope/limit |
|---|---|---|
| Java17 .\mvnw.cmd --batch-mode spotless:apply verify |224 tests;0 failures/errors/skips;BUILD SUCCESS |193 Java files clean, architecture/JaCoCo; real disposable PostgreSQL17 |
| npm ci; VITEST_MAX_WORKERS=2 npm run check |185 cases/15 files, lint/build pass |Final check rerun after whitespace-only JSX cleanup; packages/lock unchanged |
| docker compose config --quiet |Pass |Canonical config unchanged |
| git diff --check; git diff --cached --check |Pass after reviewed cleanup/staging |No remaining conflict markers or unmerged index paths |
| UC03 on actual combined clone |14 acceptance groups pass |Create/Read/Edit, roles/privacy, stale draft, reactivation/notices, four widths; controlled GET/protection UI hints remain clearly mocked |
| Actual consumer probes |5 positive checks;7 reproducible blockers |Real HTTP/PostgreSQL/held lock and UI; not secure integration acceptance |

The222 backend/185 frontend baseline is preserved. TrainingMigrationTest now adds a
previousV10 upgrade case and a V11-first rejection test, extending rather than
weakening its history/data assertions; the combined backend count becomes224.
No consumer tests/assertions are removed. Positive provider/route behavior and the
224 passing tests do not cover away the independently failing security requirements.

Current npm audit remains nonzero: full6 findings (4 moderate,1 high,1 critical),
production2 (1 moderate,1 high). No upgrade, audit fix/force, remediation or blanket
security clearance. The existing [S5 security assessment](uc03-s5-security-review.md)
records the development Windows cross-spawn and Router SSR/RSC exposure limitations;
the current audit metadata is preserved with merge evidence. No new advisory claim
or hosted security approval is inferred.

## Migration safety and actual history

V1-V11 source bytes match the entry hashes, including immutable V10 checksum
-1714113546. V11__practice_and_assessments.sql is the exact incoming migration.
No applied SQL edit, out-of-order, history repair/baseline/clean, database reset or
volume deletion was used.

Before any V11 application, canonical V10 was dumped and actually restored into a
network-isolated disposable verifier:18 tables/156 rows, every row hash equal.
The59,014-byte backup SHA256 is
eeedb8ef7f72238921e902b843634cad2d66b44b54de947d60cbcd178799e1ee.
Dump/private environment/recovery artifacts remain ignored, never staged.

Verified three distinct paths:

1. Fresh V1-V11: actual Flyway PostgreSQL tests apply all11 migrations with no pending migration and preserve the training invariants.
2. Existing V10->V11: the test retains prior checksums/data; additionally the actual combined application starts against a full restored canonical clone, applies V11 normally, retains every V10 backup row and the exact V10 checksum, and adds the three consumer tables.
3. V11-first without V10: a disposable schema deliberately installs V1-V9/V11, then the combined Flyway configuration fails with `Detected resolved migration not applied to database: 10`. Its original history is unchanged and training tables are not silently installed. Such real environments require coordinated rollout resolution; this test is not permission to repair/reset or enable out-of-order.

Canonical is still exactly successful V1-V10. No claim is made about actual remote
team databases not inspected in this task. Before any future rollout, inspect each
target's applied history; canonical's compatible order cannot certify a V11-first DB.

## Actual consumer integration blockers

All probes use new synthetic data on a restored disposable clone, not original
canonical rows. The final successful harness completes and reports BLOCKED rather
than hiding its negative cases or treating successful compilation as acceptance.

| ID | Required behavior | Actual HTTP/DB observation |
|---|---|---|
| INT-01 | Unenrolled Barista cannot submit evidence |Active matching enrollment count0, but POST practice/submit returns201 and persists evidence |
| INT-02 | Trainer may read only current assigned scope |A peer Trainer reads another program's evidence with GET pending/{id}200 instead of404 |
| INT-03 | Submission captures/protects stable Training link/enrollment/activation identities |Program, link and enrollment reference flags all remain false; practice_evidence stores no program/link/enrollment/activation identifiers |
| INT-04 | Referenced program cannot reassign Trainer after submission |Manager PUT succeeds200 after persisted submission instead of409 |
| INT-05 | Former/unassigned Trainer cannot assess current evidence |After reassignment, the old Trainer POST assessments/submit succeeds201 and persists an assessment |
| INT-06 | Historical evidence/assessment prevents association retirement |Manager replaces Skill/Barista with PUT200; original Skill link and enrollment are actually retired despite persisted evidence/assessment |
| INT-07 | Consumer joins identity -> program -> Skill locking protocol |With the Training program row held FOR UPDATE in another real DB transaction, submission still commits201 instead of failing with409 NOWAIT scope conflict |

Root cause verified in the incoming source: PracticeServiceImpl and
AssessmentServiceImpl do not call TrainingParticipationFacade. V11 evidence does not
retain the stable Training association/activation references required by C03-C05/A-D.
Role checks and Competency assessment protection alone cannot enforce BR01/BR02 or
Training history/lock semantics. Native cross-module reads in Practice also remain
upstream implementation; this merge does not silently replace them with new logic.

Positive behavior is separately observed: assigned submission succeeds, existing
role checks deny Trainer/Admin practice writes and Barista assessments, and actual
Practice/Assessment pages render via the merged routes and perform HTTP201 writes.
There are no page errors in the final positive UI exercise. These positives do not
cancel the seven failures or constitute complete UC04/UC05 acceptance.

The consumer owner must coordinate the missing wiring: submission scope/protection
and immutable reference persistence in one transaction; historical evidence-derived
assessment authorization; scoped pending reads; agreed sorted lock ordering; and
restrictive association retention. Any forward schema evolution must be newly
coordinated, not an edit to applied V11. Actual positive/negative/concurrent/rollback
consumer regressions must pass before integrated rollout. No Cuong business logic
or migration has been changed here to invent that agreement.

## Runtime disposition and remaining work

The combined verified JAR and production frontend were exercised on a dedicated
loopback verification stack with a restored clone. No canonical build tag was
replaced. Temporary network/localhost IPv6/required-label harness issues were fixed
in ignored scripts; they were not business-code failures. Final API/DB/UI findings
are reproducible after those corrections. The temporary stack is stopped after
evidence capture, leaving no duplicate app or database service running.

**Canonical http://localhost:8080 stays healthy on its existing UC03 build and V10.**
All four canonical container/image/start/mount identities match entry state; every
original business/history row and volume is preserved. Authentication operational
budgets are distinguished from immutable business rows. UC01 session restoration
remains excluded and browser reload still needs manual sign-in.

No canonical rebuild/deploy or V11 upgrade is performed because actual mandatory
integration/security gates failed. The applicable project security rule requires
"roles AND enrollment/assignment/ownership"; enabling these consumer endpoints on
the shared runtime before that is satisfied would expose the reproduced failures.
This is a real functional/security blocker, not missing permission for an otherwise
verified rollout. The merge contents can be reviewed, but secure integration and
publication readiness are not claimed. UC03/04/05 are not marked DONE.

## Manual Git completion after review

Conflict contents and the explicitly reviewed verification/gate fixes are staged;
incoming staged main changes are retained. HEAD and MERGE_HEAD stay unchanged and
the feature-branch merge remains unfinished. There is no commit/push/force-push,
main merge, new branch or PR action. Full staged/unstaged inventory is in
[machine-readable evidence](evidence/uc03-merge-verification.json).

After owner review and the required consumer/security disposition, the owner may
complete the feature-branch merge commit and update the existing PR manually:

```powershell
git status
git diff --cached --check
git diff --cached --stat
git commit -m "Merge main into feature/uc03-manage-training-programs"
git push origin feature/uc03-manage-training-programs
```

These commands are provided only; none was executed by the agent. They do not
authorize merging the PR into main or deploying the blocked combined runtime.


## Reviewed changed-file inventory

Final pending-merge scope is96 changed paths:37 modified,57 added and2 deleted,
all staged after the explicit review; no unstaged/untracked/unmerged paths remain.
The37 reviewed agent paths include the3 conflict resolutions,1 extended migration
test,12 whitespace-only files,5 plan/task/AI/trace/report documents and16 sanitized
JSON/screenshots.59 other incoming paths preserve their entry content exactly.
The incoming Postman deletions are retained; no business module is discarded.

The full inventory below includes inherited main changes; it does not attribute
all implementation to the resolver. R = explicitly reviewed agent resolution,
verification or whitespace-only fix; I = preserved incoming content.

- I `.agent/DESIGN.md`
- I `.agent/PROJECT_CONTEXT.md`
- R `.agent/TASKS.md`
- R `.agent/plans/uc03-manage-training-programs-plan.md`
- R `.agent/plans/uc04-submit-practice-evidence-plan.md`
- R `.agent/plans/uc05-assess-performance-plan.md`
- I `.agent/plans/uc07-manage-certifications-plan.md`
- R `.agent/reports/uc03-manage-training-programs-ai-assistance.md`
- R `.agent/reports/uc04-submit-practice-evidence-ai-assistance.md`
- R `.agent/reports/uc04-submit-practice-evidence-changes.md`
- R `.agent/reports/uc04-submit-practice-evidence-verification.md`
- R `.agent/reports/uc05-assess-performance-ai-assistance.md`
- R `.agent/reports/uc05-assess-performance-changes.md`
- R `.agent/reports/uc05-assess-performance-verification.md`
- I `.agent/reports/uc07-manage-certifications-ai-assistance.md`
- I `.agent/reports/uc07-manage-certifications-changes.md`
- I `.agent/reports/uc07-manage-certifications-verification.md`
- I `.postman/resources.yaml`
- I `README.md`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/README.md`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/controller/AssessmentController.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/controller/AssessmentExceptionHandler.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/dao/AssessmentRepository.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/dao/CriterionScoreRepository.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/AssessmentInput.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/AssessmentView.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/dto/CriterionScoreInput.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/entity/Assessment.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/entity/CriterionScore.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/service/AssessmentFailure.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/service/AssessmentService.java`
- I `backend/src/main/java/edu/hcmute/brewskill/assessment/service/impl/AssessmentServiceImpl.java`
- I `backend/src/main/java/edu/hcmute/brewskill/common/config/SecurityConfig.java`
- I `backend/src/main/java/edu/hcmute/brewskill/competency/README.md`
- I `backend/src/main/java/edu/hcmute/brewskill/competency/controller/CompetencyController.java`
- I `backend/src/main/java/edu/hcmute/brewskill/competency/dao/SkillRepository.java`
- I `backend/src/main/java/edu/hcmute/brewskill/competency/service/CompetencyService.java`
- I `backend/src/main/java/edu/hcmute/brewskill/competency/service/impl/CompetencyServiceImpl.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/README.md`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/controller/PracticeController.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/controller/PracticeExceptionHandler.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/dao/PracticeEvidenceRepository.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PendingEvidenceView.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PracticeEvidenceInput.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/dto/PracticeEvidenceView.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/entity/PracticeEvidence.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/service/PracticeFailure.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/service/PracticeService.java`
- I `backend/src/main/java/edu/hcmute/brewskill/practice/service/impl/PracticeServiceImpl.java`
- R `backend/src/main/resources/db/migration/README.md`
- I `backend/src/main/resources/db/migration/V11__practice_and_assessments.sql`
- R `backend/src/test/java/edu/hcmute/brewskill/competency/CompetencyIntegrationTest.java`
- I `backend/src/test/java/edu/hcmute/brewskill/identity/AuthenticationIntegrationTest.java`
- R `backend/src/test/java/edu/hcmute/brewskill/training/TrainingMigrationTest.java`
- I `docs/api/README.md`
- R `docs/api/uc04-submit-practice-evidence.md`
- R `docs/api/uc05-assess-performance.md`
- I `docs/api/uc07-manage-certifications.md`
- I `docs/testing/uc04-submit-practice-evidence-manual.md`
- I `docs/testing/uc05-assess-performance-manual.md`
- I `docs/testing/uc07-manage-certifications-manual.md`
- I `docs/traceability/README.md`
- R `docs/traceability/uc03-manage-training-programs.md`
- I `docs/traceability/uc04-submit-practice-evidence.md`
- I `docs/traceability/uc05-assess-performance.md`
- I `docs/traceability/uc07-manage-certifications.md`
- R `frontend/src/app/routes.jsx`
- I `frontend/src/app/routes.test.jsx`
- I `frontend/src/components/ui/Select.jsx`
- R `frontend/src/features/assessment/AssessmentPage.jsx`
- I `frontend/src/features/assessment/README.md`
- I `frontend/src/features/assessment/feature.js`
- I `frontend/src/features/assessment/service.js`
- I `frontend/src/features/moduleRegistry.js`
- R `frontend/src/features/practice/PracticePage.jsx`
- I `frontend/src/features/practice/README.md`
- I `frontend/src/features/practice/feature.js`
- I `frontend/src/features/practice/service.js`
- I `postman/globals/workspace.globals.yaml`
- R `.agent/reports/evidence/uc03-merge-assessment-success-1440.png`
- R `.agent/reports/evidence/uc03-merge-barista-details-390.png`
- R `.agent/reports/evidence/uc03-merge-manager-create-success-1440.png`
- R `.agent/reports/evidence/uc03-merge-manager-edit-1440.png`
- R `.agent/reports/evidence/uc03-merge-manager-edit-320.png`
- R `.agent/reports/evidence/uc03-merge-manager-edit-390.png`
- R `.agent/reports/evidence/uc03-merge-manager-edit-768.png`
- R `.agent/reports/evidence/uc03-merge-manager-success-1440.png`
- R `.agent/reports/evidence/uc03-merge-practice-success-1440.png`
- R `.agent/reports/evidence/uc03-merge-protected-preview-1440.png`
- R `.agent/reports/evidence/uc03-merge-protected-preview-390.png`
- R `.agent/reports/evidence/uc03-merge-saved-get-retry-1440.png`
- R `.agent/reports/evidence/uc03-merge-stale-draft-390.png`
- R `.agent/reports/evidence/uc03-merge-trainer-edit-390.png`
- R `.agent/reports/evidence/uc03-merge-trainer-success-390.png`
- R `.agent/reports/evidence/uc03-merge-verification.json`
- R `.agent/reports/uc03-merge-verification.md`


No ignored work directory, backup/dump, environment secret, private key, JWT or build
output is staged. Public evidence omits its recursive self-hash only; other file/index
hashes and exact Git status are recorded. HEAD/MERGE_HEAD are unchanged. Both diff
checks pass. These Git facts mean conflicts are resolved, not that the7 consumer
security blockers or required review/CI/main merge gates have been cleared.
