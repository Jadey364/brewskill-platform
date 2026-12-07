# UC-04 — implementation trace and acceptance matrix

## Current integrated main41b2dd9 evidence — 2026-12-07

The owner-authorized UC03/PR7 integration supersedes the older matrix's missing
BR01/BR02, global Skill selector, V12 and unrun-test claims. Exact V14 Practice plus
adapted V15 Training are verified. The7 original Practice PostgreSQL tests pass in
the full306-test verify; full241 frontend tests and311+78 real API checks pass.
Programme/Skill/enrollment/activation are backend-derived; only eligible ACTIVE
assignments can create or submit evidence/Drafts. Final submit rechecks scope under
the shared locks. Submitted legacy keeps null refs and original authorized assessment;
scoped prior evidence remains assessable after closure. No scoring change.

Real browser flow covers Programme/Skill deep link→JPEG Draft→edit/replace MP4→submit
→own History/shared media→Trainer Assessment→50-to100% Training progress. Static PDF
browser upload/download and notifications/responsive checks passed. See
[current integration trace](uc03-manage-training-programs.md) and
[verification](../../.agent/reports/uc03-enhancements-verification.md).
Other-member review/hosted CI/publication remain open. Older observations below are
historical PR7-authoring evidence and are preserved, not current missing-feature claims.

## Historical PR7-authoring matrix

**Task IDs:** UC04-P / UC04-I / UC04-V · **Requirement:** FR-04, BR-01, NFR-01/03/04
**Owner:** Trần Nguyễn Minh Cường · **Other-member reviewer:** Võ Nguyễn Ngọc Bích (pending)
**Sources:** owner full-implementation request; report pages 12–13; conceptual Class
Diagram page 18 (`PracticeEvidence`, PENDING/ASSESSED); UI Design System.
Full-resolution external Class/Sequence sources remain unavailable — the tables map
implementation responsibilities, **not** fabricated UML message names.
**Deliverable identity:** working tree; no commit/PR/merge claimed by this document.

[Plan](../../.agent/plans/uc04-submit-practice-evidence-plan.md) ·
[API](../api/uc04-submit-practice-evidence.md) ·
[Verification](../../.agent/reports/uc04-submit-practice-evidence-verification.md) ·
[Manual guide](../testing/uc04-submit-practice-evidence-manual.md)

## Requirement / flow → code → test → evidence

| Requirement / flow | Code | Test | Observed evidence | Status |
|---|---|---|---|---|
| Main 1–2: My Training Programs → program skills | `PracticePage` skill `Select` fed by `GET /competency/skills` | route test (form render) | Skill dropdown listed Dosing/Shaking | **ADAPTED** — skill-based per owner decision; program flow MISSING (UC-03) |
| Main 3–4: Submit Evidence for a skill → upload form | `PracticePage` New Submission tab | route test | Form rendered with skill/file/notes | ADAPTED |
| Main 5: upload video/image + optional notes | `Input type="file" accept="image/jpeg,video/mp4"`, `Textarea`, `service.submitEvidence` FormData | `baristaUploadsJpgAndTrainerReviewsPendingMedia`, `mp4UploadIsAccepted...` | JPG 3 008 314 B and MP4 33 867 402 B stored | MATCH |
| Main 6: Submit | `handleSubmit(false)` → `POST /practice/evidence` |同上 | 201, notice shown | MATCH |
| Main 7: validate format/size, store securely, mark Pending, message | `validate()`, `PracticeMediaStorage.store`, `create(...,"PENDING")` | `missingInvalidAndOversizedFilesAreRejectedWithReportMessages` | "Evidence submitted successfully."; History `PENDING` | MATCH |
| Alt 5a: Save Draft (no status change) | `handleSubmit(true)` → `saveDraft` → `DRAFT`, `submissionDate` null | `draftLifecycleSaveEditSubmitAndDeleteRemovesFiles` | DRAFT row, null `submission_date` | MATCH |
| Alt 5b: Delete draft | `confirmDelete` → `DELETE /practice/drafts/{id}`; post-commit file removal | same | Row + file removed; DRAFT count 0 | MATCH (confirmation dialog added) |
| Exc 5.1: missing file | `PracticeFailure(400, MISSING_FILE)` | same | Exact report message (UI + API) | MATCH |
| Exc 5.2: invalid type or > 50 MB | `PracticeFailure(413, INVALID_MEDIA)`; `MaxUploadSizeExceededException` → 413 | same | Exact report message for PNG, oversize, renamed PNG | MATCH |
| BR-01: enrolled programs only | — | — | — | **MISSING** — UC-03 dependency, documented gap |
| NFR-01: private media, role-based access | `SecurityConfig` per-method matchers; `media()` owner/reviewer check; random keys; `no-store` | `roleAndOwnershipBoundariesAreEnforced`, `mp4UploadIsAccepted...` | barista2 empty lists; anonymous media 401 | MATCH (Trainer scope BR-02 still MISSING) |
| NFR-03: reliable large uploads, no data loss | streamed write + atomic move + transaction cleanup | `storedFileIsRemovedWhenTheDatabaseTransactionRollsBack` | 33 MB upload succeeded; media survived backend recreation | MATCH (automated rollback test **not yet run**) |
| NFR-04: optimized playback | whole-object blob fetch, `URL.createObjectURL` | — | Video played after CSP fix | **ADAPTED** — no Range/progressive streaming |
| UC-05 4.2: media unavailable | `PracticeFailure(404, MEDIA_NOT_FOUND)` | — | Message defined; live 404 not exercised | MATCH (code) / evidence pending |
| Extension: edit draft notes / replace media | `updateDraft`, `if (key != null) cleanup(key, previous)` | `draftLifecycle...` | Replace removed old file; notes-only kept it | ADAPTED (owner-requested) |
| Extension: submit draft later | `submitDraft` → `PENDING` + timestamp | `draftLifecycle...` | DRAFT→PENDING at 09:47:00 | ADAPTED |
| Extension: submission history | `listHistory` (`PENDING`,`ASSESSED`) | `uploadedEvidenceFlowsThroughAssessmentIntoAnalytics` | History showed PENDING then ASSESSED | ADAPTED |
| Extension: Trainer inline media review | `EvidenceMedia` shared with `AssessmentPage` | — | Image inline; video played; assess → analytics 90.00 | ADAPTED |
| Database: V12 forward migration | `V12__practice_evidence_media.sql` | `BrewSkillApplicationTests` (pending run) | 12 migrations `success=t`; media columns present | MATCH; **3 checks unconfirmed** |

