package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.LearningResourceValidation.content;

import edu.hcmute.brewskill.training.dao.LearningResourceStore;
import edu.hcmute.brewskill.training.dao.LearningResourceStore.Job;
import edu.hcmute.brewskill.training.domain.LearningQuiz;
import edu.hcmute.brewskill.training.dto.LearningResources.Content;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import edu.hcmute.brewskill.training.storage.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@EnableScheduling
class LearningGeneration {
    private static final Logger LOG = LoggerFactory.getLogger(LearningGeneration.class);
    private final boolean enabled;
    private final LearningResourceStore store;
    private final PrivateTrainingDocuments documents;
    private final LearningMediaStorage media;
    private final GeminiLearningContent provider;
    private final NarratedSlides renderer;
    private final PracticalStoryboards storyboards;
    private final TransactionTemplate transactions;

    LearningGeneration(
            @Value("${brewskill.learning.enabled:false}") boolean enabled,
            LearningResourceStore store,
            PrivateTrainingDocuments documents,
            LearningMediaStorage media,
            GeminiLearningContent provider,
            NarratedSlides renderer,
            PracticalStoryboards storyboards,
            TransactionTemplate transactions) {
        this.enabled = enabled;
        this.store = store;
        this.documents = documents;
        this.media = media;
        this.provider = provider;
        this.renderer = renderer;
        this.storyboards = storyboards;
        this.transactions = transactions;
    }

    void requireEnabled() {
        if (!aiAvailable())
            throw new TrainingFailure(
                    503,
                    "LEARNING_GENERATION_DISABLED",
                    "AI learning generation is not configured.");
    }

    void requireRendering() {
        if (!enabled)
            throw new TrainingFailure(
                    503, "LEARNING_GENERATION_DISABLED", "Learning video rendering is disabled.");
    }

    boolean aiAvailable() {
        return enabled && provider.available();
    }

    @Scheduled(fixedDelayString = "${brewskill.learning.poll-delay-ms:3000}")
    public void poll() {
        if (!enabled) return;
        store.expireJobs();
        store.claim(UUID.randomUUID(), aiAvailable()).ifPresent(this::process);
    }

