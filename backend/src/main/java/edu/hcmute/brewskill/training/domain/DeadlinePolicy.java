package edu.hcmute.brewskill.training.domain;

import edu.hcmute.brewskill.training.dto.DeadlineIndicator;
import java.time.*;
import java.time.temporal.ChronoUnit;

public final class DeadlinePolicy {
    public static final int DUE_SOON_DAYS = 3;

    private DeadlinePolicy() {}

    public static LocalDate today(Clock clock) {
        return LocalDate.now(clock.withZone(ZoneOffset.UTC));
    }

    public static DeadlineIndicator indicator(LocalDate target, Clock clock) {
        if (target == null) return new DeadlineIndicator("UNSCHEDULED", null);
        long days = ChronoUnit.DAYS.between(today(clock), target);
        return new DeadlineIndicator(
                days < 0 ? "OVERDUE" : days <= DUE_SOON_DAYS ? "DUE_SOON" : "ON_SCHEDULE", days);
    }

    public static void dates(LocalDate start, LocalDate target) {
        if (start != null && target != null && target.isBefore(start))
            throw TrainingValidation.invalid(
                    "Target Completion Date must be on or after Start Date.");
    }
}
