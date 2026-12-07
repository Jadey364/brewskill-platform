package edu.hcmute.brewskill.training.domain;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;

public enum ProgramLifecycle {
    DRAFT,
    ACTIVE,
    COMPLETED,
    CANCELLED,
    ARCHIVED;

    public ProgramLifecycle transition(String action) {
        ProgramLifecycle next =
                switch (action == null ? "" : action) {
                    case "PUBLISH" -> ACTIVE;
                    case "COMPLETE" -> COMPLETED;
                    case "CANCEL" -> CANCELLED;
                    case "ARCHIVE" -> ARCHIVED;
                    default -> throw invalid("Select a valid lifecycle action.");
                };
        boolean allowed =
                this == DRAFT && next == ACTIVE
                        || this == ACTIVE && (next == COMPLETED || next == CANCELLED)
                        || (this == COMPLETED || this == CANCELLED) && next == ARCHIVED;
        if (!allowed)
            throw new edu.hcmute.brewskill.training.service.TrainingFailure(
                    409,
                    "INVALID_TRANSITION",
                    "This lifecycle transition is not allowed. Reload the program.");
        return next;
    }
}
