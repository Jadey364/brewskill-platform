package edu.hcmute.brewskill.practice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PracticeEvidenceInput(
        @NotNull Long skillId, @NotBlank String fileUrl, String notes) {}
