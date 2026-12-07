package edu.hcmute.brewskill.analytics;

import static org.assertj.core.api.Assertions.assertThat;

import edu.hcmute.brewskill.analytics.domain.CompetencyScoring;
import java.util.List;
import org.junit.jupiter.api.Test;

class CompetencyScoringTest {

    @Test
    void normalizesBothApprovedScalesToZeroThroughHundred() {
        assertThat(CompetencyScoring.normalize(4, "ONE_TO_FIVE")).isEqualTo(80.0);
        assertThat(CompetencyScoring.normalize(5, "ONE_TO_FIVE")).isEqualTo(100.0);
        assertThat(CompetencyScoring.normalize(0, "ONE_TO_FIVE")).isEqualTo(0.0);
        assertThat(CompetencyScoring.normalize(80, "ZERO_TO_HUNDRED")).isEqualTo(80.0);
        assertThat(CompetencyScoring.normalize(100, "ZERO_TO_HUNDRED")).isEqualTo(100.0);
    }

    @Test
    void clampsOutOfRangeRawScoresInsteadOfInventingData() {
        assertThat(CompetencyScoring.normalize(-3, "ONE_TO_FIVE")).isEqualTo(0.0);
        assertThat(CompetencyScoring.normalize(9, "ONE_TO_FIVE")).isEqualTo(100.0);
        assertThat(CompetencyScoring.normalize(120, "ZERO_TO_HUNDRED")).isEqualTo(100.0);
    }

    @Test
    void roundsHalfUpToTwoDecimals() {
        assertThat(CompetencyScoring.round2(83.335)).isEqualTo(83.34);
        assertThat(CompetencyScoring.round2(2.0 / 3.0)).isEqualTo(0.67);
        assertThat(CompetencyScoring.round2(80.0)).isEqualTo(80.0);
    }

    @Test
    void meanOfNoAssessedSkillsIsZeroNeverAFabricatedScore() {
        assertThat(CompetencyScoring.mean(List.of())).isEqualTo(0.0);
        assertThat(CompetencyScoring.mean(List.of(80.0, 60.0))).isEqualTo(70.0);
    }

    @Test
    void gapIsStrictlyBelowTheLockedTargetOfEighty() {
        assertThat(CompetencyScoring.isGap(79.99)).isTrue();
        assertThat(CompetencyScoring.isGap(80.0)).isFalse();
        assertThat(CompetencyScoring.isGap(80.01)).isFalse();
        assertThat(CompetencyScoring.TARGET_SCORE).isEqualTo(80.0);
    }
}
