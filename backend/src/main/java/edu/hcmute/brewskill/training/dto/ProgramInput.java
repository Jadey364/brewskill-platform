package edu.hcmute.brewskill.training.dto;

import java.time.LocalDate;
import java.util.List;

public record ProgramInput(
        String name,
        String description,
        LocalDate targetDate,
        Long assignedTrainerId,
        List<Long> skillIds,
        List<Long> baristaIds,
        Long version) {}
