# UC-08 development assistance log

## Cross-UC identification — 2026-12-08

Sources: owner standardization attachment, explicit one-time UC08 branch exception
and V17 allocation; fetched main8f0217c, actual clean402a42a source, mandatory rules,
existing DTO/facade/mapper/UI/tests. No academic artifacts or permanent workflow rule
changed. Actual gaps: Google username NULL; Training scalar/read/client projections
lack username; Manager list lacks username search. Local lowercase uniqueness and
directory search already work; UC02 has no identity display and receives no changes.

Implemented scoped shared display/fallback plus additive read/search contracts and
collision-safe Google allocation/backfill. Preserve ID mutation authority, stable
Google subject/no password, existing versions/locks/privacy and all prior migrations.
Rejected: email-derived handles, name-based keys, new ownership/avatar permissions,
protected-module/infrastructure edits, redesign/dependencies and unrelated cleanup.
Initial failures (test getter/fixture, deferred-trigger ALTER constraint, avatar
provider coupling, obsolete email assertion and required-label assertion) were
investigated and corrected without skipping tests or weakening business constraints.
Backup restore and exact data checks, final commands/results, grouped paths and
remaining review/CI/browser limits are in the linked
[plan/evidence](../plans/user-identification-plan.md). No stage/commit/push/PR/merge.
Final local results:319 backend/258 frontend tests, lint/build/verify pass;17 actual
API checks pass; actual browser same-name selection, added/removed confirmation and
saved roster pass. V17 checksum -277294761; one Google username backfilled, all other
original353-row/27-table values/history preserved immediately after migration.

Date: 2026-11-27. Feature: UC-08 Manage Users. Human reviewer: Cuong, pending.

Sources: owner's UC-08 implementation attachment; repository assignments/instructions,
rules/templates/Git workflow; current identity/UI/security/tests; UC-01/UC-02 records;
original UC-08 PDF16-17 and embedded Class Diagram18. Full external diagrams unavailable.

AI-assisted artifacts: S0 plan, proposed API, trace/acceptance matrix and inspection
evidence. No feature source code generated yet; no human approval inferred.

Accepted by source authority: owner-specified Admin-only/read-only/lock-unlock scope,
existing feature branch, identity version invalidation, no migration and reuse of
existing shell/Manager approval. These are proposed design choices where noted,
not a recorded human review of this generated plan.

Rejected approaches: applying UC-01's task-specific waiver to UC-08 automatically;
inventing last-login data; treating zero-role onboarding as an account status;
replacing the shell, role-editing scope or historical migration files.

Validation observed: successful remote fetch after authorized filesystem escalation;
HEAD/origin/main0-0 comparison; UC-01/UC-02 ancestor checks exit0; PDF text extraction
and rendered class inspection. Runtime tests have not run. Documentation/link/diff
checks are recorded in S0 evidence after execution. Review/contract approval and
all implementation verification remain pending.

## Implementation continuation after owner approval

The project/UC-08 owner explicitly approved S0 plan/API/trace/shared-file scope and
waived only pre-coding coordination in attachment 1c6eb3b6. Implementation proceeded
without claiming Cuong approval. Generated identity controller/DTO/facade/query/mapper,
users UI/service/styles and relevant tests; made only approved router/navigation/
security integration changes. Updated obsolete `/users` security expectations and
Manager fixture route tests rather than weakening new access-control rules.

Reviewed transaction lock ordering/actor revalidation, strict version input, bounded
queries, DTO privacy, account/onboarding separation, status/token/context behavior,
late UI responses, duplicate submission and success-versus-refresh-error semantics.
One review finding was corrected: Reset must clear unsubmitted filter drafts even
when URL filters were already empty; added a meaningful frontend regression case.

