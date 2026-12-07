package edu.hcmute.brewskill.training.controller;

import static edu.hcmute.brewskill.training.domain.TrainingValidation.invalid;

import com.fasterxml.jackson.databind.JsonNode;

/** Strict JSON scalar binding shared by Training write endpoints. */
final class TrainingRequestBinding {
    private TrainingRequestBinding() {}

    static void version(JsonNode body) {
        var version = body.get("version");
        if (!body.isObject()
                || version == null
                || !version.isIntegralNumber()
                || !version.canConvertToLong()
                || version.longValue() < 0) throw invalid("A current version is required.");
    }

    static void optionalId(JsonNode value) {
        if (value != null
                && !value.isNull()
                && (!value.isIntegralNumber()
                        || !value.canConvertToLong()
                        || value.longValue() <= 0))
            throw invalid("Record IDs must be positive integers.");
    }

    static void strings(JsonNode body, String... fields) {
        for (var field : fields) {
            var value = body.get(field);
            if (value != null && !value.isNull() && !value.isTextual())
                throw invalid("The program request is invalid.");
        }
    }
}
