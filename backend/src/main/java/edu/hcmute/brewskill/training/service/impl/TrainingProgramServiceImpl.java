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
            ProgramEnrollmentRepository enrollments) {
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
        var actor = readActor(Role.TRAINER, Role.MANAGER);
        var pattern = queryPattern(search, page, size);
        var ids = programs.managementIds(trainerScope(actor), pattern, PageRequest.of(page, size));
        if (ids.isEmpty())
            return new TrainingPage<>(
                    List.of(), page, size, ids.getTotalElements(), ids.getTotalPages());
        var rows = programs.summaries(ids.getContent());
        var refs =
                displayReferences(
                        rows.stream().map(ProgramListRow::assignedTrainerId).distinct().toList());
        return new TrainingPage<>(
                rows.stream()
                        .map(row -> mapper.summary(row, refs.get(row.assignedTrainerId())))
                        .toList(),
                page,
                size,
                ids.getTotalElements(),
                ids.getTotalPages());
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
                true,
                actor.activeRoles().contains(Role.MANAGER) && !program.isReferenced());
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<MyProgramSummary> getMyAssignedPrograms(String search, int page, int size) {
        var actor = readActor(Role.BARISTA);
        var pattern = queryPattern(search, page, size);
        var ids = programs.assignedIds(actor.userId(), pattern, PageRequest.of(page, size));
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
        var skillRefs = skills.resolveAndLock(input.skillIds());
        return new ValidatedAssignments(actor, trainer, refs, skillRefs);
    }

    @Override
    @Transactional
    public ProgramView create(ProgramInput input) {
        var validated = validateAndLock(input);
        var now = clock.instant();
        var program =
                new TrainingProgram(
                        input.name(),
                        input.description(),
                        input.targetDate(),
                        validated.actor().userId(),
                        validated.trainer(),
                        now);
        for (long skillId : input.skillIds()) program.linkSkill(skillId, now);
        for (long baristaId : input.baristaIds())
            program.enroll(baristaId, validated.actor().userId(), now);
        program.validateActiveAssociations();
        try {
            programs.saveAndFlush(program);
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
        var skillRefs = skills.resolveAndLock(input.skillIds());
        try {
            var now = clock.instant();
            program.updateInformation(
                    input.name(), input.description(), input.targetDate(), trainer, now);
            program.synchronizeSkills(input.skillIds(), now);
            var activated = program.synchronizeEnrollments(input.baristaIds(), actor.userId(), now);
            programs.flush();
            notices.saveAllAndFlush(activated.stream().map(AssignmentNotice::new).toList());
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

    private TrainingFailure stale() {
        return new TrainingFailure(
                409, "STALE_VERSION", "The program has changed. Reload before trying again.");
    }

    @Override
    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public TrainingPage<AssignmentOption> assignmentOptions(
            Role role, String search, int page, int size) {
        if (role == Role.TRAINER) actor(Role.MANAGER);
        else if (role == Role.BARISTA) actor(Role.TRAINER, Role.MANAGER);
        else throw invalid("The assignment query is invalid.");
        return mapper.options(accounts.eligiblePage(role, search, page, size));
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
    public ParticipationScope requireSubmissionScope(Long programId, Long skillId) {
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
        eligible(context.trainer(), Role.TRAINER);
        skills.resolveAndLock(List.of(skillId));
        program.protect(link, enrollment, clock.instant());
        programs.flush();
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
        skills.resolveAndLock(List.of(link.getSkillId()));
        return mapper.scope(program, link, enrollment);
    }
}
