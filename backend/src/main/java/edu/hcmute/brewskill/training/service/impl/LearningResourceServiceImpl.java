package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.LearningResourceValidation.*;
import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;
import static edu.hcmute.brewskill.training.dto.LearningResources.*;

import edu.hcmute.brewskill.competency.service.TrainingSkillCatalog;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.CurrentIdentity;
import edu.hcmute.brewskill.identity.service.CurrentIdentityFacade;
import edu.hcmute.brewskill.identity.service.TrainingIdentityCatalog;
import edu.hcmute.brewskill.training.dao.*;
import edu.hcmute.brewskill.training.dao.LearningResourceStore.*;
import edu.hcmute.brewskill.training.domain.LearningQuiz;
import edu.hcmute.brewskill.training.entity.ProgramEnrollment;
import edu.hcmute.brewskill.training.entity.TrainingProgram;
import edu.hcmute.brewskill.training.service.LearningResourceService;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import edu.hcmute.brewskill.training.storage.*;
import java.security.SecureRandom;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class LearningResourceServiceImpl implements LearningResourceService {
    private static final int LIBRARY_PAGE = 30;
    private static final int HISTORY_PAGE = 25;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final LearningResourceStore store;
    private final CurrentIdentityFacade identity;
    private final TrainingIdentityCatalog accounts;
    private final TrainingSkillCatalog skills;
    private final TrainingProgramRepository programs;
    private final ProgramEnrollmentRepository enrollments;
    private final PrivateTrainingDocuments documents;
    private final LearningMediaStorage media;
    private final LearningGeneration generation;
    private final PracticalStoryboards storyboards;

    public LearningResourceServiceImpl(
            LearningResourceStore store,
            CurrentIdentityFacade identity,
            TrainingIdentityCatalog accounts,
            TrainingSkillCatalog skills,
            TrainingProgramRepository programs,
            ProgramEnrollmentRepository enrollments,
            PrivateTrainingDocuments documents,
            LearningMediaStorage media,
            LearningGeneration generation,
            PracticalStoryboards storyboards) {
        this.store = store;
        this.identity = identity;
        this.accounts = accounts;
        this.skills = skills;
        this.programs = programs;
        this.enrollments = enrollments;
        this.documents = documents;
        this.media = media;
        this.generation = generation;
        this.storyboards = storyboards;
    }

    private record Actor(long id, Role role) {
        boolean manager() {
            return role == Role.MANAGER;
        }

        boolean editor(Resource resource) {
            return manager() || resource.trainer() == id;
        }
    }

    private record LearnerScope(
            Actor actor, ProgramEnrollment enrollment, Usage usage, Snapshot snapshot) {}

    private Actor actor(Role... allowed) {
        CurrentIdentity current = identity.requireCurrentIdentity();
        if (current.activeRoles().size() != 1
                || Collections.disjoint(current.activeRoles(), Set.of(allowed)))
            throw new TrainingFailure(403, "FORBIDDEN", "Access is denied.");
        return new Actor(current.userId(), current.activeRoles().iterator().next());
    }

    private Actor staff() {
        return actor(Role.TRAINER, Role.MANAGER);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<LibraryItem> library(
            String search, String category, String status, Long skill, boolean reusable, int page) {
        Actor actor = staff();
        accounts.readReferences(List.of());
        String pattern = queryPattern(search, page, LIBRARY_PAGE);
        if (skill != null) positive(skill);
        if (status != null
                && Arrays.stream(ContentStatus.values())
                        .noneMatch(value -> value.name().equals(status)))
            throw invalid("Select a valid resource status.");
        String categoryFilter =
                category == null || category.isBlank()
                        ? null
                        : text(category, 80, "Category").toLowerCase(Locale.ROOT);
        return store.library(
                actor.id(),
                actor.manager(),
                pattern,
                categoryFilter,
                status,
                skill,
                reusable,
                page * LIBRARY_PAGE,
                LIBRARY_PAGE);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ResourceView resource(long id, Integer version) {
        Actor actor = staff();
        accounts.readReferences(List.of());
        return view(actor, resource(id, false), version);
    }

    private ResourceView view(Actor actor, Resource resource, Integer requested) {
        var version = visibleVersion(actor, resource, requested);
        boolean editor = actor.editor(resource);
        var usages =
                editor
                        ? store.resourceUsages(resource.id(), actor.manager() ? null : actor.id())
                        : List.<Usage>of();
        return new ResourceView(
                LearningResourceStore.item(resource, version.info(), editor),
                version.info(),
                version.content(),
                editor ? store.generation(resource.id(), version.info().version()) : null,
                store.versions(resource.id(), editor),
                store.reviews(resource.id(), version.info().version()),
                usages);
    }

    private Snapshot visibleVersion(Actor actor, Resource resource, Integer requested) {
        Integer number =
                requested == null
                        ? actor.editor(resource)
                                ? Integer.valueOf(resource.latest())
                                : resource.approved()
                        : requested;
        if (number == null) throw missing();
        Snapshot version = version(resource.id(), number);
        if (!actor.editor(resource) && !version.info().status().reusable()) throw missing();
        return version;
    }

    @Override
    public ResourceView create(Edit edit, Upload source) {
        Actor actor = staff();
        if (edit == null
                || edit.version() != null
                || edit.content() != null
                || source == null
                || Boolean.TRUE.equals(edit.rerenderVideo()))
            throw invalid("Provide resource details and a source PDF.");
        Long trainer = actor.manager() ? edit.responsibleTrainerId() : Long.valueOf(actor.id());
        positive(trainer);
        if (!actor.manager()
                && edit.responsibleTrainerId() != null
                && !trainer.equals(edit.responsibleTrainerId()))
            throw invalid("Trainers create resources under their own review assignment.");
        requireTrainer(trainer);
        Metadata metadata = metadata(edit.metadata());
        skills.resolveAndLock(metadata.skillIds());
        var name = PrivateTrainingDocuments.filename(source.name());
        var key = storeSource(source);
        long id = store.create(actor.id(), trainer);
        store.append(id, 1, actor.id(), metadata, key, name, null, null, null);
        return view(actor, resource(id, false), 1);
    }

    private String storeSource(Upload source) {
        if (source.bytes() == null || source.bytes().length > MAX_SOURCE_BYTES)
            throw new TrainingFailure(
                    413, "DOCUMENT_TOO_LARGE", "The source PDF must not exceed 2 MB.");
        String key = documents.store(source.bytes());
        LearningSourceText.extract(source.bytes());
        return key;
    }

    @Override
    public ResourceView edit(long id, Edit edit, Upload replacement) {
        Actor actor = staff();
        Resource resource = lockEditor(id, actor);
        if (edit == null || edit.responsibleTrainerId() != null)
            throw invalid("A resource edit is required.");
        expect(edit.version(), resource.latest());
        Snapshot current = version(id, resource.latest());
        idle(id, resource.latest());
        Metadata revised = metadata(edit.metadata());
        skills.resolveAndLock(revised.skillIds());
        boolean rerender = Boolean.TRUE.equals(edit.rerenderVideo());
        if (rerender
                && (replacement != null
                        || edit.content() != null
                        || !revised.equals(current.info().metadata())
                        || current.media() == null))
            throw invalid("Rerendering requires the saved source, metadata, content and video.");
        if (replacement != null && edit.content() != null)
            throw invalid("Replace the source before adding content grounded in the new source.");
        String sourceName =
                replacement == null
                        ? current.info().sourceName()
                        : PrivateTrainingDocuments.filename(replacement.name());
        String sourceKey = replacement == null ? current.sourceKey() : storeSource(replacement);

        Content content =
                replacement != null
                        ? null
                        : edit.content() == null ? current.content() : edit.content();
        if (edit.content() != null) {
            content(content, LearningSourceText.extract(documents.read(sourceKey))::verify);
            LearningQuiz.validate(content);
        }
        boolean practical = content != null && content.tutorial() != null;
        boolean ready =
                !practical
                        || PracticalStoryboards.complete(
                                storyboards.resolve(content.tutorial(), revised.skillIds()));
        boolean render =
                ready
                        && content != null
                        && (rerender
                                || current.media() == null
                                || !Objects.equals(content.tutorial(), current.content().tutorial())
                                || !practical
                                        && !content.slides().equals(current.content().slides()));
        if (render) generation.requireRendering();
        int next = Math.incrementExact(resource.latest());
        store.append(
                id,
                next,
                actor.id(),
                revised,
                sourceKey,
                sourceName,
                content,
                render || !ready || replacement != null ? null : current.media(),
                replacement == null ? current.info().generatedAt() : null);
        if (render) store.enqueue(id, next, "RENDER");
        return view(actor, resource(id, false), next);
    }

    @Override
    public ResourceView generate(long id, Integer version, boolean retry) {
        return generate(id, version, retry, "GENERATE");
    }

    @Override
    public ResourceView generatePractical(long id, Integer version) {
        return generate(id, version, false, "PRACTICAL");
    }

    @Override
    public ResourceView cancelGeneration(long id, Integer version) {
        Actor actor = staff();
        Resource resource = lockEditor(id, actor);
        expect(version, resource.latest());
        if (!store.cancelGeneration(id, version))
            throw conflict("Only queued or running generation can be cancelled.");
        return view(actor, resource, version);
    }

    private ResourceView generate(long id, Integer version, boolean retry, String mode) {
        Actor actor = staff();
        Resource resource = lockEditor(id, actor);
        expect(version, resource.latest());
        if (retry) {
            generation.requireRendering();
            if (!store.retry(id, version, generation.aiAvailable()))
                throw conflict("Only a failed generation can be retried.");
        } else {
            generation.requireEnabled();
            idle(id, version);
            Snapshot source = version(id, version);
            int next = Math.incrementExact(version);
            store.append(
                    id,
                    next,
                    actor.id(),
                    source.info().metadata(),
                    source.sourceKey(),
                    source.info().sourceName(),
                    null,
                    null,
                    null);
            store.enqueue(id, next, mode);
        }
        return view(actor, resource(id, false), null);
    }

    private void idle(long id, int version) {
        Generation job = store.generation(id, version);
        if (job != null && Set.of("QUEUED", "RUNNING").contains(job.status()))
            throw conflict("Wait for generation to finish before changing this version.");
    }

    @Override
    public ResourceView review(long id, Command command) {
        Actor actor = staff();
        Resource resource = lockEditor(id, actor);
        if (command == null || command.action() == null) throw invalid("Select a review action.");
        expect(command.version(), resource.latest());
        Snapshot version = version(id, command.version());
        ContentStatus current = version.info().status();
        if (command.action().equals("SUBMIT")) {
            if (version.content() != null
                    && version.content().tutorial() != null
                    && !PracticalStoryboards.complete(
                            storyboards.resolve(
                                    version.content().tutorial(),
                                    version.info().metadata().skillIds())))
                throw conflict(
                        "Provide a supported simulation or approved demonstration for every practical scene.");
            if (current != ContentStatus.DRAFT
                    || version.content() == null
                    || version.media() == null)
                throw conflict("Submit a draft with completed lessons, questions and video.");
            LearningQuiz.validate(version.content());
            store.status(id, command.version(), ContentStatus.TRAINER_REVIEW);
        } else {
            ContentStatus next =
                    contentDecision(
                            actor,
                            resource,
                            current,
                            command.action(),
                            store.reviews(id, command.version()));
            boolean reasonRequired =
                    next == ContentStatus.REJECTED || next == ContentStatus.REVISION_REQUESTED;
            store.review(
                    id,
                    command.version(),
                    actor.id(),
                    actor.role().name(),
                    command.action(),
                    comments(command.comments(), reasonRequired),
                    next);
        }
        return view(actor, resource(id, false), command.version());
    }

    private ContentStatus contentDecision(
            Actor actor,
            Resource resource,
            ContentStatus current,
            String action,
            List<Audit> audit) {
        boolean trainerStage =
                current == ContentStatus.TRAINER_REVIEW
                        && actor.role() == Role.TRAINER
                        && actor.id() == resource.trainer();
        boolean managerStage = current == ContentStatus.MANAGER_APPROVAL && actor.manager();
        if (managerStage) {
            boolean approvedByDistinctTrainer =
                    audit.stream()
                            .anyMatch(
                                    row ->
                                            row.reviewerId() == resource.trainer()
                                                    && row.reviewerId() != actor.id()
                                                    && row.role().equals("TRAINER")
                                                    && row.decision().equals("APPROVE"));
            if (!approvedByDistinctTrainer)
                throw conflict("A distinct responsible Trainer must approve this version first.");
        }
        if (!trainerStage && !managerStage)
            throw conflict("This review is unavailable in the current stage.");
        return switch (action) {
            case "APPROVE" ->
                    trainerStage ? ContentStatus.MANAGER_APPROVAL : ContentStatus.APPROVED;
            case "REJECT" -> ContentStatus.REJECTED;
            case "REQUEST_REVISION" -> ContentStatus.REVISION_REQUESTED;
            default -> throw invalid("Select a valid review action.");
        };
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Media staffMedia(long id, int version, String kind) {
        Actor actor = staff();
        accounts.readReferences(List.of());
        Snapshot snapshot = visibleVersion(actor, resource(id, false), version);
        return media(snapshot, kind);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<Usage> usages(long programId) {
        Actor actor = staff();
        accounts.readReferences(List.of());
        staffProgram(actor, programId, false);
        return store.programUsages(programId).stream().map(store::withUsageReviews).toList();
    }

    @Override
    public Usage attach(long programId, Attach input) {
        Actor actor = staff();
        TrainingProgram program = staffProgram(actor, programId, true);
        requireUsageEdits(program);
        if (input == null || input.version() == null || input.version() < 1)
            throw invalid("Select an approved resource version.");
        positive(input.resourceId());
        Snapshot version = version(input.resourceId(), input.version());
        if (!version.info().status().reusable()) throw missing();
        long usageId =
                store.attach(programId, input.resourceId(), input.version(), actor.id())
                        .orElseThrow(
                                () ->
                                        conflict(
                                                "This exact resource version is already attached to the program."));
        return requiredUsage(programId, usageId);
    }

    @Override
    public Usage usageDecision(long programId, long usageId, Command command) {
        Actor actor = staff();
        TrainingProgram program = staffProgram(actor, programId, true);
        requireUsageEdits(program);
        Usage usage = requiredUsage(programId, usageId);
        if (command == null || command.action() == null) throw invalid("Select a usage decision.");
        expect(command.version(), usage.revision());
        String action = command.action();
        if (!action.equals("RESUBMIT") && !actor.manager())
            throw new TrainingFailure(
                    403, "FORBIDDEN", "Only Managers can approve or publish usage.");
        String next =
                switch (action) {
                    case "APPROVE" -> transitionUsage(usage, "PENDING", "APPROVED");
                    case "REJECT" -> transitionUsage(usage, "PENDING", "REJECTED");
                    case "RESUBMIT" -> transitionUsage(usage, "REJECTED", "PENDING");
                    case "PUBLISH" -> transitionUsage(usage, "APPROVED", "PUBLISHED");
                    default -> throw invalid("Select a valid usage action.");
                };
        String comments = comments(command.comments(), action.equals("REJECT"));
        if (next.equals("PUBLISHED")) {
            if (!program.getStatus().equals("ACTIVE"))
                throw conflict("Activate the program before publishing resources.");
            resource(usage.resourceId(), true);
            Snapshot exact = version(usage.resourceId(), usage.resourceVersion());
            if (!exact.info().status().reusable())
                throw conflict("This resource version is not approved.");
            if (exact.info().status() == ContentStatus.APPROVED)
                store.review(
                        usage.resourceId(),
                        usage.resourceVersion(),
                        actor.id(),
                        actor.role().name(),
                        "PUBLISH",
                        comments,
                        ContentStatus.PUBLISHED);
        }
        store.usageDecision(usage, actor.id(), actor.role().name(), action, comments, next);
        return store.withUsageReviews(requiredUsage(programId, usageId));
    }

    private String transitionUsage(Usage usage, String required, String next) {
        if (!usage.status().equals(required))
            throw conflict("The usage decision is unavailable in the current stage.");
        return next;
    }

    private void requireUsageEdits(TrainingProgram program) {
        if (!Set.of("ACTIVE", "DRAFT").contains(program.getStatus()))
            throw conflict("Only draft or active programs can change resource usage.");
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<LearnerUsage> learnerUsages(long programId) {
        Actor actor = actor(Role.BARISTA);
        accounts.readReferences(List.of());
        enrollment(actor, programId, false);
        return store.published(programId);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public LearnerResource learn(long programId, long usageId) {
        LearnerScope scope = learner(programId, usageId, false);
        Metadata metadata = scope.snapshot().info().metadata();
        return new LearnerResource(
                new LearnerUsage(
                        usageId, metadata.name(), metadata.description(), metadata.category()),
                scope.snapshot().content().lessons(),
                scope.snapshot().media() != null,
                progress(scope),
                storyboards.guide(scope.snapshot().content().tutorial(), metadata.skillIds()));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Media learnerMedia(long programId, long usageId, String kind) {
        return media(learner(programId, usageId, false).snapshot(), kind);
    }

    @Override
    public Progress progress(long programId, long usageId, Activity input) {
        LearnerScope scope = learner(programId, usageId, true);
        if (input == null
                || input.lesson() == null
                        && input.videoPosition() == null
                        && !input.videoCompleted())
            throw invalid("Provide a lesson or video activity.");
        var current = progress(scope);
        var read = new TreeSet<>(current.lessonsRead());
        if (input.lesson() != null) {
            int index = input.lesson();
            if (index < 0 || index >= scope.snapshot().content().lessons().size())
                throw invalid("Select a valid lesson.");
            read.add(index);
        }
        int position =
                input.videoPosition() == null ? current.videoPosition() : input.videoPosition();
        if (position < 0 || position > 3600)
            throw invalid("The video position is outside the supported range.");
        var changed =
                new Progress(
                        List.copyOf(read),
                        position,
                        current.videoCompleted() || input.videoCompleted());
        store.saveProgress(
                scope.usage().id(),
                scope.enrollment().getId(),
                scope.enrollment().getActivationVersion(),
                changed);
        return changed;
    }

    private Progress progress(LearnerScope scope) {
        return store.progress(
                scope.usage().id(),
                scope.enrollment().getId(),
                scope.enrollment().getActivationVersion());
    }

    @Override
    public Attempt startAttempt(long programId, long usageId) {
        LearnerScope scope = learner(programId, usageId, true);
        Usage usage = scope.usage();
        Content content = scope.snapshot().content();
        var last =
                store.bankAttempts(
                        scope.actor().id(), usage.resourceId(), usage.resourceVersion(), 1);
        var previous =
                last.isEmpty()
                        ? Set.<Integer>of()
                        : last.get(0).selection().stream()
                                .map(SelectedQuestion::question)
                                .collect(Collectors.toSet());
        var seen =
                store.seenQuestions(
                        scope.actor().id(), usage.resourceId(), usage.resourceVersion());
        var weak =
                store.questionHistory(usageId, scope.actor().id(), content.questions()).stream()
                        .filter(result -> !result.correct())
                        .map(
                                result ->
                                        normalized(
                                                content.questions().get(result.question()).topic()))
                        .collect(Collectors.toSet());
        var selection = LearningQuiz.select(content, previous, seen, weak, RANDOM);
        var attempt =
                store.start(
                        usage,
                        scope.enrollment().getId(),
                        scope.enrollment().getActivationVersion(),
                        scope.actor().id(),
                        selection);
        return publicAttempt(content, attempt);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public Attempt attempt(long programId, long usageId, long attemptId) {
        LearnerScope scope = learner(programId, usageId, false);
        var attempt = ownAttempt(scope, attemptId, true);
        if (attempt.submittedAt() != null)
            throw conflict("This attempt has already been submitted.");
        return publicAttempt(scope.snapshot().content(), attempt);
    }

    private Attempt publicAttempt(Content content, QuizAttempt attempt) {
        return new Attempt(
                attempt.id(),
                attempt.startedAt(),
                LearningQuiz.publicQuestions(content, attempt.selection()));
    }

    @Override
    public AttemptResult submit(long programId, long usageId, long attemptId, Answers input) {
        LearnerScope scope = learner(programId, usageId, true);
        var attempt = ownAttempt(scope, attemptId, true);
        Content content = scope.snapshot().content();
        if (attempt.submittedAt() != null) return result(content, attempt);
        var grade =
                LearningQuiz.explain(
                        content, attempt.selection(), input == null ? null : input.choices());
        int score =
                Math.toIntExact(
                        Math.round(
                                100.0
                                        * grade.stream().filter(Explanation::correct).count()
                                        / grade.size()));
        return result(content, store.grade(attemptId, input.choices(), score));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public AttemptResult result(long programId, long usageId, long attemptId) {
        LearnerScope scope = learner(programId, usageId, false);
        var attempt = ownAttempt(scope, attemptId, false);
        if (attempt.submittedAt() == null) throw missing();
        return result(scope.snapshot().content(), attempt);
    }

    private AttemptResult result(Content content, QuizAttempt attempt) {
        return new AttemptResult(
                attempt.id(),
                attempt.startedAt(),
                attempt.submittedAt(),
                attempt.score(),
                LearningQuiz.explain(content, attempt.selection(), attempt.answers()));
    }

    private QuizAttempt ownAttempt(LearnerScope scope, long id, boolean current) {
        return store.ownAttempt(
                        id,
                        scope.usage().id(),
                        scope.actor().id(),
                        current ? scope.enrollment().getActivationVersion() : null)
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public QuizHistory history(long programId, long usageId, int page) {
        LearnerScope scope = learner(programId, usageId, false);
        queryPattern(null, page, HISTORY_PAGE);
        var history =
                store.history(usageId, scope.actor().id(), page * HISTORY_PAGE, HISTORY_PAGE + 1);
        var latest = page == 0 ? history : store.history(usageId, scope.actor().id(), 0, 1);
        var questions = scope.snapshot().content().questions();
        var performance =
                store.questionHistory(usageId, scope.actor().id(), questions).stream()
                        .collect(
                                Collectors.toMap(
                                        QuestionHistory::question, QuestionHistory::correct));
        var topics = new TreeMap<String, int[]>(String.CASE_INSENSITIVE_ORDER);
        for (int index = 0; index < questions.size(); index++) {
            var coverage =
                    topics.computeIfAbsent(questions.get(index).topic().strip(), key -> new int[3]);
            coverage[2]++;
            if (performance.containsKey(index)) coverage[0]++;
            if (Boolean.TRUE.equals(performance.get(index))) coverage[1]++;
        }
        var coverage =
                topics.entrySet().stream()
                        .map(
                                entry ->
                                        new TopicCoverage(
                                                entry.getKey(),
                                                entry.getValue()[0],
                                                entry.getValue()[1],
                                                entry.getValue()[2]))
                        .toList();
        return new QuizHistory(
                latest.isEmpty() ? null : latest.get(0).score(),
                store.bestScore(usageId, scope.actor().id()),
                coverage,
                history.stream()
                        .limit(HISTORY_PAGE)
                        .map(
                                item ->
                                        new AttemptSummary(
                                                item.id(),
                                                item.startedAt(),
                                                item.submittedAt(),
                                                item.score()))
                        .toList(),
                page,
                history.size() > HISTORY_PAGE);
    }

    private LearnerScope learner(long programId, long usageId, boolean lock) {
        Actor actor = actor(Role.BARISTA);
        if (!lock) accounts.readReferences(List.of());
        ProgramEnrollment enrollment = enrollment(actor, programId, lock);
        Usage usage = requiredUsage(programId, usageId);
        if (!usage.status().equals("PUBLISHED")) throw missing();
        Snapshot snapshot = version(usage.resourceId(), usage.resourceVersion());
        if (snapshot.info().status() != ContentStatus.PUBLISHED) throw missing();
        return new LearnerScope(actor, enrollment, usage, snapshot);
    }

    private ProgramEnrollment enrollment(Actor actor, long programId, boolean lock) {
        positive(programId);
        if (lock) lockProgram(actor, programId);
        programs.assignedDetail(programId, actor.id())
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
        return enrollments
                .findByProgram_IdAndBaristaIdAndRemovedAtIsNull(programId, actor.id())
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    private TrainingProgram staffProgram(Actor actor, long id, boolean lock) {
        positive(id);
        Long trainer = actor.manager() ? null : actor.id();
        if (lock) {
            var scope = programs.discover(id);
            if (scope.isEmpty()
                    || trainer != null && ((Number) scope.get(0)[1]).longValue() != trainer)
                throw missing();
            lockProgram(actor, id);
        }
        return programs.managementDetail(id, trainer)
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    private void lockProgram(Actor actor, long id) {
        accounts.lockReferences(List.of(actor.id()));
        try {
            if (programs.lockProgram(id).isEmpty()) throw missing();
        } catch (PessimisticLockingFailureException busy) {
            throw conflict("The program is being updated. Try again.");
        }
    }

    private Resource lockEditor(long id, Actor actor) {
        Resource candidate = resource(id, false);
        if (!actor.editor(candidate)) throw missing();
        requireTrainer(candidate.trainer());
        return resource(id, true);
    }

    private void requireTrainer(long id) {
        var trainer = accounts.lockReferences(List.of(id)).get(id);
        if (trainer == null || !trainer.eligible() || trainer.role() != Role.TRAINER)
            throw invalid("Choose an active responsible Trainer.");
    }

    private Resource resource(long id, boolean lock) {
        positive(id);
        return store.resource(id, lock)
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    private Snapshot version(long id, int version) {
        return store.version(id, version)
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    private Usage requiredUsage(long programId, long id) {
        positive(id);
        return store.usage(programId, id)
                .orElseThrow(
                        edu.hcmute.brewskill.training.domain.LearningResourceValidation::missing);
    }

    private Media media(Snapshot snapshot, String kind) {
        if (kind.equals("source"))
            return new Media(
                    new ByteArrayResource(documents.read(snapshot.sourceKey())),
                    snapshot.info().sourceName(),
                    "application/pdf");
        if (snapshot.media() == null) throw missing();
        if (kind.equals("chapters") && snapshot.content().tutorial() == null) throw missing();
        return switch (kind) {
            case "video" ->
                    new Media(media.read(snapshot.media(), "mp4"), "lesson.mp4", "video/mp4");
            case "captions" ->
                    new Media(media.read(snapshot.media(), "vtt"), "captions.vtt", "text/vtt");
            case "chapters" ->
                    new Media(
                            media.read(snapshot.media(), "chapters"),
                            "chapters.json",
                            "application/json");
            default -> throw missing();
        };
    }
}
