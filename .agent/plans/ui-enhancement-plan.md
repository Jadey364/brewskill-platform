# BrewSkill UI enhancement

## Global readability correction — 2026-12-08

Owner authorizes presentation-only corrections across all frontend modules on the
same branch, preserving the complete existing working tree. Root cause inspected:
`overflow-wrap: anywhere` on all table cells, global paragraphs/headings and identity
text lowers intrinsic column sizes; headers, badges and buttons lack nonbreaking
contracts. Uniform 16px cell padding and unbounded identity values compound crowding.
The two mentioned screenshots are not present in the message or attachment inventory;
verification will use populated current pages and long-content visual fixtures.

Scope: shared Table column presentation, compact table actions, semantic badges,
identity/secondary truncation with full-value tooltips and a shared display-only
date formatter. Date-only values retain calendar dates; timestamps retain their
existing local/explicit UTC timezone semantics. No input values or business rules
change. Update affected view renderers, shared CSS and focused regression tests;
visually inspect readable populated tables/forms/dialogs at desktop/tablet/mobile,
then rebuild/recreate only the existing Compose frontend at localhost:8080.
Source changes remain unstaged/uncommitted; human review remains pending.

Correction evidence: 124 existing targeted regressions pass across shared UI,
identity, Training read/edit/notifications, Users/audit, Profile, Manager requests
and Practice upload/history. Six new focused checks cover calendar-date stability,
explicit/local timezone formatting, unchanged raw timestamps/action handlers,
keyboard tooltip dismissal and native-modal tooltip placement. Existing tests were
not edited. Populated visual checks at 1440/768/390px cover Training Programs,
User Management, Analytics, Audit Logs, Assessment, Certifications, Barista lists
and account dialogs, including both ends of horizontally scrolling tables.
Long names remain complete; metadata truncates with full-value tooltips; normal
table rows remain compact and long-content rows grow only as needed. Temporary
visual fixtures are removed before frontend deployment; they do not enter app data.
Final lint and production build pass. The existing Compose frontend was rebuilt
and recreated; all four canonical containers are healthy. localhost:8080/login
and /api/health return 200 (backend UP); served JavaScript matches the frontend
container and includes the updated shared table CSS. Backend, PostgreSQL and
gateway container IDs are unchanged. No source/environment/backend/data or Git
history operation was part of deployment; all implementation remains unstaged.

Task: UI-ENHANCE / IN_REVIEW / 2026-12-08
Branch: existing `feature/enhance-ui`; clean entry, HEAD equals freshly fetched
`origin/main` (`a14c6aa`). No synchronization or history change is needed.
Responsible shared-UI owner: Bich. Other-member reviewer: Cuong (pending).

## Approved sources and scope

The owner's current request explicitly authorizes presentation edits throughout
the frontend, including both members' feature views and shared design conventions.
Primary visual source: `D:/Download/BrewSkill_Design_Review_v1.1.html` (five screens:
identity, login, Barista, Trainer, Manager). Its demo scripts, records and instructions
are reference content, not implementation requirements. Existing routes, permission
guards, handlers, validation, localization and API-backed state are authoritative.
Requirements -> existing UC01-08 views -> unchanged class/sequence/contracts ->
shared styling and view markup -> existing regression suites -> verification below.
No business behavior or academic diagram is changed.

## Ownership and affected files

| Paths | Owner | Presentation change | Authorization / reviewer |
|---|---|---|---|
| `frontend/src/styles/`, `components/`, `public/` | Bich/shared | Tokens, self-hosted typography, approved brand/assets, primitives | Current owner request / Cuong |
| `frontend/src/app/layouts/`, `app/workspace/` | Bich/shared | Dark sidebar, public auth composition, dashboard hierarchy, responsive shell | Current owner request / Cuong |
| `frontend/src/features/auth/` | Bich | Google identity mark and admin dashboard presentation | Current owner request / Cuong |
| `frontend/src/features/{practice,assessment,certification,analytics,recommendation,competency,training,users}/` | Assigned UC owners | Only necessary view wrappers/styles; inherit shared primitives | Explicit all-frontend authorization in current request / other member |
| `docs/design/UI_DESIGN_SYSTEM.md` | Bich/shared | Document approved visual delta and asset provenance | Current owner request / Cuong |

## Cross-module agreement, security and data

No provider/consumer contract, backend, migration, dependency, auth, authorization,
calculation, state-management or business-flow changes. Preserve existing sample
dashboard fixtures with their explicit sample labels; do not copy new mockup records.
Keep native modal/drawer focus, keyboard tabs, visible labels, reduced motion and
role-filtered links. Review source diff for handler/contract changes.

## Verification, traceability and completion

Baseline and final: existing npm lint, test:run, build. Browser review at desktop,
tablet and mobile for auth and role shells, forms, tables, dialogs and navigation.
Existing tests cover forms, CRUD, uploads and role guards; distinguish mocked
regressions from real API/browser workflows. Runtime limitations are reported.
No staging, commits, push, merge, branch/worktree creation or deployment authorized.
Implementation stays in the working tree for manual review. Review/CI/UC acceptance
are separate gates and are not claimed by UI completion.

## Observed evidence

- Fresh fetch: HEAD and origin/main both `a14c6aa`; clean starting tree. No branch,
  staging, commit, merge, push or history operation was performed.
- Initial default-worker run: lint passes; 253/258 frontend tests pass. Five
  Training cases fail with timeouts or asynchronous missing-field errors. A clean
  HEAD archive with the unchanged dependencies passes all 258 tests with
  `npm run test:run -- --maxWorkers=2`; no test or timeout setting was edited.
- The implementation passes all 258 tests with the same two-worker command.
  A duplicate accessible shortcut name found during verification was corrected
  in presentation markup; the original tests were preserved.
- Final `npm run lint`, `npm run build` and `git diff --check` pass. Temporary
  visual-review files are absent; the index is unchanged. A source audit confirms
  unchanged route definitions, role-policy prefix, services, tests and dependencies.
- Baseline and updated production builds pass. Both report the pre-existing
  >500 kB JavaScript chunk advisory (baseline 529.41 kB, updated 535.43 kB).
- Browser: 84 viewport checks across all four role menus at 320, 390, 768 and
  1440px show no page-level horizontal overflow. Additional inspection covers
  Login/Register/Recovery, Profile, Training creation, empty/error states,
  populated Assessment/Certification tables and dialogs, image evidence,
  drawer dismissal on both navigation and Profile, and Escape dismissal.
- Role views used a temporary isolated context and read fixtures; writes were
  disabled. The harness was removed. These are visual/interaction checks, not
  real API persistence or full end-to-end UC acceptance. Existing automated
  suites cover auth, role guards, CRUD, practice uploads and account forms.
- The current live auth preview cannot restore a session and reports Google
  unavailable through the existing API proxy. No backend/proxy/auth configuration
  was changed. Real OAuth, live assessment submission, media persistence and
  complete CRUD end-to-end verification remain outside the observed evidence.
- Diff review: only frontend presentation/assets and scoped design documentation;
  backend, route definitions, role policy, services/API clients, calculations,
  validations, handlers, dependencies and existing tests remain unchanged.

AI assistance: Codex authored the presentation delta from the owner-supplied HTML,
current source and existing repository conventions. Mockup demo scripts, new sample
records and speculative business changes were rejected. Human review remains pending.
