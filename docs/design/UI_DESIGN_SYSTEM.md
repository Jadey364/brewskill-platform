# BrewSkill UI/UX Design System

## Table and typography readability — 2026-12-08

Use intrinsic table sizing with nonbreaking headers, badges, dates and actions.
Shared Table columns accept `layout`: `text`, `identity`, `number`, `nowrap`,
`date`, `timestamp`, `identifier` or `actions`. Text/name cells wrap at word
boundaries; identity and identifier cells constrain secondary values. Tables scroll
inside their labeled focusable region when content cannot fit. Cell padding is
10px vertically and 12px horizontally; table actions are 36px (44px on coarse
pointers). Keep avatars and status dots from shrinking. Do not apply `anywhere`
word breaking to table cells, headings or navigation; reserve it for actual long
unbroken reference text such as code, theory URLs and full-value tooltips.

Use `TruncatedText` for bounded usernames, identifiers and secondary text. Its
full value stays in the DOM and in a keyboard/hover tooltip, which is portaled
outside scroll clipping (or inside an active native modal). Keep names and prose
fully visible with natural wrapping. Compact action labels retain their full
accessible names and native title, even when visually shortened.

Use `DateTime` / `formatDisplayDate` only for display: `DD Mon YYYY` and
`DD Mon YYYY, HH:mm`. Date-only strings retain their original calendar day;
instants retain browser-local time unless the existing view explicitly uses UTC.
Inputs, stored values, filters and API payloads remain unchanged. `StatusBadge`
maps existing lifecycle states to semantic colors without changing their values.
Shared `metric-grid` layouts compact summaries and avoid unbalanced tablet grids.

## Owner-approved visual refresh — 2026-12-08

The owner approves `BrewSkill_Design_Review_v1.1.html` as the presentation reference
for the entire frontend. Brand: **BrewSkill — The Art of Mastery**. Reuse the
Bean × Growth SVG mark in `components/BrandMark.jsx` and the matching standalone
favicon. The four-color Google mark uses its own semantic brand tokens, separate
from the unchanged coffee palette. Existing routes, guards, forms and API contracts
remain authoritative; reference mockup records and demo scripts are not app data.

Shared surfaces use warm cream, white cards with 14px corners, quiet borders and
subtle shadows. The sidebar and mobile drawer use Dark Roast with cream text,
caramel active indicators and grouped navigation. Breadcrumbs display the current
module. Authentication pages share the split editorial layout, stacking below
768px; all existing fields, hints, validation and account flows remain available.
Role dashboards retain the original explicitly labeled sample fixtures; no new
sample metrics, charts or business data are introduced to imitate the mockup.

Manrope (headings/wordmark) and Fraunces (editorial hero accents) are variable fonts
self-hosted under `public/fonts/`, alongside their OFL licenses. Inter continues
to provide application text through the existing pinned package. No runtime
third-party font request or package dependency was added. Coffee photographs in
`public/images/` are extracted byte-for-byte from the owner-supplied v1.1 mockup;
their source is recorded here without claiming separate stock-image licensing.

Native dialog focus, Escape, drawer dismissal, reduced motion, visible labels and
44px control targets remain required. Wide tables scroll in labeled, focusable
regions. Use semantic tokens for all feature styling and the shared primitives for
forms, cards, tables, badges, alerts, loading and empty states.

The sections below retain the original foundation context; they do not establish
current business implementation or acceptance status. Consult current code and
the UC plans for authoritative functionality.

Status: implemented foundation, v0.1, 2026-11-04. Applies to all future frontend
work unless the project owner explicitly approves a design change. Business
features remain planned except UC-01 Slice 1 authentication. Full UC-01 is incomplete.
Workspace business values and records are illustrative sample data.

## Application shell and routes

BrewSkill combines specialty-coffee warmth with the clarity of a professional
training SaaS. Use restrained surfaces, strong hierarchy, quiet borders and
purposeful accents. Avoid decorative cafe imagery and retail/storefront patterns.

- / redirects to /login, then to the confirmed active-role workspace after sign-in.
- /workspace/:role is a protected shared shell with role-specific menus and breadcrumbs.
- Module routes live under the workspace, such as /workspace/trainer/assessments/pending
  and /workspace/manager/users.
- /login authenticates through the backend; JWT is held in memory for the approved active role set.
- /workspace/admin is an isolated administration shell, with only UC-01 Manager approval, no full UC-08 CRUD.
- /register creates an ACTIVE role-free account and returns to Sign In; no email verification.
- /onboarding uses a restricted memory context for Choose Your Role or Manager Approval Pending.
- /workspace/admin/manager-requests provides the minimal ADMIN approval UI.
- /auth/google/complete exchanges an HttpOnly one-time handoff then follows the same onboarding rules.

