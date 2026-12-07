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

    @Column(name = "file_url", length = 1024)
    private String fileUrl;

    @Column(name = "media_key", length = 48)
    private String mediaKey;

    @Column(name = "media_type", length = 20)
    private String mediaType;

    @Column(name = "media_size")
    private Long mediaSize;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(length = 2000)
    private String notes;

    @Column(nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "submission_date")
    private Instant submissionDate;

    @Column(name = "program_id")
    private Long programId;

    @Column(name = "program_skill_id")
    private Long programSkillId;

    @Column(name = "enrollment_id")
    private Long enrollmentId;

    @Column(name = "enrollment_activation_version")
    private Long activationVersion;

    public void assignParticipation(edu.hcmute.brewskill.training.dto.ParticipationScope scope) {
        if ((id != null && !"DRAFT".equals(status))
                || programId != null
                || !scope.baristaId().equals(baristaId)
                || !scope.skillId().equals(skillId))
            throw new IllegalStateException("Evidence participation is immutable.");
        programId = scope.programId();
        programSkillId = scope.programSkillId();
        enrollmentId = scope.enrollmentId();
        activationVersion = scope.enrollmentActivationVersion();
    }

    public edu.hcmute.brewskill.practice.dto.EvidenceParticipation participation() {
        return programId == null
                ? null
                : new edu.hcmute.brewskill.practice.dto.EvidenceParticipation(
                        programId, programSkillId, enrollmentId, activationVersion);
    }

    public Long getProgramId() {
        return programId;
    }

    @Column(name = "updated_date")
    private Instant updatedDate;

    protected PracticeEvidence() {}

    public PracticeEvidence(
            Long baristaId,
            Long skillId,
            String notes,
            String status,
            String mediaKey,
            String mediaType,
            long mediaSize,
            String originalFilename) {
        this.baristaId = baristaId;
        this.skillId = skillId;
        this.notes = notes;
        this.status = status;
        this.mediaKey = mediaKey;
        this.mediaType = mediaType;
        this.mediaSize = mediaSize;
        this.originalFilename = originalFilename;
        this.updatedDate = Instant.now();
        if (!"DRAFT".equals(status)) this.submissionDate = this.updatedDate;
    }

    public void updateDraft(
            String notes,
            String mediaKey,
            String mediaType,
            Long mediaSize,
            String originalFilename) {
        this.notes = notes;
        if (mediaKey != null) {
            this.mediaKey = mediaKey;
            this.mediaType = mediaType;
            this.mediaSize = mediaSize;
            this.originalFilename = originalFilename;
        }
        this.updatedDate = Instant.now();
    }

    public void submitDraft() {
        this.status = "PENDING";
        this.submissionDate = Instant.now();
        this.updatedDate = this.submissionDate;
    }

    public void markAsAssessed() {
        this.status = "ASSESSED";
        this.updatedDate = Instant.now();
    }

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

    public String getMediaKey() {
        return mediaKey;
    }

    public String getMediaType() {
        return mediaType;
    }

    public Long getMediaSize() {
        return mediaSize;
    }

    public String getOriginalFilename() {
        return originalFilename;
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

    public Instant getUpdatedDate() {
        return updatedDate;
    }
}
