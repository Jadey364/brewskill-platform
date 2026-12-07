# UC-04 — full manual verification guide

Target: http://localhost:8080 (Compose project `brewskill`).
Preserve `.env`, signing keys and the database/avatar/media volumes.
Record every result in the [verification report](../../.agent/reports/uc04-submit-practice-evidence-verification.md).

## Part 1 — Prepare (once)

1. Start Docker Desktop and wait for "Engine running".
2. Confirm these files exist: `V12__practice_evidence_media.sql`,
   `practice/media/PracticeMediaStorage.java`, `practice/config/PracticeMediaConfiguration.java`,
   `practice/PracticeIntegrationTest.java`, `features/practice/EvidenceMedia.jsx`.
   Confirm `V11__practice_and_assessments.sql` exists and no `V10__practice_and_assessments.sql` remains.
3. Build and reload the gateway (needed for the 52 m upload limit):

```powershell
docker compose -p brewskill up -d --build
docker compose -p brewskill up -d --force-recreate gateway
docker compose -p brewskill ps
Invoke-RestMethod http://localhost:8080/api/health
```

Expect all services healthy and `status : UP`.

4. Verify schema and constraints:

```powershell
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "\d practice_evidence"
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT conname FROM pg_constraint WHERE conrelid='practice_evidence'::regclass AND contype='c' ORDER BY conname;"
docker volume ls | findstr practice
```

Expect V10 training programs, V11, V12 all `t`; media columns; the practice media volume.
**Record which check constraints actually exist** (open item O-1).

5. Create accounts: `c.barista` (Barista), `c.trainer` (Trainer), `c.barista2` (Barista).
   Use a second browser profile / InPrivate window per role.
6. As Trainer, create a competency group with two skills, each with one criterion.
7. Prepare test files in the folder you actually browse (OneDrive may redirect Desktop):

```powershell
$dir = "C:\Users\<you>\OneDrive\Desktop\uc04-test"
New-Item -ItemType Directory -Force $dir
# dose.jpg / pull.mp4: real JPEG and MP4 (Paint screenshot; Camera app video)
# wrong.png: Paint → Save as PNG
Copy-Item "$dir\wrong.png" "$dir\fake.jpg"
fsutil file createnew "$dir\too-big.jpg" 52428801
Get-ChildItem $dir | Select-Object Name, Length
```

## Part 2 — Automated suites

```powershell
cd backend
.\mvnw.cmd --batch-mode spotless:apply verify
cd ..\frontend
npm ci
npm run check
cd ..
docker compose config --quiet
```

Expect `BUILD SUCCESS` with `PracticeIntegrationTest` → 7 tests, 0 failures/errors;
lint 0 warnings, all frontend tests pass, production build succeeds; compose silent.
These cover JPG/MP4 upload, reviewer/owner media, foreign-Barista 403, missing/invalid/
oversized rejection with exact messages, full draft lifecycle with file replacement and
deletion, role/ownership denial, assessment→analytics→ASSESSED, and rollback file cleanup.

## Part 3 — Main flow (Barista)

Submit Evidence → New Submission → skill **Dosing** → `dose.jpg` → notes → **Submit Evidence**.
Expect "Evidence submitted successfully.", form cleared.
History tab: `Dosing / JPG image / PENDING`, **View** shows the actual image.

```powershell
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT id, status, media_type, media_size, file_url, submission_date FROM practice_evidence ORDER BY id;"
docker exec brewskill-backend-1 ls -la /var/lib/brewskill/practice-media
```

Expect `PENDING`, `image/jpeg`, a byte size, empty `file_url`, a timestamp; only UUID-named files.

## Part 4 — Video

Repeat with **Shaking** + `pull.mp4`. History shows `MP4 video`; **View** plays with controls.
If the console reports a CSP `media-src` block, hard-refresh (`Ctrl+Shift+R`) — the tab may
hold a document loaded before the CSP rebuild.

## Part 5 — Drafts

| Step | Action | Expect |
|---|---|---|
| 5.1 | Save Draft | "Draft saved…"; Drafts row; DB `DRAFT`, `submission_date` empty |
| 5.2 | Edit → choose `pull.mp4` → Save Changes | Skill locked, file optional, info alert; "Draft updated."; row `MP4 video`; **old file gone from volume, count unchanged** |
| 5.3 | Edit → change notes only → Save Changes | "Draft updated."; same type; **same key, same file count** |
| 5.4 | Submit | "Evidence submitted successfully."; moves to History `PENDING` with timestamp |
| 5.5 | Save another draft → Delete | Dialog "Delete Draft?", **Cancel focused first**; Cancel keeps it; confirm → "Draft deleted."; `DRAFT` count 0 **and file removed** |

## Part 6 — Exceptions

