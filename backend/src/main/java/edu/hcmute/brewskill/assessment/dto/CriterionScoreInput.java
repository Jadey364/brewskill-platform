package edu.hcmute.brewskill.assessment.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record CriterionScoreInput(
        @NotNull Long criterionId,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double scoreValue) {}
