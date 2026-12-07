# Training module

EN01–EN09 extend the existing aggregate, locking, authorization and notification
implementation. Lifecycle, UTC dates/deadlines, private theory materials/PDFs,
new-Draft duplication, scoped selectors/queries and distinct assessment-completion
progress use the existing identity/competency facades and Training-owned progress
ports implemented by Practice/Assessment. Every new evidence submission requires
ACTIVE self participation; valid prior evidence remains assessable after closure.
Legacy records stay unassigned. No scoring/analytics/certification engine is added.

Current contracts and ownership authorization:
[API](../../../../../../../../docs/api/uc03-manage-training-programs.md),
[plan](../../../../../../../../.agent/plans/uc03-manage-training-programs-plan.md).

Earlier implementation notes follow as historical context.

# Training module

Owner: Vo Nguyen Ngoc Bich (UC-03); required other-member PR reviewer:
Tran Nguyen Minh Cuong. S1 implements PostgreSQL V10 foundation, aggregate/association
invariants, safe provider contracts, internal transactional scope/reference guards
and real database/provider tests. Owner-authorized S2 adds POST create, two narrow
assignment-option GET endpoints, a real one-page Create form, atomic initial
assignment notices and real isolated V10 acceptance. Owner-authorized S3 adds scoped management List/Details,
self-only Barista programs/Details and recipient notice reads, with read-only
REPEATABLE_READ snapshots and bounded public display-reference batches. Reads never
invoke submission/assessment write guards. Owner9e54a2ee authorizes S4 Edit: narrow
versioned PUT, differential stable-ID associations, protected history and atomic
activation notices. Edit reuses the existing fresh identity/program/Skill lock order.
S4 needs no migration. DELETE/status remain deferred. Owner b081280a accepted S1-S4
and authorized S5 standalone verification/manual PR preparation; see the S5 report.

Team coordination confirmed by the project owner on 2026-12-01.
Training consumes only Identity/Competency public facades and immutable DTOs; no
cross-module persistence imports. Stable enrollment/Skill links and per-activation
notices preserve history. Actual UC-04/05 consumer integration remains pending.
See docs/api/uc03-manage-training-programs.md and the existing plan/trace/S1/S2/S3 evidence.

Foundation refactoring (2026-12-03): selectors reuse TrainingPage<AssignmentOption>;
AssignmentOptions was redundant and removed. Identity/competency provider mappings
are consolidated inside their owning modules; no DAO crosses the Training boundary.
The project owner manually tested S3 and confirmed satisfactory functionality.
UC03 keeps unchanged V10; UC05 reallocation to V11 remains Cuong's responsibility.
See the refactoring verification report for current checks and remaining gates.
