# UC-02 local verification

Date: 2026-11-26 (Asia/Saigon).
Owner: Vo Nguyen Ngoc Bich. Other-member reviewer: Tran Nguyen Minh Cuong, pending.
Branch: feature/uc02-competency-models. Base: fetched origin/main408ba08.
The branch, local main and origin/main were identical before implementation.
No commit, push, PR, main merge, reset or pre-existing file discard was performed.

Sources: owner UC-02 attachment; FR-02; report pages 9-10 (text inspected using
bundled PDF dependencies), embedded Class Diagram page18 (visually inspected),
BR-03 and UI_DESIGN_SYSTEM. Full external Class/Sequence sources remain unavailable.
[Plan](../plans/uc02-competency-models-plan.md),
[API](../../docs/api/uc02-competency-models.md),
[trace](../../docs/traceability/uc02-competency-models.md).

## Delivered scope

Real group list/create/update, skill list/create/update/delete, ordered dynamic
criteria, two scoring scales, stable criterion IDs, atomic persistence, optimistic
request versions and row locks. Trainer and Manager management access; Barista,
Admin and anonymous denial through existing UC-01 security plus facade/UI checks.
The two-column page uses the existing workspace shell, colors and UI primitives,
stacks on mobile, expands criteria inline and preserves selection after operations.
Loading, empty, error, success, required-field and submission-pending states work.

V8 adds three indexed relational tables with restrictive FKs/checks and no seed data.
V1-V7 checksums and existing identity data are preserved. No business module outside
competency is implemented. Shared changes are the narrow server permission rule,
competency route, its navigation label and its accurate page-specific footer.
No dependency, global CSS token, auth behavior or other dashboard was changed.
See [complete changed-file inventory](uc02-competency-models-changes.md).

## Automated checks

| Command/check | Observed result | Integration boundary / evidence |
|---|---|---|
| git fetch origin; compare HEAD/main/origin/main | All408ba08 before edits | Fetch initially required filesystem escalation; succeeded without a branch merge |
| npm ci | Passed | Lockfile unchanged; npm reported 3 existing moderate audit findings, no dependency upgrade performed |
| npm run check | Passed: lint, 81 tests, production build | 68 existing +13 competency tests; actual log work/uc02-frontend-final.log |
| Maven spotless:apply verify, Java17 | BUILD SUCCESS: 104 tests, 0 failures/errors/skips; Spotless, ArchUnit and JAR build passed | 88 existing +16 competency tests; backend/target/uc02-verify-final.log; Testcontainers PostgreSQL17 |
| docker compose config --quiet | Passed | Existing ignored local environment; no values/secrets recorded |
| docker compose up -d --build backend frontend gateway | Passed | Existing PostgreSQL/avatar volumes retained |
| GET localhost8080/api/health | UP | Real gateway/backend/PostgreSQL |
| Flyway live history | V1-V8 success=true | Forward application onto existing V7 database; no repair/clean/reset |
| Edge headless browser smoke | Passed, 10 checks | Real gateway/UI/APIs/PostgreSQL; desktop1440x1000, mobile390x844 |
| git diff --check | Passed during review | Final source/doc scope review recorded below |

The original test iterations exposed a derived-query ambiguity, a controller-layer
dependency violation, and a migration-test comparison that included Flyway's
unversioned SCHEMA bookkeeping row. These were corrected without relaxing product
constraints or changing immutable migrations. Anonymous unsafe requests without CSRF
retain UC-01's rejection behavior; role-denial tests supply valid CSRF to independently
exercise authentication for anonymous writes.

Competency integration tests cover Trainer/Manager CRUD, all-operation role denial,
revoked identity, group/skill/criterion/scale/length validation, missing parent/version,
malformed requests, foreign/duplicate criterion IDs, stable-ID/order persistence,
stale updates/deletes, concurrent stale writers, restrictive FK rollback, protected
snapshot/edit/delete behavior, mandatory transaction and consumer rollback, protection
versus concurrent deletion, database parent/scale checks and V7-to-V8 data/checksum
preservation. Consumer fixtures exist only in disposable Testcontainers databases.
The existing UC-01 tests remain enabled and unchanged.

