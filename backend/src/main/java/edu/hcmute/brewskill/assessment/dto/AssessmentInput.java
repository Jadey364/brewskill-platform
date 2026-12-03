package edu.hcmute.brewskill.assessment.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public record AssessmentInput(
        @NotNull Long evidenceId,
        @NotNull @DecimalMin("0.0") @DecimalMax("100.0") Double totalScore,
        String feedback,
        @NotNull List<CriterionScoreInput> criterionScores) {}