## Sequence alignment (implementation responsibilities)

| Step | Lifeline | Code | Status |
|---|---|---|---|
| Barista opens Submit Evidence | Frontend | `PracticePage` `useEffect` → `/competency/skills` | MATCH |
| Select skill, attach file, notes | Frontend | `form` state, `fileRef`, `validate()` | MATCH |
| Submit | Frontend → Controller | `service.submitEvidence` → `@PostMapping("/evidence")` multipart | MATCH |
| Build upload DTO | Controller | `upload(MultipartFile)` → `MediaUpload` | MATCH |
| Authorize | Service → Identity | `requireBarista()` → `CurrentIdentityFacade` | MATCH |
| Verify skill exists | Service | `requireSkill()` native count on `competency_skills` | MATCH |
| Validate + store media | Storage | `store()` type/size/magic-byte, temp → atomic move | MATCH |
| Register cleanup | Service | `cleanup(key, null)` `TransactionSynchronization` | MATCH |
| Persist evidence | DAO | `saveAndFlush(new PracticeEvidence(...,"PENDING",...))` | MATCH |
| Return view | Controller | `ApiResponse.success(toView(...))` 201 | MATCH |
| Show success, refresh | Frontend | `setNotice`, `resetForm`, `setRefreshKey` | MATCH |
| Save draft | Service | `create(...,"DRAFT")`, `submissionDate` null | MATCH |
| Load drafts / history | Service → DAO | `findByBaristaIdAndStatusOrderByUpdatedDateDesc`, `findByBaristaIdAndStatusInOrderBySubmissionDateDesc` | MATCH |
| Replace draft media | Service | `ownedDraft`, `store`, `updateDraft`, `if (key != null) cleanup` | MATCH |
| Submit draft | Service | `submitDraft()` sets PENDING + timestamps | MATCH |
| Delete draft | Service → Storage | `delete` + `flush`; `afterCompletion(COMMITTED)` → `remove(key)` | MATCH |
| Owner/reviewer reads media | Controller → Service → Storage | `media(id)` role/owner check → `read(key)` → `ResponseEntity` bytes | MATCH |
| Trainer lists pending | Service | `requireReviewer()`, `findPendingEvidence()` | MATCH |
| Trainer opens detail | Service | `getPendingEvidenceWithCriteria` + `loadCriteria` native query | MATCH |
| Trainer assesses (UC-05) | Assessment → Practice | `protectForAssessment` → scores → `markAsAssessed` → analytics | MATCH |

## Acceptance checklist

- [x] Owner scope decisions recorded (skill-based, V12, avatar-pattern storage).
- [x] JPG and MP4 upload persisted privately; History shows PENDING.
- [x] Drafts: save, edit notes, replace media, submit, delete with confirmation.
- [x] Replace removes the old file; notes-only edit keeps it (volume-verified).
- [x] Report exception messages 5.1 and 5.2 verified in the UI and by content mismatch.
- [x] Trainer inline image/video review; assessment → ASSESSED → analytics → certification.
- [x] Ownership privacy (barista2 empty), anonymous media 401, media survives recreation.
- [x] V12 applied; V11 and teammate V10 unchanged and ordered first.
- [ ] Notes > 2000 characters check (6.7) exercised.
- [ ] `mvnw --batch-mode verify` incl. 7 `PracticeIntegrationTest` tests observed green.
- [ ] `npm run check` observed green after the upload-form route test update.
- [ ] `docker compose config --quiet` recorded for the final configuration.
- [ ] API denial matrix (403/404/413/401) exercised with real tokens.
- [ ] Mobile 390/320 and keyboard/dialog-focus evidence.
- [ ] Screenshots captured under `.agent/reports/evidence/`.
- [ ] V12 constraint discrepancy reconciled (re-check → V13 or doc narrowing).
- [ ] Other-member PR approval, hosted CI, authorized merge.

**UC-04 is IN_REVIEW, not DONE.** Trace statuses do not replace the task/UC Definition of Done.
