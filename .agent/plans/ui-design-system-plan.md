# UI/UX design system foundation

Source: owner task section 7.1, 2026-11-04. Foundation work only; UC-01–UC-08 remain
planned. Inspected current frontend, project rules and MTSE-Final UI patterns.
No business design changes or new backend/schema behavior are authorized here.

Plan: centralize warm-coffee semantic tokens, Inter typography, spacing, dimensions
and breakpoints; create one shared primitive library; replace old layout/styles
with PublicLayout and responsive DashboardLayout; organize router; demonstrate
all primitives in public and dashboard previews. Native modal supplies focus
containment and background inertness; tabs support arrow/Home/End navigation.

Affected files: frontend app/router/layouts, components/ui, shared/hooks/utils,
styles, font manifest/lock, meaningful interaction tests, design documentation,
agent rules/context and traceability. No business feature components or APIs.

Verification: npm ci/lint/test/build; Docker frontend rebuild and gateway routing;
browser desktop/tablet/mobile, form errors, dialog focus/Escape/restoration,
keyboard tabs, sidebar drawer and table overflow; token/branding/link checks.
Preserve existing Git work and keep all existing use-case statuses unchanged.
