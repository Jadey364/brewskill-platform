package edu.hcmute.brewskill.training.dto;

import java.time.LocalDate;

public record ProgramSummary(
        Long id,
        String name,
        String description,
        LocalDate targetDate,
        String status,
        long version,
        long competencyCount,
        long assignedBaristaCount,
        ProgramView.Person assignedTrainer,
        boolean canEdit,
        java.time.LocalDate startDate,
        java.time.LocalDate actualCompletionDate,
        DeadlineIndicator deadline) {}
