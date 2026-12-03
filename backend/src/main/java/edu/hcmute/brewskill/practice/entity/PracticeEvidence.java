package edu.hcmute.brewskill.practice.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "practice_evidence")
public class PracticeEvidence {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "barista_id", nullable = false)
    private Long baristaId;

    @Column(name = "skill_id", nullable = false)
    private Long skillId;

    @Column(name = "file_url", nullable = false, length = 1024)
    private String fileUrl;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "submission_date", nullable = false)
    private Instant submissionDate;

    protected PracticeEvidence() {}

    public PracticeEvidence(Long baristaId, Long skillId, String fileUrl, String notes) {
        this.baristaId = baristaId;
        this.skillId = skillId;
        this.fileUrl = fileUrl;
        this.notes = notes;
        this.status = "PENDING";
        this.submissionDate = Instant.now();
    }

    // Getters and setters
    public Long getId() {
        return id;
    }

    public Long getBaristaId() {
        return baristaId;
    }

    public Long getSkillId() {
        return skillId;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public String getNotes() {
        return notes;
    }

    public String getStatus() {
        return status;
    }

    public Instant getSubmissionDate() {
        return submissionDate;
    }

    public void markAsAssessed() {
        this.status = "ASSESSED";
    }
}
