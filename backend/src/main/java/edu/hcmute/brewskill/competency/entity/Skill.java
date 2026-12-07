package edu.hcmute.brewskill.competency.entity;

import edu.hcmute.brewskill.competency.domain.ScoringScale;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "competency_skills")
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private CompetencyGroup group;

    @Column(nullable = false, length = 200)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "scoring_scale", nullable = false, length = 24)
    private ScoringScale scoringScale;

    @Column(name = "assessment_protected", nullable = false)
    private boolean assessmentProtected;

    @Column(nullable = false)
    private long version;

    @OneToMany(mappedBy = "skill", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("position ASC, id ASC")
    private List<AssessmentCriterion> criteria = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private edu.hcmute.brewskill.competency.domain.CompetencyStatus status =
            edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE;

    private java.time.Instant createdAt;
    private java.time.Instant updatedAt;

    protected Skill() {}

    @PrePersist
    private void created() {
        createdAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        updatedAt = createdAt;
    }

    public void changeStatus(edu.hcmute.brewskill.competency.domain.CompetencyStatus status) {
        this.status = status;
        version++;
        updatedAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    public edu.hcmute.brewskill.competency.domain.CompetencyStatus getStatus() {
        return status;
    }

    public java.time.Instant getCreatedAt() {
        return createdAt;
    }

    public java.time.Instant getUpdatedAt() {
        return updatedAt;
    }

    public Skill(CompetencyGroup group, String name, ScoringScale scale) {
        this.group = group;
        this.name = name;
        this.scoringScale = scale;
    }

    public void update(String name, ScoringScale scale) {
        this.name = name;
        scoringScale = scale;
        version++;
        updatedAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
    }

    public void protectForAssessment() {
        if (!assessmentProtected) {
            assessmentProtected = true;
            version++;
            updatedAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
        }
    }

    public Long getId() {
        return id;
    }

    public boolean isEffectivelyActive() {
        return status == edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE
                && group.getStatus()
                        == edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE;
    }

    public Long getGroupId() {
        return group.getId();
    }

    public String getName() {
        return name;
    }

    public ScoringScale getScoringScale() {
        return scoringScale;
    }

    public boolean isAssessmentProtected() {
        return assessmentProtected;
    }

    public long getVersion() {
        return version;
    }

    public List<AssessmentCriterion> getCriteria() {
        return criteria;
    }
}
