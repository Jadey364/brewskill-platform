# BrewSkill — Official Team Assignments

## AI Learning Resources V18 allocation — 2026-12-17

The owner explicitly reserves `V18__ai_learning_resources.sql` for the UC-03
learning resource extension and confirms the scoped shared edits. Freshly fetched
main `9bc2307` and available local and remote refs contain V1–V17. Bích owns the
vertical slice. Cường reviews shared configuration, integration and migrations.
See the [feature plan](../.agent/plans/ai-learning-resources-plan.md).

## User identification exception and V17 allocation — 2026-12-08

The owner explicitly permits one cross-UC identification refinement on existing
feature/uc08-manage-users, preserving UC08/UC03/V16 and forbidding new branches,
worktrees or separate patches. This is not a permanent Git workflow change.
The owner allocates V17 for missing Google usernames and approved additive Identity/
Training/Manager read contracts, scoped shared display and tests. Bich authors;
Cuong review remains required. No UC04–07/infrastructure edits, dependency or scoring
change is authorized. V1–V16 and existing identities/data stay intact.
[File scope and evidence](../.agent/plans/user-identification-plan.md).

## UC08 enhancement allocation - 2026-12-07 (current)

The owner explicitly approves V16__user_administration.sql before SQL creation:
nullable actual last-login time and append-only administrative audit. Fresh fetch
main is 8f0217c; all inspected local/fetched refs contain no V16+; authenticated
unfetched open PRs remain unverified. Preserve V1-V15 byte-for-byte.

The owner also approves UC08 shared contracts in identity, users UI and narrow
SecurityConfig/routes/navigation, plus read-only dependency providers (DAO query,
facade and tests) in training/practice/assessment/certification. Providers reject
unsafe role changes under the identity lock; no downstream business/data rewrite.
Authority: explicit owner replies in the current UC08 chat. Bich owns UC08; Cuong
remains required reviewer. This approval is not Cuong review, CI or merge approval.
See the [current plan](../.agent/plans/uc08-manage-users-plan.md).

## PR7 integration — 2026-12-07 (current)

Owner approves the integration from09ba50e into latest main
`41b2dd967bcbce61e5ce41ca787b843c69114c9e` (PR7 secure Practice media/Drafts/History
and Trainer media review). The feature branch was advanced by verified fast-forward
without a new commit, stash/reset or working-file overwrite; all unpublished UC03
EN01–EN09 work is preserved. No commit/push/PR/remote modification is authorized.

The owner supersedes the earlier reservation: V14 Practice stays byte-exact with
checksum-334316823; V15 Training is reserved after a fresh origin/all-ref check and
uses checksum438649592. The immutable applied Training14 (checksum786730326) is
archived outside Flyway locations. New isolated review8096 uses a verified V13 clone
and separate DB/avatar/Practice-media/Training-PDF volumes. Canonical8080 and old
review8094 remain intact. No repair/out-of-order/reset/schema-history edit.

Practice/Assessment integration retains upstream managed-media/Draft/History behavior
and all approved ACTIVE/self-enrollment/Skill/Trainer/reference checks. Drafts do not
count as submitted progress; final submit rechecks scope under the existing shared
locks. Legacy submitted evidence stays unassigned/assessable; valid scoped evidence
remains assessable after closure. No scoring/criteria/analytics/certification change,
automatic certificate or programme status change is introduced. Full UC06 is not in
this merged PR; its unmerged branch is not imported.

Local verification:306 backend tests,241 frontend tests,311 main API checks plus78
extended checks, real PDF browser upload/download byte match, managed JPEG→Draft→MP4
→Submit→Trainer Assessment→100% progress. Source/contracts/shared configuration and
migrations still require Cuong review; hosted CI/merge gates remain open. UC03 remains
IN_REVIEW. [Current plan](../.agent/plans/uc03-manage-training-programs-plan.md) and
[verification](../.agent/reports/uc03-enhancements-verification.md) contain the evidence and limits.
Earlier dated09ba50e/V14 Training records below are historical snapshots.

## UC03 enhancement allocation — 2026-12-06

On 2026-12-07 the owner explicitly approves the intentional UC04 write-contract
change: programId and ACTIVE self participation are mandatory for all new
submissions/resubmissions; persisted legacy evidence stays unassigned/assessable.
This covers the Practice DTO/service/page, consumers, regression tests and related
contracts/rules/traceability, without changing scoring or certification behavior.

