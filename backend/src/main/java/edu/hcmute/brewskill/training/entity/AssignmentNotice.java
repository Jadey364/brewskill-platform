package edu.hcmute.brewskill.training.entity;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "training_assignment_notices")
public class AssignmentNotice {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enrollment_id", nullable = false, updatable = false)
    private Long enrollmentId;

    @Column(name = "activation_version", nullable = false, updatable = false)
    private long activationVersion;

    @Column(name = "recipient_id", nullable = false, updatable = false)
    private Long recipientId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "event_type", nullable = false, updatable = false)
    private String eventType = "ASSIGNED";

    @Column(name = "event_version", nullable = false, updatable = false)
    private long eventVersion;

    @Column(name = "target_date_snapshot", updatable = false)
    private java.time.LocalDate targetDate;

    protected AssignmentNotice() {}

    public AssignmentNotice(
            ProgramEnrollment enrollment,
            String type,
            long version,
            java.time.Instant now,
            java.time.LocalDate target) {
        this(enrollment);
        eventType = type;
        eventVersion = version;
        createdAt = now;
        targetDate = target;
    }

    public AssignmentNotice(ProgramEnrollment enrollment) {
        positive(enrollment.getId());
        if (!enrollment.isActive()) throw invalid("The enrollment is not active.");
        enrollmentId = enrollment.getId();
        activationVersion = enrollment.getActivationVersion();
        recipientId = enrollment.getBaristaId();
        createdAt = enrollment.getAssignedAt();
        targetDate = enrollment.getProgram().getTargetDate();
    }

    public boolean isAssignmentActive(TrainingProgram program, ProgramEnrollment enrollment) {
        return enrollmentId.equals(enrollment.getId())
                && program.getEnrollments().stream().anyMatch(e -> enrollmentId.equals(e.getId()))
                && recipientId.equals(enrollment.getBaristaId())
                && !"DRAFT".equals(program.getStatus())
                && enrollment.isActive()
                && activationVersion == enrollment.getActivationVersion();
    }

    public Long getId() {
        return id;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public long getActivationVersion() {
        return activationVersion;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
