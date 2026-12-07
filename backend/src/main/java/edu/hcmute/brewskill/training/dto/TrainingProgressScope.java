package edu.hcmute.brewskill.training.dto;

import java.util.List;

public record TrainingProgressScope(Long programId, List<Long> enrollmentIds, boolean selfOnly) {
    public TrainingProgressScope(Long programId, List<Long> enrollmentIds) {
        this(programId, enrollmentIds, false);
    }

    public TrainingProgressScope {
        enrollmentIds = List.copyOf(enrollmentIds);
    }
}
