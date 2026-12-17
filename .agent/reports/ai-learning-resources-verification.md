# UC-03 AI Learning Resources verification

Date: 2026-12-17. Responsible member: Võ Nguyễn Ngọc Bích. Required other-member reviewer: Trần Nguyễn Minh Cường. Branch: `feature/ai-learning-resources`, based on fetched `origin/main` at `9bc2307`. See [scope and authorization](../plans/ai-learning-resources-plan.md) and [traceability](../../docs/traceability/ai-learning-resources.md).

| Area | Observed outcome |
|---|---|
| Backend | `mvnw.cmd --batch-mode spotless:apply verify` passed with 341 tests, zero failures and zero skips. Java 17 and PostgreSQL 17.11 Testcontainers. |
| Backend focused cases | `LearningQuizTest` passed all 3 cases. `LearningResourceIntegrationTest` passed its PostgreSQL workflow and authorization scenario. |
| Migration | `TrainingMigrationTest` verified the fresh schema and retained upgrades, including V17 → V18. It compared applied checksum history and verified preserved legacy rows. |
| Frontend | `npm ci --no-audit`, `npm run lint`, `npm run test:run -- --maxWorkers=2 --testTimeout=15000`, and `npm run build` passed. All 287 tests passed. Vite reported a main bundle size warning. |
| Compose | `docker compose config --quiet` passed. An independent `brewskill-ai-verify` project became healthy at loopback port 28080 with separate PostgreSQL and media volumes. |
| Gateway | 21 smoke assertions passed against the isolated Compose stack. |
| Browser | An enrolled Barista navigated to the published lesson, played the 1280 × 720 clip to 4.76 seconds with the caption track loaded, and submitted a real practice attempt. The UI showed 100%, explanations, latest score and best score. A signed-out direct learning URL restored its destination after login. |
| Staff browser | The responsible Trainer opened the library, distinguished draft version 4 from latest approved version 3, selected the published version, and saw its decisions, question bank and program usage history. |
| Version and scope | Gateway and integration checks covered fabricated PDF citations, lossless authorized PDF download, private drafts, Trainer assignment, unenrolled learners, reviewer order and distinct identity, independent reuse decisions, rejection with a reason, resubmission and stale versions. |
| Actual media | FFmpeg decoded both H.264 video and AAC narration from the delivered MP4. The WebVTT response contained timed cues and native browser track loading succeeded. The media response used `no-store`. |
| Quiz | Exact approved question and option order were used for server grading. Repeated attempts used distinct sets, no attempt exposed answers before submission, and scores and topic coverage were persisted. |

The gateway used a source-grounded fixture for the provider output and ran the actual PDF validation, render worker, API and database. No live AI key was present. The live Responses request, model availability under a deployer's account, and provider output quality remain unverified. The missing-key failure path returned 503. The new path limits source uploads to 2 MB, and scanned PDFs need OCR before upload.

V18 was tested in isolation. The original V1–V17 files match the fetched base. No PR, hosted CI or Cường review evidence exists. The full Definition of Done remains open.
