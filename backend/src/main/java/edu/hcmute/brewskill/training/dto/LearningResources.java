package edu.hcmute.brewskill.training.dto;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class LearningResources {
    private LearningResources() {}

    public record Metadata(String name, String description, String category, List<Long> skillIds) {}

    public record Edit(
            Integer version,
            Long responsibleTrainerId,
            Metadata metadata,
            Content content,
            Boolean rerenderVideo) {
        public Edit(
                Integer version, Long responsibleTrainerId, Metadata metadata, Content content) {
            this(version, responsibleTrainerId, metadata, content, false);
        }
    }

    public record Command(Integer version, String action, String comments) {}

    public record Citation(int page, String quote) {}

    public record Lesson(String title, String text, List<Citation> sources) {}

    public record Slide(
            String title, List<String> points, String narration, List<Citation> sources) {}

    public enum Difficulty {
        EASY,
        MEDIUM,
        HARD
    }

    public record Question(
            String prompt,
            String topic,
            Difficulty difficulty,
            List<String> options,
            int correctOption,
            String explanation,
            List<Citation> sources) {}

    public record QuizRules(
            int count,
            Map<String, Integer> topicMinimums,
            Map<Difficulty, Integer> difficultyCounts) {}

    public record Content(
            List<Lesson> lessons,
            List<Slide> slides,
            List<Question> questions,
            QuizRules quizRules,
            Tutorial tutorial) {
        public Content(
                List<Lesson> lessons,
                List<Slide> slides,
                List<Question> questions,
                QuizRules quizRules) {
            this(lessons, slides, questions, quizRules, null);
        }
    }

    public record Tutorial(
            List<String> objectives,
            List<String> equipment,
            List<String> practice,
            List<Scene> scenes) {}

    public record Scene(
            String title,
            String action,
            String narration,
            String quality,
            String safety,
            String mistake,
            String correction,
            String mediaRequirement,
            UUID demonstration,
            UUID comparison,
            UUID visual,
            List<Citation> sources,
            Animation animation) {
        public Scene(
                String title,
                String action,
                String narration,
                String quality,
                String safety,
                String mistake,
                String correction,
                String mediaRequirement,
                UUID demonstration,
                UUID comparison,
                UUID visual,
                List<Citation> sources) {
            this(
                    title,
                    action,
                    narration,
                    quality,
                    safety,
                    mistake,
                    correction,
                    mediaRequirement,
                    demonstration,
                    comparison,
                    visual,
                    sources,
                    null);
        }
    }

    public enum Technique {
        PREPARE,
        DOSE_GRIND,
        DISTRIBUTE_TAMP,
        EXTRACT,
        TROUBLESHOOT,
        CLEAN_PRACTICE,
        STEAM_MILK,
        CHECK_MICROFOAM,
        ASSEMBLE_BEVERAGE,
        CLEAN_STEAM_WAND,
        CLEAN_GRINDER
    }

    public enum Motion {
        INSPECT,
        WIPE,
        CHECK_DRY,
        SET_SCALE,
        ADD_GROUNDS,
        CHECK_DOSE,
        DISTRIBUTE,
        PRESS,
        CHECK_LEVEL,
        LOCK,
        POUR,
        RECORD_YIELD,
        COMPARE_FLOW,
        ADJUST_GRIND,
        RECORD_CHANGE,
        DISCARD_PUCK,
        CLEAN,
        RECORD_PRACTICE,
        PREPARE_PITCHER,
        AERATE,
        TEXTURE,
        COMPARE_TEXTURE,
        SWIRL_PITCHER,
        CHECK_MICROFOAM,
        MEASURE_INGREDIENTS,
        POUR_MILK,
        INSPECT_BEVERAGE,
        STOP_STEAM,
        WIPE_WAND,
        PURGE_WAND,
        ISOLATE_GRINDER,
        BRUSH_GRINDER,
        CHECK_GRINDER
    }

    public record Animation(Technique technique, List<Beat> beats) {}

    public record Beat(Motion action, int seconds, String narration) {}

    public record Chapter(String title, long startMs, long endMs) {}

    public record PracticalMediaInput(
            Long skillId,
            String technique,
            String description,
            String classification,
            String tags,
            String author,
            String license,
            String attribution,
            String sourceUrl) {}

    public record PracticalMedia(
            UUID id,
            long ownerId,
            PracticalMediaInput details,
            String kind,
            String mimeType,
            long sizeBytes,
            int durationMs,
            String status,
            Long reviewerId,
            String reviewNote,
            Instant reviewedAt) {}

    public record TutorialGuide(
            List<String> objectives,
            List<String> equipment,
            List<String> practice,
            List<Instruction> steps,
            List<MediaCredit> mediaCredits) {}

    public record MediaCredit(
            String technique,
            String author,
            String license,
            String attribution,
            String sourceUrl) {}

    public record Instruction(
            String title,
            String action,
            String narration,
            String quality,
            String safety,
            String mistake,
            String correction,
            boolean simulated) {}

    public enum ContentStatus {
        DRAFT,
        TRAINER_REVIEW,
        MANAGER_APPROVAL,
        REVISION_REQUESTED,
        REJECTED,
        APPROVED,
        PUBLISHED;

        public boolean reusable() {
            return this == APPROVED || this == PUBLISHED;
        }
    }

    public record LibraryItem(
            long id,
            int latestVersion,
            Integer latestApprovedVersion,
            int visibleVersion,
            Metadata metadata,
            ContentStatus status,
            long creatorId,
            long responsibleTrainerId,
            Instant createdAt,
            boolean canEdit) {}

    public record VersionInfo(
            int version,
            Metadata metadata,
            ContentStatus status,
            String sourceName,
            long createdBy,
            Instant createdAt,
            Instant generatedAt,
            Instant reviewedAt,
            boolean videoAvailable) {}

    public record Audit(
            long reviewerId, String role, String decision, String comments, Instant decidedAt) {}

    public record Generation(String status, String stage, String error, Instant updatedAt) {}

    public record ResourceView(
            LibraryItem resource,
            VersionInfo version,
            Content content,
            Generation generation,
            List<VersionInfo> versions,
            List<Audit> reviews,
            List<Usage> usages) {}

    public record Attach(Long resourceId, Integer version) {}

    public record Usage(
            long id,
            long programId,
            String programName,
            long resourceId,
            int resourceVersion,
            String resourceName,
            String status,
            int revision,
            long attachedBy,
            Instant attachedAt,
            Instant publishedAt,
            List<Audit> reviews) {}

    public record LearnerUsage(long id, String name, String description, String category) {}

    public record LearnerResource(
            LearnerUsage usage,
            List<Lesson> lessons,
            boolean videoAvailable,
            Progress progress,
            TutorialGuide tutorial) {
        public LearnerResource(
                LearnerUsage usage,
                List<Lesson> lessons,
                boolean videoAvailable,
                Progress progress) {
            this(usage, lessons, videoAvailable, progress, null);
        }
    }

    public record Progress(List<Integer> lessonsRead, int videoPosition, boolean videoCompleted) {}

    public record Activity(Integer lesson, Integer videoPosition, boolean videoCompleted) {}

    public record SelectedQuestion(int question, List<Integer> optionOrder) {}

    public record PracticeQuestion(
            String prompt, String topic, Difficulty difficulty, List<String> options) {}

    public record Attempt(long id, Instant startedAt, List<PracticeQuestion> questions) {}

    public record Answers(List<Integer> choices) {}

    public record Explanation(
            String prompt,
            String topic,
            List<String> options,
            Integer choice,
            int correctChoice,
            boolean correct,
            String explanation,
            List<Citation> sources) {}

    public record AttemptResult(
            long id,
            Instant startedAt,
            Instant submittedAt,
            int score,
            List<Explanation> explanations) {}

    public record AttemptSummary(long id, Instant startedAt, Instant submittedAt, int score) {}

    public record TopicCoverage(
            String topic, int answeredQuestions, int correctQuestions, int totalQuestions) {}

    public record QuizHistory(
            Integer latestScore,
            Integer bestScore,
            List<TopicCoverage> coverage,
            List<AttemptSummary> attempts,
            int page,
            boolean hasMore) {}
}
