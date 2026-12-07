package edu.hcmute.brewskill.analytics.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Owner-locked scoring policy (2026-12-05, UC-02 enhancement): equal criterion weights, Criteria ->
 * Skill -> Group -> Overall aggregation, normalized 0-100, latest completed assessment per skill,
 * unassessed skills excluded, target threshold 80.
 *
 * <p>UC-06 applies this policy read-side only. The shared analytics.competency_score written by
 * UC-05 (historical average of total_score) and consumed by UC-07 is intentionally NOT modified
 * here; reconciling that write path is a separately authorized change.
 */
public final class CompetencyScoring {
    public static final double TARGET_SCORE = 80.0;

    private CompetencyScoring() {}

    public static double scaleMax(String scale) {
        return "ONE_TO_FIVE".equals(scale) ? 5.0 : 100.0;
    }

    public static double normalize(double rawScore, String scale) {
        double max = scaleMax(scale);
        double clamped = Math.max(0.0, Math.min(rawScore, max));
        return clamped / max * 100.0;
    }

    public static double round2(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    public static double mean(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0.0);
    }

    public static boolean isGap(double score) {
        return score < TARGET_SCORE;
    }
}
