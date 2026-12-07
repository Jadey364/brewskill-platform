package edu.hcmute.brewskill.training.dto;

import java.time.*;

public record AssignmentNoticeView(
        Long id,
        Long programId,
        String programName,
        LocalDate targetDate,
        long enrollmentActivationVersion,
        Instant assignedAt,
        boolean assignmentActive,
        String eventType) {}
