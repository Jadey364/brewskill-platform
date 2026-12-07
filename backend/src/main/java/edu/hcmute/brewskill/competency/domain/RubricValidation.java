package edu.hcmute.brewskill.competency.domain;

import static edu.hcmute.brewskill.competency.domain.CompetencyValidation.*;

import edu.hcmute.brewskill.competency.dto.RubricBand;
import java.math.BigDecimal;
import java.util.*;

public final class RubricValidation {
    private RubricValidation() {}

    public static List<RubricBand> validate(List<RubricBand> guide, ScoringScale scale) {
        if (guide == null || guide.isEmpty()) return List.of();
        if (guide.size() > 100) throw invalid("A scoring guide supports at most 100 bands.");
        BigDecimal next = scale == ScoringScale.ONE_TO_FIVE ? BigDecimal.ONE : BigDecimal.ZERO;
        var result = new ArrayList<RubricBand>();
        for (var band : guide) {
            if (band == null || band.minimum() == null || band.maximum() == null)
                throw invalid("Each scoring band requires valid boundaries.");
            var min = band.minimum();
            var max = band.maximum();
            if (min.compareTo(next) != 0)
                throw invalid("Scoring bands must be ordered with no overlaps or gaps.");
            if (scale == ScoringScale.ONE_TO_FIVE) {
                if (min.compareTo(max) != 0 || max.compareTo(BigDecimal.valueOf(5)) > 0)
                    throw invalid(
                            "The 1-5 guide requires exactly one description for each integer score.");
                next = max.add(BigDecimal.ONE);
            } else {
                if (min.signum() < 0
                        || max.compareTo(min) <= 0
                        || max.compareTo(BigDecimal.valueOf(100)) > 0)
                    throw invalid("Scoring ranges must increase within 0-100.");
                next = max;
            }
            var text = description(band.description());
            if (text.isBlank())
                throw invalid("Each configured scoring band requires a description.");
            result.add(
                    new RubricBand(
                            min,
                            max,
                            name(band.level(), "Each scoring band requires a level."),
                            text));
        }
        if (next.compareTo(BigDecimal.valueOf(scale == ScoringScale.ONE_TO_FIVE ? 6 : 100)) != 0)
            throw invalid("A configured scoring guide must cover the entire scoring scale.");
        return List.copyOf(result);
    }
}
