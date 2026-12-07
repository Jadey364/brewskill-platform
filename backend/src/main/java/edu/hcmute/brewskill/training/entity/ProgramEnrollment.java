package edu.hcmute.brewskill.training.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "training_program_enrollments")
public class ProgramEnrollment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false, updatable = false)
    private TrainingProgram program;

    @Column(name = "barista_id", nullable = false, updatable = false)
    private Long baristaId;

    @Column(name = "assigned_by_id", nullable = false)
    private Long assignedById;

    @Column(name = "assigned_at", nullable = false)
    private Instant assignedAt;

    @Column(name = "removed_at")
    private Instant removedAt;

    @Column(name = "activation_version", nullable = false)
    private long activationVersion;

    @Column(name = "downstream_referenced", nullable = false)
    private boolean downstreamReferenced;

    protected ProgramEnrollment() {}

    ProgramEnrollment(TrainingProgram program, Long barista, Long assignedBy, Instant now) {
        this.program = program;
        baristaId = barista;
        assignedById = assignedBy;
        assignedAt = now;
    }

    void retire(Instant now) {
        removedAt = now.isBefore(assignedAt) ? assignedAt : now;
    }

    void reactivate(Long assignedBy, Instant now) {
        assignedById = assignedBy;
        assignedAt = now;
        removedAt = null;
        activationVersion = Math.incrementExact(activationVersion);
    }

    void protect() {
        downstreamReferenced = true;
    }

    public TrainingProgram getProgram() {
        return program;
    }

    public Long getId() {
        return id;
    }

    public Long getBaristaId() {
        return baristaId;
    }

    public Long getProgramId() {
        return program.getId();
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public long getActivationVersion() {
        return activationVersion;
    }

    public boolean isActive() {
        return removedAt == null;
    }

    public boolean isReferenced() {
        return downstreamReferenced;
    }
}
