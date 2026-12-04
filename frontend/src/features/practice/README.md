# Practice module

**Owner:** Trần Nguyễn Minh Cường (UC-04 full) · **Reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Route:** `/workspace/:role/practice/submit` — BARISTA only (registered before this slice;
`routes.jsx`, `navigation.js` and `moduleRegistry.js` were **not** changed here).

## Files

| File | Responsibility |
|---|---|
| `PracticePage.jsx` | Three tabs (New Submission / Drafts / History), edit-draft mode, delete confirmation, media dialog |
| `service.js` | FormData transport for every write; JSON-free reads |
| `EvidenceMedia.jsx` | Authenticated blob fetch + object-URL lifecycle; shared with the assessment feature |

## Behaviour

- **New Submission:** skill `Select` from `GET /competency/skills`; file `Input`
  (`accept="image/jpeg,video/mp4"`, `required`); notes `Textarea`; Submit / Save Draft.
- **Client validation:** skill required, file required on create, type allowlist and
  50 MB cap checked before any request, using the report's exact messages. The backend
  and gateway remain authoritative.
- **Drafts:** Submit / Edit / Delete per row. Edit locks the skill and makes the file
  optional; choosing a file replaces it, omitting it keeps it. Delete opens a confirmation
  dialog with **Cancel focused first**.
- **History:** own `PENDING`/`ASSESSED` rows with a status `Badge` and a **View** dialog.
- **State shape:** `drafts` and `history` are `{ loading, data, error }`. Table bodies must
  map `drafts.data` / `history.data`, never the wrapper.
- `refreshKey` re-fetches the active tab after every mutation.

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

Automated `npm run check` observation, mobile 390/320 and keyboard evidence, screenshots.
BR-01 enrollment / program navigation await UC-03. No Range streaming.