Exactly one approved role is active. Onboarding uses native single-choice radios;
the global header shows username and a noninteractive role label. No role switching.
Frontend guards complement server authorization; navigation never grants roles.
Sample records remain separate fixtures; forms do not persist business data and media
selection does not upload files. The mobile shell hides the full identity label using
the existing user-menu-label convention; long desktop names are ellipsized.

## Source organization

    frontend/src/
      app/
        router/index.jsx, routes.jsx
        layouts/PublicLayout.jsx, DashboardLayout.jsx
        workspace/                 # role menus and dashboard shell
      components/
        Brand.jsx
        ui/                         # single shared primitive implementation
      features/
        auth, users, dashboard, competency, training, practice,
        assessment, analytics, recommendation, certification
        shared/                    # module page composition and unconnected services
      shared/
        api/, hooks/, types/, utils/
      styles/
        tokens.css, typography.css, global.css
        components.css, layouts.css

Import primitives from components/ui/index.js. Do not recreate inputs, buttons,
dialogs or layouts in feature directories. Module fixtures are illustrative and remain
separate from unconnected service interfaces. Future module owners can replace a
feature's fixtures and page definitions with approved API-backed implementations.

## Colors

All CSS color literals live in `styles/tokens.css`. Components use semantic
variables; only the standalone favicon mirrors brand colors in SVG attributes.
Token labels in documentation are descriptive, not duplicated styling values.

| Token | Color | Value |
|---|---|---|
| --color-primary | Espresso brown | #49352B |
| --color-primary-hover | Dark espresso | #35251E |
| --color-secondary | Coffee caramel | #B78658 |
| --color-background | Warm cream | #FAF8F5 |
| --color-surface | White | #FFFFFF |
| --color-surface-alt | Light beige | #F2ECE5 |
| --color-text-primary | Dark charcoal | #292524 |
| --color-text-secondary | Warm gray | #78716C |
| --color-border | Soft beige gray | #E7E1DA |
| --color-success | Muted green | #438568 |
| --color-warning | Amber | #CA8A35 |
| --color-error | Muted red | #C65D58 |

Caramel and status accents are not small-text colors on white. Use stronger
`--color-success-text`, `--color-warning-text`, `--color-error-text` and their
matching tinted surfaces. Beige surfaces use `--color-text-on-alt` for small muted copy. `--color-border-control` provides a stronger input
boundary than decorative card borders. Primary actions use white on espresso;
destructive actions use white on the stronger error text color. Status always
has a text label and optional icon, not color alone. Focus uses a visible espresso
outline with offset. Keep new colors semantic and review contrast before use.

## Typography

Inter is self-hosted through pinned `@fontsource-variable/inter` 5.3.0; the wght
CSS supplies Unicode-subset variable font files with font-display swap. The font
stack is `'Inter Variable', Inter, system-ui, sans-serif`. There are no runtime
requests to a third-party font service. The package includes its OFL-1.1 license.
Headings use the self-hosted Manrope variable font; editorial hero copy uses
Fraunces. Both use `font-display: swap` with local system fallbacks.

| Role | Desktop size | Weight | Line height |
|---|---|---|---|
| Page heading | 30px | 700 | 1.3 |
| Section heading | 24px | 600 | 1.3 |
| Card heading | 18px | 600 | 1.3 |
| Body | 15px (lead 16px) | 400 | 1.6 |
| Form label | 14px | 500 | 1.6 |
| Small / micro | 13px / 12px | 400 | 1.6 |
| Button | 14px | 600 | 1.3 |

Below 640px page/section headings become 26px/20px. Sizes are rem-based so browser
text preferences can scale them. Keep a single h1 per page, meaningful heading
order, readable line lengths and left-aligned page headings.

## Spacing, dimensions and grid

`--space-1/2/3/4/6/8/12/16` = **4/8/12/16/24/32/48/64px**.
Cards: 24px padding (20px on mobile), 14px radius. Controls: 44px minimum height, 8px radius.
Form fields: 16px gap. Sections: 24ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Å“32px within a page; larger public section
separation may use 48px. Use grid-two/grid-three with minmax(0,1fr) to avoid overflow.

| Layout dimension | Value |
|---|---|
| Desktop Sidebar | 248px |
| Topbar | 72px |
| Dashboard content maximum | 1440px |
| Public content maximum | 1120px |
| Desktop / tablet / mobile padding | 32px / 24px / 16px |
| Default modal width | up to 520px, constrained by viewport |

PublicLayout supplies brand/header, responsive visible navigation, skip link,
constrained content and footer. DashboardLayout accepts `navigation`, `breadcrumbs`,
`sidebarLabel`, `sidebarSupport`, `sidebarFooter`, `footer`, and `userMenu`; the workspace shell supplies role-aware navigation without treating it as access control.
Do not infer a user's role or access rights from these presentation props.

