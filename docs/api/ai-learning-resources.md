# AI Learning Resources API and operations

All paths below are relative to `/api`. JSON responses use the existing BrewSkill envelope. Requests use the current access token. Library writes require an active Trainer or Manager. Program usage writers must have program scope. Learner endpoints require current self-enrollment and published usage. Unrelated programs and private versions return 404. Invalid input returns 400 and stale versions or illegal transitions return 409.

## Library and generation

| Method and path | Contract |
|---|---|
| GET `/learning/library` | Search by `search`, `category`, `skill`, `status`, `reusable`, and zero-based `page`. Returns up to 30 entries in stable order. |
| POST `/learning/library` | Multipart JSON `details` and PDF `source`. Includes resource `metadata` with `name`, `description`, `category`, and `skillIds`. Managers send `responsibleTrainerId`. |
| GET `/learning/library/{id}?version=n` | Preview the visible version, metadata, generation progress, reviews and scoped usage history. With no version the editor sees the latest draft or release. Other staff see the latest approved version. |
| PUT `/learning/library/{id}` | Multipart JSON `details` with current `version`, `metadata`, optional `content` and optional replacement PDF `source`. Creates a successor draft. A replaced source clears the old lesson and questions. Changed slides trigger a new render. |
| POST `/learning/library/{id}/generation` | Body `{"version":1}`. Queues a new draft for generation. Returns 202. |
| POST `/learning/library/{id}/generation/retry` | Body with the current failed `version`. Retries that draft. Returns 202. |
| POST `/learning/library/{id}/review` | Body with exact `version`, `action` and `comments`. Actions are `SUBMIT`, `APPROVE`, `REJECT`, and `REQUEST_REVISION`. Rejection and revision require reasons. Trainer and Manager approvals are ordered and must come from distinct accounts. |
| GET `/learning/library/{id}/versions/{version}/media/{kind}` | Authorized source PDF download, MP4 video or WebVTT captions. `kind` is `source`, `video` or `captions`. Responses use `Cache-Control: no-store`. |

Source files are static unencrypted PDFs of at most 2 MB and 100 pages. The source must have selectable text. Processing is capped at 90,000 extracted characters. Page references include a quotation checked against the corresponding PDF page.

## Program use and self-paced learning

| Method and path | Contract |
|---|---|
| GET/POST `/learning/programs/{program}/usages` | List program usage and its review history, or attach `{resourceId, version}` for independent approval. |
| POST `/learning/programs/{program}/usages/{id}/decision` | Body contains current usage revision as `version`, `action` and `comments`. Manager actions are `APPROVE`, `REJECT` and `PUBLISH`. Authorized staff can `RESUBMIT` rejected usage. Publishing requires an active program. |
| GET `/learning/learner/{program}` | List the currently enrolled Barista's published resource usage. |
| GET `/learning/learner/{program}/{usage}` | Published theory and current enrollment progress. |
| GET `/learning/learner/{program}/{usage}/media/{kind}` | Source, video or captions under the same learner rules. |
| POST `/learning/learner/{program}/{usage}/progress` | An optional zero-based `lesson` index, `videoPosition` in seconds and `videoCompleted`. |
| GET/POST `/learning/learner/{program}/{usage}/attempts` | Read paged score and coverage history, or start a practice attempt using the reviewed bank. |
| GET `/learning/learner/{program}/{usage}/attempts/{id}` | Read the learner's current open attempt and displayed option order. |
| POST `/learning/learner/{program}/{usage}/attempts/{id}/submit` | Submit zero-based displayed option positions in `choices`. The server grades and returns explanations. |
| GET `/learning/learner/{program}/{usage}/attempts/{id}/result` | Read the learner's previously graded attempt. |

A bank supplies `quizRules.count` from 1 to 30, `topicMinimums`, and optional exact `difficultyCounts` for EASY, MEDIUM and HARD. An empty difficulty map permits a flexible mix. Submission for review requires two distinct feasible selections. History remains pinned to the usage and approved bank. Scores record the rounded percentage of correct answers.

## AI and video setup

Set the following in the ignored server `.env` or the deployment environment, then recreate the backend with `docker compose up -d --build backend`. The Compose image uses Alpine 3.24 native Python, NumPy and ONNX Runtime packages with FFmpeg, eSpeak NG and fonts. Host JVM deployments also need a writable media directory. To use Kokoro outside Compose, provision the pinned artifacts with `backend/tts/provision-kokoro.sh` in the same directory as `render-kokoro.py` and set `LEARNING_KOKORO_SCRIPT` to its absolute path.

| Server setting | Purpose |
|---|---|
| `LEARNING_AI_ENABLED=true` | Enables the generation worker and local video rendering. Defaults to false. |
| `LEARNING_AI_API_KEY` | Existing server credential for the Gemini Free Tier project. Keep it in private environment configuration. |
| `LEARNING_AI_PROVIDER` | Defaults to `gemini`. |
| `LEARNING_AI_ENDPOINT` | Defaults to the HTTPS base URL `https://generativelanguage.googleapis.com/v1beta`. |
| `LEARNING_AI_MODEL` | Defaults to `gemini-3.5-flash-lite`. The selected Gemini model must support structured JSON output. |
| `LEARNING_TTS_ENGINE` | `kokoro` by default. Set `espeak` to choose the local fallback explicitly. |
| `LEARNING_VOICE` | eSpeak NG voice for the fallback, default `en-us`. |

