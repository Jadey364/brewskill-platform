# AI Learning Resources traceability

Source: approved task A–F, the UC-03 assignment and program behavior on report page 11, and the conceptual class links on page 18. See the [feature design](../design/ai-learning-resources.md) for the additive use case, sequence and persistence design, and the [API and setup](../api/ai-learning-resources.md) for endpoint contracts.

| Approved requirement | Implementation | Evidence |
|---|---|---|
| A · PDF to lesson, narration and question bank | `LearningSourceText`, `LearningGeneration`, `OpenAiLearningContent`, `NarratedSlides`, private media and resource detail preview | Worker lease and retry integration, source quotation rejection, real MP4/AAC/VTT pipeline |
| B · Distinct Trainer and Manager review | `LearningResourceServiceImpl.review`, version decisions and append-only review entries | Ordered role checks, stale review, exact-version approval, reason validation |
| C · Reusable versioned library | V18 resource and version tables, `LearningResourceStore`, library search and version pages | Scoped search, private draft denial, source download, latest/approved split |
| D · Program usage approval | Program-scoped usages, pinned version and independent audit | Trainer scope, Manager-only publication, inactive usage, published version retention |
| E · Barista learning and progress | Assigned-program online learning tab, learner projection, progress and media endpoints | Self-enrollment denial, source/media authorization, lesson/video progress |
| F · Practice across approved question sets | `LearningQuiz`, persisted selections and grading, learner results projection | Quota feasibility, distinct consecutive sets, answer projection, server scoring and knowledge coverage |

See the [verification report](../../.agent/reports/ai-learning-resources-verification.md) for executed checks and integration limits.
