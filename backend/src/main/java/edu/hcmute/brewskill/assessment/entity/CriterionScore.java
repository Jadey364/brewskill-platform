package edu.hcmute.brewskill.assessment.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "criterion_scores")
public class CriterionScore {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "assessment_id", nullable = false)
    private Long assessmentId;

    @Column(name = "criterion_id", nullable = false)
    private Long criterionId;

    @Column(name = "score_value", nullable = false, columnDefinition = "NUMERIC(5, 2)")
    private Double scoreValue;

    protected CriterionScore() {}

    public CriterionScore(Long assessmentId, Long criterionId, Double scoreValue) {
        this.assessmentId = assessmentId;
        this.criterionId = criterionId;
        this.scoreValue = scoreValue;
    }

    public Long getId() {
        return id;
    }

    public Long getAssessmentId() {
        return assessmentId;
    }

    public Long getCriterionId() {
        return criterionId;
    }

    public Double getScoreValue() {
        return scoreValue;
    }
}