## Browser evidence

The smoke test created one synthetic review Trainer through the real registration/
onboarding flow and actual review models through UC-02. Two groups and four skills
(Espresso Preparation: Dosing/Grinding/Extraction; Milk & Latte Art: Microfoam) remain
available locally for review. A temporary skill was created and deleted. No migration
seed, production mock data source, fake assessment or direct database fixture was used.
Generated review credentials stay only in ignored work/uc02 and are not deliverables.

Observed: real Trainer login/navigation; group required-name validation; initial
input focus; Escape/opener restoration; create/update criteria; delete cancel/confirm
with safe initial focus; sidebar counts; inline criteria; desktop1:2 columns;
Tab/Shift+Tab wrapping inside the native modal; mobile Save reachable by scrolling;
database persistence after full refresh and reauthentication; mobile drawer and
stacked panels without horizontal overflow; dynamic-criteria modal; simulated
network failure shows an actionable error and preserves input; no uncaught page errors.
The network-failure case aborts only that browser request; all successful CRUD uses
real APIs and PostgreSQL. Manager browser acceptance was not separately exercised;
Manager API CRUD and frontend access are automated-test evidence.

- [Desktop models](evidence/uc02-desktop.png)
- [Mobile models](evidence/uc02-mobile.png)
- [Desktop skill dialog](evidence/uc02-skill-dialog-desktop.png)
- [Mobile skill dialog](evidence/uc02-skill-dialog-mobile.png)

## Run and manually verify

Use the existing ignored .env and signing-key files. Do not reset volumes.
From the repository root:

```powershell
docker compose config --quiet
docker compose up -d --build
Invoke-RestMethod http://localhost:8080/api/health
```

Open http://localhost:8080. Sign in with a completed Trainer or approved Manager,
then choose Competency Models. A new account can choose Trainer through the existing
UC-01 onboarding. Manager access still requires existing Admin approval.

1. Create a group with name/description, then edit it. Check the blank-name error.
2. Add a skill with either1-5 or0-100 and at least one named criterion. Add/remove
   criterion rows; the last row cannot be removed. Save and expand its criteria.
3. Edit a skill/criterion and confirm selection/counts remain correct.
4. Cancel deletion, then confirm an unused skill's deletion.
5. Refresh the browser. UC-01 deliberately keeps login only in memory; sign in again.
   Models must still be present. Check a mobile viewport and keyboard focus in dialogs.
6. Confirm Barista/Admin have no management navigation and protected APIs deny them.
7. Use the real PostgreSQL automated provider tests for assessed-skill protection until
   UC-05 exists. There is deliberately no HTTP switch to mark/unmark assessment use.

To rerun checks: backend mvnw.cmd --batch-mode verify with Java17 and Docker;
frontend npm ci then npm run check. A stale-version conflict requires closing the
form and reloading the latest model before editing again.

## Remaining gates and integration risks

The UC-05 writer does not exist. It must call CompetencyAssessmentCatalog inside
the same assessment transaction and retain restrictive skill/criterion FKs.
The provider and test-only consumer are verified; real assessment/history integration
is not claimed. The protection flag is conservative: all edits are blocked after use.
No archive/version/unprotect workflow is added.

No approved BR-03 numeric weights/normalization/rounding/targets exist. None is
invented. The conceptual maxScore follows the chosen scale's upper bound; future
scoring contracts require review. UC-03 must retain restrictive training references.
Full external diagram alignment, other-member review, hosted CI and an authorized
PR/merge remain pending. Task statuses stay IN_REVIEW/IN_PROGRESS; whole UC is not DONE.

Final source review: shared integration diffs remain limited to UC-02 routing,
permission and presentation metadata. No immutable migration, identity source,
other-owner business module, dependency manifest/lockfile, secret, build output or
runtime account file is included. New text files and relative documentation/image
links were checked alongside the tracked diff; screenshots are intentional evidence.

Recommended commit message:
`feat(competency): implement UC-02 competency model management`

