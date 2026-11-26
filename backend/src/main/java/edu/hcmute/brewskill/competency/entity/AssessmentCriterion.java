package edu.hcmute.brewskill.competency.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "competency_criteria")
public class AssessmentCriterion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private int position;

    protected AssessmentCriterion() {}

    public AssessmentCriterion(Skill skill) {
        this.skill = skill;
    }

    public void update(String name, String description, int position) {
        this.name = name;
        this.description = description;
        this.position = position;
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
}