| # | Input | Expected |
|---|---|---|
| 6.1 | No skill, Submit | "Please select a competency skill." |
| 6.2 | Skill, no file, Submit | Native browser file tooltip; no request |
| 6.3 | Skill, no file, **Save Draft** | "Please select a file to upload." |
| 6.4 | `wrong.png` (All Files) | "Invalid file type or file size exceeds the allowed limit." (no request) |
| 6.5 | `too-big.jpg` | Same message, no request. Verify `Get-Item` length is 52428801 first |
| 6.6 | `fake.jpg` | Same message; Network shows **413**; backend log has no "Unhandled request failure" |
| 6.7 | `("x" * 2001) \| Set-Clipboard` pasted into Notes + skill + file → Submit | "Notes must contain at most 2000 characters." (400) |

## Part 7 — Trainer review and UC-05/UC-07 loop

Pending Assessments → **Assess** a JPG row: image inline. Open the MP4 row: video plays.
Score every criterion + total (e.g. 90) + feedback → **Submit Assessment**.
Expect the completion notice, row leaves pending, Barista History badge `ASSESSED`.

```powershell
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT status FROM practice_evidence ORDER BY id;"
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT * FROM analytics;"
```

Then Certifications → Eligible Baristas: the Barista appears (score ≥ 80).

## Part 8 — Privacy and persistence

- barista2: History and Drafts empty.
- Anonymous `http://localhost:8080/api/practice/evidence/1/media` → `UNAUTHORIZED` JSON.
- `docker compose -p brewskill up -d --force-recreate backend`, then View again → media still loads.
- Typing a foreign-role workspace URL redirects to login (memory-only session); role denial
  itself is proven by the route tests and Part 9.

## Part 9 — API denial matrix (real tokens)

Copy a Bearer token from DevTools → Network → any authenticated request → Request Headers.
Tokens expire after 5 minutes; re-copy when you get 401. Use multipart form bodies for writes.

| Request | Token | Expect |
|---|---|---|
| POST `/api/practice/evidence` (skillId, notes, file) | barista | 201, `status PENDING`, `mediaUrl` |
| same, `file` omitted | barista | 400 `MISSING_FILE` |
| same, `fake.jpg` | barista | 413 `INVALID_MEDIA` |
| same, `too-big.jpg` | barista | 413 `INVALID_MEDIA` |
| same | trainer | 403 `FORBIDDEN` |
| POST `/api/practice/drafts` | barista | 201 `DRAFT`, `submissionDate` null |
| GET `/api/practice/drafts` / `history` | barista | 200, own rows only |
| GET `/api/practice/history` | trainer | 403 |
| GET `/api/practice/pending` | trainer | 200 with `mediaUrl` |
| GET `/api/practice/pending` | barista | 403 |
| GET `/api/practice/evidence/{id}/media` | owner barista | 200, `Content-Type`, `Cache-Control: no-store` |
| same | trainer | 200 |
| same | **barista2** | **403** |
| same | none | 401 |
| GET `/api/practice/evidence/999999/media` | barista | 404 `MEDIA_NOT_FOUND` |
| DELETE `/api/practice/drafts/{barista1 id}` | barista2 | 404 `NOT_FOUND` |

## Part 10 — Mobile and keyboard

DevTools device toolbar at **390×844** and **320×568**: tabs scroll horizontally, tables
scroll inside their own region, action buttons wrap, no page-level horizontal overflow,
delete dialog reachable. Then keyboard only: Tab through skill → file → notes → buttons;
Enter submits; View opens and Escape closes with focus restored; Delete dialog focuses
**Cancel** first.

## Part 11 — Record results

Tick only what you actually observed; copy the tables into the verification report and
save screenshots as `.agent/reports/evidence/uc04-upload-desktop.png`,
`uc04-drafts-mobile.png`, `uc04-trainer-media-desktop.png`, etc. Note the documented gaps
(BR-01/BR-02, no Range streaming, magic-byte-only validation, orphan-file window) and keep
UC-04 **IN_REVIEW** until review, hosted CI and merge are observed.

## Troubleshooting

| Symptom | Fix |
|---|---|
| Backend unhealthy, `Validate failed` / version 10 mismatch | Local DB still holds the pre-rename draft history. Owner-authorized dev-only reset: `down`, `docker volume rm brewskill_brewskill_postgres_data`, `up -d --build`. Never on a shared database |
| `required a bean of type PracticeMediaProperties` | `PracticeMediaConfiguration` missing or not scanned |
| `A practice media storage directory is required` | `brewskill.practice.media.directory` missing from `application.yml` |
| `Practice media storage is unavailable` | Compose env/volume or Dockerfile directory ownership missing |
| Valid 20–45 MB file rejected, small files fine | Gateway on the old 3 m limit → recreate gateway |
| `C.map is not a function` | Table body maps the state wrapper instead of `.data` |
| Video CSP error | Rebuild frontend with `media-src 'self' blob:` and hard-refresh the tab |
| 500 instead of 413 | Exception advice not global / not `@Order(-1)` |
| 401 everywhere in the API client | Token older than 5 minutes |
