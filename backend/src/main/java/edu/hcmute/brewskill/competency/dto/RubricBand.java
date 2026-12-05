package edu.hcmute.brewskill.competency.dto;

import java.math.BigDecimal;

/** Descriptive intervals; upper boundary is exclusive except the final score100. */
public record RubricBand(
        BigDecimal minimum, BigDecimal maximum, String level, String description) {}
