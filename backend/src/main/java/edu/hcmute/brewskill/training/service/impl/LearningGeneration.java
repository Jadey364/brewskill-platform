package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.LearningResourceValidation.content;

import edu.hcmute.brewskill.training.dao.LearningResourceStore;
import edu.hcmute.brewskill.training.dao.LearningResourceStore.Job;
import edu.hcmute.brewskill.training.domain.LearningQuiz;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import edu.hcmute.brewskill.training.storage.*;
import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@EnableScheduling
class LearningGeneration {
    private final boolean enabled;
    private final LearningResourceStore store;
    private final PrivateTrainingDocuments documents;
    private final LearningMediaStorage media;
    private final OpenAiLearningContent provider;
    private final NarratedSlides renderer;
    private final TransactionTemplate transactions;

    LearningGeneration(
            @Value("${brewskill.learning.enabled:false}") boolean enabled,
            LearningResourceStore store,
            PrivateTrainingDocuments documents,
            LearningMediaStorage media,
            OpenAiLearningContent provider,
            NarratedSlides renderer,
            TransactionTemplate transactions) {
        this.enabled = enabled;
        this.store = store;
        this.documents = documents;
        this.media = media;
        this.provider = provider;
        this.renderer = renderer;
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
        String step =
                "The PDF or generated content could not be validated. Check the source or retry.";
        try {
            var version = store.version(job.resourceId(), job.version()).orElseThrow();
            var source = LearningSourceText.extract(documents.read(version.sourceKey()));
            var draft = version.content();
            if (job.mode().equals("GENERATE")) {
                update(job, "GENERATING_CONTENT");
                step =
                        "The AI provider could not complete generation. Check its configuration and retry.";
                draft = provider.generate(version.info().metadata(), source.pages());
            }
            step = "The content did not pass source or quiz validation. Check the draft or retry.";
            content(draft, source::verify);
            LearningQuiz.validate(draft);
            step =
                    "The video renderer could not complete the lesson. Check the media tools and retry.";
            update(job, "RENDERING_VIDEO");
            workspace = media.workspace();
            renderer.render(workspace, draft.slides(), () -> update(job, "RENDERING_VIDEO"));
            media.save(workspace, asset);
            final var finished = draft;
            completed =
                    Boolean.TRUE.equals(
                            transactions.execute(
                                    status -> {
                                        store.resource(job.resourceId(), true).orElseThrow();
                                        return store.complete(job, finished, asset);
                                    }));
        } catch (InterruptedException failure) {
            store.fail(job, "Generation was interrupted. Retry this version.");
            Thread.currentThread().interrupt();
        } catch (IOException | RuntimeException failure) {
            store.fail(job, step);
        } finally {
            media.clean(workspace);
            if (!completed) media.discard(asset);
        }
    }

    private void update(Job job, String stage) {
        if (!store.stage(job, stage))
            throw new IllegalStateException("The generation claim has expired.");
    }
}
