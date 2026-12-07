# UC-04 — full implementation and local verification

**Date:** 2026-12-04 (Asia/Saigon) · **Owner:** Trần Nguyễn Minh Cường
**Other-member PR reviewer:** Võ Nguyễn Ngọc Bích — pending
**Deliverable:** working tree. No commit, push, PR, merge or hosted CI result is claimed.
**Environment:** Windows, Docker Desktop, Compose project `brewskill`, gateway
http://localhost:8080, PostgreSQL 17.12, Java 17.0.21.1, Chromium-based browser.

[Plan](../plans/uc04-submit-practice-evidence-plan.md) ·
[API](../../docs/api/uc04-submit-practice-evidence.md) ·
[Trace](../../docs/traceability/uc04-submit-practice-evidence.md) ·
[Changed files](uc04-submit-practice-evidence-changes.md) ·
[Assistance log](uc04-submit-practice-evidence-ai-assistance.md)

## Implemented scope

Secure JPG/MP4 ≤ 50 MB upload; drafts (save / edit notes / replace media / submit / delete);
submission history; authenticated media for owner Barista and Trainer/Manager; Trainer
inline review inside the UC-05 assessment dialog. Skill-based; BR-01/BR-02 remain UC-03 gaps.
Backend multipart controller + global ordered exception advice, private storage adapter,
V12 forward migration, per-method security matchers, 7 real-PostgreSQL tests.
Frontend upload form with three tabs, FormData service, shared blob-media component,
`media-src` CSP. Infrastructure: persistent media volume, nonroot directory, 52 m gateway
limit, Spring/Tomcat limits, native env mapping.

## Observed results — setup and schema

| Check | Command / action | Observed outcome |
|---|---|---|
| Flyway history | `SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank` | 12 rows, all `success = t`: V1–V9, **10 training programs**, **11 practice and assessments**, **12 practice evidence media** |
| Columns | `\d practice_evidence` | `media_key varchar(48)`, `media_type varchar(20)`, `media_size bigint`, `original_filename varchar(255)`, `updated_date timestamptz` present; `file_url` and `submission_date` nullable |
| Indexes | same | `practice_evidence_pkey`, `practice_evidence_barista_idx`, `practice_evidence_status_idx`, **`practice_evidence_barista_status_idx (barista_id, status)`** |
| Check constraints | same | **only `practice_evidence_media_check` listed** — see open item O-1 |
| Media volume | `docker volume ls \| findstr practice` | `brewskill_brewskill_practice_media_data` |
| Stack rebuild | `docker compose -p brewskill up -d --build` (+ gateway recreate) | Images built; application reachable through the gateway; all browser flows below succeeded |
| Accounts | Sign Up + onboarding | `c.barista` (BARISTA), `c.trainer` (TRAINER), `c.barista2` (BARISTA) |
| Competency data | UC-02 UI as Trainer | Group "Espresso Preparation"; skills Dosing (0–100, "Dose Accuracy") and Shaking (0–100, "Endurance") |

## Observed results — main and alternate flows

| # | Flow | Observed outcome |
|---|---|---|
| 3 | JPG upload (Dosing, `dose.jpg`, notes "My first real upload") | Notice "Evidence submitted successfully."; form cleared; History showed 2 rows `Dosing / JPG image / PENDING`; **View** rendered the actual image after a brief spinner |
| 3db | Database | ids 1,2 `PENDING`, `image/jpeg`, `media_size 3008314`, `file_url` empty, `submission_date` set |
| 3fs | Private volume | UUID-named `.jpg` files only (e.g. `c6940b7f-…jpg`, `3aafa7b0-…jpg`); no client filenames |
| 4 | MP4 upload (Shaking, `pull.mp4`) | History `Shaking / MP4 video / PENDING`; id 4, `video/mp4`, 33 867 402 B; **video played** after the CSP fix |
| 5.1 | Save Draft | Drafts tab 1 row; DB id 3 `DRAFT`, `submission_date` empty |
| 5.2 | Edit draft, replace with `pull.mp4` | Edit form showed locked skill, optional file, info alert; "Draft updated."; row became `MP4 video`; DB `video/mp4` 33 867 402; **volume stayed at 4 files — old draft `.jpg` removed** |
| 5.3 | Edit notes only, no file | "Draft updated."; still `MP4 video`; **volume unchanged (4 files), same key retained** |
| 5.4 | Submit draft | "Evidence submitted successfully."; left Drafts, appeared in History `PENDING`; DB id 3 `PENDING`, `submission_date 09:47:00.659048+00` |
| 5.5 | Delete draft (confirm) | Dialog "Delete Draft?" with **Cancel focused first**; Enter did nothing; Cancel kept the row; confirm → "Draft deleted."; `DRAFT` count 0; **file removed from volume** |

## Observed results — exceptions

