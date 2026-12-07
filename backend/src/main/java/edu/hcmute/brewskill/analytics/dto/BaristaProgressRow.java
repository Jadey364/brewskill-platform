package edu.hcmute.brewskill.analytics.dto;

import java.time.Instant;

/** Scoped directory row. status: NO_DATA | ON_TRACK | NEEDS_PRACTICE. */
public record BaristaProgressRow(
        Long userId,
        String fullName,
        String email,
        Double overallScore,
        long assessedSkillCount,
        long skillGapCount,
        long assessmentCount,
        Instant lastAssessedAt,
        String status) {}
