package edu.hcmute.brewskill.practice.dto;

import java.time.Instant;

public record PracticeEvidenceView(
        Long id,
        Long baristaId,
        Long skillId,
        String fileUrl,
        String notes,
        String status,
        Instant submissionDate) {}