The owner explicitly reserves V14__training_enhancements.sql after a fresh fetch:
main eb34ff7 contains V1–V12; UC02 separately owns immutable V13; every available
local/fetched ref has no V14+. The exact committed UC02 V13 SQL is carried forward
for contiguous fresh/retained upgrades, without merging UC02 business work.
The owner authorizes narrow Practice/Assessment contracts, participation persistence,
scope guards, progress readers and Practice navigation, plus private Training PDF
storage/configuration/volume. Scoring/analytics/certification remain unchanged.
See [file-level scope and policy](../.agent/plans/uc03-manage-training-programs-plan.md).
Bich remains UC03 owner; Cuong owns UC04/05 and required cross-member review.
Owner authorization does not claim Cuong review, hosted CI or a merged PR.

## UC02 enhancement allocation - 2026-12-05

The owner explicitly reserves V13__competency_workspace.sql before SQL creation
and authorizes batch read-only dependency facades in training, practice and
assessment for UC02 E02/E03/E04. Exact file scope and compatibility/privacy limits:
[enhancement plan](../.agent/plans/uc02-enhancement-plan.md). Bich owns UC02;
Cuong retains practice/assessment ownership and required other-member review.
Fresh fetched main eb34ff7 contains V1-V12; all available fetched remote refs have
no V13+ migration. Authenticated open PRs remain unverified (gh unavailable).
Owner authorization is not Cuong approval; applied V1-V12 remain immutable.

## UC01 migration allocation and shared authorization — 2026-12-04

The owner approved the concrete UC01 account-enhancement shared-file/contracts plan
and explicitly directed using V12 before SQL creation in this chat. Bich owns
V12__account_security.sql (refresh families, optional verified email/OTP/reset state).
Latest fetched main921c55f contains V1-V11; available remote branches have no V12+
SQL. Open PRs remain unverified (gh absent; unauthenticated API404). Owner allocation
supersedes the historical candidate-only V12 notes below, not applied-history safety:
once shared/applied, V12 cannot be renumbered/rewritten to resolve a later collision.
The owner also explicitly authorized Mailpit in existing brewskill, loopback8025 and
internal-only SMTP, plus scoped auth/mail environment forwarding. No other Cuong
business or infrastructure work is authorized. Required Cuong review remains pending.
[Approved plan](../.agent/plans/uc01-account-enhancement-plan.md),
[current evidence](../.agent/reports/uc01-account-enhancement-verification.md).

## Original allocation and historical coordination ledger

Effective 2026-11-04, from the project owner's explicit two-member allocation.
This document is the source of truth for responsibility and review coordination.
The [requirements](requirements/README.md) and [approved UC catalogue](requirements/use-cases/README.md)
remain the source of product scope; ownership does not change requirements or prove implementation.

## Team and complete use-case allocation

| Member | Official name | Responsibility area | Default PR reviewer |
|---|---|---|---|
| Member 1 / Bích | Võ Nguyễn Ngọc Bích | Account & Training Management | Trần Nguyễn Minh Cường |
| Member 2 / Cường | Trần Nguyễn Minh Cường | Practice, Assessment & Competency Outcomes | Võ Nguyễn Ngọc Bích |

| UC | Approved use-case name | Primary owner | Backend module | Frontend feature | Delivery scope |
|---|---|---|---|---|---|
| UC-01 | Authenticate User | Võ Nguyễn Ngọc Bích | `identity` | `auth` | Complete vertical slice |
| UC-02 | Manage Competency Models | Võ Nguyễn Ngọc Bích | `competency` | `competency` | Complete vertical slice |
| UC-03 | Manage Training Programs | Võ Nguyễn Ngọc Bích | `training` | `training` | Complete vertical slice |
| UC-04 | Submit Practice Evidence | Trần Nguyễn Minh Cường | `practice` | `practice` | Complete vertical slice |
| UC-05 | Assess Performance | Trần Nguyễn Minh Cường | `assessment` | `assessment` | Complete vertical slice |
| UC-06 | View Competency Analytics | Trần Nguyễn Minh Cường | `analytics, recommendation` | `analytics, recommendation` | Complete vertical slice |
| UC-07 | Manage Certifications | Trần Nguyễn Minh Cường | `certification` | `certification` | Complete vertical slice |
| UC-08 | Manage Users | Võ Nguyễn Ngọc Bích | `identity` | `users` | Complete vertical slice |

