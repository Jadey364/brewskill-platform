package edu.hcmute.brewskill.practice.dto;

import java.time.Instant;

public record PracticeEvidenceView(
        Long id,
        Long baristaId,
        Long skillId,
        String skillName,
        String fileUrl,
        String mediaUrl,
        String mediaType,
        String originalFilename,
        String notes,
        String status,
        Instant submissionDate,
        Instant updatedDate,
        EvidenceParticipation participation) {}
