# Practice evidence media storage — operations guide

## Canonical integrated storage verification — 2026-12-07

Owner-authorized canonical8080 deployment now mounts private volume
brewskill_brewskill_practice_media_data at /var/lib/brewskill/practice-media and
brewskill_brewskill_training_document_data at /var/lib/brewskill/training-documents,
alongside the unchanged original avatar/PostgreSQL volumes. All3 file paths are
writable by existing nonroot UID100/GID101. Canonical had0 files/0 evidence before
deployment; empty contents and all business rows remain. No review media/fixtures
were imported. New JPEG/MP4/PDF writes were tested only on the separate restored
canonical rehearsal using the exact deployed image (311+78 API checks), not by
mutating canonical business data. Existing8094/8096 volumes/containers remain intact.

Practice52MiB gateway/50MiB file/52MiB multipart bounds and Training PDF11MiB gateway/
10MiB document bounds are active; nginx -t passes. Scoped Trainer media access now
uses TrainingParticipationFacade for associated records; legacy reviewer policy is
retained. V14 Practice and V15 Training checksums are recorded in the migration ledger.
The existing backup/rollback/limits below still apply. Current evidence is in the
[canonical verification](../../.agent/reports/uc03-enhancements-verification.md).

**Owner:** Trần Nguyễn Minh Cường (deployment / shared media infrastructure)
**Scope:** UC-04 practice evidence media. Avatar storage is documented separately in
[LOCAL_ADMIN_PROFILE](LOCAL_ADMIN_PROFILE.md) and the Profile API.

## Model

Private local filesystem, following the approved avatar pattern. No object storage,
public bucket, CDN or media microservice. Files are reachable **only** through the
authenticated endpoint `GET /api/practice/evidence/{id}/media`, which checks that the
caller is the owning Barista or a Trainer/Manager and returns bytes with
`Cache-Control: no-store`. There is no static file route and no directory listing.

| Item | Value |
|---|---|
| Config key | `brewskill.practice.media.directory` |
| Environment variable | `PRACTICE_MEDIA_DIRECTORY` |
| Native default | `../private-assets/practice-media` (ignored by Git) |
| Compose path | `/var/lib/brewskill/practice-media` |
| Compose volume | `brewskill_practice_media_data` |
| Container user | nonroot `brewskill` (directory created and chowned in `backend/Dockerfile`) |
| Key format | `<uuid>.jpg` or `<uuid>.mp4` (max 48 chars) |
| Client filename | never stored or returned; `originalFilename` holds the internal key |

## Limits (all layers must agree)

| Layer | Setting |
|---|---|
| Browser | `accept="image/jpeg,video/mp4"`, type allowlist, 50 MB check |
| Gateway `/api/practice/` | `client_max_body_size 52m`, `proxy_send_timeout`/`proxy_read_timeout` 120 s |
| Gateway other `/api/` | `client_max_body_size 3m` (unchanged) |
| Tomcat | `server.tomcat.max-swallow-size: 52MB` |
| Spring | `max-file-size: 50MB`, `max-request-size: 52MB`, `file-size-threshold: 0` |
| Storage adapter | declared and streamed cap 52 428 800 bytes |
| Database | `practice_evidence_media_check`: type + `media_size BETWEEN 1 AND 52428800` |
| Frontend CSP | `media-src 'self' blob:` (video), `img-src 'self' data: blob: …` (image) |

Changing the size limit requires updating **every** row; a single stale layer rejects
otherwise-valid uploads.

## Lifecycle and failure behaviour

1. Bytes stream to `upload-*.tmp` inside the storage directory; the first 16 bytes are kept.
2. Content is validated (JPEG `FF D8 FF`; MP4 `ftyp` + brand allowlist), then atomically
   moved to the final UUID key. The temporary file is deleted on any failure.
3. The database row is written in the same transaction.
   - **Rollback** → the new file is deleted.
   - **Commit** → a replaced or deleted file is removed.
   - Notes-only draft edits register no cleanup, so the attached file is preserved.
4. Reads validate the key format and refuse symbolic links.

**Orphan window.** A process crash between file write and commit, or a failed post-commit
delete, can leave an unreachable file. It is never publicly addressable. Cleanup failures
log a generic warning. **No automatic cleanup job exists** — this is a documented limit
shared with avatars.

## Backup and recovery

- The media volume and the PostgreSQL volume must be backed up **together**: rows reference
  keys, and keys without rows (or rows without keys) are inconsistent.
- A missing file surfaces as `404 MEDIA_NOT_FOUND` with the report message
  "Media file could not be loaded. Please try again later or contact support."
- Recreating the backend container preserves the volume:

```powershell
docker compose -p brewskill up -d --force-recreate backend
```

- `docker compose -p brewskill down` stops the stack and **retains** volumes.
- Never use `down -v`, `docker volume rm` on media/Postgres, or Flyway repair/clean to
  resolve an application problem. The only authorized volume recreation in this project
  was the disposable local dev database during the V10→V11 renumbering.

## Inspection (read-only)

```powershell
docker volume ls | findstr practice
docker exec brewskill-backend-1 ls -la /var/lib/brewskill/practice-media
docker exec -it brewskill-postgres-1 psql -U brewskill -d brewskill -c "SELECT id, status, media_key, media_type, media_size FROM practice_evidence ORDER BY id;"
```

Row count and file count should agree, except for legacy URL rows (no file) and any
documented orphan. Do not delete files by hand while the application is running.

## Native development

`scripts/Start-Backend.ps1` maps `PRACTICE_*` from the ignored root `.env`. Add privately:

```dotenv
PRACTICE_MEDIA_DIRECTORY=../private-assets/practice-media
```

The directory must be writable by the developer account. It is Git-ignored; never commit
uploaded evidence.

## Deployment checklist (beyond trusted local use)

- [ ] Persistent, backed-up volume with correct nonroot ownership.
- [ ] HTTPS termination and `AUTH_COOKIE_SECURE=true`.
- [ ] Gateway/Tomcat/Spring/storage/DB limits aligned and load-tested at the 50 MB boundary.
- [ ] Reverse-proxy body limits and timeouts reviewed for slow mobile uploads.
- [ ] Monitoring for storage capacity and `PRACTICE_STORAGE_UNAVAILABLE` / `MEDIA_NOT_FOUND` rates.
- [ ] Decision recorded on object storage, replication, Range streaming and orphan cleanup
      before scaling beyond a single node (currently out of scope).

Production TLS, capacity and live provider checks are **not** verified by the local
UC-04 evidence.
