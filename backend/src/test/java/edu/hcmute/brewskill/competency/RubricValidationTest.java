package edu.hcmute.brewskill.competency;

import static org.assertj.core.api.Assertions.*;

import edu.hcmute.brewskill.competency.domain.*;
import edu.hcmute.brewskill.competency.dto.RubricBand;
import edu.hcmute.brewskill.competency.service.CompetencyFailure;
import java.math.BigDecimal;
import java.util.*;
import org.junit.jupiter.api.Test;

class RubricValidationTest {
    RubricBand band(double min, double max) {
        return new RubricBand(
                BigDecimal.valueOf(min),
                BigDecimal.valueOf(max),
                "Competent",
                "Observable performance");
    }

    @Test
    void acceptsLegacyEmptyAndCompleteGuidesForBothScales() {
        assertThat(RubricValidation.validate(null, ScoringScale.ONE_TO_FIVE)).isEmpty();
        var discrete =
                java.util.stream.IntStream.rangeClosed(1, 5).mapToObj(i -> band(i, i)).toList();
        assertThat(RubricValidation.validate(discrete, ScoringScale.ONE_TO_FIVE)).hasSize(5);
        assertThat(
                        RubricValidation.validate(
                                List.of(band(0, 39.5), band(39.5, 100)),
                                ScoringScale.ZERO_TO_HUNDRED))
                .hasSize(2);
    }

    @Test
    void rejectsGapsOverlapsInvalidBoundsAndUnobservableDefinitions() {
        for (var bad :
                List.of(
                        List.of(band(0, 40), band(39, 100)),
                        List.of(band(0, 39), band(40, 100)),
                        List.of(band(-1, 100)),
                        List.of(band(0, 101)),
                        List.of(band(0, 99)),
                        List.of(band(0, 0)),
                        List.of(
                                new RubricBand(
                                        BigDecimal.ZERO, BigDecimal.valueOf(100), "Level", " "))))
            assertThatThrownBy(() -> RubricValidation.validate(bad, ScoringScale.ZERO_TO_HUNDRED))
                    .isInstanceOf(CompetencyFailure.class);
        assertThatThrownBy(
                        () ->
                                RubricValidation.validate(
                                        List.of(band(1, 5)), ScoringScale.ONE_TO_FIVE))
                .isInstanceOf(CompetencyFailure.class);
    }
}
