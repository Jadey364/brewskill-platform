# Shared back navigation plan

Task / status / date: User-requested foundation refinement / DONE / 2026-11-23.
Approved UC: None; this is shared UI navigation only.
Responsible member: Võ Nguyễn Ngọc Bích (shared frontend shell).
Other-member reviewer: Trần Nguyễn Minh Cường.
Branch / scope: `codex/modular-application-foundation`; add a Back button to non-home pages.

## Approved sources and scope

The user's explicit request authorizes a Back button on all pages other than the home
dashboard. The existing UI Design System requires shared `components/ui` primitives
and the current public/dashboard layouts. This change does not implement a UC or alter
module business behavior.

## Ownership and affected files

| Path | Owner | Change | Authorization / reviewer |
|---|---|---|---|
| `frontend/src/app/components/BackButton.jsx` | Bích, shared shell | Add history-aware shared navigation control with a safe workspace fallback. | User request; Cường reviews. |
| `frontend/src/components/ui/Icon.jsx` | Bích, shared UI | Add left-arrow icon path for the shared control. | User request; Cường reviews. |
| `frontend/src/features/shared/FeatureModulePage.jsx` | Shared module page composition | Show Back on all nested module pages; fallback to current role dashboard. | User request covers shared shell use across module routes; Cường reviews. |
| `frontend/src/features/auth/LoginPage.jsx`, `frontend/src/app/NotFound.jsx` | Bích, shared/public shell | Show Back on login and not-found pages with Barista workspace fallback. | User request; Cường reviews. |

No business module, API, role/security rule, persistence, or route ownership changes.

## Navigation behavior

When React Router has a prior in-app history entry, Back uses browser history. For a
direct URL with no prior in-app entry, it replaces the current location with the
provided workspace fallback, avoiding a loop back to the same page. Role dashboards
remain the home pages and do not display Back.

## Verification and completion

No test files or test commands are included in this follow-up. The existing foundation
checks from the preceding task are not re-run. The user can exercise the button in the
already running demo; no UC acceptance or business behavior is claimed.
