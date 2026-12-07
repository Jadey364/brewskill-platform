package edu.hcmute.brewskill.training.dto;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.*;

import java.util.*;
import org.springframework.data.domain.Sort;

public record ProgramFilter(
        String status,
        Long trainerId,
        Long skillId,
        String deadline,
        String sort,
        String direction) {
    public static ProgramFilter defaults() {
        return new ProgramFilter(null, null, null, null, "ID", "ASC");
    }

    public void validate(boolean manager) {
        if (status != null
                        && !Set.of("DRAFT", "ACTIVE", "COMPLETED", "CANCELLED", "ARCHIVED")
                                .contains(status)
                || deadline != null
                        && !Set.of("OVERDUE", "DUE_SOON", "ON_SCHEDULE", "UNSCHEDULED")
                                .contains(deadline)
                || !Set.of("ID", "NAME", "CREATED_DATE", "DEADLINE")
                        .contains(sort == null ? "" : sort)
                || !Set.of("ASC", "DESC").contains(direction == null ? "" : direction))
            throw invalid("The program filters are invalid.");
        if (trainerId != null) {
            positive(trainerId);
            if (!manager)
                throw new edu.hcmute.brewskill.training.service.TrainingFailure(
                        403, "FORBIDDEN", "Only Managers may filter by responsible Trainer.");
        }
        if (skillId != null) positive(skillId);
    }

    public Sort ordering() {
        String field =
                switch (sort) {
                    case "NAME" -> "name";
                    case "CREATED_DATE" -> "createdAt";
                    case "DEADLINE" -> "targetDate";
                    default -> "id";
                };
        Sort ordered = Sort.by(Sort.Direction.valueOf(direction), field);
        if (sort.equals("NAME"))
            ordered =
                    Sort.by(new Sort.Order(Sort.Direction.valueOf(direction), field).ignoreCase());
        return field.equals("id") ? ordered : ordered.and(Sort.by("id"));
    }
}
