# Modular BrewSkill application foundation

- Scope: User-requested application skeleton based on the attached POSE report; no UC workflow or backend business logic is implemented.
- Date: 2026-11-22.
- Source branch: `main` at `e0c067c`; implementation branch: `codex/modular-application-foundation` in an isolated worktree.
- Shared UI/router owner: Võ Nguyễn Ngọc Bích. Other-member reviewer: Trần Nguyễn Minh Cường.
- Authorization: The direct user task requests module shells across both members' areas. Authorization is limited to frontend skeleton pages, routes, local sample fixtures, display models and unconnected service interfaces; module owners retain business implementation and Cường reviews shared/module boundary impacts.

## Requirements and design sources

- Attached POSE Report_Group 06 (1).pdf, 21 pages: project scope and roles (pp. 3-4); FR/BR/NFR (pp. 5-7); module flows (UC-02–UC-08, pp. 10-18); class diagram (p. 19).
- Existing shared UI contract: `docs/design/UI_DESIGN_SYSTEM.md`.
- Ownership: `docs/TEAM_ASSIGNMENTS.md`; implementation constraints: `.agent/AGENTS.md` and `.agent/rules/architecture-and-patterns.md`.

The full-resolution sequence diagram is linked from the report but unavailable in the supplied files. The class diagram is conceptual, not an approved physical schema. Its single `User.role` field and `AssessmentCriteria.maxScore` do not define multi-role assignment, scoring scale/weights, threshold or eligibility policy. Do not infer these rules. UC-01 is excluded: `/login` is a nonfunctional shell only; no authentication/session/API flow is included. Role workspaces and fixtures are presentation-only.

## Affected areas

| Path/layer | Owner | Planned change | Cross-owner authorization / reviewer |
|---|---|---|---|
| `frontend/src/app/`, `frontend/src/app/router/`, `frontend/src/app/layouts/` | Bích, shared shell | Replace landing/showcase routes with workspace routing, role menus, breadcrumbs and placeholder login entry. | User-requested shell scope; Cường reviews. |
| `frontend/src/app/preview/`, `frontend/src/styles/preview.css` | Bích, shared shell | Remove presentation-only pages/styles/tests. | User-requested removal; Cường reviews shared impacts. |
| `frontend/src/features/{dashboard,users,competency,training,practice,assessment,analytics,recommendation,certification}/` | Named UC owners in `docs/TEAM_ASSIGNMENTS.md` | Add UI-only pages/config, JSDoc display types, sample fixtures, and service interfaces with no network/persistence behavior. | Direct user request authorizes skeleton-only paths; Cường reviews; no UC is marked implemented. |
| `frontend/src/shared/` and `frontend/src/components/` | Coordinated/shared | Reuse existing UI primitives; add only neutral feature-page composition where needed. | User-requested foundation scope; Cường reviews. |
| Frontend tests, `README.md`, `docs/design/UI_DESIGN_SYSTEM.md` | Bích | Verify module routes and role menus; remove obsolete preview references and explain sample/auth boundaries. | User-requested foundation scope; Cường reviews. |

No backend module, database, dependency, migration, security policy or deployment change is planned.

## Verification

Run frontend lint, tests and production build; verify registered route patterns and role menus against the POSE module catalogue. Do not claim UC acceptance, persistence, authentication, score calculation, eligibility or media integration from placeholder UI checks.
