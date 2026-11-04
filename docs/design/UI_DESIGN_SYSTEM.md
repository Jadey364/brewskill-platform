# BrewSkill UI/UX Design System

Status: implemented foundation, v0.1, 2026-11-04. Applies to all future frontend
work unless the project owner explicitly approves a design change. Business
features and UC-01ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Å“UC-08 remain planned. Preview content is demonstration only.

## Identity and live previews

BrewSkill combines specialty-coffee warmth with the clarity of a professional
training SaaS. Use restrained surfaces, strong hierarchy, quiet borders and
purposeful accents. Avoid decorative cafÃƒÆ’Ã‚Â© imagery and retail/storefront patterns.

- `/`: public foundation landing in PublicLayout.
- `/ui`: tokens, typography, spacing and every shared primitive in PublicLayout.
- `/ui/dashboard`: DashboardLayout, Sidebar, Topbar, breadcrumbs, user disclosure,
  reusable cards, empty state and horizontally scrollable table.

The previews do not authenticate, save forms, load training records or implement
role dashboards. Preview navigation is public and is not an authorization boundary.

## Source organization

```text
frontend/src/
  app/
    App.jsx
    router/index.jsx
    layouts/PublicLayout.jsx, DashboardLayout.jsx
    preview/                   # demonstration composition, no business features
  components/
    Brand.jsx
    ui/                        # single shared primitive implementation
  features/                    # unchanged planned business boundaries
  shared/api/, hooks/, utils/
  styles/
    tokens.css, typography.css, global.css
    components.css, layouts.css, preview.css
  assets/
```

Import primitives from `components/ui/index.js`. Do not recreate inputs, buttons,
dialogs or layouts in feature directories. The superseded AppLayout, app stylesheet
and old flat router were removed. The reference was used for structural patterns;
no reference branding or component implementation was copied.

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
Cards: 24px padding, 12px radius. Controls: 44px minimum height, 8px radius.
Form fields: 16px gap. Sections: 24ÃƒÂ¢Ã¢â€šÂ¬Ã¢â‚¬Å“32px within a page; larger public section
separation may use 48px. Use grid-two/grid-three with minmax(0,1fr) to avoid overflow.

| Layout dimension | Value |
|---|---|
| Desktop Sidebar | 256px |
| Topbar | 64px |
| Dashboard content maximum | 1440px |
| Public content maximum | 1120px |
| Desktop / tablet / mobile padding | 32px / 24px / 16px |
| Default modal width | up to 520px, constrained by viewport |

PublicLayout supplies brand/header, responsive visible navigation, skip link,
constrained content and footer. DashboardLayout accepts `navigation`, `breadcrumbs`,
`sidebarLabel`, `sidebarSupport`, `sidebarFooter`, `footer`, and `userMenu`; preview content lives in app/preview and is supplied by composition.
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

Run npm ci, npm run lint, npm run test:run and npm run build. Verify `/ui` and
`/ui/dashboard` in the production gateway at desktop/tablet/mobile widths, including
keyboard focus, modal/drawer behavior, tab activation, forms and table overflow.
See `.agent/reports/ui-design-system-verification.md` for observed results.
