# AI Learning Resources design

## Use cases

1. A Trainer creates a resource with a static theory PDF and their own Trainer assignment. A Manager creates one with an eligible responsible Trainer. Staff can search the library by metadata, skill and version status. Staff can reuse approved versions. The responsible Trainer and Managers can inspect version history and draft content.
2. An authorized editor starts asynchronous generation. The server extracts numbered PDF pages, requests structured theory, slides and a question bank, verifies page quotations, and renders slides, narration and captions. Failure is visible and retryable. Source replacement and regeneration create drafts with new version numbers.
3. An authorized editor submits an exact draft. Its responsible Trainer approves professional content first. A distinct Manager gives final approval. A reviewer can request revisions or reject with a reason. Changes create a successor draft and retain all prior decisions. An approval applies only to its recorded content version.
4. A Manager or a program's assigned Trainer attaches an approved version. A Manager independently approves and publishes the usage. Attaching another version creates another usage with its own decisions. Existing program associations continue to point to their original versions.
5. An enrolled Barista opens a published usage in their assigned program, reads the theory, watches or replays the video, and records progress. Attempts use approved questions from the pinned version. Each submission returns the score and answer explanations. History includes latest and best scores, topics and coverage.

## Sequence

```mermaid
sequenceDiagram
    participant E as Editor
    participant L as Learning resource service
    participant DB as PostgreSQL
    participant W as Generation worker
    participant AI as Text provider
    E->>L: Upload source and create draft
    L->>DB: Store resource identity and version 1
    E->>L: Queue generation for current version
    L->>DB: Append draft and queue job
    W->>DB: Claim job with a bounded lease
    W->>AI: Request structured content from extracted pages
    W->>W: Verify citations and render narrated slides
    W->>DB: Save content and private asset references for claimed draft
    E->>L: Submit exact completed draft
    L->>DB: Record Trainer decision then distinct Manager decision
    L->>DB: Attach approved version and audit program usage
    L->>DB: Record Manager usage approval and publication
```

## Class and persistence boundaries

- A resource owns a sequence of version snapshots. Metadata, competency mappings, PDF and generated content belong to each version. Review records reference a version plus reviewer identity, role, decision, explanation and time. The resource records a latest version pointer. The latest approved version is computed from accepted version states.
- A generation job belongs to an exact version. An expired claim fails with a retryable state. Jobs run outside the HTTP transaction. Worker output can be saved only for the active claim. Extraction uses bounded PDFBox input. The configured text provider receives extracted text only. Server-rendered slides, local speech synthesis and FFmpeg produce H.264/AAC MP4 and WebVTT.
- Program usage references the exact resource ID and version. Usage history and decisions remain independent of content review. Program authorization uses the owning Training module's current assigned Trainer and Barista enrollment.
- Progress belongs to an enrollment and usage. Each quiz attempt records the enrollment activation, bank version, ordered question positions and option positions. The same immutable bank supplies server grading and explanations. Selection satisfies requested difficulty counts and minimum topic coverage, favors unseen and weak topics, and tests feasibility with a distinct alternative set. Practical assessment and certification continue to use their existing data and calculations.

## Practical tutorial extension

The Training media catalogue stores privately uploaded, rights-documented videos and reference images. A distinct Manager approves the immutable upload. The worker offers a bounded set of approved, skill-matched technique descriptions and IDs to Gemini with the numbered source pages. Server validation checks the AI selection against that set and checks role, category, skill and source citations. Manual assignments use the same approval and skill rules.

The optional versioned tutorial stores objectives, equipment, practice and sequential scenes. If a required correct-technique clip is missing, the worker saves the storyboard without a video and the submission guard keeps the version in draft. With complete assignments, the same leased worker composes a branded opening, local clips, optional diagrams and technique comparisons, Kokoro narration, WebVTT and timed chapters. The footage plays at its original rate. The output reuses the private learning media volume and is capped at 64 MiB for a practical video.

An editor can complete the storyboard or revise assignments in a successor draft. Trainer review and distinct Manager approval apply to that exact version. Program publication still requires an independent Manager decision. The learner receives the compiled video, transcript, chapter navigation, checklists and credits through the existing published and enrolled view. Theory quizzes and practical assessment retain separate data and scoring.

### Procedural simulations

Each supported technique maps to fixed equipment and exactly three motions. Gemini selects a technique and proposes motion narration and bounded display times. The worker validates the sequence and cited source, draws 1280 × 720 Java2D frames and passes them to the existing FFmpeg render. Per-motion duration expands only when needed to retain narration. Captions use the actual synthesized sample counts. The leased worker releases staged frame files after each motion and the existing private workspace cleanup handles interruption and failure.

Supported simulations can render with an empty approved media catalogue. Approved clips and reference images remain supplementary. Scenes beyond the registry need an approved demonstration and stay in draft until supported. The generated video is explicitly marked as a schematic simulation. The registry represents technique and qualitative comparisons. It does not estimate tamp force, predict flow or replace Trainer verification.

The instructional renderer uses consistent Java2D equipment, hand grips, close-ups, annotated cutaways and simulated displays. Reading values appear only when drawn from a cited example recipe, and elapsed time on the display is labeled as compressed. Motion windows use the sample positions of the corresponding narration cues. The practical export analyzes decoded AAC after muxing. If a peak exceeds the delivery ceiling, the worker re-encodes from the original narration PCM with bounded peak correction and verifies the final MP4 before saving it.