| # | Input | Observed outcome |
|---|---|---|
| 6.1 | No skill selected, Submit | "Please select a competency skill." |
| 6.2 | Skill, no file, Submit | Native browser "please select a file" tooltip; nothing sent |
| 6.3 | Skill, no file, **Save Draft** | App message "Please select a file to upload." |
| 6.4 | `wrong.png` (All Files filter) | "Invalid file type or file size exceeds the allowed limit." |
| 6.5 | `too-big.jpg` (50 MB + 1 byte) | Same limit message. **Note:** the first attempt accepted a file because the oversize fixture had been created in a different Desktop folder (OneDrive redirection); after recreating it in the browsed folder the rejection was correct |
| 6.6 | `fake.jpg` (PNG renamed) | Same limit message; backend log tail showed **no** "Unhandled request failure" — the ordered advice returned 413 instead of the earlier 500 |
| 6.7 | Notes > 2000 characters | **NOT RUN** |

## Observed results — Trainer review, privacy, persistence

| Check | Observed outcome |
|---|---|
| Pending list (Trainer) | 5 rows with Barista name, skill, date, Assess button |
| Assess dialog — JPG | Actual image rendered inline (no external "View File" link) |
| Assess dialog — MP4 | Video loaded and played |
| Submit assessment (90 / Dose Accuracy, total 90, feedback) | "Assessment completed for … Competency score recalculated."; row left pending |
| Barista History | Badge `ASSESSED`; DB statuses `ASSESSED, PENDING, PENDING, PENDING, PENDING` |
| Analytics | `user_id 2`, `competency_score 90.00` |
| UC-07 loop | Barista appeared under Certifications → Eligible Baristas |
| Role-guarded URLs typed in the address bar | Redirected to login. **Expected:** sign-in is memory-only, so a full page load loses the session before the role guard runs. Role denial itself is covered by the automated route tests and API matchers |
| barista2 privacy | History "No submissions yet"; Drafts empty |
| Anonymous `GET /api/practice/evidence/1/media` | `{"success":false,"code":"UNAUTHORIZED","message":"Authentication is required.",...}` |
| Persistence | `up -d --force-recreate backend`; image still loaded and video still played (volume retained) |

Residual local data: the extra `PENDING` row is the real image uploaded during the first
6.5 attempt. It is harmless test data, recorded so the row counts reconcile.

## Not run / not observed (must not be reported as passed)

| Check | Reason |
|---|---|
| `.\mvnw.cmd --batch-mode spotless:apply verify` incl. **7 `PracticeIntegrationTest` tests** | Not executed for the full UC-04 code. The Docker image build uses `-DskipTests` and still compiles tests, so compilation is proven but assertions are not |
| `npm ci` + `npm run check` | Not executed after the upload-form route test and `PracticePage`/`EvidenceMedia` changes |
| `docker compose config --quiet` | Not separately recorded for the final configuration (compose build/up did succeed) |
| `Invoke-RestMethod /api/health` | Not separately re-queried in this pass; reachability proven by browser flows |
| API denial matrix (Yaak/curl): 403 foreign media, 403 Trainer upload, 403 Barista pending, 404 foreign draft, 413 fake content, 401 anonymous | Not run |
| Mobile 390/320 layout, tabs/table scroll, keyboard Tab/Enter/Escape, dialog focus restore | Not run |
| Screenshots under `.agent/reports/evidence/` | None captured for full UC-04 |
| Hosted CI, other-member PR review, authorized merge | Pending |

## Open items

**O-1 — V12 constraint discrepancy (documentation accuracy, blocking for review).**
The authored V12 declares `practice_evidence_status_check`, `practice_evidence_source_check`,
`practice_evidence_media_check`, `practice_evidence_submission_check`. The live
`\d practice_evidence` output listed only `practice_evidence_media_check`. Re-check:

```powershell
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT conname FROM pg_constraint WHERE conrelid = 'practice_evidence'::regclass AND contype = 'c' ORDER BY conname;"
```

Resolve by **either** adding a forward **V13** with the missing checks (never edit applied
V12), **or** narrowing the API/migration docs to state that those three invariants are
service-enforced only. Until then the docs mark them unconfirmed.

**O-2** Notes-length exception (6.7) unverified.
**O-3** Automated backend/frontend suites unrun (see table above).
**O-4** No API-level denial evidence or mobile/keyboard/screenshot evidence yet.

## Known limitations (documented, not defects)

BR-01 enrollment and BR-02 Trainer scope await UC-03. Magic-byte validation is not full
media decoding; no transcoding, thumbnails or antivirus. Playback is whole-object blob
download — NFR-04 progressive/Range streaming is partial. Crash-window or failed post-commit
cleanup can leave unreachable orphan files; no cleanup job. Single-node local volume; no
object storage/CDN/replication. Draft skill is immutable in the UI; drafts are unpaginated.

## Reproduce

```powershell
# Backend (formats new code, then real-PostgreSQL suite incl. 7 practice tests)
cd backend
.\mvnw.cmd --batch-mode spotless:apply verify

# Frontend
cd ..\frontend
npm ci
npm run check

# Configuration and stack (existing volumes preserved)
cd ..
docker compose config --quiet
docker compose -p brewskill up -d --build
docker compose -p brewskill up -d --force-recreate gateway
Invoke-RestMethod http://localhost:8080/api/health
```

Full step-by-step manual procedure: [manual guide](../../docs/testing/uc04-submit-practice-evidence-manual.md).
Storage operations and recovery: [media storage guide](../../docs/development/PRACTICE_MEDIA_STORAGE.md).

**Whole UC-04 is not DONE.** Status stays IN_REVIEW until the open items close and the
other-member review, hosted CI and authorized merge are actually observed.
