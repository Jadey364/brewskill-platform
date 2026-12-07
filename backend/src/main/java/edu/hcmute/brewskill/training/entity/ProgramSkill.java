package edu.hcmute.brewskill.training.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "training_program_skills")
public class ProgramSkill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "program_id", nullable = false, updatable = false)
    private TrainingProgram program;

    @Column(name = "skill_id", nullable = false, updatable = false)
    private Long skillId;

    @Column(name = "linked_at", nullable = false)
    private Instant linkedAt;

    @Column(name = "removed_at")
    private Instant removedAt;

    @Column(name = "downstream_referenced", nullable = false)
    private boolean downstreamReferenced;

    protected ProgramSkill() {}

    ProgramSkill(TrainingProgram program, Long skillId, Instant now) {
        this.program = program;
        this.skillId = skillId;
        linkedAt = now;
    }

    void retire(Instant now) {
        removedAt = now.isBefore(linkedAt) ? linkedAt : now;
    }

    void reactivate(Instant now) {
        linkedAt = now;
        removedAt = null;
    }

    void protect() {
        downstreamReferenced = true;
    }

    public Long getProgramId() {
        return program.getId();
    }

    public Long getId() {
        return id;
    }

    public Long getSkillId() {
        return skillId;
    }

    public boolean isActive() {
        return removedAt == null;
    }

    public boolean isReferenced() {
        return downstreamReferenced;
    }
}
