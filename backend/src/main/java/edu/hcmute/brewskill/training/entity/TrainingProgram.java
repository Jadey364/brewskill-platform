package edu.hcmute.brewskill.training.entity;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import jakarta.persistence.*;
import java.time.*;
import java.util.*;

@Entity
@Table(name = "training_programs")
public class TrainingProgram {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "created_by_id", nullable = false, updatable = false)
    private Long createdById;

    @Column(name = "assigned_trainer_id", nullable = false)
    private Long assignedTrainerId;

    @Column(nullable = false, length = 16)
    private String status = "ACTIVE";

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "actual_completion_date")
    private LocalDate actualCompletionDate;

    @Version
    @Column(nullable = false)
    private long version;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "downstream_referenced", nullable = false)
    private boolean downstreamReferenced;

    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<ProgramSkill> skills = new ArrayList<>();

    @OneToMany(mappedBy = "program", cascade = CascadeType.ALL)
    @OrderBy("id ASC")
    private List<ProgramEnrollment> enrollments = new ArrayList<>();

    protected TrainingProgram() {}

    public TrainingProgram(
            String name,
            String description,
            LocalDate targetDate,
            Long creator,
            Long trainer,
            Instant now) {
        this.name = name(name);
        this.description = description(description);
        if (targetDate == null) throw invalid("Target Date is required.");
        positive(creator);
        positive(trainer);
        this.targetDate = targetDate;
        createdById = creator;
        assignedTrainerId = trainer;
        createdAt = Objects.requireNonNull(now);
        updatedAt = now;
    }

    public static TrainingProgram draft(
            String name,
            String description,
            Long creator,
            Long trainer,
            LocalDate start,
            LocalDate target,
            Instant now) {
        var program =
                new TrainingProgram(
                        name,
                        description,
                        target == null ? LocalDate.of(1970, 1, 1) : target,
                        creator,
                        trainer,
                        now);
        program.status = "DRAFT";
        program.targetDate = target;
        program.startDate = start;
        edu.hcmute.brewskill.training.domain.DeadlinePolicy.dates(start, target);
        return program;
    }

    public void setStartDate(LocalDate start, Instant now) {
        edu.hcmute.brewskill.training.domain.DeadlinePolicy.dates(start, targetDate);
        startDate = start;
        touch(now);
    }

    public void transition(String action, LocalDate today, Instant now) {
        var next =
                edu.hcmute.brewskill.training.domain.ProgramLifecycle.valueOf(status)
                        .transition(action);
        if (next == edu.hcmute.brewskill.training.domain.ProgramLifecycle.ACTIVE) {
            if (targetDate == null || startDate == null)
                throw invalid("Start Date and Target Completion Date are required to publish.");
            if (skills.stream().noneMatch(ProgramSkill::isActive)
                    || enrollments.stream().noneMatch(ProgramEnrollment::isActive))
                throw invalid("Publishing requires competency skills and Barista assignments.");
        }
        status = next.name();
        if (next == edu.hcmute.brewskill.training.domain.ProgramLifecycle.COMPLETED) {
            if (startDate != null && today.isBefore(startDate))
                throw invalid("A program cannot complete before its Start Date.");
            actualCompletionDate = today;
        }
        touch(now);
    }

    public void requireEditable() {
        if (!status.equals("DRAFT") && !status.equals("ACTIVE"))
            throw new edu.hcmute.brewskill.training.service.TrainingFailure(
                    409, "PROGRAM_CLOSED", "Closed training programs cannot be edited.");
    }

    public void requireActive() {
        if (!status.equals("ACTIVE"))
            throw new edu.hcmute.brewskill.training.service.TrainingFailure(
                    409,
                    "PROGRAM_NOT_ACTIVE",
                    "New evidence can only be submitted to an active training program.");
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getActualCompletionDate() {
        return actualCompletionDate;
    }

    private void touch(Instant now) {
        Instant minimum = updatedAt.plusMillis(1);
        updatedAt = now.isAfter(minimum) ? now : minimum;
    }

    public void updateInformation(
            String name, String description, LocalDate targetDate, Long trainer, Instant now) {
        positive(trainer);
        if (targetDate == null && !status.equals("DRAFT"))
            throw invalid("Target Date is required.");
        requireEditable();
        if (!assignedTrainerId.equals(trainer) && downstreamReferenced) throw inUse();
        this.name = name(name);
        this.description = description(description);
        this.targetDate = targetDate;
        assignedTrainerId = trainer;
        touch(now);
    }

    /** Validate the final set, then retire before adding to support bounded full replacements. */
    public void synchronizeSkills(List<Long> desired, Instant now) {
        associationIds(desired, "A training program must have at least one competency linked.");
        var wanted = new HashSet<>(desired);
        var removed =
                skills.stream()
                        .filter(s -> s.isActive() && !wanted.contains(s.getSkillId()))
                        .toList();
        if (removed.stream().anyMatch(ProgramSkill::isReferenced)) throw inUse();
        for (var link : removed) {
            link.retire(now);
            touch(now);
        }
        for (long id : desired)
            if (skills.stream().noneMatch(s -> s.isActive() && s.getSkillId().equals(id)))
                linkSkill(id, now);
        validateActiveAssociations();
    }

    /** Return only new activations; retained enrollments must not produce duplicate notices. */
    public List<ProgramEnrollment> synchronizeEnrollments(
            List<Long> desired, Long assignedBy, Instant now) {
        associationIds(desired, "Please assign at least one Barista.");
        positive(assignedBy);
        var wanted = new HashSet<>(desired);
        var removed =
                enrollments.stream()
                        .filter(e -> e.isActive() && !wanted.contains(e.getBaristaId()))
                        .toList();
        if (removed.stream().anyMatch(ProgramEnrollment::isReferenced)) throw inUse();
        for (var enrollment : removed) {
            enrollment.retire(now);
            touch(now);
        }
        var activated = new ArrayList<ProgramEnrollment>();
        for (long id : desired)
            if (enrollments.stream().noneMatch(e -> e.isActive() && e.getBaristaId().equals(id)))
                activated.add(enroll(id, assignedBy, now));
        validateActiveAssociations();
        return List.copyOf(activated);
    }

    public ProgramSkill linkSkill(Long skillId, Instant now) {
        positive(skillId);
        var existing = skills.stream().filter(s -> s.getSkillId().equals(skillId)).findFirst();
        if (existing.isPresent()) {
            var link = existing.get();
            if (link.isActive()) throw invalid("The competency skill is already linked.");
            if (skills.stream().filter(ProgramSkill::isActive).count() >= 1000)
                throw invalid("At most 1000 competency skills may be linked.");
            link.reactivate(now);
            touch(now);
            return link;
        }
        if (skills.stream().filter(ProgramSkill::isActive).count() >= 1000)
            throw invalid("At most 1000 competency skills may be linked.");
        var link = new ProgramSkill(this, skillId, now);
        skills.add(link);
        touch(now);
        return link;
    }

    public ProgramEnrollment enroll(Long baristaId, Long assignedBy, Instant now) {
        positive(baristaId);
        positive(assignedBy);
        var existing =
                enrollments.stream().filter(e -> e.getBaristaId().equals(baristaId)).findFirst();
        if (existing.isPresent()) {
            var enrollment = existing.get();
            if (enrollment.isActive()) throw invalid("The Barista is already assigned.");
            if (enrollments.stream().filter(ProgramEnrollment::isActive).count() >= 1000)
                throw invalid("At most 1000 Baristas may be assigned.");
            enrollment.reactivate(assignedBy, now);
            touch(now);
            return enrollment;
        }
        if (enrollments.stream().filter(ProgramEnrollment::isActive).count() >= 1000)
            throw invalid("At most 1000 Baristas may be assigned.");
        var enrollment = new ProgramEnrollment(this, baristaId, assignedBy, now);
        enrollments.add(enrollment);
        touch(now);
        return enrollment;
    }

    public void retireSkill(Long skillId, Instant now) {
        var link =
                skills.stream()
                        .filter(s -> s.isActive() && s.getSkillId().equals(skillId))
                        .findFirst()
                        .orElseThrow(() -> invalid("The competency link is not active."));
        if (link.isReferenced()) throw inUse();
        if (skills.stream().filter(ProgramSkill::isActive).count() <= 1)
            throw invalid("A training program must have at least one competency linked.");
        link.retire(now);
        touch(now);
    }

    public void retireEnrollment(Long baristaId, Instant now) {
        var enrollment =
                enrollments.stream()
                        .filter(e -> e.isActive() && e.getBaristaId().equals(baristaId))
                        .findFirst()
                        .orElseThrow(() -> invalid("The enrollment is not active."));
        if (enrollment.isReferenced()) throw inUse();
        if (enrollments.stream().filter(ProgramEnrollment::isActive).count() <= 1)
            throw invalid("Please assign at least one Barista.");
        enrollment.retire(now);
        touch(now);
    }

    public void protect(ProgramSkill skill, ProgramEnrollment enrollment, Instant now) {
        if (!skills.contains(skill)
                || !enrollments.contains(enrollment)
                || !skill.isActive()
                || !enrollment.isActive()) throw invalid("The training association is not active.");
        if (!downstreamReferenced || !skill.isReferenced() || !enrollment.isReferenced()) {
            downstreamReferenced = true;
            skill.protect();
            enrollment.protect();
            touch(now);
        }
    }

    private void associationIds(List<Long> desired, String message) {
        if (status.equals("DRAFT") && desired != null && desired.isEmpty()) return;
        ids(desired, message);
    }

    @PrePersist
    @PreUpdate
    public void validateActiveAssociations() {
        edu.hcmute.brewskill.training.domain.DeadlinePolicy.dates(startDate, targetDate);
        if (status.equals("DRAFT")) return;
        if (skills.stream().noneMatch(ProgramSkill::isActive))
            throw invalid("A training program must have at least one competency linked.");
        if (enrollments.stream().noneMatch(ProgramEnrollment::isActive))
            throw invalid("Please assign at least one Barista.");
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public Long getCreatedById() {
        return createdById;
    }

    public Long getAssignedTrainerId() {
        return assignedTrainerId;
    }

    public String getStatus() {
        return status;
    }

    public LocalDate getTargetDate() {
        return targetDate;
    }

    public long getVersion() {
        return version;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public boolean isReferenced() {
        return downstreamReferenced;
    }

    public List<ProgramSkill> getSkills() {
        return List.copyOf(skills);
    }

    public List<ProgramEnrollment> getEnrollments() {
        return List.copyOf(enrollments);
    }
}