Kokoro 82M v1.0 uses the quantized ONNX weights and the American English Heart (`af_heart`) voice at 0.95 speed. The Docker build provisions the immutable revision and verifies SHA-256 for the model, voice, vocabulary and Apache 2.0 license. Synthesis uses the CPU provider and local eSpeak phonemes with a single model session per render. FFmpeg applies two-pass loudness normalization and encodes 48 kHz AAC. Captions use measured speech samples and slides end on frame boundaries with a minimum four-second dwell. [Kokoro model](https://huggingface.co/hexgrad/Kokoro-82M) · [Pinned ONNX release](https://huggingface.co/onnx-community/Kokoro-82M-v1.0-ONNX/tree/1939ad2a8e416c0acfeecc08a694d14ef25f2231)
| `LEARNING_MEDIA_DIRECTORY` | Private persistent media directory. Compose uses the named learning media volume. |
| `LEARNING_FFMPEG`, `LEARNING_SPEECH` | Optional executable paths when running the backend directly. |

The backend sends numbered PDF text to `POST /models/{model}:generateContent` at the configured base URL. It sends the key in the `x-goog-api-key` header and requests JSON through `generationConfig.responseMimeType` and `responseJsonSchema`. Use non-confidential source material suitable for your project's Gemini Free Tier terms. [Model](https://ai.google.dev/gemini-api/docs/models/gemini-3.5-flash-lite) · [generateContent](https://ai.google.dev/api/generate-content) · [Structured output](https://ai.google.dev/gemini-api/docs/structured-output)

## Practical tutorials

| Endpoint | Effect |
|---|---|
| `GET /learning/practical-media?skill=&search=` | Staff catalogue search by skill and technique, description or tags. Approved assets are reusable by staff. The owner and Managers can also view unapproved assets. |
| `POST /learning/practical-media` | Multipart `details` JSON and `file`. Requires skill, technique, description, classification, tags, author, license or ownership, and attribution. The optional HTTPS source URL is metadata. Accepts H.264 MP4 of 1–60 seconds, PNG or JPEG up to 10 MiB. |
| `GET /learning/practical-media/{id}/file` | Private authorized preview of stored bytes. |
| `POST /learning/practical-media/{id}/review` | A Manager other than the uploader submits `APPROVE` or `REJECT` and an optional approval or required rejection comment. |
| `POST /learning/library/{id}/practical-generation` | Queues source-grounded lessons, questions and a practical storyboard with optional media matches. Uses the existing job lease, version command and bounded Gemini retry policy. |
| Existing versioned `PUT /learning/library/{id}` | Accepts optional `content.tutorial` with objectives, equipment, practice and cited scenes. A scene has a correct demonstration, optional mistake comparison and optional reference image. Only approved, skill-matched asset IDs qualify. |
| Existing staff and learner media endpoints with kind `chapters` | Private JSON chapter intervals in milliseconds for a rendered practical video. |

A practical scene can supply `animation` with a registered `technique` and its three ordered `beats`. A beat supplies `action`, its minimum playback time `seconds` (2–12), and `narration` (up to 200 characters). The registry determines the equipment and motion. The scene supplies annotations and required PDF citations. Gemini chooses among the eleven registered technique templates in the same practical generation request: preparation, dose and grind, distribution and tamp, extraction, troubleshooting, cleaning practice, milk steaming, microfoam inspection, beverage assembly, steam-wand hygiene and grinder hygiene. The server checks the motion sequence, timing and source relevance before rendering. The procedure-specific units and measurements remain governed by the approved recipe.

To refresh the visuals from an already rendered version, send `rerenderVideo: true` in the versioned edit request with the current stored metadata and version. Omit replacement PDF and content. The worker renders the exact saved storyboard, narration text and quiz into a successor draft without Gemini. The previous version and its media remain intact.

Supported templates cover preparation, dose and grind, distribution and tamp, extraction, troubleshooting, cleaning and practice, milk steaming, microfoam inspection, beverage assembly, steam-wand hygiene and grinder hygiene. The rendered frames and learner guide identify a procedural simulation. Approved videos and images are optional supplements for those scenes. Scenes with neither a supported simulation nor a relevant approved demonstration have no finished practical video and cannot enter review. A generated storyboard is retained when the job reports `MISSING_MEDIA`. Staff can edit the simulations and render a successor without calling Gemini again. Existing review, version pinning and program usage approval continue to apply.

The observed project limits are 15 requests per minute, 250,000 tokens per minute and 500 requests per day. Google enforces the project's actual quota and billing tier. Each request has a 65-second deadline and there is at most one automatic retry. For a retryable 5xx, the worker uses the longer of Gemini's `Retry-After` and `google.rpc.RetryInfo` hints, up to 20 seconds. With neither hint, it waits a randomized three to five seconds. Temporary connection failures and timeouts retain the one-second delay. A 429 is only retried when the provider supplies an eligible hint of at most five seconds, and daily quota failures require a manual retry after reset. Truncated or invalid output is reported as a failed job. [Gemini retry strategy](https://ai.google.dev/gemini-api/docs/troubleshooting#retry-strategy)

Use `gemini_attempt` and `learning_job` backend logs filtered by the resource ID and version to diagnose failures. A generation job is keyed by this pair. The logs record exact HTTP status, a classified provider error, timings, retry decisions, request sizes and token counts. Credentials, payloads, response bodies and PDF text are excluded.

Back up PostgreSQL along with the existing Training PDF volume and the learning media volume. An expired worker lease is marked failed so a stale worker cannot publish its output.
