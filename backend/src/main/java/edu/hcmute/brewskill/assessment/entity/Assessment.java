package edu.hcmute.brewskill.assessment.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "assessments")
public class Assessment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evidence_id", nullable = false, unique = true)
    private Long evidenceId;

    @Column(name = "barista_id", nullable = false)
    private Long baristaId;

    @Column(name = "trainer_id", nullable = false)
    private Long trainerId;

    @Column(name = "total_score", nullable = false, columnDefinition = "NUMERIC(5, 2)")
    private Double totalScore;

    @Column(length = 2000)
    private String feedback;

    @Column(name = "assessment_date", nullable = false)
    private Instant assessmentDate;

    @Column(name = "program_id", updatable = false)
    private Long programId;

    @Column(name = "program_skill_id", updatable = false)
    private Long programSkillId;

    @Column(name = "enrollment_id", updatable = false)
    private Long enrollmentId;

    @Column(name = "enrollment_activation_version", updatable = false)
    private Long activationVersion;

    public void assignParticipation(edu.hcmute.brewskill.practice.dto.EvidenceParticipation scope) {
        if (scope == null) return;
        if (programId != null)
            throw new IllegalStateException("Assessment participation is immutable.");
        programId = scope.programId();
        programSkillId = scope.programSkillId();
        enrollmentId = scope.enrollmentId();
        activationVersion = scope.activationVersion();
    }

    protected Assessment() {}

    public Assessment(
            Long evidenceId, Long baristaId, Long trainerId, Double totalScore, String feedback) {
        this.evidenceId = evidenceId;
        this.baristaId = baristaId;
        this.trainerId = trainerId;
        this.totalScore = totalScore;
        this.feedback = feedback;
        this.assessmentDate = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public Long getEvidenceId() {
        return evidenceId;
    }

    public Long getBaristaId() {
        return baristaId;
    }

    public Long getTrainerId() {
        return trainerId;
    }

    public Double getTotalScore() {
        return totalScore;
    }

    public String getFeedback() {
        return feedback;
    }

    public Instant getAssessmentDate() {
        return assessmentDate;
    }
}
