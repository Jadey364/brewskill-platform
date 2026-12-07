package edu.hcmute.brewskill.training.service.impl;

import edu.hcmute.brewskill.competency.service.TrainingSkillCatalog;
import edu.hcmute.brewskill.identity.service.TrainingIdentityCatalog;
import edu.hcmute.brewskill.training.dao.*;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.entity.*;
import edu.hcmute.brewskill.training.service.*;
import edu.hcmute.brewskill.training.service.TrainingAssessmentProgress;
import edu.hcmute.brewskill.training.service.TrainingEvidenceProgress;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;

@Service
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
public class TrainingProgressServiceImpl implements TrainingProgressService {
    private final TrainingParticipationFacade scope;
    private final ProgramEnrollmentRepository enrollments;
    private final ProgramSkillRepository links;
    private final TrainingIdentityCatalog identities;
    private final TrainingSkillCatalog skills;
    private final TrainingEvidenceProgress evidence;
    private final TrainingAssessmentProgress assessments;

    public TrainingProgressServiceImpl(
            TrainingParticipationFacade scope,
            ProgramEnrollmentRepository enrollments,
            ProgramSkillRepository links,
            TrainingIdentityCatalog identities,
            TrainingSkillCatalog skills,
            TrainingEvidenceProgress evidence,
            TrainingAssessmentProgress assessments) {
        this.scope = scope;
        this.enrollments = enrollments;
        this.links = links;
        this.identities = identities;
        this.skills = skills;
        this.evidence = evidence;
        this.assessments = assessments;
    }

    private record Key(Long enrollment, long activation, Long link) {}

    public ProgramProgress get(Long id) {
        var allowed = scope.requireProgressScope(id);
        var allowedIds = new HashSet<>(allowed.enrollmentIds());
        var people =
                enrollments.findByProgram_IdAndRemovedAtIsNullOrderById(id).stream()
                        .filter(e -> allowedIds.contains(e.getId()))
                        .toList();
        var required = links.findByProgram_IdAndRemovedAtIsNullOrderById(id);
        var refs =
                skills
                        .readReferences(required.stream().map(ProgramSkill::getSkillId).toList())
                        .stream()
                        .collect(java.util.stream.Collectors.toMap(ref -> ref.id(), ref -> ref));
        boolean available =
                !required.isEmpty()
                        && refs.size() == required.size()
                        && refs.values().stream().allMatch(ref -> ref.available());
        var names =
                identities.readReferences(
                        people.stream().map(ProgramEnrollment::getBaristaId).toList());
        var submitted = new HashSet<Key>();
        evidence.submittedSkills(id)
                .forEach(
                        row ->
                                submitted.add(
                                        new Key(
                                                row.enrollmentId(),
                                                row.activationVersion(),
                                                row.programSkillId())));
        var assessed = new HashSet<Key>();
        assessments
                .assessedSkills(id)
                .forEach(
                        row ->
                                assessed.add(
                                        new Key(
                                                row.enrollmentId(),
                                                row.activationVersion(),
                                                row.programSkillId())));
        var rows = new ArrayList<ProgramProgress.BaristaProgress>();
        int completed = 0, started = 0, notStarted = 0, totalAssessed = 0;
        for (var person : people) {
            var states = new ArrayList<ProgramProgress.SkillProgress>();
            int done = 0, pending = 0;
            for (var link : required) {
                var key = new Key(person.getId(), person.getActivationVersion(), link.getId());
                boolean finished = assessed.contains(key),
                        waiting = submitted.contains(key) && !finished;
                if (finished) done++;
                else if (waiting) pending++;
                var ref = refs.get(link.getSkillId());
                if (allowed.selfOnly())
                    states.add(
                            new ProgramProgress.SkillProgress(
                                    link.getSkillId(),
                                    link.getId(),
                                    ref == null ? "Unavailable competency" : ref.name(),
                                    ref == null || !ref.available()
                                            ? "UNAVAILABLE"
                                            : finished
                                                    ? "ASSESSED"
                                                    : waiting
                                                            ? "PENDING_ASSESSMENT"
                                                            : "NOT_STARTED",
                                    finished));
            }
            if (available && done == required.size()) completed++;
            else if (done + pending > 0) started++;
            else notStarted++;
            totalAssessed += done;
            rows.add(
                    new ProgramProgress.BaristaProgress(
                            person.getBaristaId(),
                            names.get(person.getBaristaId()).fullName(),
                            done,
                            pending,
                            required.size() - done - pending,
                            available ? 100.0 * done / required.size() : null,
                            List.copyOf(states),
                            names.get(person.getBaristaId()).username()));
        }
        Double overall =
                available && !people.isEmpty()
                        ? 100.0 * totalAssessed / (required.size() * people.size())
                        : null;
        return new ProgramProgress(
                id,
                people.size(),
                completed,
                started,
                notStarted,
                overall,
                available,
                List.copyOf(rows));
    }

