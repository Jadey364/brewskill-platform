package edu.hcmute.brewskill.training.domain;

import edu.hcmute.brewskill.training.dto.ProgramInput;
import edu.hcmute.brewskill.training.service.TrainingFailure;
import java.util.*;

public final class TrainingValidation {
    private TrainingValidation() {}

    public static void queryKeys(Map<String, String> query, String... allowed) {
        if (!Set.of(allowed).containsAll(query.keySet()))
            throw invalid("The program query is invalid.");
    }

    public static String queryPattern(String search, int page, int size) {
        String query = search == null ? "" : search.strip();
        if (page < 0
                || size < 1
                || size > 100
                || (long) page * size > Integer.MAX_VALUE
                || query.length() > 254) throw invalid("The program query is invalid.");
        return "%"
                + query.toLowerCase(Locale.ROOT)
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_")
                + "%";
    }

    public static TrainingFailure invalid(String message) {
        return new TrainingFailure(400, "VALIDATION_ERROR", message);
    }

    public static void positive(Long id) {
        if (id == null || id <= 0) throw invalid("A positive record ID is required.");
    }

    public static String name(String name) {
        if (name == null || name.strip().isEmpty()) throw invalid("Program Name is required.");
        if (name.strip().length() > 200)
            throw invalid("Program Name must not exceed 200 characters.");
        return name.strip();
    }

    public static String description(String description) {
        if (description != null && description.length() > 2000)
            throw invalid("Description must not exceed 2000 characters.");
        return description == null ? "" : description;
    }

    public static void ids(List<Long> ids, String emptyMessage) {
        if (ids == null || ids.isEmpty()) throw invalid(emptyMessage);
        if (ids.size() > 1000
                || ids.stream().anyMatch(id -> id == null || id <= 0)
                || new HashSet<>(ids).size() != ids.size())
            throw invalid("Select at most 1000 unique positive record IDs.");
    }

    public static void program(ProgramInput input, boolean editing) {
        if (input == null) throw invalid("Program information is required.");
        name(input.name());
        description(input.description());
        if (input.targetDate() == null && !input.isDraft())
            throw invalid("Target Date is required.");
        if (input.assignedTrainerId() != null) positive(input.assignedTrainerId());
        if (!input.isDraft() || input.skillIds() == null || !input.skillIds().isEmpty())
            ids(input.skillIds(), "A training program must have at least one competency linked.");
        if (!input.isDraft() || input.baristaIds() == null || !input.baristaIds().isEmpty())
            ids(input.baristaIds(), "Please assign at least one Barista.");
        DeadlinePolicy.dates(input.startDate(), input.targetDate());
        if (editing ? input.version() == null || input.version() < 0 : input.version() != null)
            throw invalid("A current version is required only for an edit.");
    }

    public static TrainingFailure inUse() {
        return new TrainingFailure(
                409,
                "ASSOCIATION_IN_USE",
                "This change is blocked by historical training references.");
    }
}