## Responsive behavior

Mobile <640px; tablet 640ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Å“1023px; desktop >=1024px. CSS uses these explicit media
query boundaries because custom properties cannot substitute media query values.
JS media subscriptions share `DESKTOP_QUERY` from shared/utils/breakpoints.js.

Desktop has a fixed sidebar. Tablet/mobile use the same Sidebar inside the shared
native Dialog drawer. Navigation closes after choosing a link, Escape or the close
button; breakpoint changes close it as well. Background scroll is locked while
modal/drawer content is open. Cards reflow, forms are full-width, actions wrap,
and tables scroll within keyboard-focusable labeled regions. The page itself must
not overflow horizontally at supported widths. Keep controls/touch targets 44px.

## Shared primitive contracts

| Component | Main props and behavior |
|---|---|
| Button | variant primary/secondary/ghost/danger, loading, disabled, icon; type defaults button; optional to uses a Router link with disabled semantics |
| Input / Textarea / Select | label, hint, error, id plus native props; one FormControl handles associated labels/descriptions/errors; refs pass through on React 19 |
| Checkbox | label, hint, error plus native checked/disabled/required props; 44px label target |
| Badge | tone neutral/success/warning/error/info; visible status text |
| Card | title, description, actions, footer, children; optional as/headingLevel; labeled section when titled |
| Dialog | controlled open/onClose, required title, optional description/footer/initialFocusRef; native modal focus behavior, Escape and restored opener; modal/drawer variants |
| Table | caption, columns (key/header/render/rowHeader), rows with id or getRowKey; emptyMessage; labeled scroll region; no implied sorting/pagination |
| Tabs | label, stable items {value,label,content,disabled}; defaultValue or controlled value/onValueChange; automatic keyboard activation for local content |
| EmptyState | title, description, action, optional decorative icon |
| LoadingSpinner | meaningful label creates status; label null is decorative inside an already-labeled busy action |
| Alert | tone, title, children, optional onDismiss; error/warning alert role, other messages status role |
| PageHeader | title, eyebrow, description, actions; headingLevel defaults 1 |
| Sidebar | items {to,label,icon,end}, onNavigate, showBrand, label/support/footer; active route indication |
| Topbar | breadcrumbs {label,to}, onMenuClick/navigationId, optional userMenu slot; no assumed account or authentication behavior |

Native disabled controls are non-interactive; error and loading states are explicit.
Labels must remain visible. Supply accessible names to icon-only buttons and tables.
Read-only/disabled fields may be shown as examples, but do not create fake actions
that imply a business operation is complete. Dialogs require a mounted opener when
possible so focus restoration has a meaningful target. Use evergreen browsers with
native dialog support; jsdom polyfills are test adapters, not production behavior.

## Accessibility

Use landmarks and skip links; keep focus visible; use native controls before ARIA.
Dialogs use showModal for background inertness, plus explicit Tab/Shift+Tab wrapping to keep keyboard focus within their controls; the shared scroll
lock supports overlapping dialog mounts. Escape and explicit close buttons request
controlled dismissal and cleanup restores focus. Tabs support Left/Right/Home/End,
skip disabled items and link each panel to its tab. Panels join the tab sequence.
Don't auto-activate tabs with slow network work without revisiting the interaction.

Use descriptive errors linked with aria-describedby/aria-invalid; do not rely on
placeholders as labels. Announce actionable feedback sparingly. Preserve native
checkbox/select interactions. Respect prefers-reduced-motion. Contrast checks and
keyboard/browser tests provide bounded evidence, not a claim of full WCAG certification.

Interaction references: [WAI Tabs Pattern](https://www.w3.org/WAI/ARIA/apg/patterns/tabs/),
[native dialog](https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Elements/dialog).

## Usage

```jsx
import { Button, Card, Input, PageHeader } from '../../components/ui/index.js'

<PageHeader title="Page title" description="Helpful context." />
<Card title="Details">
  <Input label="Name" value={name} onChange={e => setName(e.target.value)}
    hint="Use a descriptive name." error={errors.name} required />
  <Button type="submit" loading={saving}>Save</Button>
</Card>
```

Keep example form state in the consumer. Primitives provide presentation and native
interaction, not business rules, data fetching or authentication. Read the future
feature's approved requirements and design before wiring APIs. Use design tokens
for feature styles and record approved system changes here and in traceability.

## Validation

Run npm run lint, npm run test:run and npm run build. Verify role routes and module
list/detail/form layouts at desktop, tablet and mobile widths. Shared dialog, drawer,
keyboard and table behavior remains covered by the reusable component tests.
