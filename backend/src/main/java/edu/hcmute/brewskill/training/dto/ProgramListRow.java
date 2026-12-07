package edu.hcmute.brewskill.training.dto;

import java.time.LocalDate;

/** Internal batched query projection; never serialized by a controller. */
public record ProgramListRow(
        Long id,
        String name,
        String description,
        LocalDate targetDate,
        String status,
        long version,
        Long assignedTrainerId,
        long competencyCount,
        long assignedBaristaCount,
        java.time.LocalDate startDate,
        java.time.LocalDate actualCompletionDate,
        long materialCount) {}
