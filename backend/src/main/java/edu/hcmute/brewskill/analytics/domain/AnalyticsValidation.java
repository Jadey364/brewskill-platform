package edu.hcmute.brewskill.analytics.domain;

import edu.hcmute.brewskill.analytics.service.AnalyticsFailure;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public final class AnalyticsValidation {
    private AnalyticsValidation() {}

    public static AnalyticsFailure invalid(String message) {
        return new AnalyticsFailure(400, "VALIDATION_ERROR", message);
    }

    public static void queryKeys(Map<String, String> query, String... allowed) {
        if (!Set.of(allowed).containsAll(query.keySet()))
            throw invalid("The analytics query is invalid.");
    }

    /** Bounded, literal, case-insensitive substring pattern; mirrors UC-03 escaping. */
    public static String queryPattern(String search, int page, int size) {
        String query = search == null ? "" : search.strip();
        if (page < 0
                || size < 1
                || size > 100
                || (long) page * size > Integer.MAX_VALUE
                || query.length() > 254) throw invalid("The analytics query is invalid.");
        return "%"
                + query.toLowerCase(Locale.ROOT)
                        .replace("!", "!!")
                        .replace("%", "!%")
                        .replace("_", "!_")
                + "%";
    }

    public static LocalDate date(String value) {
        if (value == null || value.isBlank()) return null;
        try {
            return LocalDate.parse(value);
        } catch (DateTimeParseException failure) {
            throw invalid("Filters must use valid ISO calendar dates (yyyy-MM-dd).");
        }
    }

    public static void range(LocalDate from, LocalDate to) {
        if (from != null && to != null && from.isAfter(to))
            throw invalid("The start date must not be after the end date.");
    }

    public static void positive(Long id) {
        if (id == null || id <= 0) throw invalid("A positive record ID is required.");
    }
}
