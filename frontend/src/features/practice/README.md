# Practice Module

## Current owner-approved integration — main41b2dd9

Retains Cuong's private JPEG/MP4 upload, editable/replacable/deletable Drafts, own
History and shared authenticated EvidenceMedia. All create/final-submit writes require
explicit eligible programme context; no URL-write fallback. Bound Draft programme/
Skill are immutable; notes/file edits remain owner-only. Final submit rechecks ACTIVE
participation on the server. Existing submitted evidence/legacy review remain intact.
Reuses Training service/hooks and shared Table/Tabs/Dialog/controls rather than adding
parallel infrastructure. PracticePage.test covers selection/deep links, empty/closed
states, multipart create, Save Draft, notes-only edit/final submit and History viewer.
The service sends FormData only for create/edit and programId query for Draft submit.

**Owner:** Trần Nguyễn Minh Cường (UC-04 full) · **Reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Route:** `/workspace/:role/practice/submit` — BARISTA only (registered before this slice;
`routes.jsx`, `navigation.js` and `moduleRegistry.js` were **not** changed here).

## Files

| File | Responsibility |
|---|---|
| `PracticePage.jsx` | Three tabs (New Submission / Drafts / History), edit-draft mode, delete confirmation, media dialog |
| `service.js` | FormData create/edit, explicit programme query on Draft submit, own reads and authenticated media |
| `EvidenceMedia.jsx` | Authenticated blob fetch + object-URL lifecycle; shared with the assessment feature |

## Behaviour

- **New Submission:** programme `Select` from paged ACTIVE self assignments and Skill `Select` from the selected programme; file `Input`
  (`accept="image/jpeg,video/mp4"`, `required`); notes `Textarea`; Submit / Save Draft.
- **Client validation:** skill required, file required on create, type allowlist and
  50 MB cap checked before any request, using the report's exact messages. The backend
  and gateway remain authoritative.
- **Drafts:** Submit / Edit / Delete per row. Edit locks the skill and makes the file
  optional; choosing a file replaces it, omitting it keeps it. Delete opens a confirmation
  dialog with **Cancel focused first**.
- **History:** own `PENDING`/`ASSESSED` rows with a status `Badge` and a **View** dialog.
- Reads reuse useTrainingRead/ReadState. Service boundaries validate Draft/History arrays before shared Table rendering.
- The mutation revision re-fetches the selected Records tab; unselected Draft/History tabs do not load. The New form preserves typed input while switching tabs.

## Media transport

`EvidenceMedia` calls `request(mediaUrl, { responseType: 'blob' })`, creates an object URL,
renders `<video controls>` for `video/mp4` or `<img>` otherwise, and revokes the URL on
unmount/change. Legacy rows with `fileUrl` render an external link; rows with neither show
"No media attached." Failures show the report's media-unavailable message.

**CSP requirement:** `frontend/nginx.conf` must include `media-src 'self' blob:` for video
and `blob:` in `img-src` for images. Blob URLs are only creatable by scripts already allowed
under `script-src 'self'`, so no external media origin is opened.

## Design system

Uses only `components/ui` primitives (`Alert`, `Badge`, `Button`, `Card`, `Dialog`,
`EmptyState`, `Input`, `LoadingSpinner`, `PageHeader`, `Select`, `Tabs`, `Textarea`) and
existing tokens/utility classes. `ref` passes through on React 19. No new primitive,
global style or token was added.

## Pending

Integrated lint, full241 frontend tests and production build passed; real browser
390/320 layouts, shared video, Draft workflow and screenshots were observed.
Full keyboard-only audit, other-member review and hosted CI remain open.
BR-01 enrollment / programme navigation are integrated through current Training contracts. No Range streaming.
