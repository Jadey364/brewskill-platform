package edu.hcmute.brewskill.certification.dto;

import jakarta.validation.constraints.NotNull;

public record IssueCertificateRequest(
        @NotNull Long baristaId,
        String comments) {
}