Each UC has exactly one primary owner. That owner delivers **frontend, backend,
database changes, unit tests, relevant integration tests, API/design documentation,
traceability and verification evidence**. Frontend and backend are not divided between
members. The other member reviews the PR. Full UC acceptance remains pending;
the existing technical/UI foundation does not implement them. Current implementation
status is maintained in TASKS; UC-01 Slice 1 subsequently entered owner review.

UC-08 stays in `identity`; no separate backend users module is required.
Recommendations support UC-06 and belong to Cường in both existing `recommendation`
directories. There is no UC-09 unless a new requirement is formally approved.

## Module ownership matrix

Backend base: `backend/src/main/java/edu/hcmute/brewskill/`.
Frontend feature base: `frontend/src/features/`.

| Backend module | Primary owner | UC | Frontend feature(s), same owner |
|---|---|---|---|
| `identity` | Võ Nguyễn Ngọc Bích | UC-01, UC-08 | `auth`, `users` |
| `competency` | Võ Nguyễn Ngọc Bích | UC-02 | `competency` |
| `training` | Võ Nguyễn Ngọc Bích | UC-03 | `training` |
| `practice` | Trần Nguyễn Minh Cường | UC-04 | `practice` |
| `assessment` | Trần Nguyễn Minh Cường | UC-05 | `assessment` |
| `analytics` | Trần Nguyễn Minh Cường | UC-06 | `analytics` |
| `recommendation` | Trần Nguyễn Minh Cường | UC-06 support | `recommendation` |
| `certification` | Trần Nguyễn Minh Cường | UC-07 | `certification` |
| `common` technical infrastructure | Coordinated changes; identify one responsible author per plan | Shared | Shared contracts/transport as below |

Module-specific tests and schema changes follow the assigned UC owner, including when
test files are outside the module's source directory. Ownership is forward delivery
accountability; it does not retroactively attribute authorship of the existing scaffold.

## Shared infrastructure and files

| Area / actual paths | Primary responsibility | Coordination and review |
|---|---|---|
| Global frontend layouts, router, navigation: `frontend/src/app/layouts/`, `app/router/`, `app/routes.jsx`, `app/NotFound.jsx`, `frontend/src/main.jsx` | Bích | Cường reviews shared impacts; no business routes added without the UC plan |
| Design tokens, typography, spacing, global CSS: `frontend/src/styles/`; shared UI/brand: `frontend/src/components/`; public-facing shell/assets: `app/layouts/PublicLayout.jsx`, `frontend/public/` | Bích | Use the approved [Design System](design/UI_DESIGN_SYSTEM.md); explicit approval for changes to its conventions |
| Reusable frontend UI hooks/utils | Bích | Coordinate any effect on Cường's features and tests |
| Authentication/security configuration, including `common/config/SecurityConfig.java`; user-role management in `identity` | Bích | Cường reviews evidence-access/integration impacts; current deny-by-default baseline stays until approved implementation |
| Shared file storage and media upload infrastructure | Cường | Agree identity, enrollment, Trainer scope and secure media contracts with Bích first; concrete storage design/path pending |
| `backend/Dockerfile`, `frontend/Dockerfile`, Docker ignores, `docker-compose.yml`, `deployment/nginx/`, deployment/environment scripts | Cường | Other-member review; coordinate credential/security or port changes |
| `.github/workflows/`, CI/CD and integration-test infrastructure, shared test setup | Cường | Bích reviews; configured CI is distinct from observed hosted execution or CD deployment |
| Requirement indices, task assignments, agent workflow/templates, this document, Git workflow and PR template | Bích | UC owners maintain their own detail/evidence; other member reviews shared coordination changes |
| UC verification, tests and implementation evidence | Assigned UC owner | Other member reviews results; Cường coordinates integration infrastructure |
| `backend/pom.xml`, `frontend/package.json` and lockfile, `backend/src/main/resources/application.yml` | Coordinated: affected UC owner is responsible author | Agree scope with the other member before editing; explicit PR review; no unrequested dependency/config churn |
| Application router, shared API clients in `frontend/src/shared/api/`, global CSS and technical `common` contracts | Coordinated; Bích maintains router/CSS, contract author named in plan | Consumer impact and compatibility agreed before change; preserve DTO boundaries |
| `backend/src/main/resources/db/migration/` | Assigned UC owner writes the migration | Both coordinate numbering/schema impacts; applied/shared history is immutable |
| `.github/CODEOWNERS` and review policy | Coordinated; Bích maintains confirmed identity mapping | Both verify handles/access; neither author self-approves their PR |

