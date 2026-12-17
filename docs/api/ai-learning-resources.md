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

Set the following in the ignored server `.env` or the deployment environment, then recreate the backend with `docker compose up -d --build backend`. The repository's Compose build installs FFmpeg, eSpeak NG and fonts. Host JVM deployments need equivalent binaries and a writable media directory.

| Server setting | Purpose |
|---|---|
| `LEARNING_AI_ENABLED=true` | Enables the generation worker and local video rendering. Defaults to false. |
| `LEARNING_AI_API_KEY` | Server credential for text generation. Set it in private environment configuration. |
| `LEARNING_AI_PROVIDER` | Defaults to `openai`. Use `openai-compatible` only for an HTTPS service implementing the same Responses API schema. |
| `LEARNING_AI_ENDPOINT` | Defaults to `https://api.openai.com/v1/responses`. Control this endpoint through server configuration. Extracted PDF text is sent here when an authorized user starts generation. |
| `LEARNING_AI_MODEL` | Defaults to `gpt-5.4-mini`. The selected model must support structured Responses output. |
| `LEARNING_VOICE` | eSpeak NG voice, default `en-us`. |
| `LEARNING_MEDIA_DIRECTORY` | Private persistent media directory. Compose uses the named learning media volume. |
| `LEARNING_FFMPEG`, `LEARNING_SPEECH` | Optional executable paths when running the backend directly. |

OpenAI contract references: [Responses structured outputs](https://developers.openai.com/api/docs/guides/structured-outputs?api-mode=responses) and [GPT-5.4 mini](https://developers.openai.com/api/docs/models/gpt-5.4-mini).

Back up PostgreSQL along with the existing Training PDF volume and the learning media volume. Retry a failed current generation from the staff resource page. An expired worker lease is marked failed so a stale worker cannot publish its output.