    public TrainingPage<MyProgramSummary> listMine(String search, int page, int size) {
        return listMine(search, page, size, null);
    }

    @Override
    public TrainingPage<MyProgramSummary> listMine(
            String search, int page, int size, String status) {
        var result = scope.getMyAssignedPrograms(search, page, size, status);
        if (result.items().isEmpty()) return result;
        var ids = result.items().stream().map(MyProgramSummary::id).toList();
        var allowed = scope.requireMyProgressScopes(ids);
        var own =
                enrollments.findAllById(
                        allowed.stream().flatMap(item -> item.enrollmentIds().stream()).toList());
        var ownByProgram =
                own.stream()
                        .collect(
                                java.util.stream.Collectors.toMap(
                                        ProgramEnrollment::getProgramId, e -> e));
        var required = links.findByProgram_IdInAndRemovedAtIsNullOrderById(ids);
        var skillIds = required.stream().map(ProgramSkill::getSkillId).distinct().toList();
        var availableSkills = new HashSet<Long>();
        for (int offset = 0; offset < skillIds.size(); offset += 1000)
            skills
                    .readReferences(
                            skillIds.subList(offset, Math.min(offset + 1000, skillIds.size())))
                    .stream()
                    .filter(ref -> ref.available())
                    .forEach(ref -> availableSkills.add(ref.id()));
        var completed = new HashSet<Key>();
        for (var row : assessments.myAssessedSkills(ids))
            completed.add(
                    new Key(row.enrollmentId(), row.activationVersion(), row.programSkillId()));
        var byProgram =
                required.stream()
                        .collect(
                                java.util.stream.Collectors.groupingBy(ProgramSkill::getProgramId));
        var items =
                result.items().stream()
                        .map(
                                program -> {
                                    var enrollment = ownByProgram.get(program.id());
                                    var active = byProgram.getOrDefault(program.id(), List.of());
                                    boolean available =
                                            !active.isEmpty()
                                                    && active.stream()
                                                            .allMatch(
                                                                    link ->
                                                                            availableSkills
                                                                                    .contains(
                                                                                            link
                                                                                                    .getSkillId()));
                                    int assessed =
                                            (int)
                                                    active.stream()
                                                            .filter(
                                                                    link ->
                                                                            completed.contains(
                                                                                    new Key(
                                                                                            enrollment
                                                                                                    .getId(),
                                                                                            enrollment
                                                                                                    .getActivationVersion(),
                                                                                            link
                                                                                                    .getId())))
                                                            .count();
                                    return program.withProgress(
                                            available ? 100.0 * assessed / active.size() : null,
                                            assessed,
                                            available,
                                            active.stream()
                                                    .anyMatch(
                                                            link ->
                                                                    availableSkills.contains(
                                                                            link.getSkillId())));
                                })
                        .toList();
        return new TrainingPage<>(
                items, result.page(), result.size(), result.totalElements(), result.totalPages());
    }
}
