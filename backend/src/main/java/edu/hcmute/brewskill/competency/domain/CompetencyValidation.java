package edu.hcmute.brewskill.competency.domain;

import edu.hcmute.brewskill.competency.dto.*;
import edu.hcmute.brewskill.competency.service.CompetencyFailure;
import java.util.HashSet;

public final class CompetencyValidation {
    private CompetencyValidation() {}

    public static CompetencyFailure invalid(String message) {
        return new CompetencyFailure(400, "VALIDATION_ERROR", message);
    }

    public static String name(String value, String message) {
        if (value == null || value.isBlank()) throw invalid(message);
        if (value.strip().length() > 200)
            throw invalid("Names must contain at most 200 characters.");
        return value.strip();
    }

    public static String description(String value) {
        if (value == null) return "";
        if (value.length() > 2000)
            throw invalid("Descriptions must contain at most 2000 characters.");
        return value.strip();
    }

    public static void group(GroupInput input) {
        if (input == null) throw invalid("Group Name is required.");
        name(input.name(), "Group Name is required.");
        description(input.description());
    }

    public static ScoringScale skill(SkillInput input) {
        if (input == null) throw invalid("Please fill out all required fields.");
        name(input.name(), "Please fill out all required fields.");
        if (input.criteria() == null || input.criteria().isEmpty() || input.criteria().size() > 100)
            throw invalid("A skill must contain between 1 and 100 valid assessment criteria.");
        var ids = new HashSet<Long>();
        var names = new HashSet<String>();
        for (CriterionInput criterion : input.criteria()) {
            if (criterion == null) throw invalid("Please fill out all required fields.");
            name(criterion.name(), "Please fill out all required fields.");
            description(criterion.description());
            if (!names.add(criterion.name().strip().toLowerCase(java.util.Locale.ROOT)))
                throw invalid("Criterion names must be unique within a skill.");
            if (criterion.id() != null && (criterion.id() <= 0 || !ids.add(criterion.id())))
                throw invalid("Criterion IDs must be positive and unique.");
        }
        try {
            return ScoringScale.valueOf(input.scoringScale() == null ? "" : input.scoringScale());
        } catch (IllegalArgumentException failure) {
            throw invalid("Select a valid scoring scale: 1-5 or 0-100.");
        }
    }

    public static void version(Long supplied, long actual) {
        if (supplied == null || supplied < 0) throw invalid("A valid version is required.");
        if (supplied != actual)
            throw new CompetencyFailure(
                    409,
                    "STALE_VERSION",
                    "This record changed. Reload the latest data and try again.");
    }

    public static void newVersion(Long version) {
        if (version != null) throw invalid("Do not supply a version when creating a record.");
    }
}