Ownership never grants permission for unreviewed breaking changes. Never edit the
other member's business module without explicit authorization from that member or
the project owner. Record authorization and affected paths in the plan/PR. Agree
cross-module changes before coding; request explicit review by the other member.
Prefer a separate owner-authored provider PR when a consumer needs a contract change.
Keep unrelated module changes out of a UC PR, including another UC owned by the same person.

## Cross-module contract register

These are **contract topics to agree**, not approved endpoints, Java methods, DTO
schemas or database mappings. None is invented or implemented by this document.
Bích provides the identity/competency/training contracts; Cường reviews and consumes
them through stable service interfaces/facades or explicit read-only access contracts.

| Topic provided by Bích | Provider boundary | Consumer(s) owned by Cường | Required agreement before dependent implementation |
|---|---|---|---|
| User identity and authentication context | identity / UC-01, UC-08 | practice, assessment, analytics, certification | Principal identity, active/locked status, account bootstrap, failure semantics |
| Roles and permissions | identity / UC-01, UC-08 | All protected consumer operations | Role selection/multiple-role behavior; who may access which data |
| Trainer assignment scope | training with identity context / UC-03 | evidence access and assessment / UC-04, UC-05 | Authoritative Trainer-to-Barista/program scope and change timing; BR-02 |
| Training program information and Barista enrollment | training / UC-03 | practice and outcomes | Enrollment and program-state rules; BR-01; transaction/consistency boundaries |
| Competency groups and skills | competency / UC-02 | practice, assessment, analytics, certification | Stable identifiers, hierarchy, lifecycle and referenced design version |
| Assessment criteria, scoring scales and configured weights | competency / UC-02 | assessment calculations, gap analysis and eligibility | Approved scale/weight semantics, historical consistency and validation; BR-03 |
| Target thresholds and competency links | competency/training, exact ownership aligned in design | analytics/recommendation and certification / UC-06, UC-07 | Approved source/version of targets; no invented values or eligibility policy |

**BR-01:** Baristas may submit evidence only for programs in which they are enrolled.
**BR-02:** Trainers may assess only Baristas within their assigned training scope.
**BR-03:** Scores follow Competency Group → Skill → Assessment Criteria and approved
configured weights. These requirements are not accepted merely because mocks pass.

Both members record source requirement/diagram, provider and consumer owner, approved
DTO/API contract, validation/failure behavior, authorization scope, compatibility,
tests and review decision in the feature plan and API documentation before dependent
code. Read-only contracts do not grant unrestricted access. No direct cross-module
DAO/entity/ServiceImpl access. Controllers use public service interfaces/facades.
Consumers must handle denied access and stale/missing context according to the approved design.

Cường may prepare UC-04/UC-05 against **agreed contracts with mocked dependencies**
while upstream features are developed. Record the mock assumptions; replace them
with real integration evidence before UC acceptance. A mock does not satisfy BR-01/02/03.

## Integration and migration rules

1. Use one feature branch per UC and a PR to integrate into `main`; follow
   [Git workflow](development/GIT_WORKFLOW.md) and the [PR template](../.github/pull_request_template.md).
2. Plan paths, ownership and shared contracts before implementation. Owner permission
   for a cross-module edit and PR review are separate requirements; neither replaces the other.
3. The other team member reviews every UC PR. Re-review affected changes after conflict
   resolution. Passing applicable CI and resolved blocking findings are required before merge.
4. Feature owners write their own unit/integration tests and evidence. Cường maintains
   shared integration infrastructure; this is not a transfer of all test responsibility.
