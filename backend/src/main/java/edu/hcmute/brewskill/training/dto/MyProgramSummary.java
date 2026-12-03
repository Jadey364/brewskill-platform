package edu.hcmute.brewskill.training.dto;

import java.time.*;

public record MyProgramSummary(
        Long id,
        String name,
        String description,
        LocalDate targetDate,
        String status,
        long competencyCount,
        ProgramView.Person assignedTrainer,
        OwnAssignment assignment) {
    public record OwnAssignment(Long enrollmentId, Instant assignedAt) {}
}
