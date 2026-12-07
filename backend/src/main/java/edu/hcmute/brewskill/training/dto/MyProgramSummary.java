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
        OwnAssignment assignment,
        java.time.LocalDate startDate,
        java.time.LocalDate actualCompletionDate,
        DeadlineIndicator deadline,
        Double progressPercentage,
        int assessedSkills,
        boolean progressAvailable,
        long materialCount,
        boolean canSubmitEvidence) {
    public MyProgramSummary withProgress(
            Double percentage, int assessed, boolean available, boolean hasAvailableSkill) {
        return new MyProgramSummary(
                id,
                name,
                description,
                targetDate,
                status,
                competencyCount,
                assignedTrainer,
                assignment,
                startDate,
                actualCompletionDate,
                deadline,
                percentage,
                assessed,
                available,
                materialCount,
                canSubmitEvidence && hasAvailableSkill);
    }

    public record OwnAssignment(Long enrollmentId, Instant assignedAt) {}
}