5. Each migration author follows their UC assignment. Coordinate version reservations
   with both members using the ledger below before writing a migration. Recheck latest
   `main` and open PRs before merge; UC numbers are not Flyway version numbers.
6. Never alter, renumber or remove a migration applied to a shared environment. Correct
   it with a new forward migration. Renumbering an unshared/unapplied draft requires
   both members' agreement. Do not reset shared databases to resolve conflicts.
7. This documentation task does not create branches, PRs, remotes, commits, schema or deployment changes.

Migration ledger update, 2026-11-24: the owner explicitly waived pre-coding cross-member
contract/shared-file approval and migration reservations for the current UC-01 task.
This does not reallocate ownership or authorize other-member business edits. See the
[authorization and implementation plan](../.agent/plans/uc01-authentication-plan.md).

| Version | Scope / accountable owner | Provenance and purpose | Applied/shared evidence |
|---|---|---|---|
| V1 create identity | Historical artifact; original author unverified | Recovered unchanged from running JAR, checksum -1798850963; users/user_roles/auth_grants | Existing brewskill database already applied it on 2026-11-05; recovery matches checksum |
| V2 secure identity access | UC-01 / Bich | Owner-authorized forward migration, ADMIN assignment and authorization version | Applied only in isolated Testcontainers/review stack during this task; existing brewskill remains V1; owner review pending |
| V3 email verification | UC-01 Slice 1.5 / Bich | Owner-approved public registration extension; separate email state, hash-only tokens and request budgets | Verified in PostgreSQL Testcontainers and applied to review stack; old brewskill remains V1 |
| V4 role onboarding | UC-01 workflow revision / Bich | Owner-authorized forward removal of verification-only schema; legacy defaults, onboarding contexts and audited Manager requests | Fresh/V3 upgrade tested; review application evidence in current report; old brewskill remains V1 |
| V5 optional email/remediation | UC-01 / Bich | Owner final single-role/resume decision; nullable email, operator audit preparation | Forward-only; see current single-role evidence |
| V6 single-role policy | UC-01 / Bich | Explicit conflict preflight, singleton role/default constraints and state invariants | Resolve conflicts only with owner authorization; see single-role evidence |
| V7 self-service profile | UC-01 / Bich | Owner0552e11f authorizes nullable legacy date/new-account timestamp and private avatar metadata; coordination waiver applies | Applied to brewskill8080, checksum -338196088; V1-V6 unchanged; Cuong review pending |

Never overwrite applied migrations. Other environments must verify their own
history and version collisions before upgrade; future coordination follows the active
owner instructions. See [Slice 1 verification](../.agent/reports/uc01-slice1-verification.md).

## Planned development phases

These phases describe order, not completion. [TASKS](../.agent/TASKS.md) records actual status.

| Phase | Bích | Cường | Integration gate |
|---|---|---|---|
| 1 — Foundation | Design system/shared layouts; authentication foundation; cross-module contract definitions | File storage foundation; Docker/Nginx; CI/CD; assessment scoring design | Review existing foundation evidence; agree missing design/contracts |
| 2 — Core features | UC-01 and UC-02 | Prepare UC-04/UC-05 using agreed contracts and mocked dependencies | Provider contract agreement; mocks explicitly identified |
| 3 — Main implementation | UC-08 then UC-03 | UC-04 then UC-05 | Real identity, enrollment, criteria and assignment authorization integration |
| 4 — Analytics/certification | Complete training workflows; review authorization and integration | UC-06, including recommendations; UC-07 | Approved scoring/targets and real assessment results |
| 5 — Integration/final testing | Cross-review, E2E/regression, diagrams/traceability and evidence | Cross-review, E2E/regression, diagrams/traceability and evidence | Reviewed/merged PRs and observed complete workflow evidence |

## Definition of Done per UC

A UC may be marked `DONE` only after its primary owner links evidence for every item:

- Approved main flow works; required alternate and exception flows are handled.
- Role, account-state, enrollment/assignment/ownership and privacy checks are enforced.
- Complete backend **and frontend** implementation exists for the approved scope.
- Required database changes are versioned, or a justified no-migration decision is recorded.
- Unit and relevant real integration tests pass; mock-only evidence is not final acceptance.
- API contracts and their provider/consumer agreement are documented.
- Sequence/Class-to-code traceability, test mapping and verification evidence are updated.
- Applicable CI passes; the other member approves and the PR is merged.
- No known blocking regression remains; screenshots/manual evidence are linked where applicable.