Executed Maven verify:119 tests,0 failures/errors/skips, Spotless/ArchUnit/JAR pass;
npm ci and check: lint/96 tests/build pass; Compose config/build/health; actual 8080
Edge/API/PostgreSQL flow 9 check groups plus read-only UC-01/UC-02 regression smoke.
The initial local Admin credential mismatch was resolved by the owner updating the
ignored environment file; no password reset. A temporary isolated review stack also
passed and was stopped with volumes retained. Seven final 8080 screenshots were
visually reviewed. No secrets, test credentials or raw private logs were committed.

Rejected unrelated changes: account creation/deletion/role editing, new approval
workflow, global styling/layout changes, dependency upgrades, migration rewrites and
credential resets. No other-owner business module edited. Human implementation
review/hosted CI/commit/push/PR/merge and full academic alignment remain pending.
See [actual evidence](uc08-manage-users-verification.md).

Final review refinement: actor-first existing approval locks could interact with
ascending UC-08 locks. Added management-only NOWAIT acquisition and service-level
409 translation plus a real PostgreSQL contention/rollback/approval regression.
Moved the exception translation out of the controller after ArchUnit caught the
initial placement; no architecture test was relaxed. Final verification 119 tests
passes, including 15 UC-08 tests. Added scoped long-name wrapping and verified a
200-character response-only layout stress case without changing stored data.
Final frontend remains 96 tests/lint/build passing; final 8080 browser 9 groups and
read-only UC-01/UC-02 regression smoke pass. Seven real-response screenshots retained.

## Final review and acceptance preparation

On2026-11-27 the owner accepted the implementation evidence for the next review stage
and requested actual-source final review, explicitly accepting the scoped NOWAIT
approach. Read all tracked/untracked UC-08 source/tests/docs and compatibility code.
No actionable UC-08 defect was found; application source/tests/images were preserved.
Fresh origin/main still equals approved baseline1caa6cd. Focused PostgreSQL/Manager
approval/ArchUnit run passed22 tests with no failures/errors/skips; prior full119 and
frontend96 logs were checked rather than claimed as newly rerun suites.
Compose/config/health and read-only synthetic-account/state checks passed. Added
only a final review/manual-acceptance/commit-scope record and this log entry; no
staging/commit/push/PR/merge, runtime mutation or new screenshot. Other-member review,
hosted CI and merge are still pending; no Cuong acceptance inferred. See
[final review](uc08-final-review.md).

## Enhancement assistance - 2026-12-07

Sources: current owner attachment a8382771, explicit V16/shared-contract/provider
approvals, repository instructions/assignment/Git/design rules, current UC08/UC01
contracts/source/tests/evidence and downstream owned schema. Existing branch safely
fast-forwarded after fresh fetch; no new branch/worktree/publication.

AI-assisted edits cover the approved ten functions, exact read-only dependency
provider DAOs/adapters, V16, meaningful identity/UI tests and English plan/requirements/
API/trace/task/verification records. The owner approved scope and coordination before
dependent edits/SQL; Cuong has not reviewed generated code. No review is invented.

Reviewed/accepted: existing Single Role/version/session/Manager workflow and UI
primitives, mandatory reason/version, current actor/target locks, immutable safe
audit snapshots, conservative dependency protection, nullable real login telemetry.
Rejected: downstream writer changes, new auth/session architecture, invented historic
login/activity, applied SQL edits, dependency upgrades and Git publication. Corrected
an N+1 mapper finding and request-specific asynchronous UI-test race. Deployment
checks caught path-spelling/list-order differences, safely restored old app images,
then verified semantic mount/key equality before completing the unchanged V16 rollout.

Actual validation:313 backend tests/Spotless/architecture/package/JaCoCo;249 frontend
tests/lint/build/npm ci;Compose;restored V15->V16;91 clone API+17 race/restart checks;
89 canonical smoke checks;real browser/responsive/canonical UI and original-row/hash
preservation. See the current verification and machine-readable evidence. npm's six
existing vulnerabilities and Vite chunk warning remain. Hosted CI/Cuong approval/
authenticated open-PR review/academic alignment/authorized merge are not observed.
