# UC03 manual publication package

No files have been staged and no commit/push/PR/merge/branch action has been taken.
Current verdict: S5 VERIFIED — INTEGRATION GATES REMAIN. Owner accepted S1-S4;
Cuong review, hosted CI, security disposition and combined integration remain pending.
Use [the exact allowlist/exclusions](uc03-publication-inventory.md); do not git add .
or include ignored work/archive/merge-preview files. Refresh actual heads/diff before
manual publication: current UC03 base cd67229 is0 ahead/9 behind latest main e409830.

Suggested English commit message:

```text
feat(training): implement UC03 training program management
```

English PR title:

```text
UC03: Manage training programs with scoped assignments and versioned editing
```

The description below follows .github/pull_request_template.md. All paths in the draft body are relative to
the repository root. It is draft text only, not an opened PR or requested external
message; the owner must explicitly request Cuong's review when publishing.

---

## Assigned UC and responsibility

- UC-03 Manage Training Programs; FR03, BR01/02 provider responsibilities, NFR01/02.
- UC03-P/I IN_REVIEW; UC03-V IN_PROGRESS. Plan: `.agent/plans/uc03-manage-training-programs-plan.md`.
- Responsible member: Vo Nguyen Ngoc Bich. Required other-member reviewer: Tran Nguyen Minh Cuong (approval pending).
- Sources: approved UC03 report p11, conceptual Class p18, owner-approved D01-D06/C01-C06/A-E working adaptation. Full external Class/Sequence alignment remains open.

## Implemented functionality and changed scope

- Managers and assigned Trainers can create, list, inspect and edit real training programs with existing Skills and eligible Baristas. Edits require the loaded version, preserve association identities/history and reject stale writes with409 while retaining the UI draft.
- Baristas see current self-only assigned programs and Details. New/reactivated enrollments create atomic recipient-only notices; removals retire logically and protected associations cannot be discarded. Creator remains immutable; current Trainer assignment controls scope.
- Shared Create/Edit form, eligible selectors, deterministic Back/Cancel, authoritative Details, one-time success messages and explicit conflict reload replace training fixtures. Tasks/delete/status/scoring remain excluded.
- Frontend/backend training, Bich-owned Identity/Competency public provider additions, narrow shared security/router/navigation/Back changes and tests/docs/evidence are included. No Cuong business implementation or UC01 Slice3 session source is changed.
- Owner manually accepted all S1-S4 business/foundation/UI/runtime and validation/concurrent-editing checks. UC03 is not DONE.

## Shared files, contracts and migrations

- Shared changes: SecurityConfig training matchers, app routes/navigation/WorkspaceLayout/Back and bounded UC03-only LoginPage/ProtectedRoute return paths. POM/package/lock/application/global CSS/API transport/Compose unchanged.
- C01-C06/A-E agreements and V10 reservation were confirmed by the owner on2026-12-01; Identity/Competency expose immutable DTO/public catalog boundaries. Mandatory transactions and sorted identity -> fresh program -> Skill locking protect writes. No cross-module DAO/entity access.
- No cross-owner business-module edit; Cuong's consumer code remains outside this diff. Actual consumer integration is not certified by provider tests.
- Immutable new UC03 V10__training_programs.sql, Bich author, checksum-1714113546; existing V1-V9 source/shared history unchanged. Latest main e409830 already merges UC05 V11 via PR5; this standalone branch/DB has not integrated/applied it. Reviewed V10->V11 rollout and real combined checks remain mandatory, especially for environments already atV11. No out-of-order/repair/reset/history rewrite.
- Five unrelated blocked-Task-A UC01 documents were recoverably archived/excluded. Memory-only authentication still requires manual sign-in after reload; general session restoration/server logout remain separate coordination work.

## Verification and evidence

- Java17 `.\mvnw.cmd --batch-mode spotless:apply verify`:222 tests,0 failures/errors/skips; Spotless/architecture/JaCoCo pass. `npm ci` and `VITEST_MAX_WORKERS=2 npm run check`: lint,185 tests and production build pass. Compose config and diff checks pass.
-14 actual standalone8080 Create/Read/Edit/concurrency/role/privacy/notice acceptance groups pass. Real PostgreSQL tests cover reference protection, stable IDs, retirement/reactivation, NOWAIT and atomic rollback. Protection UI hints and one destination GET500 are explicitly controlled previews, not integrated consumer evidence.
- All entry business/history row hashes, PostgreSQL container/volume and V1-V10 history/checksums preserved. No S5 runtime rebuild/deploy or database reset. Source/test baselines remain intact.
- `.agent/reports/uc03-s5-verification.md`, `docs/api/uc03-manage-training-programs.md`, `docs/traceability/uc03-manage-training-programs.md`, `.agent/reports/evidence/uc03-s5-verification.json`, `.agent/reports/uc03-publication-inventory.md`.
- Known gates: branch0 ahead/9 behind main; three conflicting shared files in read-only preview; candidate copies are not integrated/compiled/tested. Actual UC04/05 integration, external academic alignment, hosted CI and Cuong approval remain pending.
- Security debt: full npm audit exits1 with6 findings (4 moderate/1 high/1 critical); production audit exits1 with2 (1 moderate/1 high). No dependency remediation or blanket security clearance. `.agent/reports/uc03-s5-security-review.md`.

## Review and completion checklist

- [x] Correct UC and responsible member; complete vertical ownership respected.
- [x] Approved implementation plan and UC main/alternate/exception scope followed.
- [x] Changed modules declared; no unrelated UC/module changes.
- [x] Shared-file scope coordinated by recorded owner confirmation; no cross-owner business edits.
- [x] API/DTO provider-consumer impacts documented/agreed before dependent implementation; actual consumer acceptance pending.
- [ ] Migration numbering/local immutable history verified; target-environment applied-history/integrated rollout still requires review.
- [x] Relevant local success, exception, boundary and authorization tests pass.
- [ ] Applicable hosted CI passes; not observed in this task.
- [x] API/design/traceability and verification evidence updated.
- [x] Screenshots included; publication content scanned for secrets/private runtime artifacts.
- [ ] Other team member explicitly approves; Cuong approval pending.
- [ ] Reviewed merge and every official DoD gate complete; UC03 is not DONE.
