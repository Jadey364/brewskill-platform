package edu.hcmute.brewskill.assessment.dto;

import java.time.Instant;

public record AssessmentView(
        Long id,
        Long evidenceId,
        Long baristaId,
        Long trainerId,
        Double totalScore,
        String feedback,
        Instant assessmentDate) {}