    private void process(Job job) {
        Path workspace = null;
        UUID asset = UUID.randomUUID();
        boolean completed = false;
        String stage = "READING_PDF";
        String step =
                "The PDF or generated content could not be validated. Check the source or retry.";
        try {
            var version = store.version(job.resourceId(), job.version()).orElseThrow();
            var source = LearningSourceText.extract(documents.read(version.sourceKey()));
            var draft = version.content();
            if (!job.mode().equals("RENDER")) {
                stage = "GENERATING_CONTENT";
                update(job, stage);
                step =
                        "The AI provider could not complete generation. Check its configuration and retry.";
                var metadata = version.info().metadata();
                var candidates =
                        job.mode().equals("PRACTICAL") ? storyboards.candidates(metadata) : null;
                draft =
                        provider.generate(
                                metadata,
                                source.pages(),
                                job.resourceId(),
                                job.version(),
                                candidates);
                if (candidates != null)
                    PracticalStoryboards.requireOffered(draft.tutorial(), candidates);
            }
            step = "The content did not pass source or quiz validation. Check the draft or retry.";
            stage = "VALIDATING_CONTENT";
            update(job, stage);
            content(
                    draft,
                    citation -> {
                        try {
                            source.verify(citation);
                        } catch (TrainingFailure failure) {
                            LOG.warn(
                                    "learning_citation_rejected job_id={}:{} resource_id={} version={} stage=VALIDATING_CONTENT page={} exception_type={}",
                                    job.resourceId(),
                                    job.version(),
                                    job.resourceId(),
                                    job.version(),
                                    citation.page(),
                                    failure.getClass().getSimpleName());
                            throw failure;
                        }
                    });
            stage = "VALIDATING_QUIZ";
            update(job, stage);
            LearningQuiz.validate(draft);
            var storyboard = draft.tutorial();
            var scenes =
                    storyboard == null
                            ? null
                            : storyboards.resolve(storyboard, version.info().metadata().skillIds());
            if (scenes != null && !PracticalStoryboards.complete(scenes)) {
                stage = "MISSING_MEDIA";
                completed = complete(job, draft, null);
                logOutcome(job, stage, completed ? "STORYBOARD_SAVED" : "CLAIM_EXPIRED", null);
                return;
            }
            step =
                    "The video renderer could not complete the lesson. Check the media tools and retry.";
            stage = "RENDERING_VIDEO";
            if (job.mode().equals("RENDER")) update(job, stage);
            else if (!saveForRender(job, draft)) return;
            workspace = media.workspace();
            Runnable heartbeat = () -> update(job, "RENDERING_VIDEO");
            if (scenes == null) renderer.render(workspace, draft.slides(), heartbeat);
            else
                renderer.renderPractical(
                        workspace, version.info().metadata(), storyboard, scenes, media, heartbeat);
            media.save(workspace, asset);
            stage = "SAVING_DRAFT";
            completed = complete(job, draft, asset);
            logOutcome(job, stage, completed ? "SUCCEEDED" : "CLAIM_EXPIRED", null);
        } catch (InterruptedException failure) {
            logOutcome(job, stage, "INTERRUPTED", failure);
            store.fail(job, "Generation was interrupted. Retry this version.");
            Thread.currentThread().interrupt();
        } catch (GeminiLearningContent.Failure failure) {
            logOutcome(job, stage, "PROVIDER_FAILURE", failure);
            store.fail(job, "PROVIDER_FAILED", failure.getMessage());
        } catch (TrainingFailure failure) {
            logOutcome(job, stage, "VALIDATION_FAILURE", failure);
            store.fail(job, failureStage(stage), failure.getMessage());
        } catch (IOException | RuntimeException failure) {
            logOutcome(job, stage, "FAILED", failure);
            store.fail(
                    job,
                    switch (stage) {
                        case "READING_PDF" -> "SOURCE_FAILED";
                        case "VALIDATING_CONTENT", "VALIDATING_QUIZ" -> "VALIDATION_FAILED";
                        case "RENDERING_VIDEO", "SAVING_DRAFT" -> "RENDER_FAILED";
                        default -> "FAILED";
                    },
                    step);
        } finally {
            media.clean(workspace);
            if (!completed) media.discard(asset);
        }
    }

    private boolean saveForRender(Job job, Content content) {
        return Boolean.TRUE.equals(
                transactions.execute(
                        status -> {
                            store.resource(job.resourceId(), true).orElseThrow();
                            return store.prepareRender(job, content);
                        }));
    }

    private boolean complete(Job job, Content content, UUID asset) {
        return Boolean.TRUE.equals(
                transactions.execute(
                        status -> {
                            store.resource(job.resourceId(), true).orElseThrow();
                            return store.complete(job, content, asset);
                        }));
    }

    private String failureStage(String stage) {
        return switch (stage) {
            case "READING_PDF" -> "SOURCE_FAILED";
            case "GENERATING_CONTENT" -> "PROVIDER_FAILED";
            case "VALIDATING_CONTENT", "VALIDATING_QUIZ" -> "VALIDATION_FAILED";
            case "RENDERING_VIDEO", "SAVING_DRAFT" -> "RENDER_FAILED";
            default -> "FAILED";
        };
    }

    private void logOutcome(Job job, String stage, String outcome, Exception failure) {
        var logger = failure == null ? LOG.atInfo() : LOG.atWarn();
        logger.log(
                "learning_job job_id={}:{} resource_id={} version={} stage={} outcome={} exception_type={}",
                job.resourceId(),
                job.version(),
                job.resourceId(),
                job.version(),
                stage,
                outcome,
                failure == null ? null : failure.getClass().getSimpleName());
    }

    private void update(Job job, String stage) {
        if (!store.stage(job, stage))
            throw new IllegalStateException("The generation claim has expired.");
    }
}