Use statuses `TODO`, `IN_PROGRESS`, `BLOCKED`, `IN_REVIEW`, `DONE`. `BLOCKED` needs a
specific dependency/decision and next action; lack of work started stays `TODO`.
`IN_REVIEW` is not `DONE`. A business UC's status does not inherit completed foundation tasks.

## Verified GitHub identity mapping and CODEOWNERS activation

| Member | GitHub username | Repository write access | Status |
|---|---|---|---|
| Võ Nguyễn Ngọc Bích | Not provided / unverified | Not verified | Pending member confirmation |
| Trần Nguyễn Minh Cường | Not provided / unverified | Not verified | Pending member confirmation |

Do not infer usernames from names, email, prior projects or commit activity.
[CODEOWNERS](../.github/CODEOWNERS) contains **comments only** until handles and access
are verified. Its commented path map records this allocation without invalid owners.
After an authorized repository setup, both members verify identity/access and review
activation. Broad shared patterns precede module/security overrides; last matching
patterns take precedence. CODEOWNERS ownership is not itself a mandatory cross-review
policy: configure required PR review/status checks separately when authorized and
available for the repository. With two members, explicitly request the other member's
review even when the PR author is the sole code owner for their module. Do not
activate an incompatible gate that would require the author to approve their own PR;
review required-code-owner eligibility against the two-member workflow first. Any
review-eligibility mapping still leaves primary implementation ownership in this matrix.
See [GitHub CODEOWNERS](https://docs.github.com/en/repositories/managing-your-repositorys-settings-and-features/customizing-your-repository/about-code-owners)
and [protected branches](https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-protected-branches/about-protected-branches).
No hosted enforcement or identity verification is claimed here.

## Existing alignment and review register

| Item | Observation / decision | Responsible follow-up |
|---|---|---|
| Allocation | No earlier BrewSkill official assignment was found; this explicit two-member allocation introduces no conflicting reassignment | Bích coordinates; both review |
| recommendation | Both backend/frontend directories already exist; now explicitly Cường-owned under UC-06 | Cường; Bích reviews provider inputs |
| Historical foundation evidence | Technical/UI foundation already exists; accountability now assigned without claiming either member authored it or that a UC is done | Both |
| Full Class/Sequence sources | Existing [design register](design/README.md) records inaccessible linked sources | Bích coordinates access; both review relevant flows |
| Roles/account provisioning | Existing report describes multi-role sessions while the conceptual image has one role attribute; initial account/temporary-password design needs alignment | Bích, reviewed by Cường |
| Draft evidence/assessment | Draft flows and the conceptual state list need alignment | Cường, reviewed by Bích |
| Scales, weights, thresholds and historical consistency | Existing design questions remain unresolved; no numeric policy is created here | Cường owns calculation/outcomes design; Bích owns competency/training provider contracts |
| Git/review infrastructure | Repository is locally initialized, with staged foundation and no authorized remote/PR history | Both coordinate future authorized setup; CODEOWNERS remains inactive |

No approved product, architecture, design-system, runtime-port or database decision
is overwritten. Backend/frontend code, dependencies and deployment architecture are unchanged.


## UC-03 V10 reservation - 2026-12-01

Team coordination confirmed by the project owner on 2026-12-01.
Authority: owner attachment 96700883-712e-4ce3-b5a1-cc1ada3c4413, final coordination
and S1 implementation instruction. Reserved version: V10; file
`V10__training_programs.sql`; author: Vo Nguyen Ngoc Bich; reviewer: Tran Nguyen
Minh Cuong. Scope: training_programs, training_program_skills,
training_program_enrollments, training_assignment_notices.

Reservation recorded before SQL creation after successful fresh fetch of origin/main
cd6722984701ec0e9d19811122d54d8dff85a517 and inventory of every available local and
fetched remote branch: highest version V9; no competing V10 file/reservation found.
Live history is successful V1-V8; V9 remains unapplied live. GitHub CLI is unavailable;
unauthenticated API access previously returned404, so open PR contents are not
verified and are not assumed absent. Recheck authenticated open PRs and coordinated
reservations before merge; any collision requires coordination, never changing an
applied migration. This reservation does not claim a direct Cuong message/signature,
GitHub review, live application or final PR approval. Tests use disposable databases.


V10 S1 verification: disposable PostgreSQL 17.11 fresh, V9->V10 and V8->V9->V10
upgrades pass with existing data and checksums preserved. V10 checksum -1714113546.
Final verification on 2026-12-02: all 149 backend tests pass, including 30 S1 tests. Existing live BrewSkill remains
V1-V8; no shared/live application, final consumer acceptance or PR review is claimed.


## UC-03 S3 migration coordination recheck - 2026-12-03

Fresh origin/main remains cd6722984701ec0e9d19811122d54d8dff85a517 (V1-V9 source).
Reserved UC03 V10__training_programs.sql remains unchanged and is applied only in
the authorized isolated S2/S3 runtime (checksum -1714113546); primary live remainsV8.
Actual fetched origin/feature/uc05-assess-performance at bf8d327 contains a separate
V10__practice_and_assessments.sql. This is a real duplicate-version integration
conflict, plus shared security/router/competency contract overlaps. Neither branch
is automatically integrated or changed by UC03 S3. No migration is renumbered or
rewritten. Before any merge/deployment, the owner and both members must coordinate
version allocation and verify every relevant applied history/open PR, preserving
all applied migrations/data. Authenticated open-PR contents remain unavailable;
HTTP404 never proves no competing PRs. S3 adds read behavior only, no migration.


Final S3 fetch recheck: origin/feature/uc05-assess-performance now da4630e
(2026-12-03), main remains cd67229. The competing V10 SQL is unchanged; the new
commit changes an exception handler, upstream tests and frontend moduleRegistry.
No integration performed. The migration/shared-contract pre-merge gate above remains.


## Foundation refactoring and owner direction - 2026-12-03

The project owner manually tested S3 and confirmed satisfactory functionality.
The owner identified excessive foundation duplication and authorized refactoring
without S4/S5 or Git publication. See the [refactoring verification](../.agent/reports/uc03-refactoring-verification.md) for the
source audit, actual changes, regression results and complete-tree measurements.

UC03 retains the exact V10__training_programs.sql (checksum -1714113546). This owner
decision supersedes earlier proposals to move UC03 to V11. Cuong is responsible
for moving UC05 to V11__practice_and_assessments.sql. Fetched UC05 2e060be still
contains V10__practice_and_assessments.sql and is not merged into main cd67229.
The collision remains an integration blocker; no migration is edited or renumbered.
Authenticated open-PR inspection and mandatory other-member review remain pending.


### Standard runtime observation - 2026-12-03

Owner attachment888a6297 authorizes canonical localhost:8080 deployment. Verified
backup/restore precedes normal Flyway V8->V9->UC03V10; V10 SQL/checksum-1714113546
unchanged, original data/volume preserved. Actual remote UC05 b27c229 now contains
V11__practice_and_assessments.sql (unchanged SQL rename), not V10; not merged into
main cd67229. Source numbering collision is resolved. Cuong applied-history safety,
actual consumer contracts/integrated verification and mandatory review remain open.
No UC05 code integrated. Current local runtime is8080; isolated apps stopped, DB and
backup preserved. This supersedes earlier dated runtime/collision observations only.


### S5 latest remote observation - 2026-12-03

Fresh origin/main e40983063b6c8e1ab12b32174a08e2a139f1628b merges UC05
b27c229c66d9b77f2b6494a44bac4f3dd80b4643 via PR5. Actual UC05 migration is
V11__practice_and_assessments.sql, and main still lacks UC03 V10. Local UC03
HEAD/main cd67229 and canonical DB V1-V10 are unchanged; no UC05 integration is
performed here. Preserve exact UC03 V10 checksum-1714113546 and V1-V10 source bytes.
Future combined order is V10 -> V11 -> separately coordinated auth migration.
Any environment already atV11 needs its real applied-history plan reviewed before
UC03 rollout; no automatic out-of-order/repair/reset or applied SQL rename is allowed.
Owner accepted UC03 S1-S4 and authorized S5 manual-publication preparation. Actual
consumer integration, hosted CI, Cuong review/security disposition and merge remain.
