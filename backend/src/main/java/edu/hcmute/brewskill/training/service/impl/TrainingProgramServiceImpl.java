package edu.hcmute.brewskill.training.service.impl;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import edu.hcmute.brewskill.competency.dto.TrainingSkillRef;
import edu.hcmute.brewskill.competency.service.TrainingSkillCatalog;
import edu.hcmute.brewskill.identity.domain.Role;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.identity.service.*;
import edu.hcmute.brewskill.training.dao.AssignmentNoticeRepository;
import edu.hcmute.brewskill.training.dao.ProgramEnrollmentRepository;
import edu.hcmute.brewskill.training.dao.ProgramSkillRepository;
import edu.hcmute.brewskill.training.dao.TrainingProgramRepository;
import edu.hcmute.brewskill.training.domain.DeadlinePolicy;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.entity.*;
import edu.hcmute.brewskill.training.mapper.TrainingMapper;
import edu.hcmute.brewskill.training.service.*;
import jakarta.persistence.EntityManager;
import java.time.Clock;
import java.util.*;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(propagation = Propagation.MANDATORY)
public class TrainingProgramServiceImpl
        implements TrainingProgramService, TrainingParticipationFacade {
    private final TrainingProgramRepository programs;
    private final CurrentIdentityFacade identities;
    private final TrainingIdentityCatalog accounts;
    private final TrainingSkillCatalog skills;
    private final TrainingMapper mapper;
    private final EntityManager entities;
    private final Clock clock;
    private final AssignmentNoticeRepository notices;
    private final ProgramSkillRepository links;
    private final ProgramEnrollmentRepository enrollments;
    private final edu.hcmute.brewskill.training.dao.TrainingMaterialRepository materials;

    public TrainingProgramServiceImpl(
            TrainingProgramRepository programs,
            CurrentIdentityFacade identities,
            TrainingIdentityCatalog accounts,
            TrainingSkillCatalog skills,
            TrainingMapper mapper,
            EntityManager entities,
            Clock clock,
            AssignmentNoticeRepository notices,
            ProgramSkillRepository links,
            ProgramEnrollmentRepository enrollments,
            edu.hcmute.brewskill.training.dao.TrainingMaterialRepository materials) {
        this.programs = programs;
        this.identities = identities;
        this.accounts = accounts;
        this.skills = skills;
        this.mapper = mapper;
        this.entities = entities;
        this.clock = clock;
        this.notices = notices;
        this.links = links;
        this.enrollments = enrollments;
        this.materials = materials;
    }

    private CurrentIdentity actor(Role... roles) {
        var actor = identities.requireCurrentIdentity();
        if (actor.activeRoles().size() != 1
                || Collections.disjoint(actor.activeRoles(), Set.of(roles)))
            throw new TrainingFailure(403, "FORBIDDEN", "Access is denied.");
        return actor;
    }

    private void eligible(TrainingIdentityRef ref, Role role) {
        if (ref == null || !ref.eligible() || ref.role() != role)
            throw invalid("A selected assignment is no longer eligible.");
    }

    private TrainingFailure missing() {
        return new TrainingFailure(404, "PROGRAM_NOT_FOUND", "The training program was not found.");
    }

    private TrainingFailure conflict() {
        return new TrainingFailure(
                409,
                "ASSIGNMENT_CONFLICT",
                "Training scope changed or is being updated. Reload before trying again.");
    }

    private CurrentIdentity readActor(Role... roles) {
        var actor = actor(roles);
        accounts.readReferences(List.of());
        return actor;
    }

    private Map<Long, TrainingIdentityRef> displayReferences(Collection<Long> ids) {
        var refs = accounts.readReferences(ids);
        if (!refs.keySet().containsAll(ids)) throw conflict();
        return refs;
    }

    private List<TrainingSkillRef> displaySkills(List<ProgramSkill> active) {
        var refs = skills.readReferences(active.stream().map(ProgramSkill::getSkillId).toList());
        if (refs.size() != active.size()) throw conflict();
        return refs;
    }

    private Long trainerScope(CurrentIdentity actor) {
        return actor.activeRoles().contains(Role.TRAINER) ? actor.userId() : null;
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<ProgramSummary> list(String search, int page, int size) {
        return list(search, page, size, ProgramFilter.defaults());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<ProgramSummary> list(
            String search, int page, int size, ProgramFilter filter) {
        var actor = readActor(Role.TRAINER, Role.MANAGER);
        var pattern = queryPattern(search, page, size);
        filter.validate(actor.activeRoles().contains(Role.MANAGER));
        var scope = trainerScope(actor);
        var trainer = scope == null ? filter.trainerId() : scope;
        var today = DeadlinePolicy.today(clock);
        var ids =
                programs.managementIds(
                        trainer,
                        pattern,
                        filter.status(),
                        filter.skillId(),
                        filter.deadline(),
                        today,
                        today.plusDays(DeadlinePolicy.DUE_SOON_DAYS),
                        PageRequest.of(page, size, filter.ordering()));
        var stats = programs.statistics(scope, today);
        if (ids.isEmpty())
            return new TrainingPage<>(
                    List.of(), page, size, ids.getTotalElements(), ids.getTotalPages(), stats);
        var rows = programs.summaries(ids.getContent());
        var refs =
                displayReferences(
                        rows.stream().map(ProgramListRow::assignedTrainerId).distinct().toList());
        var byId =
                rows.stream()
                        .collect(java.util.stream.Collectors.toMap(ProgramListRow::id, row -> row));
        return new TrainingPage<>(
                ids.stream()
                        .map(
                                id ->
                                        mapper.summary(
                                                byId.get(id),
                                                refs.get(byId.get(id).assignedTrainerId())))
                        .toList(),
                page,
                size,
                ids.getTotalElements(),
                ids.getTotalPages(),
                stats);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public ProgramView get(Long programId) {
        var actor = readActor(Role.TRAINER, Role.MANAGER);
        positive(programId);
        var program =
                programs.managementDetail(programId, trainerScope(actor))
                        .orElseThrow(this::missing);
        var activeLinks = links.findByProgram_IdAndRemovedAtIsNullOrderById(programId);
        var activeEnrollments = enrollments.findByProgram_IdAndRemovedAtIsNullOrderById(programId);
        var identityIds = new HashSet<Long>();
        identityIds.add(program.getCreatedById());
        identityIds.add(program.getAssignedTrainerId());
        activeEnrollments.forEach(enrollment -> identityIds.add(enrollment.getBaristaId()));
        var refs = displayReferences(identityIds);
        var skillRefs = displaySkills(activeLinks);
        return mapper.program(
                program,
                activeLinks,
                activeEnrollments,
                refs,
                skillRefs,
                editable(program),
                editable(program)
                        && actor.activeRoles().contains(Role.MANAGER)
                        && !program.isReferenced());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<MyProgramSummary> getMyAssignedPrograms(String search, int page, int size) {
        return getMyAssignedPrograms(search, page, size, null);
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<MyProgramSummary> getMyAssignedPrograms(
            String search, int page, int size, String status) {
        if (status != null
                && !Set.of("ACTIVE", "COMPLETED", "CANCELLED", "ARCHIVED").contains(status))
            throw invalid("The assigned program status is invalid.");
        var actor = readActor(Role.BARISTA);
        var pattern = queryPattern(search, page, size);
        var ids = programs.assignedIds(actor.userId(), pattern, status, PageRequest.of(page, size));
        if (ids.isEmpty())
            return new TrainingPage<>(
                    List.of(), page, size, ids.getTotalElements(), ids.getTotalPages());
        var rows = programs.summaries(ids.getContent());
        var refs =
                displayReferences(
                        rows.stream().map(ProgramListRow::assignedTrainerId).distinct().toList());
        var own =
                enrollments.ownAssignments(actor.userId(), ids.getContent()).stream()
                        .collect(java.util.stream.Collectors.toMap(e -> e.getProgramId(), e -> e));
        return new TrainingPage<>(
                rows.stream()
                        .map(
                                row ->
                                        mapper.mySummary(
                                                row,
                                                refs.get(row.assignedTrainerId()),
                                                own.get(row.id())))
                        .toList(),
                page,
                size,
                ids.getTotalElements(),
                ids.getTotalPages());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public MyProgramView readMyProgram(Long programId) {
        var actor = readActor(Role.BARISTA);
        positive(programId);
        var program = programs.assignedDetail(programId, actor.userId()).orElseThrow(this::missing);
        var own =
                enrollments
                        .findByProgram_IdAndBaristaIdAndRemovedAtIsNull(programId, actor.userId())
                        .orElseThrow(this::missing);
        var refs = displayReferences(List.of(program.getAssignedTrainerId()));
        return mapper.myProgram(
                program,
                refs.get(program.getAssignedTrainerId()),
                own,
                displaySkills(links.findByProgram_IdAndRemovedAtIsNullOrderById(programId)));
    }

    @Override
    public Long validateNewAssignments(ProgramInput input) {
        return validateAndLock(input).trainer();
    }

    private record ValidatedAssignments(
            CurrentIdentity actor,
            Long trainer,
            Map<Long, TrainingIdentityRef> identities,
            List<TrainingSkillRef> skills) {}

    /** Both public callers already have their declared active Spring transaction. */
    private ValidatedAssignments validateAndLock(ProgramInput input) {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        program(input, false);
        Long trainer = input.assignedTrainerId();
        if (actor.activeRoles().contains(Role.TRAINER)) {
            if (trainer != null && !trainer.equals(actor.userId()))
                throw new TrainingFailure(
                        403,
                        "FORBIDDEN",
                        "A Trainer can assign responsibility only to themselves.");
            trainer = actor.userId();
        }
        if (trainer == null) throw invalid("Please select a responsible Trainer.");
        var ids = new HashSet<>(input.baristaIds());
        ids.add(trainer);
        var refs = accounts.lockReferences(ids);
        eligible(refs.get(trainer), Role.TRAINER);
        for (long id : input.baristaIds()) eligible(refs.get(id), Role.BARISTA);
        var skillRefs =
                input.skillIds().isEmpty()
                        ? List.<TrainingSkillRef>of()
                        : skills.resolveAndLock(input.skillIds());
        return new ValidatedAssignments(actor, trainer, refs, skillRefs);
    }

    @Override
    @Transactional
    public ProgramView create(ProgramInput input) {
        var validated = validateAndLock(input);
        var now = clock.instant();
        var program =
                input.isDraft()
                        ? TrainingProgram.draft(
                                input.name(),
                                input.description(),
                                validated.actor().userId(),
                                validated.trainer(),
                                input.startDate(),
                                input.targetDate(),
                                now)
                        : new TrainingProgram(
                                input.name(),
                                input.description(),
                                input.targetDate(),
                                validated.actor().userId(),
                                validated.trainer(),
                                now);
        if (!input.isDraft()) program.setStartDate(input.startDate(), now);
        for (long skillId : input.skillIds()) program.linkSkill(skillId, now);
        for (long baristaId : input.baristaIds())
            program.enroll(baristaId, validated.actor().userId(), now);
        program.validateActiveAssociations();
        try {
            programs.saveAndFlush(program);
            if (!input.isDraft())
                notices.saveAllAndFlush(
                        program.getEnrollments().stream().map(AssignmentNotice::new).toList());
        } catch (DataIntegrityViolationException failure) {
            throw new TrainingFailure(
                    500,
                    "PERSISTENCE_FAILURE",
                    "The program could not be saved. Please try again after checking the latest data.");
        }
        return mapper.program(
                program,
                validated.identities(),
                validated.skills(),
                true,
                validated.actor().activeRoles().contains(Role.MANAGER));
    }

    @Override
    @Transactional
    public ProgramView update(Long programId, ProgramInput input) {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        program(input, true);
        Long trainer = input.assignedTrainerId();
        if (actor.activeRoles().contains(Role.TRAINER)) trainer = actor.userId();
        if (trainer == null) throw invalid("Please select a responsible Trainer.");
        var identityIds = new HashSet<>(input.baristaIds());
        identityIds.add(trainer);
        var context = locked(programId, identityIds);
        var program = context.program();
        if (actor.activeRoles().contains(Role.TRAINER)
                && !program.getAssignedTrainerId().equals(actor.userId())) throw missing();
        if (actor.activeRoles().contains(Role.TRAINER)
                && input.assignedTrainerId() != null
                && !input.assignedTrainerId().equals(actor.userId()))
            throw new TrainingFailure(
                    403, "FORBIDDEN", "A Trainer can assign responsibility only to themselves.");
        if (program.getVersion() != input.version()) throw stale();
        program.requireEditable();
        if (input.isDraft() != program.getStatus().equals("DRAFT"))
            throw invalid("Draft mode must match the current program.");

        var activeSkills =
                program.getSkills().stream()
                        .filter(ProgramSkill::isActive)
                        .map(ProgramSkill::getSkillId)
                        .collect(java.util.stream.Collectors.toSet());
        var activeBaristas =
                program.getEnrollments().stream()
                        .filter(ProgramEnrollment::isActive)
                        .map(ProgramEnrollment::getBaristaId)
                        .collect(java.util.stream.Collectors.toSet());
        boolean newWork =
                input.skillIds().stream().anyMatch(id -> !activeSkills.contains(id))
                        || input.baristaIds().stream().anyMatch(id -> !activeBaristas.contains(id));
        if (!trainer.equals(program.getAssignedTrainerId()) || newWork)
            eligible(context.identities().get(trainer), Role.TRAINER);
        for (long id : input.baristaIds())
            if (!activeBaristas.contains(id)) eligible(context.identities().get(id), Role.BARISTA);

        // Creator is immutable display data, not an assignment; this read acquires no identity
        // lock.
        var refs = new HashMap<>(context.identities());
        if (!refs.containsKey(program.getCreatedById()))
            refs.putAll(accounts.readReferences(List.of(program.getCreatedById())));
        var skillRefs =
                input.skillIds().isEmpty()
                        ? List.<TrainingSkillRef>of()
                        : skills.resolveAndLock(input.skillIds());
        try {
            var now = clock.instant();
            var oldTarget = program.getTargetDate();
            var oldTrainer = program.getAssignedTrainerId();
            program.updateInformation(
                    input.name(), input.description(), input.targetDate(), trainer, now);
            if (input.startDate() != null) program.setStartDate(input.startDate(), now);
            var retainedLinkIds =
                    program.getSkills().stream()
                            .filter(link -> input.skillIds().contains(link.getSkillId()))
                            .map(ProgramSkill::getId)
                            .collect(java.util.stream.Collectors.toSet());
            if (materials.findByProgramIdOrderById(programId).stream()
                    .anyMatch(
                            material ->
                                    material.getProgramSkillId() != null
                                            && !retainedLinkIds.contains(
                                                    material.getProgramSkillId())))
                throw invalid(
                        "Move or remove skill-specific training materials before unlinking their competency.");
            program.synchronizeSkills(input.skillIds(), now);
            var activated = program.synchronizeEnrollments(input.baristaIds(), actor.userId(), now);
            programs.flush();
            if (program.getStatus().equals("ACTIVE")) {
                notices.saveAllAndFlush(activated.stream().map(AssignmentNotice::new).toList());
                if (!Objects.equals(oldTarget, program.getTargetDate()))
                    event(program, "DEADLINE_UPDATED", now);
                if (!oldTrainer.equals(trainer)) event(program, "TRAINER_REASSIGNED", now);
            }
        } catch (OptimisticLockingFailureException failure) {
            throw stale();
        } catch (DataIntegrityViolationException failure) {
            throw new TrainingFailure(
                    500,
                    "PERSISTENCE_FAILURE",
                    "The program could not be saved. Please try again after checking the latest data.");
        }
        return mapper.program(
                program,
                refs,
                skillRefs,
                true,
                actor.activeRoles().contains(Role.MANAGER) && !program.isReferenced());
    }

    private boolean editable(TrainingProgram program) {
        return Set.of("DRAFT", "ACTIVE").contains(program.getStatus());
    }

    private void event(TrainingProgram program, String type, java.time.Instant now) {
        notices.saveAllAndFlush(
                program.getEnrollments().stream()
                        .filter(ProgramEnrollment::isActive)
                        .map(
                                enrollment ->
                                        new AssignmentNotice(
                                                enrollment,
                                                type,
                                                program.getVersion(),
                                                now,
                                                program.getTargetDate()))
                        .toList());
    }

    @Override
    @Transactional
    public ProgramView transition(Long id, ProgramCommands.Lifecycle input) {
        var snapshot = get(id);
        if (input == null || input.version() == null || input.version() < 0)
            throw invalid("A current version is required.");
        var ids = snapshot.baristas().stream().map(ProgramView.AssignedBarista::userId).toList();
        var context = locked(id, ids);
        var program = context.program();
        if (program.getVersion() != input.version()) throw stale();
        if (!program.getAssignedTrainerId().equals(snapshot.assignedTrainer().id()))
            throw conflict();
        if ("PUBLISH".equals(input.action())) {
            eligible(context.trainer(), Role.TRAINER);
            if (materials.existsByProgramIdAndCategoryAndDocumentKeyIsNull(id, "PDF_DOCUMENT"))
                throw invalid("Upload every PDF material before publishing.");
            for (var enrollment : program.getEnrollments())
                if (enrollment.isActive())
                    eligible(context.identities().get(enrollment.getBaristaId()), Role.BARISTA);
            var activeSkills =
                    program.getSkills().stream()
                            .filter(ProgramSkill::isActive)
                            .map(ProgramSkill::getSkillId)
                            .toList();
            if (activeSkills.isEmpty()) throw invalid("Publishing requires competency skills.");
            skills.resolveAndLock(activeSkills);
        }
        var now = clock.instant();
        program.transition(input.action(), DeadlinePolicy.today(clock), now);
        programs.flush();
        if (Set.of("ACTIVE", "COMPLETED", "CANCELLED").contains(program.getStatus()))
            event(
                    program,
                    program.getStatus().equals("ACTIVE") ? "PUBLISHED" : program.getStatus(),
                    now);
        return get(id);
    }

    @Override
    @Transactional
    public ProgramView extendDeadline(Long id, ProgramCommands.Deadline input) {
        requireManagementScope(id, input.version());
        var program = programs.findById(id).orElseThrow(this::missing);
        program.requireActive();
        if (input.targetDate() == null || !input.targetDate().isAfter(program.getTargetDate()))
            throw invalid("The new deadline must be later than the current deadline.");
        var now = clock.instant();
        program.updateInformation(
                program.getName(),
                program.getDescription(),
                input.targetDate(),
                program.getAssignedTrainerId(),
                now);
        programs.flush();
        event(program, "DEADLINE_UPDATED", now);
        return get(id);
    }

    private TrainingFailure stale() {
        return new TrainingFailure(
                409, "STALE_VERSION", "The program has changed. Reload before trying again.");
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<AssignmentOption> assignmentOptions(
            Role role, String search, int page, int size) {
        CurrentIdentity actor;
        if (role == Role.TRAINER) actor = actor(Role.MANAGER);
        else if (role == Role.BARISTA) actor = actor(Role.TRAINER, Role.MANAGER);
        else throw invalid("The assignment query is invalid.");
        var options = mapper.options(accounts.eligiblePage(role, search, page, size));
        if (role != Role.BARISTA || options.items().isEmpty()) return options;
        var counts = new HashMap<Long, Long>();
        programs.activeProgramCounts(
                        options.items().stream().map(AssignmentOption::id).toList(),
                        trainerScope(actor))
                .forEach(
                        row ->
                                counts.put(
                                        ((Number) row[0]).longValue(),
                                        ((Number) row[1]).longValue()));
        return new TrainingPage<>(
                options.items().stream()
                        .map(
                                ref ->
                                        new AssignmentOption(
                                                ref.id(),
                                                ref.fullName(),
                                                ref.email(),
                                                counts.getOrDefault(ref.id(), 0L),
                                                ref.username()))
                        .toList(),
                page,
                size,
                options.totalElements(),
                options.totalPages());
    }

    /** Scalar discovery is a hint; no user lock is acquired after the program lock. */
    private record LockedProgram(
            TrainingProgram program, Map<Long, TrainingIdentityRef> identities) {
        TrainingIdentityRef trainer() {
            return identities.get(program.getAssignedTrainerId());
        }
    }

    private LockedProgram locked(Long id) {
        return locked(id, List.of());
    }

    private LockedProgram locked(Long id, Collection<Long> assignmentIds) {
        positive(id);
        var found = programs.discover(id);
        if (found.isEmpty()) throw missing();
        long trainer = ((Number) found.get(0)[1]).longValue();
        long version = ((Number) found.get(0)[2]).longValue();
        var ids = new HashSet<>(assignmentIds);
        ids.add(trainer);
        var refs = accounts.lockReferences(ids);
        try {
            if (programs.lockProgram(id).isEmpty()) throw missing();
        } catch (PessimisticLockingFailureException failure) {
            throw conflict();
        }
        var program = programs.findById(id).orElseThrow(this::missing);
        entities.refresh(program);
        if (!program.getAssignedTrainerId().equals(trainer) || program.getVersion() != version)
            throw conflict();
        return new LockedProgram(program, refs);
    }

    @Override
    public void requireManagementScope(Long programId, long expectedVersion) {
        var actor = actor(Role.TRAINER, Role.MANAGER);
        if (expectedVersion < 0) throw invalid("A nonnegative version is required.");
        var context = locked(programId);
        var program = context.program();
        if (actor.activeRoles().contains(Role.TRAINER)
                && !program.getAssignedTrainerId().equals(actor.userId())) throw missing();
        if (program.getVersion() != expectedVersion) throw stale();
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingProgressScope requireProgressScope(Long id) {
        var actor = readActor(Role.MANAGER, Role.TRAINER, Role.BARISTA);
        positive(id);
        if (actor.activeRoles().contains(Role.BARISTA)) {
            programs.assignedDetail(id, actor.userId()).orElseThrow(this::missing);
            return new TrainingProgressScope(
                    id,
                    enrollments.ownAssignments(actor.userId(), List.of(id)).stream()
                            .map(ProgramEnrollment::getId)
                            .toList(),
                    true);
        }
        programs.managementDetail(id, trainerScope(actor)).orElseThrow(this::missing);
        return new TrainingProgressScope(
                id,
                enrollments.findByProgram_IdAndRemovedAtIsNullOrderById(id).stream()
                        .map(ProgramEnrollment::getId)
                        .toList());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<Long> assessmentProgramIds() {
        var actor = readActor(Role.TRAINER, Role.MANAGER);
        return programs.assessmentProgramIds(trainerScope(actor));
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public List<TrainingProgressScope> requireMyProgressScopes(Collection<Long> ids) {
        var actor = readActor(Role.BARISTA);
        if (ids == null || ids.size() > 100 || new HashSet<>(ids).size() != ids.size())
            throw invalid("Select at most 100 unique program IDs.");
        ids.forEach(edu.hcmute.brewskill.training.domain.TrainingValidation::positive);
        if (ids.isEmpty()) return List.of();
        var allowed = programs.ownRequestedIds(actor.userId(), ids);
        if (allowed.size() != ids.size()) throw missing();
        return enrollments.ownAssignments(actor.userId(), allowed).stream()
                .map(e -> new TrainingProgressScope(e.getProgramId(), List.of(e.getId())))
                .toList();
    }

    @Override
    public ParticipationScope resolveDraftScope(Long programId, Long skillId) {
        return submissionScope(programId, skillId, false);
    }

    @Override
    public ParticipationScope requireSubmissionScope(Long programId, Long skillId) {
        return submissionScope(programId, skillId, true);
    }

    private ParticipationScope submissionScope(Long programId, Long skillId, boolean protect) {
        var actor = actor(Role.BARISTA);
        positive(skillId);
        var context = locked(programId);
        var program = context.program();
        var enrollment =
                program.getEnrollments().stream()
                        .filter(e -> e.isActive() && e.getBaristaId().equals(actor.userId()))
                        .findFirst()
                        .orElseThrow(this::missing);
        var link =
                program.getSkills().stream()
                        .filter(s -> s.isActive() && s.getSkillId().equals(skillId))
                        .findFirst()
                        .orElseThrow(this::missing);
        if (program.getStatus().equals("DRAFT")) throw missing();
        program.requireActive();
        eligible(context.trainer(), Role.TRAINER);
        skills.resolveAndLock(List.of(skillId));
        if (protect) {
            program.protect(link, enrollment, clock.instant());
            programs.flush();
        }
        return mapper.scope(program, link, enrollment);
    }

    @Override
    public ParticipationScope requireAssessmentScope(
            Long programId, Long linkId, Long enrollmentId, long activationVersion) {
        var actor = actor(Role.TRAINER);
        positive(linkId);
        positive(enrollmentId);
        if (activationVersion < 0) throw invalid("A nonnegative activation version is required.");
        var context = locked(programId);
        var program = context.program();
        if (!program.getAssignedTrainerId().equals(actor.userId())) throw missing();
        var enrollment =
                program.getEnrollments().stream()
                        .filter(e -> e.getId().equals(enrollmentId))
                        .findFirst()
                        .orElseThrow(this::missing);
        var link =
                program.getSkills().stream()
                        .filter(s -> s.getId().equals(linkId))
                        .findFirst()
                        .orElseThrow(this::missing);
        if (!program.isReferenced()
                || !link.isReferenced()
                || !enrollment.isReferenced()
                || enrollment.getActivationVersion() != activationVersion
                || !enrollment.isActive()
                || !link.isActive()) throw conflict();
        if (skills.readReferences(List.of(link.getSkillId())).isEmpty()) throw conflict();
        return mapper.scope(program, link, enrollment);
    }
}
