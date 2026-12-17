# UC-03 Practical Learning Videos

Status: IN_REVIEW · 2026-12-17 · `feature/ai-learning-resources`

Responsible member: Võ Nguyễn Ngọc Bích. Reviewer: Trần Nguyễn Minh Cường.

## Approved source and flow

The owner-approved practical-video task extends [UC-03 Learning Resources](../../docs/design/ai-learning-resources.md). The stored Espresso demo PDF supports the two-page proof storyboard. The existing design records the source and review flows. The full external diagrams remain unavailable; this plan adds the practical branch to the inspected design.

1. Trainer uploads owned or licensed media with technique, classification, skill and attribution. A distinct Manager reviews the exact upload. The API limits approved reuse and scopes pending and rejected media to their uploader and Managers.
2. Trainer requests a practical draft. The leased worker sends only source text and bounded, skill-matched approved metadata to the existing Gemini adapter. Each scene cites verified PDF text. Unknown and ineligible references cannot become render inputs.
3. Save a storyboard with missing-media warnings when any required clip is absent. An authorized Trainer assigns eligible media in a successor draft. With verified clips for every scene, render a playable private video, narration, captions and chapters.
4. Apply the existing Trainer approval, distinct Manager approval and independent usage publication to the exact resource version. Learners receive the composite media and instructional projection through their existing enrollment scope.

## Ownership and affected files

| Path or layer | Owner | Change | Authorization |
|---|---|---|---|
| Training DTO/service/controller/domain/DAO/storage and frontend feature | Bích | Practical media, storyboard, render and learner projection | Owner-approved practical-video task |
| `V19__practical_learning_media.sql` and `SecurityConfig.java` | Bích with Cường review | Additive migration and narrowly scoped staff routes | Owner confirmed V19, security and compatible learning contracts |
| `deployment/nginx/default.conf` | Bích with Cường review | 11 MiB multipart envelope for the practical media upload route | Owner explicitly confirmed 10 MiB file limit |
| Tests, design/API and evidence | Bích | Regressions, verification and storyboard | Cường review |

Local and cached refs contain no V19. The read-only remote branch tip inventory matches the cached refs. V18 is immutable. No changes to Practice, Assessment, Analytics, Certification or shared frontend contracts.

## Persistence, UI and rendering

V19 adds immutable media metadata and review decisions. Existing resource version JSON stores an optional storyboard. A nullable JSON property preserves pre-V19 theory content. The generation job gains a practical mode. Asset IDs refer to immutable, reviewed bytes. Store uploads under the existing private media volume.

The worker validates correct-video coverage before rendering. Each action scene uses its approved clip at original playback speed, with a short freeze only when narration extends past the clip. An optional image or diagram can accompany a scene introduction, and optional mistake footage receives a separate label and correction. Compose branded title, visual labels, H.264/AAC, WebVTT and chapter timestamps with existing local tools. Timing derives from clip and speech durations. Trainer and learner views reuse existing Training pages and player. Quiz scoring and practical assessment remain separate.

## Verification and completion

Verify upload size/format, scope, review, asset allowlist, incomplete storyboard persistence, version isolation, render/lease and playback. Use explicitly labeled test fixtures for technical checks. Require real approved demonstration footage and Trainer and Manager review before claiming a practical tutorial. Record gates and resource costs in the verification report.

## Autonomous procedural animation follow-up

The revised owner task permits clearly labeled simulated demonstrations. The Espresso PDF and existing storyboard supply the technique and verification sources. Approved media can supplement supported animations. Unsupported scenes retain the missing-demonstration guard. Trainer verification of simulation accuracy precedes Manager approval and independent program usage approval.

Use headless Java2D vector geometry in Training, then encode with the existing local FFmpeg path. Java2D already provides fonts and drawing in the deployed JVM. A Python animation renderer would add drawing or rasterization packages and a second rendering boundary. Keep Python for the existing Kokoro runtime. The initial benchmark uses the stored tamping storyboard and zero Gemini requests.

| Path or layer | Owner | Change | Authorization |
|---|---|---|---|
| Training render, validation, Gemini schema and adaptive UI | Bích | Bounded object and action registry, animated MP4 and simulation label | Revised owner task and existing compatible `/learning` approval, Cường review |
| Versioned tutorial JSON and existing render job | Bích | Optional simulation specification in the existing JSON snapshot | Compatible extension. No migration or shared runtime configuration needed |
| Tests and evidence | Bích | Benchmarks, render and provider fixtures, existing review gates | Cường review |

Validate motion order, duration, supported shapes and source evidence before rendering. Runtime command arguments are fixed by code. Store only the versioned result and sidecars. Maintain the existing lease and workspace cleanup paths. The proof demonstrates visible tamping, compression and a level-versus-tilted comparison.

## Instructional visual and audio follow-up

Bích owns the Training renderer and compatible draft-edit contract. Cường reviews. Use the saved six-scene Espresso storyboard and existing source citations. First compare the tamping close-up with the existing MP4 using the same encoded narration. Then render a successor draft from the exact saved content through the authorized versioned edit workflow.

Use reusable Java2D equipment and hand illustrations, close-ups, action annotations and cue-derived motion timing. Preserve the simulation label. Physical readings must be supported by source citations and shown as an example. Analyze the final decoded AAC and apply bounded corrective encoding when needed. Preserve the existing Kokoro runtime and narration, generation worker, private storage, approval and publication rules. The change requires no migration, provider, shared deployment or frontend changes.

## Module completion checklist

The owner-approved completion task extends the practical registry and connects its existing review and study flow. The feature remains IN_REVIEW. Bích owns the Training module and compatible learning contracts. Cường reviews the result. The external diagrams remain unavailable. The existing design and traceability document the inspected contracts and exact-version review flow.

- [x] Extend the registered, cited three-motion simulations to milk preparation, microfoam comparison, beverage assembly and equipment hygiene. The registry now contains eleven bounded templates, and the animation regression covers every registered technique's visible motion.
- [x] Connect the full generation and saved-content rerender actions in the staff workspace. Theory-only generation, practical generation, exact-version rerendering and unsupported-scene correction use the existing version and review boundaries.
- [x] Expose real worker stages and actionable failures. The persisted job stages include source reading, content and quiz validation, rendering, missing media, provider, source, validation and render failures; lease, stale-write, cancellation, cleanup and retry paths are covered by focused checks.
- [x] Verify immutable Trainer and distinct Manager review, independent usage review and publication, learner enrollment scope, chapter/caption playback, source access, transcript/checklist and server-graded quiz review through the existing regression and isolated runtime evidence.
- [x] Run the full quality gates and an isolated multi-category HTTP provider fixture through the production Gemini adapter and worker. The fixture and live provider attempts are recorded separately in the verification report; successful live practical generation and human technique acceptance remain review gates.

| Path | Owner | Intended work |
|---|---|---|
| Training DTO, simulation registry, renderer and worker | Bích | Add compatible enum values and bounded motions. Preserve existing snapshots, media worker, provider and retry policy. |
| Training service, controller and store | Bích | Extend existing authorized generation commands and enforce the current version and claim before changing job state. No migration. |
| Training editors and previews | Bích | Connect existing generation, supported templates, review and learner controls. No shared frontend changes. |
| Training regressions and local verification | Bích | Exercise the exact-version API, real isolated runtime and supported categories. Use a test-only Gemini HTTP endpoint outside production configuration. |
| Learning API, design, traceability and evidence | Bích | Record compatibility, fixture/live differences and pending acceptance. |

Review remains independent from generation. Practice evidence, practical competency scores, analytics and certifications keep their existing contracts and rules.
