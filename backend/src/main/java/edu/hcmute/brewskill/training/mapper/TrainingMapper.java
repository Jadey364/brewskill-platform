package edu.hcmute.brewskill.training.mapper;

import edu.hcmute.brewskill.competency.dto.TrainingSkillRef;
import edu.hcmute.brewskill.identity.dto.*;
import edu.hcmute.brewskill.training.dto.*;
import edu.hcmute.brewskill.training.dto.ParticipationScope;
import edu.hcmute.brewskill.training.entity.*;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {
    private final java.time.Clock clock;

    public TrainingMapper(java.time.Clock clock) {
        this.clock = clock;
    }

    public TrainingPage<AssignmentOption> options(TrainingIdentityPage page) {
        return new TrainingPage<>(
                page.items().stream()
                        .map(
                                ref ->
                                        new AssignmentOption(
                                                ref.id(),
                                                ref.fullName(),
                                                ref.email(),
                                                null,
                                                ref.username()))
                        .toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages());
    }

    public ProgramView program(
            TrainingProgram program,
            Map<Long, TrainingIdentityRef> identities,
            List<TrainingSkillRef> skillRefs,
            boolean canEdit,
            boolean canReassignTrainer) {
        return program(
                program,
                program.getSkills(),
                program.getEnrollments(),
                identities,
                skillRefs,
                canEdit,
                canReassignTrainer);
    }

    public ProgramView program(
            TrainingProgram program,
            List<ProgramSkill> activeSkills,
            List<ProgramEnrollment> activeEnrollments,
            Map<Long, TrainingIdentityRef> identities,
            List<TrainingSkillRef> skillRefs,
            boolean canEdit,
            boolean canReassignTrainer) {
        var catalog =
                skillRefs.stream()
                        .collect(Collectors.toMap(TrainingSkillRef::id, Function.identity()));
        var linked =
                activeSkills.stream()
                        .filter(ProgramSkill::isActive)
                        .map(
                                link -> {
                                    var ref = catalog.get(link.getSkillId());
                                    return new ProgramView.LinkedSkill(
                                            link.getId(),
                                            ref.id(),
                                            ref.groupId(),
                                            ref.groupName(),
                                            ref.name(),
                                            link.isReferenced());
                                })
                        .toList();
        var assigned =
                activeEnrollments.stream()
                        .filter(ProgramEnrollment::isActive)
                        .map(
                                enrollment -> {
                                    var ref = identities.get(enrollment.getBaristaId());
                                    return new ProgramView.AssignedBarista(
                                            enrollment.getId(),
                                            ref.id(),
                                            ref.fullName(),
                                            ref.email(),
                                            ref.eligible(),
                                            enrollment.getAssignedAt(),
                                            enrollment.isReferenced(),
                                            ref.username());
                                })
                        .toList();
        var creator = identities.get(program.getCreatedById());
        var trainer = identities.get(program.getAssignedTrainerId());
        return new ProgramView(
                program.getId(),
                program.getName(),
                program.getDescription(),
                program.getTargetDate(),
                program.getStatus(),
                program.getVersion(),
                linked.size(),
                assigned.size(),
                new ProgramView.Person(creator.id(), creator.fullName(), creator.username()),
                new ProgramView.Person(trainer.id(), trainer.fullName(), trainer.username()),
                program.getCreatedAt(),
                program.getUpdatedAt(),
                linked,
                assigned,
                canEdit,
                canReassignTrainer,
                program.getStartDate(),
                program.getActualCompletionDate(),
                edu.hcmute.brewskill.training.domain.DeadlinePolicy.indicator(
                        program.getTargetDate(), clock));
    }

    public ProgramSummary summary(ProgramListRow row, TrainingIdentityRef trainer) {
        return new ProgramSummary(
                row.id(),
                row.name(),
                row.description(),
                row.targetDate(),
                row.status(),
                row.version(),
                row.competencyCount(),
                row.assignedBaristaCount(),
                new ProgramView.Person(trainer.id(), trainer.fullName(), trainer.username()),
                java.util.Set.of("DRAFT", "ACTIVE").contains(row.status()),
                row.startDate(),
                row.actualCompletionDate(),
                edu.hcmute.brewskill.training.domain.DeadlinePolicy.indicator(
                        row.targetDate(), clock));
    }

    public MyProgramSummary mySummary(
            ProgramListRow row, TrainingIdentityRef trainer, ProgramEnrollment enrollment) {
        return new MyProgramSummary(
                row.id(),
                row.name(),
                row.description(),
                row.targetDate(),
                row.status(),
                row.competencyCount(),
                new ProgramView.Person(trainer.id(), trainer.fullName(), trainer.username()),
                new MyProgramSummary.OwnAssignment(enrollment.getId(), enrollment.getAssignedAt()),
                row.startDate(),
                row.actualCompletionDate(),
                edu.hcmute.brewskill.training.domain.DeadlinePolicy.indicator(
                        row.targetDate(), clock),
                null,
                0,
                false,
                row.materialCount(),
                row.status().equals("ACTIVE") && trainer.eligible());
    }

    public MyProgramView myProgram(
            TrainingProgram program,
            TrainingIdentityRef trainer,
            ProgramEnrollment own,
            List<TrainingSkillRef> skillRefs) {
        return new MyProgramView(
                program.getId(),
                program.getName(),
                program.getDescription(),
                program.getTargetDate(),
                program.getStatus(),
                skillRefs.size(),
                new ProgramView.Person(trainer.id(), trainer.fullName(), trainer.username()),
                new MyProgramSummary.OwnAssignment(own.getId(), own.getAssignedAt()),
                skillRefs.stream()
                        .map(
                                ref ->
                                        new RequiredSkill(
                                                ref.id(),
                                                ref.groupId(),
                                                ref.groupName(),
                                                ref.name(),
                                                ref.available()))
                        .toList(),
                program.getStartDate(),
                program.getActualCompletionDate(),
                edu.hcmute.brewskill.training.domain.DeadlinePolicy.indicator(
                        program.getTargetDate(), clock),
                program.getStatus().equals("ACTIVE")
                        && trainer.eligible()
                        && skillRefs.stream().anyMatch(ref -> ref.available()));
    }

    public ParticipationScope scope(
            TrainingProgram program, ProgramSkill skill, ProgramEnrollment enrollment) {
        return new ParticipationScope(
                program.getId(),
                program.getVersion(),
                program.getStatus(),
                program.getTargetDate(),
                skill.getSkillId(),
                skill.getId(),
                enrollment.getId(),
                enrollment.getActivationVersion(),
                enrollment.getBaristaId(),
                program.getAssignedTrainerId());
    }
}
