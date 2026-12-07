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
        Long version,
        LocalDate startDate,
        Boolean draft) {
    public ProgramInput(
            String name,
            String description,
            LocalDate targetDate,
            Long assignedTrainerId,
            List<Long> skillIds,
            List<Long> baristaIds,
            Long version) {
        this(
                name,
                description,
                targetDate,
                assignedTrainerId,
                skillIds,
                baristaIds,
                version,
                null,
                false);
    }

    public boolean isDraft() {
        return Boolean.TRUE.equals(draft);
    }
}
