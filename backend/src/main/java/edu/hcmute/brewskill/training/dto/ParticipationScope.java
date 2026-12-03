package edu.hcmute.brewskill.training.dto;

import java.time.LocalDate;

public record ParticipationScope(
        Long programId,
        long programVersion,
        String status,
        LocalDate targetDate,
        Long skillId,
        Long programSkillId,
        Long enrollmentId,
        long enrollmentActivationVersion,
        Long baristaId,
        Long assignedTrainerId) {}
