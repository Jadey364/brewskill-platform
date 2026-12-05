package edu.hcmute.brewskill.competency.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "competency_groups")
public class CompetencyGroup {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 2000)
    private String description;

    @Column(nullable = false)
    private long version;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private edu.hcmute.brewskill.competency.domain.CompetencyStatus status =
            edu.hcmute.brewskill.competency.domain.CompetencyStatus.ACTIVE;

    private java.time.Instant createdAt;
    private java.time.Instant updatedAt;

    protected CompetencyGroup() {}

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

    public CompetencyGroup(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void update(String name, String description) {
        this.name = name;
        this.description = description;
        version++;
        updatedAt = java.time.Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MICROS);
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

    public long getVersion() {
        return version;
    }
}
